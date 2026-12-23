package de.pdzierzon.reissbrett.blueprint;

import static de.pdzierzon.reissbrett.blueprint.TestBlueprints.docsJson;
import static de.pdzierzon.reissbrett.blueprint.TestBlueprints.json;
import static de.pdzierzon.reissbrett.blueprint.TestBlueprints.parseCleanly;
import static de.pdzierzon.reissbrett.blueprint.TestBlueprints.parseSuccessfully;
import static de.pdzierzon.reissbrett.blueprint.TestBlueprints.row;
import static de.pdzierzon.reissbrett.blueprint.TestBlueprints.stoneCubeJson;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class BlueprintWriterTest {
    /** Goes through text, like a file or a network message. */
    private static Blueprint writeAndRead(Blueprint blueprint) {
        String text = BlueprintWriter.write(blueprint).toString();
        return parseSuccessfully(JsonParser.parseString(text)).blueprint();
    }

    @ParameterizedTest
    @ValueSource(strings = {"stone_cube", "kleines_blockhaeuschen"})
    void roundTripKeepsExampleBlueprints(String name) {
        Blueprint blueprint = parseCleanly(docsJson(name));

        Blueprint copy = writeAndRead(blueprint);

        assertEquals(blueprint, copy);
        assertEquals(blueprint.hashCode(), copy.hashCode());
    }

    @Test
    void writesTheSameJsonForCompleteFiles() {
        JsonObject logCabin = docsJson("kleines_blockhaeuschen");

        assertEquals(stoneCubeJson(), BlueprintWriter.write(parseCleanly(stoneCubeJson())));
        assertEquals(logCabin, BlueprintWriter.write(parseCleanly(logCabin)));
    }

    @Test
    void roundTripKeepsAllFields() {
        Blueprint blueprint = parseSuccessfully(json("""
                {
                  "format_version": 1,
                  "name": { "translate": "some.key", "with": ["a"], "color": "red" },
                  "description": ["Two ", { "text": "parts", "bold": true }],
                  "size": [4, 2, 1],
                  "front": "west",
                  "ground_level": 1,
                  "palette": [
                    "stone",
                    "minecraft:oak_stairs[half=top,facing=north]",
                    { "state": "minecraft:dirt_path", "item": "dirt", "item_count": 1, "hint": { "translate": "hint" } },
                    { "state": "missing_mod:block[a=b]", "item": "missing_mod:item", "item_count": 0, "optional": true }
                  ],
                  "layers": [{ "y": 1, "description": "Top" }, { "y": 0 }],
                  "phases": [
                    { "id": "b", "name": "B", "description": "Text", "blocks": [[3,1,0,3], [0,0,0,0]] },
                    { "id": "empty", "name": "Empty", "blocks": [] },
                    { "id": "a", "name": "A", "blocks": [[1,0,0,1], [2,0,0,2]] }
                  ]
                }
                """)).blueprint();

        assertEquals(blueprint, writeAndRead(blueprint));
    }

    @Test
    void namedPropertiesAreWrittenAndPartOfEquality() {
        Blueprint named = parseCleanly(row("\"minecraft:oak_stairs[facing=north]\""));
        Blueprint unnamed = parseCleanly(row("\"minecraft:oak_stairs\""));

        assertNotEquals(named, unnamed);
        assertEquals(
                "minecraft:oak_stairs[facing=north]",
                BlueprintWriter.write(named).getAsJsonArray("palette").get(0).getAsString());
        assertEquals(
                "minecraft:oak_stairs",
                BlueprintWriter.write(unnamed).getAsJsonArray("palette").get(0).getAsString());
    }
}
