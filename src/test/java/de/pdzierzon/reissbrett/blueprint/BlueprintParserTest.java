package de.pdzierzon.reissbrett.blueprint;

import static de.pdzierzon.reissbrett.blueprint.TestBlueprints.docsJson;
import static de.pdzierzon.reissbrett.blueprint.TestBlueprints.json;
import static de.pdzierzon.reissbrett.blueprint.TestBlueprints.parse;
import static de.pdzierzon.reissbrett.blueprint.TestBlueprints.parseCleanly;
import static de.pdzierzon.reissbrett.blueprint.TestBlueprints.parseSuccessfully;
import static de.pdzierzon.reissbrett.blueprint.TestBlueprints.row;
import static de.pdzierzon.reissbrett.blueprint.TestBlueprints.stoneCubeJson;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class BlueprintParserTest {
    /** Two phases and a layer description, so that every rule can be broken by changing one field. */
    private static JsonObject valid() {
        return json("""
                {
                  "format_version": 1,
                  "name": "Test",
                  "size": [2, 2, 1],
                  "palette": ["minecraft:stone", { "state": "minecraft:dirt" }],
                  "layers": [{ "y": 0, "name": "Bottom" }, { "y": 1 }],
                  "phases": [
                    { "id": "one", "name": "One", "blocks": [[0,0,0,0], [1,0,0,1]] },
                    { "id": "two", "name": "Two", "blocks": [[0,1,0,0]] }
                  ]
                }
                """);
    }

    private static JsonObject phase(JsonObject root, int index) {
        return root.getAsJsonArray("phases").get(index).getAsJsonObject();
    }

    private static JsonElement value(String text) {
        return JsonParser.parseString(text);
    }

    private static void assertRejected(JsonElement json, String field, String reason) {
        String error = assertInstanceOf(BlueprintParseResult.Failure.class, parse(json)).error();
        String prefix = "Blueprint reissbrett:test, field " + field + ": ";
        assertTrue(error.startsWith(prefix), error);
        assertTrue(error.substring(prefix.length()).contains(reason), error);
    }

    private static void assertWarnings(JsonElement json, String... expectedParts) {
        List<String> warnings = parseSuccessfully(json).warnings();
        assertEquals(expectedParts.length, warnings.size(), warnings::toString);
        for (int i = 0; i < expectedParts.length; i++) {
            String warning = warnings.get(i);
            assertTrue(warning.startsWith("Blueprint reissbrett:test, field " + expectedParts[i]), warning);
        }
    }

    // Example files

    @Test
    void readsStoneCube() {
        Blueprint blueprint = parseCleanly(stoneCubeJson());

        assertEquals(TestBlueprints.ID, blueprint.id());
        assertEquals(Component.literal("Steinwürfel"), blueprint.name());
        assertEquals(Optional.of("Claude"), blueprint.author());
        assertEquals(new Vec3i(3, 3, 3), blueprint.size());
        assertEquals(Direction.SOUTH, blueprint.front());
        assertEquals(0, blueprint.groundLevel());
        assertEquals(27, blueprint.blockCount());
        assertEquals(3, blueprint.layerCount());
        assertEquals(1, blueprint.phases().size());
    }

    @Test
    void shippedStoneCubeMatchesDocumentation() {
        assertEquals(docsJson("stone_cube"), stoneCubeJson());
    }

    @Test
    void readsLogCabin() {
        Blueprint blueprint = parseCleanly(docsJson("kleines_blockhaeuschen"));

        assertEquals(329, blueprint.blockCount());
        assertEquals(9, blueprint.layerCount());
        assertEquals(1, blueprint.groundLevel());
        assertEquals(9, blueprint.layerInfos().size());
        assertEquals(
                List.of("fundament", "waende", "innenausbau", "dach", "garten"),
                blueprint.phases().stream().map(Phase::id).toList());
        assertEquals(59, blueprint.blocksInLayer(0).size());
        assertEquals(55, blueprint.blocksInPhase(0).size());
    }

    // Access

    @Test
    void findsBlocksByPositionLayerAndPhase() {
        Blueprint blueprint = parseCleanly(valid());

        BlueprintBlock dirt = new BlueprintBlock(new BlockPos(1, 0, 0), 1, 0);
        BlueprintBlock top = new BlueprintBlock(new BlockPos(0, 1, 0), 0, 1);
        assertEquals(Optional.of(dirt), blueprint.blockAt(new BlockPos(1, 0, 0)));
        assertSame(Blocks.DIRT, blueprint.paletteEntry(dirt).state().getBlock());
        assertEquals(Optional.empty(), blueprint.blockAt(new BlockPos(1, 1, 0)));
        assertEquals(Optional.empty(), blueprint.blockAt(new BlockPos(-1, 0, 0)));
        assertEquals(Optional.empty(), blueprint.blockAt(new BlockPos(0, 2, 0)));
        assertEquals(List.of(top), blueprint.blocksInLayer(1));
        assertEquals(List.of(top), blueprint.blocksInPhase(1));
        assertThrows(IndexOutOfBoundsException.class, () -> blueprint.blocksInLayer(2));
        assertThrows(IndexOutOfBoundsException.class, () -> blueprint.blocksInPhase(2));
    }

    @Test
    void findsEveryBlockOfTheLogCabinAtItsPosition() {
        Blueprint blueprint = parseCleanly(docsJson("kleines_blockhaeuschen"));

        for (BlueprintBlock block : blueprint.blocks()) {
            assertEquals(Optional.of(block), blueprint.blockAt(block.pos()));
        }
    }

    // Fields

    @Test
    void usesDefaultsForMissingOptionalFields() {
        Blueprint blueprint = parseCleanly(row("\"minecraft:stone\""));

        assertEquals(Optional.empty(), blueprint.description());
        assertEquals(Optional.empty(), blueprint.author());
        assertEquals(Direction.SOUTH, blueprint.front());
        assertEquals(0, blueprint.groundLevel());
        assertEquals(List.of(), blueprint.layerInfos());
        PaletteEntry entry = blueprint.palette().getFirst();
        assertEquals(Optional.empty(), entry.item());
        assertEquals(OptionalInt.empty(), entry.itemCount());
        assertFalse(entry.optional());
        assertEquals(Optional.empty(), entry.hint());
        assertFalse(entry.isUnknown());
    }

    @Test
    void readsPaletteObject() {
        PaletteEntry entry = parseCleanly(row("""
                { "state": "minecraft:dirt_path", "item": "minecraft:dirt", "item_count": 2, "optional": true, "hint": "Tip" }
                """)).palette().getFirst();

        assertSame(Blocks.DIRT_PATH, entry.state().getBlock());
        assertEquals(Optional.of(ResourceLocation.withDefaultNamespace("dirt")), entry.item());
        assertEquals(OptionalInt.of(2), entry.itemCount());
        assertTrue(entry.optional());
        assertEquals(Optional.of(Component.literal("Tip")), entry.hint());
    }

    @Test
    void readsTranslatableTexts() {
        JsonObject json = valid();
        json.add("name", value("{ \"translate\": \"some.key\" }"));

        assertEquals(Component.translatable("some.key"), parseCleanly(json).name());
    }

    @Test
    void remembersNamedProperties() {
        PaletteEntry entry = parseCleanly(row("\"minecraft:oak_stairs[facing=east]\"")).palette().getFirst();

        assertEquals(Set.of(StairBlock.FACING), entry.namedProperties());
        assertEquals(Blocks.OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.EAST), entry.state());
    }

    @Test
    void remembersNamedPropertiesWithDefaultValue() {
        PaletteEntry entry = parseCleanly(row("\"minecraft:oak_stairs[facing=north]\"")).palette().getFirst();

        assertEquals(Blocks.OAK_STAIRS.defaultBlockState(), entry.state());
        assertEquals(Set.of(StairBlock.FACING), entry.namedProperties());
    }

    // Errors

    @ParameterizedTest
    @ValueSource(strings = {"format_version", "name", "size", "palette", "phases"})
    void rejectsMissingRootField(String field) {
        JsonObject json = valid();
        json.remove(field);

        assertRejected(json, field, "missing");
    }

    @ParameterizedTest
    @ValueSource(strings = {"id", "name", "blocks"})
    void rejectsMissingPhaseField(String field) {
        JsonObject json = valid();
        phase(json, 1).remove(field);

        assertRejected(json, "phases[1]." + field, "missing");
    }

    @Test
    void rejectsMissingPaletteState() {
        assertRejected(row("{ \"item\": \"minecraft:dirt\" }"), "palette[0].state", "missing");
    }

    @Test
    void rejectsMissingLayerHeight() {
        JsonObject json = valid();
        json.add("layers", value("[{ \"name\": \"Bottom\" }]"));

        assertRejected(json, "layers[0].y", "missing");
    }

    @Test
    void rejectsUnknownVersionBeforeAnythingElse() {
        assertRejected(json("{ \"format_version\": 2 }"), "format_version", "unsupported version 2");
    }

    @ParameterizedTest
    @CsvSource(delimiter = ';', value = {
            "[2,0,0,0]; [0]; 2 is outside",
            "[0,2,0,0]; [1]; 2 is outside",
            "[0,0,1,0]; [2]; 1 is outside",
            "[-1,0,0,0]; [0]; -1 is outside",
            "[0,0,0,2]; [3]; palette index 2 does not exist",
            "[0,0,0,-1]; [3]; palette index -1 does not exist",
            "[0,0,0]; ''; expected 4 integers",
            "[0.5,0,0,0]; [0]; expected an integer",
            "[4294967296,0,0,0]; [0]; expected an integer",
    })
    void rejectsInvalidBlock(String block, String fieldSuffix, String reason) {
        JsonObject json = valid();
        phase(json, 0).add("blocks", value("[" + block + "]"));

        assertRejected(json, "phases[0].blocks[0]" + fieldSuffix, reason);
    }

    @Test
    void rejectsDuplicatePositionInPhase() {
        JsonObject json = valid();
        phase(json, 0).add("blocks", value("[[0,0,0,0], [0,0,0,1]]"));

        assertRejected(json, "phases[0].blocks[1]", "position [0, 0, 0] is used more than once");
    }

    @Test
    void rejectsDuplicatePositionAcrossPhases() {
        JsonObject json = valid();
        phase(json, 1).add("blocks", value("[[1,0,0,0]]"));

        assertRejected(json, "phases[1].blocks[0]", "position [1, 0, 0] is used more than once");
    }

    @Test
    void rejectsDuplicatePhaseId() {
        JsonObject json = valid();
        phase(json, 1).addProperty("id", "one");

        assertRejected(json, "phases[1].id", "duplicate phase id 'one'");
    }

    @Test
    void rejectsInvalidPhaseId() {
        JsonObject json = valid();
        phase(json, 0).addProperty("id", "Wände");

        assertRejected(json, "phases[0].id", "may only contain");
    }

    @Test
    void rejectsMissingPhases() {
        JsonObject json = valid();
        json.add("phases", value("[]"));

        assertRejected(json, "phases", "at least one phase");
    }

    @Test
    void rejectsLayerOutsideOfHeight() {
        JsonObject json = valid();
        json.add("layers", value("[{ \"y\": 2 }]"));

        assertRejected(json, "layers[0].y", "2 is outside");
    }

    @Test
    void rejectsDuplicateLayer() {
        JsonObject json = valid();
        json.add("layers", value("[{ \"y\": 1 }, { \"y\": 1 }]"));

        assertRejected(json, "layers[1].y", "more than once");
    }

    @ParameterizedTest
    @CsvSource(delimiter = ';', value = {
            "size; [0,2,1]; size[0]; outside",
            "size; [2,2,65]; size[2]; outside",
            "size; [2,2]; size; expected 3 integers",
            "front; \"up\"; front; not one of",
            "ground_level; 2; ground_level; outside",
            "ground_level; -1; ground_level; outside",
            "ground_level; \"1\"; ground_level; expected an integer",
            "name; 5; name; not a valid text component",
            "author; 5; author; expected a text",
            "phases; {}; phases; expected a list",
            "palette; null; palette; expected a list",
    })
    void rejectsInvalidValue(String key, String value, String field, String reason) {
        JsonObject json = valid();
        json.add(key, value(value));

        assertRejected(json, field, reason);
    }

    @Test
    void rejectsRootThatIsNotAnObject() {
        assertRejected(value("[]"), "(root)", "expected an object");
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "minecraft:Stone",
            "#minecraft:logs",
            "minecraft:oak_stairs[facing=east",
            "minecraft:oak_stairs[facing]",
            "minecraft:oak_stairs[facing=east,facing=west]",
            "minecraft:chest{Lock:\"a\"}",
            "missing_mod:chest{Lock:\"a\"}",
            "missing_mod:block[facing=east",
            "minecraft:air",
            "minecraft:cave_air",
    })
    void rejectsInvalidBlockState(String state) {
        JsonObject json = valid();
        json.getAsJsonArray("palette").get(1).getAsJsonObject().addProperty("state", state);

        assertRejected(json, "palette[1].state", "");
    }

    @ParameterizedTest
    @CsvSource(delimiter = ';', value = {
            "item; \"Not an id\"",
            "item; \"minecraft:air\"",
            "item_count; -1",
            "item_count; 1.5",
            "optional; \"true\"",
    })
    void rejectsInvalidPaletteValue(String key, String value) {
        JsonObject json = valid();
        json.getAsJsonArray("palette").get(1).getAsJsonObject().add(key, value(value));

        assertRejected(json, "palette[1]." + key, "");
    }

    // Warnings

    @ParameterizedTest
    @CsvSource(delimiter = ';', value = {
            "missing_mod:block; missing_mod:block",
            "missing_mod:block[facing=east]; missing_mod:block",
            "minecraft:oak_stairs[missing=east]; minecraft:oak_stairs",
            "minecraft:oak_stairs[facing=up]; minecraft:oak_stairs",
    })
    void replacesUnknownBlockStateWithPlaceholder(String state, String blockId) {
        JsonObject json = row("\"" + state + "\"");

        assertWarnings(json, "palette[0]: unknown block state '" + state + "'");
        PaletteEntry entry = parseSuccessfully(json).blueprint().palette().getFirst();
        assertTrue(entry.isUnknown());
        assertEquals(Optional.of(state), entry.unknownState());
        assertEquals(ResourceLocation.parse(blockId), entry.blockId());
        assertEquals(PaletteEntry.PLACEHOLDER_STATE, entry.state());
        assertEquals(Set.of(), entry.namedProperties());
    }

    @Test
    void warnsAboutUnknownItem() {
        assertWarnings(
                row("{ \"state\": \"minecraft:stone\", \"item\": \"missing_mod:item\" }"),
                "palette[0].item: unknown item 'missing_mod:item'");
    }

    @Test
    void warnsIfNotNormalized() {
        JsonObject json = valid();
        phase(json, 0).add("blocks", value("[[1,0,0,0]]"));
        phase(json, 1).add("blocks", value("[[1,1,0,0]]"));

        assertWarnings(json, "phases: not normalized, the lowest x coordinate is 1");
    }

    @Test
    void warnsIfSizeIsLargerThanNecessary() {
        JsonObject json = valid();
        json.add("size", value("[2,2,5]"));

        assertWarnings(json, "size[2]: 5 is larger than necessary, 1 is enough");
    }

    @Test
    void warnsIfThereAreNoBlocks() {
        JsonObject json = valid();
        phase(json, 0).add("blocks", value("[]"));
        phase(json, 1).add("blocks", value("[]"));

        assertWarnings(json, "phases: the blueprint contains no blocks");
    }
}
