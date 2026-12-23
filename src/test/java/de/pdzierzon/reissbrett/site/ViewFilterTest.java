package de.pdzierzon.reissbrett.site;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.pdzierzon.reissbrett.blueprint.Blueprint;
import de.pdzierzon.reissbrett.blueprint.TestBlueprints;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class ViewFilterTest {
    private static final BlueprintView ALL = BlueprintView.DEFAULT;

    private final Blueprint cube = TestBlueprints.parseCleanly(TestBlueprints.stoneCubeJson());

    @Test
    void wholeBuildingShowsAllBlocks() {
        assertEquals(27, countMissingShown(ALL));
    }

    @Test
    void layerShowsOnlyItsBlocks() {
        assertEquals(9, countMissingShown(layer(0)));
        assertEquals(9, countMissingShown(layer(1)));
        assertEquals(9, countMissingShown(layer(2)));
        assertTrue(ViewFilter.shows(layer(1), 1, BlockStatus.MISSING));
        assertFalse(ViewFilter.shows(layer(1), 0, BlockStatus.MISSING));
        assertFalse(ViewFilter.shows(layer(1), 2, BlockStatus.MISSING));
    }

    @ParameterizedTest
    @EnumSource(names = {"WRONG_BLOCK", "WRONG_STATE"})
    void mistakesStayVisibleInLowerLayersOnly(BlockStatus mistake) {
        assertTrue(ViewFilter.shows(layer(1), 0, mistake));
        assertTrue(ViewFilter.shows(layer(1), 1, mistake));
        assertFalse(ViewFilter.shows(layer(1), 2, mistake));
    }

    @Test
    void blocksInTheWayAreOnlyShownWithTheWholeBuilding() {
        assertTrue(ViewFilter.shows(ALL, 0, BlockStatus.OBSTRUCTED));
        for (int layer = 0; layer < 3; layer++) {
            assertFalse(ViewFilter.shows(layer(1), layer, BlockStatus.OBSTRUCTED));
        }
    }

    @ParameterizedTest
    @EnumSource
    void hiddenViewShowsNothing(BlockStatus status) {
        assertFalse(ViewFilter.shows(ALL.withVisible(false), 0, status));
        assertFalse(ViewFilter.shows(layer(0).withVisible(false), 0, status));
        assertFalse(ViewFilter.shows(layer(1).withVisible(false), 0, status));
    }

    private long countMissingShown(BlueprintView view) {
        return cube.blocks().stream()
                .filter(block -> ViewFilter.shows(view, block.pos().getY(), BlockStatus.MISSING))
                .count();
    }

    private static BlueprintView layer(int layer) {
        return ALL.withMode(ViewMode.LAYER).withLayer(layer);
    }
}
