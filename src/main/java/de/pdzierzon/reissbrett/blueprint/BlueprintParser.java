package de.pdzierzon.reissbrett.blueprint;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandExceptionType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.JsonOps;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.regex.Pattern;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

/** Reads and validates blueprints in the format described in {@code docs/bauplan-format.md}. */
public final class BlueprintParser {
    /** The only format version so far. */
    public static final int FORMAT_VERSION = 1;

    private static final Pattern PHASE_ID = Pattern.compile("[a-z0-9_]+");
    /** Tells a well-formed but unknown block state from a malformed one. */
    private static final Pattern BLOCK_STATE = Pattern.compile("([a-z0-9_.-]+:)?[a-z0-9_./-]+(\\[[^\\[\\]]*])?");
    private static final Set<CommandExceptionType> UNKNOWN_STATE_ERRORS = Set.of(
            BlockStateParser.ERROR_UNKNOWN_BLOCK,
            BlockStateParser.ERROR_UNKNOWN_PROPERTY,
            BlockStateParser.ERROR_INVALID_VALUE);

    private final ResourceLocation id;
    private final HolderLookup<Block> blockLookup;
    private final List<String> warnings = new ArrayList<>();

    private BlueprintParser(ResourceLocation id, HolderLookup<Block> blockLookup) {
        this.id = id;
        this.blockLookup = blockLookup;
    }

    public static BlueprintParseResult parse(ResourceLocation id, JsonElement json, HolderLookup<Block> blocks) {
        BlueprintParser parser = new BlueprintParser(id, blocks);
        try {
            Blueprint blueprint = parser.readBlueprint(json);
            return new BlueprintParseResult.Success(blueprint, parser.warnings);
        } catch (InvalidFieldException e) {
            return new BlueprintParseResult.Failure(parser.message(e.field, e.getMessage()));
        }
    }

    private Blueprint readBlueprint(JsonElement json) throws InvalidFieldException {
        JsonObject root = asObject(json, "(root)");
        // Checked first, because other versions may have different fields.
        int version = asInt(required(root, "", "format_version"), "format_version");
        if (version != FORMAT_VERSION) {
            throw new InvalidFieldException(
                    "format_version", "unsupported version " + version + ", expected " + FORMAT_VERSION);
        }

        Component name = asComponent(required(root, "", "name"), "name");
        Optional<Component> description = optionalComponent(root, "", "description");
        Optional<String> author = root.has("author")
                ? Optional.of(asString(root.get("author"), "author"))
                : Optional.empty();
        Vec3i size = readSize(required(root, "", "size"));
        Direction front = root.has("front") ? readFront(root.get("front")) : Direction.SOUTH;
        int groundLevel = root.has("ground_level") ? asInt(root.get("ground_level"), "ground_level") : 0;
        checkRange(groundLevel, size.getY(), "ground_level");

        List<PaletteEntry> palette = new ArrayList<>();
        JsonArray paletteJson = asArray(required(root, "", "palette"), "palette");
        for (int i = 0; i < paletteJson.size(); i++) {
            palette.add(readPaletteEntry(paletteJson.get(i), "palette[" + i + "]"));
        }

        List<LayerInfo> layers = root.has("layers") ? readLayers(root.get("layers"), size.getY()) : List.of();
        List<Phase> phases = readPhases(required(root, "", "phases"), size, palette.size());

        Blueprint blueprint = new Blueprint(
                id, name, description, author, size, front, groundLevel, palette, layers, phases);
        checkExtent(blueprint);
        return blueprint;
    }

    private Vec3i readSize(JsonElement json) throws InvalidFieldException {
        int[] size = asInts(json, 3, "size");
        for (int i = 0; i < size.length; i++) {
            if (size[i] < 1 || size[i] > Blueprint.MAX_SIZE) {
                throw new InvalidFieldException(
                        "size[" + i + "]", size[i] + " is outside of the range 1 to " + Blueprint.MAX_SIZE);
            }
        }
        return new Vec3i(size[0], size[1], size[2]);
    }

    private Direction readFront(JsonElement json) throws InvalidFieldException {
        String text = asString(json, "front");
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (direction.getSerializedName().equals(text)) {
                return direction;
            }
        }
        throw new InvalidFieldException("front", "'" + text + "' is not one of north, south, east, west");
    }

    private PaletteEntry readPaletteEntry(JsonElement json, String field) throws InvalidFieldException {
        if (!json.isJsonObject()) {
            return readState(
                    asString(json, field), field, Optional.empty(), OptionalInt.empty(), false, Optional.empty());
        }

        JsonObject object = json.getAsJsonObject();
        String stateText = asString(required(object, field, "state"), child(field, "state"));

        Optional<ResourceLocation> item = Optional.empty();
        if (object.has("item")) {
            item = Optional.of(readItem(object.get("item"), child(field, "item")));
        }

        OptionalInt itemCount = OptionalInt.empty();
        if (object.has("item_count")) {
            int count = asInt(object.get("item_count"), child(field, "item_count"));
            if (count < 0) {
                throw new InvalidFieldException(child(field, "item_count"), count + " is negative");
            }
            itemCount = OptionalInt.of(count);
        }

        boolean optional = object.has("optional") && asBoolean(object.get("optional"), child(field, "optional"));
        Optional<Component> hint = optionalComponent(object, field, "hint");
        return readState(stateText, child(field, "state"), item, itemCount, optional, hint);
    }

    private PaletteEntry readState(
            String text,
            String field,
            Optional<ResourceLocation> item,
            OptionalInt itemCount,
            boolean optional,
            Optional<Component> hint)
            throws InvalidFieldException {
        StringReader reader = new StringReader(text);
        BlockStateParser.BlockResult result;
        try {
            result = BlockStateParser.parseForBlock(blockLookup, reader, false);
        } catch (CommandSyntaxException e) {
            if (UNKNOWN_STATE_ERRORS.contains(e.getType()) && BLOCK_STATE.matcher(text).matches()) {
                warn(field, "unknown block state '" + text + "', using a placeholder: " + e.getMessage());
                return new PaletteEntry(
                        PaletteEntry.PLACEHOLDER_STATE, Set.of(), item, itemCount, optional, hint, Optional.of(text));
            }
            throw new InvalidFieldException(field, "invalid block state '" + text + "': " + e.getMessage());
        }
        if (reader.canRead()) {
            throw new InvalidFieldException(
                    field, "invalid block state '" + text + "': unexpected '" + reader.getRemaining() + "'");
        }
        if (result.blockState().isAir()) {
            throw new InvalidFieldException(field, "air is not allowed, leave the cell empty instead");
        }
        return new PaletteEntry(
                result.blockState(), result.properties().keySet(), item, itemCount, optional, hint, Optional.empty());
    }

    private ResourceLocation readItem(JsonElement json, String field) throws InvalidFieldException {
        String text = asString(json, field);
        ResourceLocation itemId = ResourceLocation.tryParse(text);
        if (itemId == null || itemId.getPath().isEmpty()) {
            throw new InvalidFieldException(field, "'" + text + "' is not a valid item id");
        }
        if (itemId.equals(BuiltInRegistries.ITEM.getKey(Items.AIR))) {
            throw new InvalidFieldException(field, "air is not a material, use \"item_count\": 0 instead");
        }
        if (!BuiltInRegistries.ITEM.containsKey(itemId)) {
            warn(field, "unknown item '" + itemId + "'");
        }
        return itemId;
    }

    private List<LayerInfo> readLayers(JsonElement json, int height) throws InvalidFieldException {
        JsonArray array = asArray(json, "layers");
        List<LayerInfo> layers = new ArrayList<>();
        Set<Integer> seen = new HashSet<>();
        for (int i = 0; i < array.size(); i++) {
            String field = "layers[" + i + "]";
            JsonObject object = asObject(array.get(i), field);
            int y = asInt(required(object, field, "y"), child(field, "y"));
            checkRange(y, height, child(field, "y"));
            if (!seen.add(y)) {
                throw new InvalidFieldException(child(field, "y"), "layer " + y + " is described more than once");
            }
            layers.add(new LayerInfo(
                    y, optionalComponent(object, field, "name"), optionalComponent(object, field, "description")));
        }
        return layers;
    }

    private List<Phase> readPhases(JsonElement json, Vec3i size, int paletteSize) throws InvalidFieldException {
        JsonArray array = asArray(json, "phases");
        if (array.isEmpty()) {
            throw new InvalidFieldException("phases", "at least one phase is required");
        }
        List<Phase> phases = new ArrayList<>();
        Set<String> seenIds = new HashSet<>();
        Set<BlockPos> seenPositions = new HashSet<>();
        for (int i = 0; i < array.size(); i++) {
            String field = "phases[" + i + "]";
            JsonObject object = asObject(array.get(i), field);
            String phaseId = asString(required(object, field, "id"), child(field, "id"));
            if (!PHASE_ID.matcher(phaseId).matches()) {
                throw new InvalidFieldException(
                        child(field, "id"), "'" + phaseId + "' may only contain a-z, 0-9 and _ and must not be empty");
            }
            if (!seenIds.add(phaseId)) {
                throw new InvalidFieldException(child(field, "id"), "duplicate phase id '" + phaseId + "'");
            }
            Component name = asComponent(required(object, field, "name"), child(field, "name"));
            Optional<Component> description = optionalComponent(object, field, "description");

            String blocksField = child(field, "blocks");
            JsonArray blocksJson = asArray(required(object, field, "blocks"), blocksField);
            List<BlueprintBlock> blocks = new ArrayList<>();
            for (int j = 0; j < blocksJson.size(); j++) {
                String blockField = blocksField + "[" + j + "]";
                int[] values = asInts(blocksJson.get(j), 4, blockField);
                checkRange(values[0], size.getX(), blockField + "[0]");
                checkRange(values[1], size.getY(), blockField + "[1]");
                checkRange(values[2], size.getZ(), blockField + "[2]");
                if (values[3] < 0 || values[3] >= paletteSize) {
                    throw new InvalidFieldException(
                            blockField + "[3]", "palette index " + values[3] + " does not exist");
                }
                BlockPos pos = new BlockPos(values[0], values[1], values[2]);
                if (!seenPositions.add(pos)) {
                    throw new InvalidFieldException(
                            blockField, "position [" + pos.toShortString() + "] is used more than once");
                }
                blocks.add(new BlueprintBlock(pos, values[3], i));
            }
            phases.add(new Phase(phaseId, name, description, blocks));
        }
        return phases;
    }

    /** Warns if the blueprint does not start at 0 or is larger than its blocks. */
    private void checkExtent(Blueprint blueprint) {
        if (blueprint.blockCount() == 0) {
            warn("phases", "the blueprint contains no blocks");
            return;
        }
        for (Direction.Axis axis : Direction.Axis.values()) {
            int min = Integer.MAX_VALUE;
            int max = Integer.MIN_VALUE;
            for (BlueprintBlock block : blueprint.blocks()) {
                int value = block.pos().get(axis);
                min = Math.min(min, value);
                max = Math.max(max, value);
            }
            if (min > 0) {
                warn("phases", "not normalized, the lowest " + axis.getName() + " coordinate is " + min + ", expected 0");
            }
            int size = blueprint.size().get(axis);
            if (max + 1 < size) {
                warn("size[" + axis.ordinal() + "]", size + " is larger than necessary, " + (max + 1) + " is enough");
            }
        }
    }

    private void warn(String field, String reason) {
        warnings.add(message(field, reason));
    }

    private String message(String field, String reason) {
        return "Blueprint " + id + ", field " + field + ": " + reason;
    }

    private static String child(String parent, String key) {
        return parent.isEmpty() ? key : parent + "." + key;
    }

    private static JsonElement required(JsonObject object, String parent, String key) throws InvalidFieldException {
        JsonElement value = object.get(key);
        if (value == null) {
            throw new InvalidFieldException(child(parent, key), "required field is missing");
        }
        return value;
    }

    private static Optional<Component> optionalComponent(JsonObject object, String parent, String key)
            throws InvalidFieldException {
        return object.has(key) ? Optional.of(asComponent(object.get(key), child(parent, key))) : Optional.empty();
    }

    private static Component asComponent(JsonElement json, String field) throws InvalidFieldException {
        return ComponentSerialization.CODEC
                .parse(JsonOps.INSTANCE, json)
                .getOrThrow(error -> new InvalidFieldException(field, "not a valid text component: " + error));
    }

    private static JsonObject asObject(JsonElement json, String field) throws InvalidFieldException {
        if (!json.isJsonObject()) {
            throw new InvalidFieldException(field, "expected an object");
        }
        return json.getAsJsonObject();
    }

    private static JsonArray asArray(JsonElement json, String field) throws InvalidFieldException {
        if (!json.isJsonArray()) {
            throw new InvalidFieldException(field, "expected a list");
        }
        return json.getAsJsonArray();
    }

    private static String asString(JsonElement json, String field) throws InvalidFieldException {
        if (!json.isJsonPrimitive() || !json.getAsJsonPrimitive().isString()) {
            throw new InvalidFieldException(field, "expected a text");
        }
        return json.getAsString();
    }

    private static boolean asBoolean(JsonElement json, String field) throws InvalidFieldException {
        if (!json.isJsonPrimitive() || !json.getAsJsonPrimitive().isBoolean()) {
            throw new InvalidFieldException(field, "expected true or false");
        }
        return json.getAsBoolean();
    }

    /** Unlike Gson and Vanilla, rejects fractions and values that do not fit instead of truncating them. */
    private static int asInt(JsonElement json, String field) throws InvalidFieldException {
        if (json.isJsonPrimitive() && json.getAsJsonPrimitive().isNumber()) {
            try {
                return json.getAsBigDecimal().intValueExact();
            } catch (ArithmeticException | NumberFormatException e) {
                // Reported below.
            }
        }
        throw new InvalidFieldException(field, "expected an integer");
    }

    private static int[] asInts(JsonElement json, int length, String field) throws InvalidFieldException {
        JsonArray array = asArray(json, field);
        if (array.size() != length) {
            throw new InvalidFieldException(field, "expected " + length + " integers");
        }
        int[] values = new int[length];
        for (int i = 0; i < length; i++) {
            values[i] = asInt(array.get(i), field + "[" + i + "]");
        }
        return values;
    }

    private static void checkRange(int value, int size, String field) throws InvalidFieldException {
        if (value < 0 || value >= size) {
            throw new InvalidFieldException(field, value + " is outside of the range 0 to " + (size - 1));
        }
    }

    private static final class InvalidFieldException extends Exception {
        private final String field;

        private InvalidFieldException(String field, String reason) {
            super(reason);
            this.field = field;
        }
    }
}
