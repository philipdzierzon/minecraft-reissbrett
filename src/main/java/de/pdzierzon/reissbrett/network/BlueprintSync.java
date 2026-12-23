package de.pdzierzon.reissbrett.network;

import de.pdzierzon.reissbrett.Reissbrett;
import de.pdzierzon.reissbrett.blueprint.BlueprintManager;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Sends the blueprints of the server to the clients. */
@EventBusSubscriber(modid = Reissbrett.MOD_ID)
public final class BlueprintSync {
    private BlueprintSync() {
    }

    /** Fires when a player logs in and for all players after {@code /reload}. */
    @SubscribeEvent
    static void onDatapackSync(OnDatapackSyncEvent event) {
        send(event.getPlayerList().getServer(), event.getRelevantPlayers());
    }

    public static void sendToAll(MinecraftServer server) {
        send(server, server.getPlayerList().getPlayers().stream());
    }

    private static void send(MinecraftServer server, Stream<ServerPlayer> players) {
        BlueprintManager manager = BlueprintManager.get(server);
        BlueprintListPayload payload = new BlueprintListPayload(List.copyOf(manager.all()), manager.brokenFiles());
        players
                // The mock players of GameTests have no channels, sending to them would fail.
                .filter(player -> player.connection.hasChannel(BlueprintListPayload.TYPE))
                .forEach(player -> PacketDistributor.sendToPlayer(player, payload));
    }
}
