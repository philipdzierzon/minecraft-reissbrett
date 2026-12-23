package de.pdzierzon.reissbrett.network;

import de.pdzierzon.reissbrett.Reissbrett;
import de.pdzierzon.reissbrett.block.DraftingTableBlockEntity;
import de.pdzierzon.reissbrett.blueprint.BlueprintManager;
import de.pdzierzon.reissbrett.item.BlueprintItem;
import de.pdzierzon.reissbrett.item.SiteRef;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * Client to server: give me a blueprint item of a drafting table.
 *
 * @param pos position of the drafting table
 */
public record TakeBlueprintPayload(BlockPos pos) implements CustomPacketPayload {
    public static final Type<TakeBlueprintPayload> TYPE = new Type<>(Reissbrett.id("take_blueprint"));

    public static final StreamCodec<ByteBuf, TakeBlueprintPayload> STREAM_CODEC =
            BlockPos.STREAM_CODEC.map(TakeBlueprintPayload::new, TakeBlueprintPayload::pos);

    @Override
    public Type<TakeBlueprintPayload> type() {
        return TYPE;
    }

    /**
     * Applies the message on the server. Silently ignores it if the player could not have sent it with the GUI. That
     * includes a table whose selected blueprint is currently not available.
     */
    public void handle(Player player) {
        if (!(player.level() instanceof ServerLevel level) || player.isSpectator()) {
            return;
        }
        DraftingTableBlockEntity.findInReach(player, pos)
                .flatMap(DraftingTableBlockEntity::blueprintId)
                .filter(id -> BlueprintManager.get(level).get(id).isPresent())
                .map(id -> BlueprintItem.create(new SiteRef(GlobalPos.of(level.dimension(), pos), id)))
                // Drops the item if the inventory is full.
                .ifPresent(stack -> ItemHandlerHelper.giveItemToPlayer(player, stack));
    }
}
