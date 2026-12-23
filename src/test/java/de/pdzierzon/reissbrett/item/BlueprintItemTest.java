package de.pdzierzon.reissbrett.item;

import static org.junit.jupiter.api.Assertions.assertEquals;

import de.pdzierzon.reissbrett.Reissbrett;
import de.pdzierzon.reissbrett.site.BlueprintView;
import de.pdzierzon.reissbrett.site.ViewMode;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.junit.jupiter.api.Test;

/** Tests which blueprint determines what the player sees. */
class BlueprintItemTest {
    private static final GlobalPos TABLE = GlobalPos.of(Level.OVERWORLD, new BlockPos(1, 64, 2));

    private final Inventory inventory = new Inventory(null);

    @Test
    void withoutABlueprintOfTheTableThereIsNoView() {
        inventory.setItem(0, new ItemStack(ModItems.BLUEPRINT.get()));
        inventory.setItem(1, blueprint(GlobalPos.of(Level.NETHER, TABLE.pos()), 1));
        inventory.setItem(2, blueprint(GlobalPos.of(Level.OVERWORLD, TABLE.pos().above()), 1));

        assertEquals(Optional.empty(), BlueprintItem.findView(inventory, TABLE));
    }

    @Test
    void newBlueprintShowsEverything() {
        inventory.setItem(20, BlueprintItem.create(new SiteRef(TABLE, Reissbrett.id("stone_cube"))));

        assertEquals(Optional.of(BlueprintView.DEFAULT), BlueprintItem.findView(inventory, TABLE));
    }

    @Test
    void blueprintInTheHandCountsBeforeTheFirstInTheInventory() {
        inventory.selected = 4;
        inventory.setItem(3, blueprint(TABLE, 1));
        inventory.setItem(10, blueprint(TABLE, 2));
        assertEquals(1, shownLayer());

        inventory.setItem(Inventory.SLOT_OFFHAND, blueprint(TABLE, 3));
        assertEquals(3, shownLayer());

        inventory.setItem(4, blueprint(TABLE, 4));
        assertEquals(4, shownLayer());

        // A blueprint of another table in the hand does not matter.
        inventory.setItem(4, blueprint(GlobalPos.of(Level.NETHER, TABLE.pos()), 5));
        assertEquals(3, shownLayer());
    }

    private int shownLayer() {
        return BlueprintItem.findView(inventory, TABLE).orElseThrow().layer();
    }

    private static ItemStack blueprint(GlobalPos table, int layer) {
        ItemStack stack = BlueprintItem.create(new SiteRef(table, Reissbrett.id("stone_cube")));
        stack.set(ModDataComponents.VIEW, new BlueprintView(ViewMode.LAYER, layer, 0, true));
        return stack;
    }
}
