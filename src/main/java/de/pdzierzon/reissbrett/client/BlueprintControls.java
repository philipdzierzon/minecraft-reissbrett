package de.pdzierzon.reissbrett.client;

import de.pdzierzon.reissbrett.Reissbrett;
import de.pdzierzon.reissbrett.block.DraftingTableBlockEntity;
import de.pdzierzon.reissbrett.blueprint.Blueprint;
import de.pdzierzon.reissbrett.item.BlueprintItem;
import de.pdzierzon.reissbrett.item.ModDataComponents;
import de.pdzierzon.reissbrett.item.SiteRef;
import de.pdzierzon.reissbrett.network.UpdateViewPayload;
import de.pdzierzon.reissbrett.site.BlueprintView;
import de.pdzierzon.reissbrett.site.ViewMode;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Lets the player change the view with the blueprint item, and describes the item. */
@EventBusSubscriber(modid = Reissbrett.MOD_ID, value = Dist.CLIENT)
final class BlueprintControls implements BlueprintItem.ClientHandler {
    private static final Component UNBOUND = translate("unbound");
    private static final Component NOT_ON_SITE = translate("not_on_site");
    private static final Component NO_BLUEPRINT = translate("no_blueprint");

    /** Whether the use key was already held down in the previous tick. */
    private static boolean useKeyHeld;

    @SubscribeEvent
    static void onClientTick(ClientTickEvent.Post event) {
        useKeyHeld = Minecraft.getInstance().options.keyUse.isDown();
    }

    /** Using the item shows or hides the ghost blocks, or changes the mode while sneaking. */
    @Override
    public void onUse(Player player, int slot) {
        if (useKeyHeld) {
            // The game repeats the use while the key is held down, which would let the ghost blocks flash.
            return;
        }
        ItemStack stack = player.getInventory().getItem(slot);
        findBlueprint(player, stack).ifPresent(blueprint -> {
            BlueprintView view = BlueprintItem.viewOf(stack).clampTo(blueprint);
            if (player.isSecondaryUseActive()) {
                BlueprintView changed = view.withMode(view.mode().next());
                change(player, slot, changed, describe(changed, Optional.of(blueprint)));
            } else {
                BlueprintView changed = view.withVisible(!view.visible());
                change(player, slot, changed, translate(changed.visible() ? "shown" : "hidden"));
            }
        });
    }

    /** Changes the layer while sneaking. Only then the wheel does not also select another item. */
    @SubscribeEvent
    static void onMouseScroll(InputEvent.MouseScrollingEvent event) {
        Player player = Minecraft.getInstance().player;
        if (player == null || player.isSpectator() || !player.isShiftKeyDown()) {
            return;
        }
        Inventory inventory = player.getInventory();
        int slot = Stream.of(inventory.selected, Inventory.SLOT_OFFHAND)
                .filter(hand -> BlueprintItem.siteOf(inventory.getItem(hand)).isPresent())
                .findFirst()
                .orElse(-1);
        if (slot < 0 || BlueprintItem.viewOf(inventory.getItem(slot)).mode() != ViewMode.LAYER) {
            return;
        }
        ItemStack stack = inventory.getItem(slot);
        findBlueprint(player, stack).ifPresent(blueprint -> {
            event.setCanceled(true);
            // Some systems scroll sideways while shift is held down. The game handles that in the same way.
            double delta = event.getScrollDeltaY() == 0 ? -event.getScrollDeltaX() : event.getScrollDeltaY();
            BlueprintView view = BlueprintItem.viewOf(stack).clampTo(blueprint);
            BlueprintView changed = view.withLayer(view.layer() + (int) Math.signum(delta)).clampTo(blueprint);
            change(player, slot, changed, describe(changed, Optional.of(blueprint)));
        });
    }

    /** The blueprint of the site the player is on. If there is none, tells the player why. */
    private static Optional<Blueprint> findBlueprint(Player player, ItemStack stack) {
        SiteRef site = BlueprintItem.siteOf(stack).orElse(null);
        if (site == null) {
            player.displayClientMessage(UNBOUND, true);
            return Optional.empty();
        }
        Optional<Blueprint> blueprint = site.blueprintAround(player, ClientBlueprintCache::get);
        if (blueprint.isEmpty()) {
            boolean withoutBlueprint = site.findTable(player.level())
                    .filter(table -> table.blueprintId().flatMap(ClientBlueprintCache::get).isEmpty())
                    .isPresent();
            player.displayClientMessage(withoutBlueprint ? NO_BLUEPRINT : NOT_ON_SITE, true);
        }
        return blueprint;
    }

    /** Also changes the item of the client at once, so that the next step does not have to wait for the server. */
    private static void change(Player player, int slot, BlueprintView view, Component message) {
        ItemStack stack = player.getInventory().getItem(slot);
        if (!BlueprintItem.viewOf(stack).equals(view)) {
            stack.set(ModDataComponents.VIEW, view);
            PacketDistributor.sendToServer(new UpdateViewPayload(slot, view));
        }
        player.displayClientMessage(message, true);
    }

    @Override
    public void appendTooltip(ItemStack stack, Consumer<Component> lines) {
        SiteRef site = BlueprintItem.siteOf(stack).orElse(null);
        if (site == null) {
            lines.accept(UNBOUND.copy().withStyle(ChatFormatting.GRAY));
            return;
        }
        Player player = Minecraft.getInstance().player;
        // The table can have another blueprint by now. The item only knows the one from when it was taken.
        ResourceLocation id = Optional.ofNullable(player)
                .flatMap(viewer -> site.findTable(viewer.level()))
                .flatMap(DraftingTableBlockEntity::blueprintId)
                .orElse(site.blueprintId());
        Optional<Blueprint> blueprint = ClientBlueprintCache.get(id);
        BlockPos pos = site.table().pos();
        BlueprintView view = BlueprintItem.viewOf(stack);
        lines.accept(blueprint.map(Blueprint::name)
                .orElse(Component.literal(id.toString()))
                .copy()
                .withStyle(ChatFormatting.GRAY));
        lines.accept(translate("table", pos.getX(), pos.getY(), pos.getZ()).withStyle(ChatFormatting.GRAY));
        lines.accept(translate("view", describe(view, blueprint)).withStyle(ChatFormatting.GRAY));
    }

    /** For example "Layer 2 of 3". Without the blueprint the number of layers is unknown. */
    private static Component describe(BlueprintView requested, Optional<Blueprint> blueprint) {
        BlueprintView view = blueprint.map(requested::clampTo).orElse(requested);
        Component mode = switch (view.mode()) {
            case ALL -> translate("mode.all");
            case LAYER -> blueprint
                    .map(known -> translate("mode.layer", view.layer() + 1, known.layerCount()))
                    .orElseGet(() -> translate("mode.layer_only", view.layer() + 1));
        };
        return view.visible() ? mode : translate("mode.hidden", mode);
    }

    private static MutableComponent translate(String key, Object... args) {
        return Component.translatable("item.reissbrett.blueprint." + key, args);
    }
}
