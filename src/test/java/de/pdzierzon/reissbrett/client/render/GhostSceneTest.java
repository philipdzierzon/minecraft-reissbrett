package de.pdzierzon.reissbrett.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.pdzierzon.reissbrett.TestWorld;
import de.pdzierzon.reissbrett.blueprint.Blueprint;
import de.pdzierzon.reissbrett.blueprint.BlueprintBlock;
import de.pdzierzon.reissbrett.blueprint.TestBlueprints;
import de.pdzierzon.reissbrett.site.Site;
import de.pdzierzon.reissbrett.site.SitePlacement;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.Test;

class GhostSceneTest {
    private static final BlockPos BOARD = new BlockPos(0, 64, 0);

    private final TestWorld world = new TestWorld();
    private final Blueprint cube = TestBlueprints.parseCleanly(TestBlueprints.stoneCubeJson());

    @Test
    void emptyWorldShowsTheWholeCubeInAllDirections() {
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            Site site = place(cube, facing);

            Map<BlockPos, GhostBlock> ghosts = compute(cube, site);

            assertEquals(27, ghosts.size());
            assertEquals(
                    BlockPos.betweenClosedStream(site.bounds()).map(BlockPos::immutable).collect(Collectors.toSet()),
                    ghosts.keySet());
            ghosts.values().forEach(ghost -> assertEquals(Blocks.STONE.defaultBlockState(), ghost.state()));
        }
    }

    @Test
    void builtBlockIsNotShownAndUncoversItsNeighbors() {
        Site site = place(cube, Direction.SOUTH);
        BlockPos built = site.toWorld(BlockPos.ZERO);
        world.set(built, Blocks.STONE.defaultBlockState());

        Map<BlockPos, GhostBlock> ghosts = compute(cube, site);

        assertEquals(26, ghosts.size());
        assertFalse(ghosts.containsKey(built));
        assertTrue(ghosts.get(built.east()).visibleFaces().contains(Direction.WEST));
    }

    @Test
    void wrongBlockIsStillShown() {
        Site site = place(cube, Direction.SOUTH);
        world.set(site.toWorld(BlockPos.ZERO), Blocks.COBBLESTONE.defaultBlockState());

        assertEquals(27, compute(cube, site).size());
    }

    @Test
    void onlyTheOutsideOfTheCubeIsVisible() {
        Site site = place(cube, Direction.SOUTH);

        Map<BlockPos, GhostBlock> ghosts = compute(cube, site);

        assertEquals(Set.of(), ghosts.get(site.toWorld(new BlockPos(1, 1, 1))).visibleFaces());
        assertEquals(Set.of(Direction.UP), ghosts.get(site.toWorld(new BlockPos(1, 2, 1))).visibleFaces());
        assertEquals(
                Set.of(Direction.DOWN, Direction.NORTH, Direction.WEST),
                ghosts.get(site.toWorld(BlockPos.ZERO)).visibleFaces());
        assertEquals(6 * 9, ghosts.values().stream().mapToInt(ghost -> ghost.visibleFaces().size()).sum());
    }

    @Test
    void glassDoesNotHideTheStoneBehindIt() {
        Blueprint blueprint = TestBlueprints.parseCleanly(
                TestBlueprints.row("\"minecraft:stone\"", "\"minecraft:glass\"", "\"minecraft:glass\""));
        Site site = place(blueprint, Direction.SOUTH);

        Map<BlockPos, GhostBlock> ghosts = compute(blueprint, site);

        assertEquals(Set.of(Direction.values()), ghosts.get(site.toWorld(BlockPos.ZERO)).visibleFaces());
        Set<Direction> middleGlass = ghosts.get(site.toWorld(new BlockPos(1, 0, 0))).visibleFaces();
        assertEquals(Set.of(Direction.UP, Direction.DOWN, Direction.NORTH, Direction.SOUTH), middleGlass);
    }

    @Test
    void statesAreRotatedAndComparedByNamedProperties() {
        Blueprint blueprint =
                TestBlueprints.parseCleanly(TestBlueprints.row("\"minecraft:oak_stairs[facing=east]\""));
        BlockState stairs = Blocks.OAK_STAIRS.defaultBlockState();

        for (Direction facing : Direction.Plane.HORIZONTAL) {
            Site site = place(blueprint, facing);
            BlockPos pos = site.toWorld(BlockPos.ZERO);
            BlockState planned = stairs.setValue(StairBlock.FACING, site.rotation().rotate(Direction.EAST));

            world.set(pos, planned.rotate(Rotation.CLOCKWISE_90));
            assertEquals(planned, compute(blueprint, site).get(pos).state());

            world.set(pos, planned.setValue(StairBlock.WATERLOGGED, true));
            assertEquals(Map.of(), compute(blueprint, site));
        }
    }

    /** A rotation moves the connection of a fence from one property to another. */
    @Test
    void namedConnectionsAreComparedInTheRotatedDirection() {
        Blueprint blueprint =
                TestBlueprints.parseCleanly(TestBlueprints.row("\"minecraft:oak_fence[north=true]\""));
        BlockState fence = Blocks.OAK_FENCE.defaultBlockState();
        // The front of the blueprint is south, so its north points to the west here.
        Site site = place(blueprint, Direction.EAST);
        BlockPos pos = site.toWorld(BlockPos.ZERO);

        world.set(pos, fence.setValue(FenceBlock.NORTH, true));
        assertEquals(1, compute(blueprint, site).size());

        world.set(pos, fence.setValue(FenceBlock.WEST, true).setValue(FenceBlock.SOUTH, true));
        assertEquals(0, compute(blueprint, site).size());
    }

    @Test
    void blocksWithoutModelAreNeutralCubes() {
        Blueprint blueprint = TestBlueprints.parseSuccessfully(TestBlueprints.row(
                "\"minecraft:chest\"",
                "\"minecraft:red_bed\"",
                "\"minecraft:oak_sign\"",
                "\"minecraft:white_banner\"",
                "\"othermod:machine\"")).blueprint();

        Map<BlockPos, GhostBlock> ghosts = compute(blueprint, place(blueprint, Direction.SOUTH));

        assertEquals(5, ghosts.size());
        ghosts.values().forEach(ghost -> assertEquals(GhostScene.NEUTRAL_CUBE, ghost.state()));
    }

    @Test
    void unknownBlockIsNeverBuilt() {
        Blueprint blueprint =
                TestBlueprints.parseSuccessfully(TestBlueprints.row("\"othermod:machine\"")).blueprint();
        Site site = place(blueprint, Direction.SOUTH);
        world.set(site.toWorld(BlockPos.ZERO), Blocks.BEDROCK.defaultBlockState());

        assertEquals(1, compute(blueprint, site).size());
    }

    @Test
    void completedHouseHasNoGhostBlocks() {
        Blueprint house = TestBlueprints.parseCleanly(TestBlueprints.docsJson("kleines_blockhaeuschen"));
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            Site site = place(house, facing);
            assertEquals(house.blockCount(), GhostScene.compute(house, site, new TestWorld()).blocks().size());

            TestWorld built = new TestWorld();
            for (BlueprintBlock block : house.blocks()) {
                BlockPos pos = site.toWorld(block.pos());
                built.set(pos, site.plannedState(house, pos).orElseThrow());
            }
            assertEquals(new GhostScene(List.of()), GhostScene.compute(house, site, built));
        }
    }

    private Map<BlockPos, GhostBlock> compute(Blueprint blueprint, Site site) {
        return GhostScene.compute(blueprint, site, world).blocks().stream()
                .collect(Collectors.toMap(GhostBlock::pos, Function.identity()));
    }

    private static Site place(Blueprint blueprint, Direction facing) {
        return SitePlacement.compute(BOARD, facing, blueprint, Vec3i.ZERO, Rotation.NONE);
    }
}
