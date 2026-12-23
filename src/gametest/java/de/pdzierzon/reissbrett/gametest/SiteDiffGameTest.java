package de.pdzierzon.reissbrett.gametest;

import com.google.gson.JsonParser;
import de.pdzierzon.reissbrett.Reissbrett;
import de.pdzierzon.reissbrett.blueprint.Blueprint;
import de.pdzierzon.reissbrett.blueprint.BlueprintManager;
import de.pdzierzon.reissbrett.blueprint.BlueprintParseResult;
import de.pdzierzon.reissbrett.blueprint.BlueprintParser;
import de.pdzierzon.reissbrett.site.BlockStatus;
import de.pdzierzon.reissbrett.site.Site;
import de.pdzierzon.reissbrett.site.SiteDiff;
import de.pdzierzon.reissbrett.site.SitePlacement;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Tests the parts of the comparison that need block tags, which unit tests do not have. */
@GameTestHolder(Reissbrett.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SiteDiffGameTest {
    private static final BlockPos BOARD = new BlockPos(2, 1, 4);

    private SiteDiffGameTest() {
    }

    @GameTest(template = "empty")
    public static void cubeIsComparedWithTheLevel(GameTestHelper helper) {
        Blueprint cube = BlueprintManager.get(helper.getLevel()).get(Reissbrett.id("stone_cube")).orElseThrow();
        for (Rotation rotation : Rotation.values()) {
            Site site = place(helper, cube, rotation);
            BlockPos corner = site.origin();

            assertCount(helper, site, cube, BlockStatus.MISSING, 27);
            assertStatus(helper, site, cube, corner, Blocks.TALL_GRASS, BlockStatus.MISSING);
            assertStatus(helper, site, cube, corner, Blocks.POPPY, BlockStatus.MISSING);
            assertCount(helper, site, cube, BlockStatus.MISSING, 27);
            assertStatus(helper, site, cube, corner, Blocks.COBBLESTONE, BlockStatus.WRONG_BLOCK);
            assertStatus(helper, site, cube, corner, Blocks.STONE, BlockStatus.CORRECT);
            assertCount(helper, site, cube, BlockStatus.MISSING, 26);
            set(helper, corner, Blocks.AIR);
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void smallPlantsDoNotObstructEmptyCells(GameTestHelper helper) {
        Blueprint blueprint = blueprintWithEmptyCell(helper);
        for (Rotation rotation : Rotation.values()) {
            Site site = place(helper, blueprint, rotation);
            BlockPos empty = site.toWorld(new BlockPos(1, 0, 0));

            for (Block ignored : List.of(
                    Blocks.POPPY, Blocks.SUNFLOWER, Blocks.OAK_SAPLING, Blocks.RED_MUSHROOM, Blocks.SNOW)) {
                assertStatus(helper, site, blueprint, empty, ignored, BlockStatus.EMPTY);
            }
            assertStatus(helper, site, blueprint, empty, Blocks.DIRT, BlockStatus.OBSTRUCTED);
            assertStatus(helper, site, blueprint, empty, Blocks.TORCH, BlockStatus.OBSTRUCTED);
            set(helper, empty, Blocks.AIR);
        }
        helper.succeed();
    }

    /** Like {@code docs/blueprints/abgleich_test.json}. */
    private static Blueprint blueprintWithEmptyCell(GameTestHelper helper) {
        BlueprintParseResult result = BlueprintParser.parse(
                Reissbrett.id("gametest"),
                JsonParser.parseString("""
                        {
                          "format_version": 1,
                          "name": "Test",
                          "size": [3, 1, 1],
                          "palette": ["minecraft:oak_log[axis=x]"],
                          "phases": [{ "id": "all", "name": "All", "blocks": [[0,0,0,0], [2,0,0,0]] }]
                        }
                        """),
                helper.getLevel().holderLookup(Registries.BLOCK));
        return ((BlueprintParseResult.Success) result).blueprint();
    }

    /** All rotations of the blueprints used here fit into the test structure. */
    private static Site place(GameTestHelper helper, Blueprint blueprint, Rotation rotation) {
        return SitePlacement.compute(
                helper.absolutePos(BOARD), Direction.SOUTH, blueprint, Vec3i.ZERO, rotation);
    }

    private static void assertStatus(
            GameTestHelper helper, Site site, Blueprint blueprint, BlockPos pos, Block block, BlockStatus expected) {
        set(helper, pos, block);
        BlockStatus actual = SiteDiff.compute(site, blueprint, helper.getLevel()).statusAt(pos);
        helper.assertValueEqual(actual, expected, "status of " + block + " with rotation " + site.rotation());
    }

    private static void assertCount(
            GameTestHelper helper, Site site, Blueprint blueprint, BlockStatus status, int expected) {
        int actual = SiteDiff.compute(site, blueprint, helper.getLevel()).count(status);
        helper.assertValueEqual(actual, expected, "number of " + status + " with rotation " + site.rotation());
    }

    /** Without updates, so that plants stay where they could not grow. */
    private static void set(GameTestHelper helper, BlockPos pos, Block block) {
        helper.getLevel().setBlock(
                pos, block.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }
}
