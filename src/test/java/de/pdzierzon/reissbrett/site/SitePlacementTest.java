package de.pdzierzon.reissbrett.site;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.pdzierzon.reissbrett.blueprint.Blueprint;
import de.pdzierzon.reissbrett.blueprint.BlueprintBlock;
import de.pdzierzon.reissbrett.blueprint.TestBlueprints;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class SitePlacementTest {
    private static final BlockPos BOARD = new BlockPos(0, 64, 0);

    @ParameterizedTest
    @CsvSource({
            "SOUTH, NONE,                -1, -4,  1, -2,  -1, -4",
            "WEST,  CLOCKWISE_90,         2, -1,  4,  1,   4, -1",
            "NORTH, CLOCKWISE_180,       -1,  2,  1,  4,   1,  4",
            "EAST,  COUNTERCLOCKWISE_90, -4, -1, -2,  1,  -4,  1"
    })
    void stoneCubeStandsBehindTheTable(
            Direction facing, Rotation rotation, int minX, int minZ, int maxX, int maxZ, int originX, int originZ) {
        Blueprint cube = TestBlueprints.parseCleanly(TestBlueprints.stoneCubeJson());

        Site site = place(cube, facing);

        assertEquals(cube.id(), site.blueprintId());
        assertEquals(rotation, site.rotation());
        assertEquals(new BoundingBox(minX, 64, minZ, maxX, 66, maxZ), site.bounds());
        assertEquals(new BlockPos(originX, 64, originZ), site.origin());
    }

    @Test
    void houseIsCenteredWithItsGroundLevelAtTheTable() {
        Site site = place(house(), Direction.SOUTH);

        assertEquals(new BoundingBox(-4, 63, -15, 4, 71, -2), site.bounds());
        assertEquals(63, site.toWorld(BlockPos.ZERO).getY());
    }

    /** The center of an even width is half a block to the left of a player in front of the table. */
    @ParameterizedTest
    @CsvSource({
            "SOUTH, -2, -2,  1, -2",
            "WEST,   2, -2,  2,  1",
            "NORTH, -1,  2,  2,  2",
            "EAST,  -2, -1, -2,  2"
    })
    void evenWidthIsRoundedToTheLeft(Direction facing, int minX, int minZ, int maxX, int maxZ) {
        Blueprint row = TestBlueprints.parseCleanly(TestBlueprints.row(
                "\"minecraft:stone\"", "\"minecraft:dirt\"", "\"minecraft:glass\"", "\"minecraft:clay\""));

        assertEquals(new BoundingBox(minX, 64, minZ, maxX, 64, maxZ), place(row, facing).bounds());
    }

    @Test
    void positionIsRelativeToTheTable() {
        Blueprint cube = TestBlueprints.parseCleanly(TestBlueprints.stoneCubeJson());

        Site site = SitePlacement.compute(
                new BlockPos(100, -20, -300), Direction.SOUTH, cube, Vec3i.ZERO, Rotation.NONE);

        assertEquals(new BoundingBox(99, -20, -304, 101, -18, -302), site.bounds());
    }

    @ParameterizedTest
    @EnumSource(value = Direction.class, names = {"NORTH", "SOUTH", "EAST", "WEST"})
    void frontOfTheBlueprintTurnsToTheTable(Direction front) {
        var json = TestBlueprints.docsJson("kleines_blockhaeuschen");
        json.addProperty("front", front.getSerializedName());
        Blueprint blueprint = TestBlueprints.parseSuccessfully(json).blueprint();

        for (Direction facing : Direction.Plane.HORIZONTAL) {
            Site site = place(blueprint, facing);

            assertEquals(facing, site.rotation().rotate(front));
            BlockPos frontRow = BOARD.relative(facing.getOpposite(), 2);
            assertTrue(site.bounds().isInside(frontRow));
            assertFalse(site.bounds().isInside(frontRow.relative(facing)));
        }
    }

    @ParameterizedTest
    @CsvSource({
            "SOUTH, CLOCKWISE_90,        -4, -15,  9, -7",
            "SOUTH, COUNTERCLOCKWISE_90, -4, -15,  9, -7",
            "SOUTH, CLOCKWISE_180,       -1, -17,  7, -4",
            "WEST,  CLOCKWISE_90,         8,  -9, 16,  4",
            "NORTH, CLOCKWISE_90,        -3,   3, 10, 11",
            "EAST,  CLOCKWISE_90,       -10,  -8, -2,  5"
    })
    void extraRotationKeepsTheCenterAndOffsetFollowsTheWorldAxes(
            Direction facing, Rotation extraRotation, int minX, int minZ, int maxX, int maxZ) {
        Site site = SitePlacement.compute(BOARD, facing, house(), new Vec3i(3, 0, -2), extraRotation);

        assertEquals(new BoundingBox(minX, 63, minZ, maxX, 71, maxZ), site.bounds());
        assertEquals(extraRotation.rotate(facing), site.rotation().rotate(Direction.SOUTH));
    }

    @ParameterizedTest
    @EnumSource(Rotation.class)
    void convertingToTheWorldAndBackIsTheIdentity(Rotation rotation) {
        Blueprint house = house();
        Site site = SitePlacement.compute(BOARD, Direction.SOUTH, house, new Vec3i(3, 1, -2), rotation);

        BlockPos last = new BlockPos(house.size()).offset(-1, -1, -1);
        assertEquals(site.bounds(), BoundingBox.fromCorners(site.toWorld(BlockPos.ZERO), site.toWorld(last)));
        for (BlockPos pos : BlockPos.betweenClosed(BlockPos.ZERO, last)) {
            assertEquals(pos, site.toBlueprint(site.toWorld(pos)));
        }
        BoundingBox around = site.bounds().inflatedBy(1);
        BlockPos.betweenClosedStream(around)
                .forEach(pos -> assertEquals(pos, site.toWorld(site.toBlueprint(pos))));
    }

    @Test
    void plannedStateIsRotatedWithTheSite() {
        Blueprint blueprint = TestBlueprints.parseCleanly(
                TestBlueprints.row("\"minecraft:oak_stairs[facing=east]\"", "\"minecraft:stone\""));
        BlockState stairs = Blocks.OAK_STAIRS.defaultBlockState();

        for (Direction facing : Direction.Plane.HORIZONTAL) {
            Site site = place(blueprint, facing);
            BlockState expected = stairs.setValue(StairBlock.FACING, site.rotation().rotate(Direction.EAST));

            assertEquals(Optional.of(expected), site.plannedState(blueprint, site.toWorld(BlockPos.ZERO)));
            assertEquals(Optional.empty(), site.plannedState(blueprint, BOARD));
        }
    }

    @Test
    void everyBlockOfTheHouseIsFoundInTheWorld() {
        Blueprint house = house();
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            Site site = place(house, facing);
            for (BlueprintBlock block : house.blocks()) {
                assertEquals(
                        Optional.of(house.paletteEntry(block).state().rotate(site.rotation())),
                        site.plannedState(house, site.toWorld(block.pos())));
            }
        }
    }

    private static Blueprint house() {
        return TestBlueprints.parseCleanly(TestBlueprints.docsJson("kleines_blockhaeuschen"));
    }

    private static Site place(Blueprint blueprint, Direction facing) {
        return SitePlacement.compute(BOARD, facing, blueprint, Vec3i.ZERO, Rotation.NONE);
    }
}
