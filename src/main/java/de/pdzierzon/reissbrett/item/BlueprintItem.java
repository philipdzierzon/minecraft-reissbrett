package de.pdzierzon.reissbrett.item;

import de.pdzierzon.reissbrett.site.BlueprintView;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** Belongs to a drafting table and controls which part of its site the player sees. */
public final class BlueprintItem extends Item {
    /** Set by the client, so that this class does not have to reference client classes. */
    private static ClientHandler clientHandler = new ClientHandler() {
        @Override
        public void onUse(Player player, int slot) {
        }

        @Override
        public void appendTooltip(ItemStack stack, Consumer<Component> lines) {
        }
    };

    public BlueprintItem(Properties properties) {
        super(properties);
    }

    /** Only for the client: what to do with the item. */
    public static void setClientHandler(ClientHandler handler) {
        clientHandler = handler;
    }

    /** A new item for a site, which shows everything. */
    public static ItemStack create(SiteRef site) {
        ItemStack stack = new ItemStack(ModItems.BLUEPRINT.get());
        stack.set(ModDataComponents.SITE_REF, site);
        return stack;
    }

    /** The site that a stack belongs to. Empty for other items and for blueprints that do not belong to a table. */
    public static Optional<SiteRef> siteOf(ItemStack stack) {
        return stack.is(ModItems.BLUEPRINT)
                ? Optional.ofNullable(stack.get(ModDataComponents.SITE_REF))
                : Optional.empty();
    }

    public static BlueprintView viewOf(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.VIEW, BlueprintView.DEFAULT);
    }

    /**
     * How a player looks at the site of a drafting table. With several blueprints of this table the one in the main hand
     * counts, then the one in the offhand, then the first in the inventory. Empty without a blueprint of this table.
     */
    public static Optional<BlueprintView> findView(Inventory inventory, GlobalPos table) {
        return Stream.concat(
                        Stream.of(inventory.getSelected(), inventory.getItem(Inventory.SLOT_OFFHAND)),
                        IntStream.range(0, inventory.getContainerSize()).mapToObj(inventory::getItem))
                .filter(stack -> siteOf(stack).filter(site -> site.table().equals(table)).isPresent())
                .findFirst()
                .map(BlueprintItem::viewOf);
    }

    /** Changes nothing on the server. The client decides what the click means and sends the new view. */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide) {
            clientHandler.onUse(
                    player, hand == InteractionHand.MAIN_HAND ? player.getInventory().selected : Inventory.SLOT_OFFHAND);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        clientHandler.appendTooltip(stack, lines::add);
    }

    /** Otherwise the item would disappear from the hand for a moment with each change of the view. */
    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !newStack.is(this);
    }

    /** Everything that needs client classes. */
    public interface ClientHandler {
        /** @param slot the slot of the used item in the inventory of the player */
        void onUse(Player player, int slot);

        void appendTooltip(ItemStack stack, Consumer<Component> lines);
    }
}
