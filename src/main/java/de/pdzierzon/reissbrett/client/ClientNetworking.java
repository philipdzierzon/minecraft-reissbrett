package de.pdzierzon.reissbrett.client;

import de.pdzierzon.reissbrett.Reissbrett;
import de.pdzierzon.reissbrett.network.ModPayloads;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Receives the payloads of the server and forgets their content when leaving it. */
@EventBusSubscriber(modid = Reissbrett.MOD_ID, value = Dist.CLIENT)
final class ClientNetworking {
    private ClientNetworking() {
    }

    @SubscribeEvent
    static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientBlueprintCache.clear();
    }

    /** The handlers run on the main thread. */
    @SubscribeEvent
    static void registerPayloads(RegisterPayloadHandlersEvent event) {
        ModPayloads.registerToClient(
                event, (payload, context) ->
                        ClientBlueprintCache.replaceAll(payload.blueprints(), payload.brokenFiles()));
    }
}
