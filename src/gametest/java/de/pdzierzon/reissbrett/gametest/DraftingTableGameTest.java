package de.pdzierzon.reissbrett.gametest;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import de.pdzierzon.reissbrett.Reissbrett;
import de.pdzierzon.reissbrett.block.DraftingTableBlock;
import de.pdzierzon.reissbrett.block.DraftingTableBlockEntity;
import de.pdzierzon.reissbrett.block.ModBlocks;
import de.pdzierzon.reissbrett.blueprint.Blueprint;
import de.pdzierzon.reissbrett.blueprint.BlueprintManager;
import de.pdzierzon.reissbrett.item.ModItems;
import de.pdzierzon.reissbrett.network.SelectBlueprintPayload;
import java.util.List;
import java.util.Optional;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Vec3i;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Tests the drafting table in a world. */
@GameTestHolder(Reissbrett.MOD_ID)
@PrefixGameTestTemplate(false)
public final class DraftingTableGameTest {
    private static final BlockPos POS = new BlockPos(0, 1, 0);
    private static final ResourceLocation STONE_CUBE = Reissbrett.id("stone_cube");

    private DraftingTableGameTest() {
    }

    @GameTest(template = "empty")
    public static void selectionSurvivesSavingAndLoading(GameTestHelper helper) {
        DraftingTableBlockEntity table = placeTable(helper);
        table.setBlueprintId(Optional.of(STONE_CUBE));

        DraftingTableBlockEntity loaded = saveAndLoad(helper, table);

        helper.assertValueEqual(loaded.blueprintId(), Optional.of(STONE_CUBE), "blueprint");
        helper.assertValueEqual(loaded.offset(), Vec3i.ZERO, "offset");
        helper.assertValueEqual(loaded.extraRotation(), Rotation.NONE, "extra rotation");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void placementSurvivesSavingAndLoading(GameTestHelper helper) {
        DraftingTableBlockEntity table = placeTable(helper);
        CompoundTag tag = new CompoundTag();
        tag.putIntArray("offset", new int[] {3, 0, -2});
        tag.putString("extra_rotation", "clockwise_90");
        table.loadCustomOnly(tag, registries(helper));

        DraftingTableBlockEntity loaded = saveAndLoad(helper, table);

        helper.assertValueEqual(loaded.blueprintId(), Optional.empty(), "blueprint");
        helper.assertValueEqual(loaded.offset(), new Vec3i(3, 0, -2), "offset");
        helper.assertValueEqual(loaded.extraRotation(), Rotation.CLOCKWISE_90, "extra rotation");
        helper.succeed();
    }

    /** The client loads the update tag. It ignores an empty one, so removing the selection needs some content. */
    @GameTest(template = "empty")
    public static void updateTagCarriesTheSelectionAndItsRemoval(GameTestHelper helper) {
        DraftingTableBlockEntity table = placeTable(helper);
        DraftingTableBlockEntity client = new DraftingTableBlockEntity(table.getBlockPos(), table.getBlockState());

        table.setBlueprintId(Optional.of(STONE_CUBE));
        client.loadCustomOnly(table.getUpdateTag(registries(helper)), registries(helper));
        helper.assertValueEqual(client.blueprintId(), Optional.of(STONE_CUBE), "synchronized blueprint");

        table.setBlueprintId(Optional.empty());
        CompoundTag tag = table.getUpdateTag(registries(helper));
        helper.assertFalse(tag.isEmpty(), "the update tag must not be empty");
        client.loadCustomOnly(tag, registries(helper));
        helper.assertValueEqual(client.blueprintId(), Optional.empty(), "synchronized blueprint after removal");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void siteIsBehindTheTable(GameTestHelper helper) {
        DraftingTableBlockEntity table = placeTable(helper);
        Blueprint cube = BlueprintManager.get(helper.getLevel()).get(STONE_CUBE).orElseThrow();
        Direction back = table.getBlockState().getValue(DraftingTableBlock.FACING).getOpposite();
        BlockPos center = table.getBlockPos().relative(back, 3).above();

        helper.assertValueEqual(
                table.computeSite(cube).bounds(), new BoundingBox(center).inflatedBy(1), "bounds of the site");
        helper.succeed();
    }

    /** The GUI opens on the client only, so the server must neither fail nor change anything. */
    @GameTest(template = "empty")
    public static void usingTheTableKeepsAMissingBlueprint(GameTestHelper helper) {
        DraftingTableBlockEntity table = placeTable(helper);
        ResourceLocation missing = Reissbrett.id("missing");
        table.setBlueprintId(Optional.of(missing));

        helper.useBlock(POS, helper.makeMockPlayer(GameType.SURVIVAL));

        helper.assertValueEqual(table.blueprintId(), Optional.of(missing), "a missing blueprint stays selected");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void payloadSelectsAndRemovesTheBlueprint(GameTestHelper helper) {
        DraftingTableBlockEntity table = placeTable(helper);
        Player player = playerAt(helper, 7.9);

        new SelectBlueprintPayload(table.getBlockPos(), Optional.of(STONE_CUBE)).handle(player);
        helper.assertValueEqual(table.blueprintId(), Optional.of(STONE_CUBE), "selected blueprint");

        new SelectBlueprintPayload(table.getBlockPos(), Optional.empty()).handle(player);
        helper.assertValueEqual(table.blueprintId(), Optional.empty(), "blueprint after removal");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void invalidPayloadsChangeNothing(GameTestHelper helper) {
        DraftingTableBlockEntity table = placeTable(helper);
        table.setBlueprintId(Optional.of(STONE_CUBE));
        BlockPos pos = table.getBlockPos();

        new SelectBlueprintPayload(pos, Optional.of(Reissbrett.id("missing"))).handle(playerAt(helper, 1));
        helper.assertValueEqual(table.blueprintId(), Optional.of(STONE_CUBE), "blueprint after an unknown id");

        new SelectBlueprintPayload(pos, Optional.empty()).handle(playerAt(helper, 8.1));
        helper.assertValueEqual(table.blueprintId(), Optional.of(STONE_CUBE), "blueprint after a distant player");

        // No table there, and far outside of the loaded world. Both must not fail.
        new SelectBlueprintPayload(pos.above(), Optional.of(STONE_CUBE)).handle(playerAt(helper, 1));
        new SelectBlueprintPayload(pos.offset(1_000_000, 0, 0), Optional.empty()).handle(playerAt(helper, 1));
        helper.succeed();
    }

    /** A player at a distance from the center of the table. */
    private static Player playerAt(GameTestHelper helper, double distance) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(Vec3.atCenterOf(helper.absolutePos(POS)).add(0, distance, 0));
        return player;
    }

    @GameTest(template = "empty")
    public static void setCommandSelectsTheBlueprint(GameTestHelper helper) throws CommandSyntaxException {
        DraftingTableBlockEntity table = placeTable(helper);
        BlockPos pos = table.getBlockPos();
        String at = "reissbrett set %d %d %d ".formatted(pos.getX(), pos.getY(), pos.getZ());
        String above = "reissbrett set %d %d %d ".formatted(pos.getX(), pos.getY() + 1, pos.getZ());

        assertCommandFails(helper, 0, at + STONE_CUBE);
        assertCommandFails(helper, 2, at + "reissbrett:missing");
        assertCommandFails(helper, 2, above + STONE_CUBE);
        helper.assertValueEqual(table.blueprintId(), Optional.empty(), "blueprint after failed commands");

        run(helper, 2, at + STONE_CUBE);
        helper.assertValueEqual(table.blueprintId(), Optional.of(STONE_CUBE), "blueprint");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void recipeMakesTheTable(GameTestHelper helper) {
        CraftingInput input = CraftingInput.of(2, 3, List.of(
                new ItemStack(Items.PAPER), new ItemStack(Items.PAPER),
                new ItemStack(Items.OAK_PLANKS), new ItemStack(Items.BIRCH_PLANKS),
                new ItemStack(Items.STICK), new ItemStack(Items.STICK)));

        ItemStack result = helper.getLevel()
                .getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, input, helper.getLevel())
                .map(recipe -> recipe.value().assemble(input, registries(helper)))
                .orElse(ItemStack.EMPTY);

        helper.assertTrue(result.is(ModItems.DRAFTING_TABLE.get()), "unexpected result: " + result);
        helper.assertValueEqual(result.getCount(), 1, "number of tables");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void tableDropsItselfWhenBroken(GameTestHelper helper) {
        BlockPos pos = placeTable(helper).getBlockPos();

        helper.getLevel().destroyBlock(pos, true);

        helper.assertBlockNotPresent(ModBlocks.DRAFTING_TABLE.get(), POS);
        helper.assertItemEntityPresent(ModItems.DRAFTING_TABLE.get(), POS, 2);
        helper.assertTrue(
                new ItemStack(Items.IRON_AXE).getDestroySpeed(ModBlocks.DRAFTING_TABLE.get().defaultBlockState()) > 1,
                "an axe must be the right tool");
        helper.succeed();
    }

    private static DraftingTableBlockEntity placeTable(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.DRAFTING_TABLE.get());
        return helper.getBlockEntity(POS);
    }

    private static DraftingTableBlockEntity saveAndLoad(GameTestHelper helper, DraftingTableBlockEntity table) {
        CompoundTag tag = table.saveWithFullMetadata(registries(helper));
        BlockEntity loaded = BlockEntity.loadStatic(
                table.getBlockPos(), table.getBlockState(), tag, registries(helper));
        helper.assertTrue(loaded instanceof DraftingTableBlockEntity, "unexpected block entity: " + loaded);
        return (DraftingTableBlockEntity) loaded;
    }

    private static HolderLookup.Provider registries(GameTestHelper helper) {
        return helper.getLevel().registryAccess();
    }

    private static void assertCommandFails(GameTestHelper helper, int permission, String command) {
        try {
            run(helper, permission, command);
        } catch (CommandSyntaxException e) {
            return;
        }
        helper.fail("must fail with permission level " + permission + ": " + command);
    }

    private static void run(GameTestHelper helper, int permission, String command) throws CommandSyntaxException {
        MinecraftServer server = helper.getLevel().getServer();
        CommandSourceStack source = server.createCommandSourceStack()
                .withLevel(helper.getLevel())
                .withSuppressedOutput()
                .withPermission(permission);
        server.getCommands().getDispatcher().execute(command, source);
    }
}
