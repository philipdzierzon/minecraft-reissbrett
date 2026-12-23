package de.pdzierzon.reissbrett.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.pdzierzon.reissbrett.Reissbrett;
import de.pdzierzon.reissbrett.blueprint.Blueprint;
import de.pdzierzon.reissbrett.blueprint.BlueprintSummary;
import de.pdzierzon.reissbrett.blueprint.TestBlueprints;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class ClientBlueprintCacheTest {
    private final Blueprint blueprint = TestBlueprints.parseCleanly(TestBlueprints.stoneCubeJson());

    @AfterEach
    void clear() {
        ClientBlueprintCache.clear();
    }

    @Test
    void newListReplacesTheOldOne() {
        ClientBlueprintCache.replaceAll(List.of(blueprint), Set.of());

        assertEquals(List.of(BlueprintSummary.of(blueprint, false)), ClientBlueprintCache.summaries());
        assertEquals(Optional.of(blueprint), ClientBlueprintCache.get(blueprint.id()));

        ClientBlueprintCache.replaceAll(List.of(), Set.of());

        assertEquals(Optional.empty(), ClientBlueprintCache.get(blueprint.id()));
    }

    @Test
    void brokenFilesMarkTheirBlueprintsAsOutdated() {
        ResourceLocation lost = Reissbrett.id("lost");

        ClientBlueprintCache.replaceAll(List.of(blueprint), Set.of(blueprint.id(), lost));

        assertEquals(List.of(BlueprintSummary.of(blueprint, true)), ClientBlueprintCache.summaries());
        assertTrue(ClientBlueprintCache.isFileBroken(lost));
        assertEquals(Set.of(blueprint.id(), lost), ClientBlueprintCache.brokenFiles());

        ClientBlueprintCache.replaceAll(List.of(blueprint), Set.of());

        assertEquals(List.of(BlueprintSummary.of(blueprint, false)), ClientBlueprintCache.summaries());
        assertFalse(ClientBlueprintCache.isFileBroken(lost));
    }

    @Test
    void clearForgetsEverything() {
        ClientBlueprintCache.replaceAll(List.of(blueprint), Set.of());

        ClientBlueprintCache.clear();

        assertEquals(List.of(), ClientBlueprintCache.summaries());
        assertEquals(Optional.empty(), ClientBlueprintCache.get(blueprint.id()));
    }
}
