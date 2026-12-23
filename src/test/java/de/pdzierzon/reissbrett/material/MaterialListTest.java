package de.pdzierzon.reissbrett.material;

import static de.pdzierzon.reissbrett.blueprint.TestBlueprints.docsJson;
import static de.pdzierzon.reissbrett.blueprint.TestBlueprints.parseCleanly;
import static de.pdzierzon.reissbrett.blueprint.TestBlueprints.parseSuccessfully;
import static de.pdzierzon.reissbrett.blueprint.TestBlueprints.row;
import static de.pdzierzon.reissbrett.blueprint.TestBlueprints.stoneCubeJson;
import static org.junit.jupiter.api.Assertions.assertEquals;

import de.pdzierzon.reissbrett.blueprint.Blueprint;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

class MaterialListTest {
    private static ResourceLocation id(String id) {
        return ResourceLocation.parse(id);
    }

    private static MaterialList all(Blueprint blueprint) {
        return MaterialList.of(blueprint, MaterialList.Filter.ALL);
    }

    @Test
    void countsStoneCube() {
        MaterialList materials = all(parseCleanly(stoneCubeJson()));

        assertEquals(Map.of(id("stone"), 27L), materials.required());
        assertEquals(Map.of(), materials.optional());
    }

    @Test
    void countsLogCabin() {
        MaterialList materials = all(parseCleanly(docsJson("kleines_blockhaeuschen")));

        assertEquals(55, materials.required().get(id("spruce_stairs")));
        assertEquals(47, materials.required().get(id("oak_planks")));
        assertEquals(44, materials.required().get(id("spruce_log")));
        assertEquals(Map.of(id("poppy"), 1L, id("dandelion"), 1L), materials.optional());
    }

    @Test
    void filtersByLayerAndPhase() {
        Blueprint cube = parseCleanly(stoneCubeJson());
        assertEquals(Map.of(id("stone"), 9L), MaterialList.of(cube, new MaterialList.Filter.Layer(1)).required());

        Blueprint cabin = parseCleanly(docsJson("kleines_blockhaeuschen"));
        MaterialList groundLayer = MaterialList.of(cabin, new MaterialList.Filter.Layer(0));
        MaterialList foundation = MaterialList.of(cabin, new MaterialList.Filter.Phase(0));
        // The path in layer 0 belongs to the garden phase and is made of dirt.
        assertEquals(4, groundLayer.required().get(id("dirt")));
        assertEquals(59, groundLayer.required().values().stream().mapToLong(Long::longValue).sum());
        assertEquals(55, foundation.required().values().stream().mapToLong(Long::longValue).sum());
    }

    @Test
    void usesItemFromPalette() {
        MaterialList materials = all(parseCleanly(row(
                "{ \"state\": \"minecraft:dirt_path\", \"item\": \"minecraft:dirt\" }", "\"minecraft:dirt\"")));

        assertEquals(Map.of(id("dirt"), 2L), materials.required());
    }

    @Test
    void usesItemCountFromPalette() {
        MaterialList materials = all(parseCleanly(row(
                "{ \"state\": \"minecraft:stone\", \"item_count\": 0 }",
                "{ \"state\": \"minecraft:dirt\", \"item_count\": 3 }")));

        assertEquals(Map.of(id("dirt"), 3L), materials.required());
    }

    @Test
    void listsOptionalMaterialsSeparately() {
        MaterialList materials = all(parseCleanly(row(
                "{ \"state\": \"minecraft:poppy\", \"optional\": true }", "\"minecraft:stone\"")));

        assertEquals(Map.of(id("stone"), 1L), materials.required());
        assertEquals(Map.of(id("poppy"), 1L), materials.optional());
    }

    @Test
    void listsUnknownBlocksWithTheirId() {
        MaterialList materials = all(parseSuccessfully(row("\"missing_mod:block[facing=east]\"")).blueprint());

        assertEquals(Map.of(id("missing_mod:block"), 1L), materials.required());
    }

    @Test
    void skipsBlocksWithoutItem() {
        assertEquals(Map.of(), all(parseCleanly(row("\"minecraft:fire\""))).required());
    }

    @Test
    void byCountPutsTheLargestCountFirst() {
        Map<ResourceLocation, Long> materials = new LinkedHashMap<>();
        materials.put(ResourceLocation.withDefaultNamespace("a"), 2L);
        materials.put(ResourceLocation.withDefaultNamespace("b"), 80L);
        materials.put(ResourceLocation.withDefaultNamespace("c"), 2L);

        assertEquals(
                List.of("b", "a", "c"),
                MaterialList.byCount(materials).stream().map(entry -> entry.getKey().getPath()).toList());
    }
}
