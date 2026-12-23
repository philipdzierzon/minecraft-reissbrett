package de.pdzierzon.reissbrett.blueprint;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.pdzierzon.reissbrett.Reissbrett;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

/** Loads and parses blueprints for tests. */
public final class TestBlueprints {
    public static final ResourceLocation ID = Reissbrett.id("test");

    private TestBlueprints() {
    }

    /** The stone cube as shipped with the mod. */
    public static JsonObject stoneCubeJson() {
        return load(Reissbrett.class, "/data/reissbrett/reissbrett/blueprint/stone_cube.json");
    }

    /** A blueprint from {@code docs/blueprints}. */
    public static JsonObject docsJson(String name) {
        return load(TestBlueprints.class, "/blueprints/" + name + ".json");
    }

    /** A valid blueprint of one phase with the palette entries side by side, each used once. */
    public static JsonObject row(String... paletteEntries) {
        StringBuilder blocks = new StringBuilder();
        for (int i = 0; i < paletteEntries.length; i++) {
            blocks.append(i == 0 ? "" : ",").append("[%d,0,0,%d]".formatted(i, i));
        }
        return json("""
                {
                  "format_version": 1,
                  "name": "Test",
                  "size": [%d, 1, 1],
                  "palette": [%s],
                  "phases": [{ "id": "all", "name": "All", "blocks": [%s] }]
                }
                """.formatted(paletteEntries.length, String.join(",", paletteEntries), blocks));
    }

    public static JsonObject json(String text) {
        return JsonParser.parseString(text).getAsJsonObject();
    }

    public static BlueprintParseResult parse(JsonElement json) {
        return BlueprintParser.parse(ID, json, BuiltInRegistries.BLOCK.asLookup());
    }

    public static BlueprintParseResult.Success parseSuccessfully(JsonElement json) {
        return assertInstanceOf(BlueprintParseResult.Success.class, parse(json));
    }

    /** Parses a blueprint that must cause neither errors nor warnings. */
    public static Blueprint parseCleanly(JsonElement json) {
        BlueprintParseResult.Success success = parseSuccessfully(json);
        assertEquals(List.of(), success.warnings());
        return success.blueprint();
    }

    private static JsonObject load(Class<?> owner, String path) {
        try (Reader reader = new InputStreamReader(
                Objects.requireNonNull(owner.getResourceAsStream(path), path), StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
