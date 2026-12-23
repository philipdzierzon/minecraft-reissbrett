package de.pdzierzon.reissbrett.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.pdzierzon.reissbrett.TestWorld;
import de.pdzierzon.reissbrett.blueprint.Blueprint;
import de.pdzierzon.reissbrett.blueprint.TestBlueprints;
import de.pdzierzon.reissbrett.client.ClientSiteTracker.TrackedSite;
import de.pdzierzon.reissbrett.site.BlueprintView;
import de.pdzierzon.reissbrett.site.SitePlacement;
import de.pdzierzon.reissbrett.site.ViewMode;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class GhostScenesTest {
    private static final Vec3 NEAR = new Vec3(0, 64, 0);

    private final TestWorld world = new TestWorld();
    private final TrackedSite cube = trackedCube();
    private BlueprintView view = BlueprintView.DEFAULT;

    @AfterEach
    void clear() {
        GhostScenes.clear();
    }

    @Test
    void sceneIsOnlyReplacedWhenTheWorldChanged() {
        update(NEAR, false);
        GhostScene first = onlyScene();

        update(NEAR, true);
        assertSame(first, onlyScene());

        world.set(cube.site().origin(), Blocks.STONE.defaultBlockState());
        update(NEAR, false);
        assertSame(first, onlyScene());
        update(NEAR, true);
        assertNotSame(first, onlyScene());
        assertEquals(26, onlyScene().blocks().size());

        world.set(cube.site().origin(), Blocks.AIR.defaultBlockState());
        update(NEAR, true);
        assertEquals(first, onlyScene());
    }

    /** The wrong block itself does not matter, only the status. */
    @Test
    void sceneIsKeptWhenAWrongBlockIsReplacedByAnother() {
        world.set(cube.site().origin(), Blocks.DIRT.defaultBlockState());
        update(NEAR, true);
        GhostScene first = onlyScene();

        world.set(cube.site().origin(), Blocks.COBBLESTONE.defaultBlockState());
        update(NEAR, true);

        assertSame(first, onlyScene());
    }

    /** Without waiting for the next comparison with the world. */
    @Test
    void sceneIsReplacedAtOnceWhenTheViewChanged() {
        update(NEAR, false);
        assertEquals(27, onlyScene().blocks().size());

        view = view.withMode(ViewMode.LAYER);
        update(NEAR, false);
        GhostScene layer = onlyScene();
        assertEquals(9, layer.blocks().size());
        update(NEAR, false);
        assertSame(layer, onlyScene());

        view = view.withVisible(false);
        update(NEAR, false);
        assertEquals(0, onlyScene().blocks().size());
    }

    /** The table can have another, lower blueprint than when the layer was chosen. */
    @Test
    void layerAboveTheBlueprintShowsTheTopLayer() {
        view = view.withMode(ViewMode.LAYER).withLayer(99);

        update(NEAR, false);

        assertEquals(9, onlyScene().blocks().size());
        assertTrue(onlyScene().blocks().stream()
                .allMatch(block -> block.pos().getY() == cube.site().bounds().maxY()));
    }

    @Test
    void sitesOutOfViewAndRemovedSitesAreForgotten() {
        // The cube ends at x = 2.
        update(new Vec3(65.9, 65, -3), false);
        assertEquals(1, GhostScenes.all().size());
        update(new Vec3(66.1, 65, -3), false);
        assertEquals(0, GhostScenes.all().size());

        update(NEAR, false);
        GhostScenes.update(List.of(), site -> view, world, NEAR, 64, false);
        assertEquals(0, GhostScenes.all().size());
    }

    @Test
    void distanceIsMeasuredToTheClosestPointOfTheBox() {
        BoundingBox box = new BoundingBox(0, 0, 0, 2, 2, 2);

        assertEquals(0, GhostScenes.distanceSquared(box, new Vec3(1.5, 3, 0)));
        assertEquals(25, GhostScenes.distanceSquared(box, new Vec3(-3, 1, 7)));
        assertEquals(4, GhostScenes.distanceSquared(box, new Vec3(1, -2, 1)));
    }

    private void update(Vec3 camera, boolean compareWorld) {
        GhostScenes.update(List.of(cube), site -> view, world, camera, 64, compareWorld);
    }

    private static GhostScene onlyScene() {
        assertEquals(1, GhostScenes.all().size());
        return GhostScenes.all().iterator().next();
    }

    private static TrackedSite trackedCube() {
        Blueprint blueprint = TestBlueprints.parseCleanly(TestBlueprints.stoneCubeJson());
        BlockPos table = new BlockPos(0, 64, 0);
        return new TrackedSite(table, blueprint, SitePlacement.compute(
                table, Direction.SOUTH, blueprint, Vec3i.ZERO, Rotation.NONE));
    }
}
