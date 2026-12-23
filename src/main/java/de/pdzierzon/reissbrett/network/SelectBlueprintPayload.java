package de.pdzierzon.reissbrett.network;

import de.pdzierzon.reissbrett.Reissbrett;
import de.pdzierzon.reissbrett.block.DraftingTableBlockEntity;
import de.pdzierzon.reissbrett.blueprint.BlueprintManager;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;

/**
 * Client to server: select a blueprint at a drafting table. The update of the block entity is the confirmation.
 *
 * @param pos         position of the drafting table
 * @param blueprintId empty to remove the selection
 */
public record SelectBlueprintPayload(BlockPos pos, Optional<ResourceLocation> blueprintId)
        implements CustomPacketPayload {
    public static final Type<SelectBlueprintPayload> TYPE = new Type<>(Reissbrett.id("select_blueprint"));

    public static final StreamCodec<ByteBuf, SelectBlueprintPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, SelectBlueprintPayload::pos,
            ByteBufCodecs.optional(ResourceLocation.STREAM_CODEC), SelectBlueprintPayload::blueprintId,
            SelectBlueprintPayload::new);

    @Override
    public Type<SelectBlueprintPayload> type() {
        return TYPE;
    }

    /** Applies the message on the server. Silently ignores it if the player could not have sent it with the GUI. */
    public void handle(Player player) {
        if (!(player.level() instanceof ServerLevel level) || player.isSpectator()) {
            return;
        }
        DraftingTableBlockEntity table = DraftingTableBlockEntity.findInReach(player, pos).orElse(null);
        if (table == null) {
            return;
        }
        if (blueprintId.isPresent() && BlueprintManager.get(level).get(blueprintId.get()).isEmpty()) {
            return;
        }
        table.setBlueprintId(blueprintId);
    }
}
