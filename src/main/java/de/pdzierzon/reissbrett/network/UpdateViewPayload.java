package de.pdzierzon.reissbrett.network;

import de.pdzierzon.reissbrett.Reissbrett;
import de.pdzierzon.reissbrett.blueprint.BlueprintManager;
import de.pdzierzon.reissbrett.item.BlueprintItem;
import de.pdzierzon.reissbrett.item.ModDataComponents;
import de.pdzierzon.reissbrett.site.BlueprintView;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Client to server: change the view of a blueprint item. The client has already changed its own copy of the item.
 *
 * @param slot slot of the item in the inventory of the player. Not the hand, because the server can learn later than
 *             this message that the player has switched to another item.
 */
public record UpdateViewPayload(int slot, BlueprintView view) implements CustomPacketPayload {
    public static final Type<UpdateViewPayload> TYPE = new Type<>(Reissbrett.id("update_view"));

    public static final StreamCodec<ByteBuf, UpdateViewPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, UpdateViewPayload::slot,
            BlueprintView.STREAM_CODEC, UpdateViewPayload::view,
            UpdateViewPayload::new);

    /** Container id for a slot of the player inventory, whatever menu is open. */
    private static final int PLAYER_INVENTORY = -2;

    @Override
    public Type<UpdateViewPayload> type() {
        return TYPE;
    }

    /**
     * Applies the message on the server, limited to what the blueprint has. Ignores it if the player is not on the site
     * of the item.
     */
    public void handle(Player player) {
        Inventory inventory = player.getInventory();
        if (!(player.level() instanceof ServerLevel level)
                || player.isSpectator()
                || slot < 0
                || slot >= inventory.getContainerSize()) {
            return;
        }
        ItemStack stack = inventory.getItem(slot);
        BlueprintItem.siteOf(stack)
                .flatMap(site -> site.blueprintAround(player, BlueprintManager.get(level)::get))
                .ifPresent(blueprint -> stack.set(ModDataComponents.VIEW, view.clampTo(blueprint)));

        boolean differsFromClient = !BlueprintItem.viewOf(stack).equals(view);
        if (differsFromClient && player instanceof ServerPlayer serverPlayer) {
            // The game only sends slots that have changed on the server.
            serverPlayer.connection.send(new ClientboundContainerSetSlotPacket(PLAYER_INVENTORY, 0, slot, stack));
        }
    }
}
