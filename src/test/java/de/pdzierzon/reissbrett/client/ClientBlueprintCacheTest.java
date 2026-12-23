package de.pdzierzon.reissbrett.client;

import static org.junit.jupiter.api.Assertions.assertEquals;

import de.pdzierzon.reissbrett.blueprint.Blueprint;
import de.pdzierzon.reissbrett.blueprint.BlueprintSummary;
import de.pdzierzon.reissbrett.blueprint.TestBlueprints;
import java.util.List;
import java.util.Optional;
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
        ClientBlueprintCache.replaceAll(List.of(blueprint));

        assertEquals(List.of(BlueprintSummary.of(blueprint)), ClientBlueprintCache.summaries());
        assertEquals(Optional.of(blueprint), ClientBlueprintCache.get(blueprint.id()));

        ClientBlueprintCache.replaceAll(List.of());

        assertEquals(Optional.empty(), ClientBlueprintCache.get(blueprint.id()));
    }

    @Test
    void clearForgetsEverything() {
        ClientBlueprintCache.replaceAll(List.of(blueprint));

        ClientBlueprintCache.clear();

        assertEquals(List.of(), ClientBlueprintCache.summaries());
        assertEquals(Optional.empty(), ClientBlueprintCache.get(blueprint.id()));
    }
}
