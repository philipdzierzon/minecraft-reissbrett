package de.pdzierzon.reissbrett.site;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import de.pdzierzon.reissbrett.TestWorld;
import de.pdzierzon.reissbrett.blueprint.Blueprint;
import de.pdzierzon.reissbrett.blueprint.BlueprintBlock;
import de.pdzierzon.reissbrett.blueprint.TestBlueprints;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * Every test runs for all four directions of the site. Block tags are not available here, so the tag
 * {@code ignored_obstructions} is covered by {@code SiteDiffGameTest}.
 */
class SiteDiffTest {
    private static final BlockPos FIRST_LOG = new BlockPos(0, 0, 0);
    private static final BlockPos EMPTY_CELL = new BlockPos(1, 0, 0);

    private final TestWorld world = new TestWorld();
    private final Blueprint cube = TestBlueprints.parseCleanly(TestBlueprints.stoneCubeJson());
    private final Blueprint logs = TestBlueprints.parseCleanly(TestBlueprints.docsJson("abgleich_test"));

    @ParameterizedTest
    @EnumSource(Rotation.class)
    void emptyWorldMissesTheWholeCube(Rotation rotation) {
        assertCounts(Map.of(BlockStatus.MISSING, 27), compute(cube, place(cube, rotation)));
    }

    @ParameterizedTest
    @EnumSource(Rotation.class)
    void otherBlockIsWrongAndPlannedBlockIsCorrect(Rotation rotation) {
        Site site = place(cube, rotation);
        BlockPos wrong = site.toWorld(new BlockPos(2, 1, 0));
        BlockPos correct = site.toWorld(new BlockPos(0, 2, 1));
        set(wrong, Blocks.COBBLESTONE);
        set(correct, Blocks.STONE);

        SiteDiff diff = compute(cube, site);

        assertEquals(BlockStatus.WRONG_BLOCK, diff.statusAt(wrong));
        assertEquals(BlockStatus.CORRECT, diff.statusAt(correct));
        assertCounts(Map.of(BlockStatus.MISSING, 25, BlockStatus.WRONG_BLOCK, 1, BlockStatus.CORRECT, 1), diff);
    }

    @ParameterizedTest
    @EnumSource(Rotation.class)
    void replaceableBlocksCountAsMissing(Rotation rotation) {
        Site site = place(cube, rotation);
        set(site.toWorld(new BlockPos(0, 0, 0)), Blocks.TALL_GRASS);
        set(site.toWorld(new BlockPos(1, 0, 0)), Blocks.SHORT_GRASS);
        set(site.toWorld(new BlockPos(2, 0, 0)), Blocks.WATER);
        set(site.toWorld(new BlockPos(0, 0, 1)), Blocks.SNOW);

        assertCounts(Map.of(BlockStatus.MISSING, 27), compute(cube, site));
    }

    @ParameterizedTest
    @EnumSource(Rotation.class)
    void directionOfALogIsCompared(Rotation rotation) {
        Site site = place(logs, rotation);
        BlockPos log = site.toWorld(FIRST_LOG);
        BlockState alongX = Blocks.OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X);
        BlockState alongZ = alongX.setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z);

        // The axes are those of the blueprint, so the blocks in the world turn with the site.
        world.set(log, alongZ.rotate(rotation));
        assertEquals(BlockStatus.WRONG_STATE, compute(logs, site).statusAt(log));

        world.set(log, alongX.rotate(rotation));
        assertEquals(BlockStatus.CORRECT, compute(logs, site).statusAt(log));
    }

    @ParameterizedTest
    @EnumSource(Rotation.class)
    void onlySolidBlocksObstructEmptyCells(Rotation rotation) {
        Site site = place(logs, rotation);
        BlockPos empty = site.toWorld(EMPTY_CELL);
        assertCounts(Map.of(BlockStatus.MISSING, 2, BlockStatus.EMPTY, 1), compute(logs, site));

        set(empty, Blocks.DIRT);
        assertEquals(BlockStatus.OBSTRUCTED, compute(logs, site).statusAt(empty));

        set(empty, Blocks.SHORT_GRASS);
        assertEquals(BlockStatus.EMPTY, compute(logs, site).statusAt(empty));
    }

    @ParameterizedTest
    @EnumSource(Rotation.class)
    void groundAndSurroundingsAreIgnored(Rotation rotation) {
        Site site = place(logs, rotation);
        BlockPos.betweenClosedStream(site.bounds().inflatedBy(1))
                .filter(pos -> !site.bounds().isInside(pos))
                .forEach(pos -> set(pos, Blocks.DIRT));

        SiteDiff diff = compute(logs, site);

        assertCounts(Map.of(BlockStatus.MISSING, 2, BlockStatus.EMPTY, 1), diff);
        assertThrows(IllegalArgumentException.class, () -> diff.statusAt(site.origin().below()));
    }

    /** On a flat meadow only the planned blocks have to replace the ground, the garden can stay as it is. */
    @ParameterizedTest
    @EnumSource(Rotation.class)
    void groundDoesNotObstructEmptyCellsBelowGroundLevel(Rotation rotation) {
        Blueprint house = TestBlueprints.parseCleanly(TestBlueprints.docsJson("kleines_blockhaeuschen"));
        Site site = place(house, rotation);
        int groundY = site.bounds().minY() + 1;
        BlockPos.betweenClosedStream(site.bounds())
                .filter(pos -> pos.getY() < groundY)
                .forEach(pos -> set(pos, Blocks.GRASS_BLOCK));

        SiteDiff diff = compute(house, site);
        assertEquals(0, diff.count(BlockStatus.OBSTRUCTED));
        // The four cells of the dirt path only need a shovel.
        assertEquals(4, diff.count(BlockStatus.WRONG_STATE));
        assertEquals(55, diff.count(BlockStatus.WRONG_BLOCK));

        BlockPos emptyAboveGround = BlockPos.betweenClosedStream(site.bounds())
                .filter(pos -> pos.getY() == groundY && diff.statusAt(pos) == BlockStatus.EMPTY)
                .findFirst().orElseThrow().immutable();
        set(emptyAboveGround, Blocks.DIRT);
        assertEquals(BlockStatus.OBSTRUCTED, compute(house, site).statusAt(emptyAboveGround));
    }

    @ParameterizedTest
    @EnumSource(Rotation.class)
    void existingDirtIsUsed(Rotation rotation) {
        Blueprint blueprint = TestBlueprints.parseCleanly(TestBlueprints.row(
                "\"minecraft:dirt\"", "{\"state\": \"minecraft:dirt_path\", \"item\": \"minecraft:dirt\"}"));
        Site site = place(blueprint, rotation);
        BlockPos dirt = site.toWorld(BlockPos.ZERO);
        BlockPos path = site.toWorld(new BlockPos(1, 0, 0));
        assertCounts(Map.of(BlockStatus.MISSING, 2), compute(blueprint, site));

        for (Block ground : List.of(Blocks.DIRT, Blocks.GRASS_BLOCK)) {
            set(dirt, ground);
            set(path, ground);
            assertEquals(BlockStatus.CORRECT, compute(blueprint, site).statusAt(dirt));
            assertEquals(BlockStatus.WRONG_STATE, compute(blueprint, site).statusAt(path));
        }
        set(path, Blocks.DIRT_PATH);
        assertCounts(Map.of(BlockStatus.CORRECT, 2), compute(blueprint, site));

        set(dirt, Blocks.STONE);
        set(path, Blocks.STONE);
        assertCounts(Map.of(BlockStatus.WRONG_BLOCK, 2), compute(blueprint, site));
    }

    @ParameterizedTest
    @EnumSource(Rotation.class)
    void propertiesThatTheBlueprintDoesNotNameAreIgnored(Rotation rotation) {
        Blueprint stairs = TestBlueprints.parseCleanly(TestBlueprints.row("\"minecraft:oak_stairs[facing=east]\""));
        Site site = place(stairs, rotation);
        world.set(site.origin(), Blocks.OAK_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING, rotation.rotate(Direction.EAST))
                .setValue(StairBlock.WATERLOGGED, true));

        assertCounts(Map.of(BlockStatus.CORRECT, 1), compute(stairs, site));
    }

    /** The placeholder of unknown blocks is bedrock. */
    @ParameterizedTest
    @EnumSource(Rotation.class)
    void unknownBlockIsMissingOrWrongButNeverCorrect(Rotation rotation) {
        Blueprint unknown =
                TestBlueprints.parseSuccessfully(TestBlueprints.row("\"othermod:machine\"")).blueprint();
        Site site = place(unknown, rotation);
        assertCounts(Map.of(BlockStatus.MISSING, 1), compute(unknown, site));

        set(site.origin(), Blocks.BEDROCK);
        assertCounts(Map.of(BlockStatus.WRONG_BLOCK, 1), compute(unknown, site));
    }

    @ParameterizedTest
    @EnumSource(Rotation.class)
    void completedHouseIsCorrect(Rotation rotation) {
        Blueprint house = TestBlueprints.parseCleanly(TestBlueprints.docsJson("kleines_blockhaeuschen"));
        Site site = place(house, rotation);
        for (BlueprintBlock block : house.blocks()) {
            BlockPos pos = site.toWorld(block.pos());
            world.set(pos, site.plannedState(house, pos).orElseThrow());
        }

        assertCounts(
                Map.of(BlockStatus.CORRECT, 329, BlockStatus.EMPTY, 9 * 9 * 14 - 329), compute(house, site));
    }

    @ParameterizedTest
    @EnumSource(Rotation.class)
    void equalWhenEveryStatusIsEqual(Rotation rotation) {
        Site site = place(cube, rotation);
        BlockPos pos = site.origin();
        set(pos, Blocks.COBBLESTONE);
        SiteDiff first = compute(cube, site);

        set(pos, Blocks.DIRT);
        assertEquals(first, compute(cube, site));
        assertEquals(first.hashCode(), compute(cube, site).hashCode());

        // The same counts, but at a different position.
        set(pos, Blocks.AIR);
        set(pos.above(), Blocks.COBBLESTONE);
        assertNotEquals(first, compute(cube, site));
    }

    private void set(BlockPos pos, Block block) {
        world.set(pos, block.defaultBlockState());
    }

    private SiteDiff compute(Blueprint blueprint, Site site) {
        return SiteDiff.compute(site, blueprint, world);
    }

    private static Site place(Blueprint blueprint, Rotation rotation) {
        return SitePlacement.compute(new BlockPos(5, 64, -3), Direction.SOUTH, blueprint, Vec3i.ZERO, rotation);
    }

    /** All statuses that are not named must not occur. */
    private static void assertCounts(Map<BlockStatus, Integer> expected, SiteDiff diff) {
        Map<BlockStatus, Integer> actual = new EnumMap<>(BlockStatus.class);
        Arrays.stream(BlockStatus.values())
                .filter(status -> diff.count(status) > 0)
                .forEach(status -> actual.put(status, diff.count(status)));
        assertEquals(expected, actual);
    }
}
