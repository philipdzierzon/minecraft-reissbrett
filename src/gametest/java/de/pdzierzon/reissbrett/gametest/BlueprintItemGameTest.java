package de.pdzierzon.reissbrett.gametest;

import de.pdzierzon.reissbrett.Reissbrett;
import de.pdzierzon.reissbrett.block.DraftingTableBlockEntity;
import de.pdzierzon.reissbrett.block.ModBlocks;
import de.pdzierzon.reissbrett.blueprint.Blueprint;
import de.pdzierzon.reissbrett.blueprint.BlueprintManager;
import de.pdzierzon.reissbrett.item.BlueprintItem;
import de.pdzierzon.reissbrett.item.ModItems;
import de.pdzierzon.reissbrett.item.SiteRef;
import de.pdzierzon.reissbrett.network.TakeBlueprintPayload;
import de.pdzierzon.reissbrett.network.UpdateViewPayload;
import de.pdzierzon.reissbrett.site.BlueprintView;
import de.pdzierzon.reissbrett.site.ViewMode;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Tests taking blueprint items from a drafting table and changing their view. */
@GameTestHolder(Reissbrett.MOD_ID)
@PrefixGameTestTemplate(false)
public final class BlueprintItemGameTest {
    private static final BlockPos POS = new BlockPos(0, 1, 0);
    private static final ResourceLocation STONE_CUBE = Reissbrett.id("stone_cube");
    private static final BlueprintView TOP_LAYER = layer(2);

    private BlueprintItemGameTest() {
    }

    @GameTest(template = "empty")
    public static void takenBlueprintBelongsToTheTable(GameTestHelper helper) {
        DraftingTableBlockEntity table = placeTable(helper, Optional.of(STONE_CUBE));
        Player player = playerAt(helper, 7.9);

        take(player, table);
        take(player, table);

        helper.assertValueEqual(countBlueprints(player), 2, "number of blueprints");
        ItemStack stack = player.getInventory().getItem(0);
        helper.assertValueEqual(stack.getCount(), 1, "stack size");
        helper.assertValueEqual(
                BlueprintItem.siteOf(stack),
                Optional.of(new SiteRef(GlobalPos.of(helper.getLevel().dimension(), table.getBlockPos()), STONE_CUBE)),
                "site");
        helper.assertValueEqual(BlueprintItem.viewOf(stack), BlueprintView.DEFAULT, "view");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void nothingToTakeWithoutAnAvailableBlueprint(GameTestHelper helper) {
        DraftingTableBlockEntity table = placeTable(helper, Optional.empty());
        Player player = playerAt(helper, 1);

        take(player, table);
        helper.assertValueEqual(countBlueprints(player), 0, "blueprints without a selection");

        table.setBlueprintId(Optional.of(Reissbrett.id("missing")));
        take(player, table);
        helper.assertValueEqual(countBlueprints(player), 0, "blueprints of a missing blueprint");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void nothingToTakeFromFarAwayOrWithoutATable(GameTestHelper helper) {
        DraftingTableBlockEntity table = placeTable(helper, Optional.of(STONE_CUBE));

        Player distant = playerAt(helper, 8.1);
        take(distant, table);
        helper.assertValueEqual(countBlueprints(distant), 0, "blueprints of a distant player");

        Player near = playerAt(helper, 1);
        new TakeBlueprintPayload(table.getBlockPos().above()).handle(near);
        new TakeBlueprintPayload(table.getBlockPos().offset(1_000_000, 0, 0)).handle(near);
        helper.assertValueEqual(countBlueprints(near), 0, "blueprints without a table");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void blueprintIsDroppedIfTheInventoryIsFull(GameTestHelper helper) {
        DraftingTableBlockEntity table = placeTable(helper, Optional.of(STONE_CUBE));
        Player player = playerAt(helper, 1);
        for (int slot = 0; slot < player.getInventory().items.size(); slot++) {
            player.getInventory().items.set(slot, new ItemStack(Items.STONE, 64));
        }

        take(player, table);

        helper.assertValueEqual(countBlueprints(player), 0, "blueprints in the full inventory");
        helper.assertItemEntityPresent(ModItems.BLUEPRINT.get(), POS, 3);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void viewIsLimitedToTheBlueprint(GameTestHelper helper) {
        Player player = playerWithBlueprint(helper);

        new UpdateViewPayload(0, layer(1)).handle(player);
        helper.assertValueEqual(viewInSlot(player, 0), layer(1), "valid view");

        new UpdateViewPayload(0, new BlueprintView(ViewMode.LAYER, 99, 99, true)).handle(player);
        helper.assertValueEqual(viewInSlot(player, 0), TOP_LAYER, "view that is too high");

        new UpdateViewPayload(0, layer(-5)).handle(player);
        helper.assertValueEqual(viewInSlot(player, 0), layer(0), "view that is too low");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void twoBlueprintsOfOneTableHaveTheirOwnViews(GameTestHelper helper) {
        DraftingTableBlockEntity table = placeTable(helper, Optional.of(STONE_CUBE));
        Player player = playerAt(helper, 1);
        take(player, table);
        take(player, table);
        player.getInventory().setItem(Inventory.SLOT_OFFHAND, player.getInventory().removeItemNoUpdate(1));

        new UpdateViewPayload(0, layer(1)).handle(player);
        new UpdateViewPayload(Inventory.SLOT_OFFHAND, TOP_LAYER).handle(player);

        helper.assertValueEqual(viewInSlot(player, 0), layer(1), "view in the main hand");
        helper.assertValueEqual(viewInSlot(player, Inventory.SLOT_OFFHAND), TOP_LAYER, "view in the offhand");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void viewOnlyChangesOnTheSite(GameTestHelper helper) {
        Player player = playerWithBlueprint(helper);
        DraftingTableBlockEntity table = helper.getBlockEntity(POS);
        Blueprint cube = BlueprintManager.get(helper.getLevel()).get(STONE_CUBE).orElseThrow();
        BoundingBox bounds = table.computeSite(cube).bounds();
        Vec3 topCenter = new Vec3(bounds.getCenter().getX(), bounds.maxY() + 1, bounds.getCenter().getZ());

        player.setPos(topCenter.add(0, 8.1, 0));
        new UpdateViewPayload(0, TOP_LAYER).handle(player);
        helper.assertValueEqual(viewInSlot(player, 0), BlueprintView.DEFAULT, "view outside of the site");

        player.setPos(topCenter.add(0, 7.9, 0));
        new UpdateViewPayload(0, TOP_LAYER).handle(player);
        helper.assertValueEqual(viewInSlot(player, 0), TOP_LAYER, "view at the edge of the site");

        table.setBlueprintId(Optional.empty());
        new UpdateViewPayload(0, layer(0)).handle(player);
        helper.assertValueEqual(viewInSlot(player, 0), TOP_LAYER, "view without a selected blueprint");

        helper.destroyBlock(POS);
        new UpdateViewPayload(0, layer(0)).handle(player);
        helper.assertValueEqual(viewInSlot(player, 0), TOP_LAYER, "view without a table");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void viewDoesNotChangeInAnotherDimension(GameTestHelper helper) {
        Player player = playerWithBlueprint(helper);
        BlockPos table = helper.absolutePos(POS);
        ItemStack elsewhere =
                BlueprintItem.create(new SiteRef(GlobalPos.of(Level.NETHER, table), STONE_CUBE));
        player.getInventory().setItem(1, elsewhere);

        new UpdateViewPayload(1, TOP_LAYER).handle(player);

        helper.assertValueEqual(viewInSlot(player, 1), BlueprintView.DEFAULT, "view of another dimension");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void invalidSlotsChangeNothing(GameTestHelper helper) {
        Player player = playerWithBlueprint(helper);
        player.getInventory().setItem(1, new ItemStack(Items.STONE));
        player.getInventory().setItem(2, new ItemStack(ModItems.BLUEPRINT.get()));

        for (int slot : new int[] {-1, 1, 2, 3, 41, Integer.MAX_VALUE}) {
            new UpdateViewPayload(slot, TOP_LAYER).handle(player);
        }

        helper.assertTrue(
                ItemStack.isSameItemSameComponents(player.getInventory().getItem(1), new ItemStack(Items.STONE)),
                "other items must not get a view");
        helper.assertValueEqual(viewInSlot(player, 0), BlueprintView.DEFAULT, "view in another slot");
        helper.assertValueEqual(viewInSlot(player, 2), BlueprintView.DEFAULT, "view of an unbound blueprint");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void blueprintSurvivesSavingAndLoading(GameTestHelper helper) {
        Player player = playerWithBlueprint(helper);
        new UpdateViewPayload(0, layer(1).withVisible(false)).handle(player);
        ItemStack stack = player.getInventory().getItem(0);
        HolderLookup.Provider registries = helper.getLevel().registryAccess();

        ItemStack loaded = ItemStack.parse(registries, stack.save(registries)).orElseThrow();

        helper.assertTrue(ItemStack.matches(loaded, stack), "loaded " + loaded.getComponents());
        helper.assertValueEqual(BlueprintItem.viewOf(loaded), layer(1).withVisible(false), "view");
        helper.succeed();
    }

    /** Above the table, so also on the site, with a new blueprint in the first slot. */
    private static Player playerWithBlueprint(GameTestHelper helper) {
        DraftingTableBlockEntity table = placeTable(helper, Optional.of(STONE_CUBE));
        Player player = playerAt(helper, 1);
        take(player, table);
        helper.assertValueEqual(countBlueprints(player), 1, "number of blueprints");
        return player;
    }

    private static DraftingTableBlockEntity placeTable(GameTestHelper helper, Optional<ResourceLocation> blueprint) {
        helper.setBlock(POS, ModBlocks.DRAFTING_TABLE.get());
        DraftingTableBlockEntity table = helper.getBlockEntity(POS);
        table.setBlueprintId(blueprint);
        return table;
    }

    private static Player playerAt(GameTestHelper helper, double distance) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(Vec3.atCenterOf(helper.absolutePos(POS)).add(0, distance, 0));
        return player;
    }

    private static void take(Player player, DraftingTableBlockEntity table) {
        new TakeBlueprintPayload(table.getBlockPos()).handle(player);
    }

    private static int countBlueprints(Player player) {
        return player.getInventory().countItem(ModItems.BLUEPRINT.get());
    }

    private static BlueprintView viewInSlot(Player player, int slot) {
        return BlueprintItem.viewOf(player.getInventory().getItem(slot));
    }

    private static BlueprintView layer(int layer) {
        return new BlueprintView(ViewMode.LAYER, layer, 0, true);
    }
}
