package de.pdzierzon.reissbrett.blueprint;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

/** Writes blueprints in the newest format version. {@link BlueprintParser} reads the result as an equal blueprint. */
public final class BlueprintWriter {
    private BlueprintWriter() {
    }

    public static JsonObject write(Blueprint blueprint) {
        JsonObject root = new JsonObject();
        root.addProperty("format_version", BlueprintParser.FORMAT_VERSION);
        root.add("name", writeComponent(blueprint.name()));
        blueprint.description().ifPresent(description -> root.add("description", writeComponent(description)));
        blueprint.author().ifPresent(author -> root.addProperty("author", author));
        root.add("size", writeInts(blueprint.size().getX(), blueprint.size().getY(), blueprint.size().getZ()));
        root.addProperty("front", blueprint.front().getSerializedName());
        root.addProperty("ground_level", blueprint.groundLevel());

        JsonArray palette = new JsonArray();
        blueprint.palette().forEach(entry -> palette.add(writePaletteEntry(entry)));
        root.add("palette", palette);

        if (!blueprint.layerInfos().isEmpty()) {
            JsonArray layers = new JsonArray();
            blueprint.layerInfos().forEach(layer -> layers.add(writeLayer(layer)));
            root.add("layers", layers);
        }

        JsonArray phases = new JsonArray();
        blueprint.phases().forEach(phase -> phases.add(writePhase(phase)));
        root.add("phases", phases);
        return root;
    }

    private static JsonElement writePaletteEntry(PaletteEntry entry) {
        JsonObject object = new JsonObject();
        object.addProperty("state", entry.unknownState().orElseGet(() -> writeState(entry)));
        entry.item().ifPresent(item -> object.addProperty("item", item.toString()));
        entry.itemCount().ifPresent(count -> object.addProperty("item_count", count));
        if (entry.optional()) {
            object.addProperty("optional", true);
        }
        entry.hint().ifPresent(hint -> object.add("hint", writeComponent(hint)));
        return object.size() == 1 ? object.get("state") : object;
    }

    /** Writes only the named properties, in the order defined by the block. */
    private static String writeState(PaletteEntry entry) {
        String properties = entry.state().getProperties().stream()
                .filter(entry.namedProperties()::contains)
                .map(property -> property.getName() + "=" + valueName(entry.state(), property))
                .collect(Collectors.joining(","));
        return properties.isEmpty() ? entry.blockId().toString() : entry.blockId() + "[" + properties + "]";
    }

    private static <T extends Comparable<T>> String valueName(BlockState state, Property<T> property) {
        return property.getName(state.getValue(property));
    }

    private static JsonObject writeLayer(LayerInfo layer) {
        JsonObject object = new JsonObject();
        object.addProperty("y", layer.y());
        layer.name().ifPresent(name -> object.add("name", writeComponent(name)));
        layer.description().ifPresent(description -> object.add("description", writeComponent(description)));
        return object;
    }

    private static JsonObject writePhase(Phase phase) {
        JsonObject object = new JsonObject();
        object.addProperty("id", phase.id());
        object.add("name", writeComponent(phase.name()));
        phase.description().ifPresent(description -> object.add("description", writeComponent(description)));
        JsonArray blocks = new JsonArray();
        for (BlueprintBlock block : phase.blocks()) {
            BlockPos pos = block.pos();
            blocks.add(writeInts(pos.getX(), pos.getY(), pos.getZ(), block.paletteIndex()));
        }
        object.add("blocks", blocks);
        return object;
    }

    private static JsonArray writeInts(int... values) {
        JsonArray array = new JsonArray(values.length);
        for (int value : values) {
            array.add(value);
        }
        return array;
    }

    private static JsonElement writeComponent(Component component) {
        return ComponentSerialization.CODEC.encodeStart(JsonOps.INSTANCE, component).getOrThrow();
    }
}
