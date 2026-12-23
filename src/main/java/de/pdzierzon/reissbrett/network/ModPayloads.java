package de.pdzierzon.reissbrett.network;

import de.pdzierzon.reissbrett.Reissbrett;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadHandler;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** Registers the payloads of the mod. */
@EventBusSubscriber(modid = Reissbrett.MOD_ID, value = Dist.DEDICATED_SERVER)
public final class ModPayloads {
    /** Clients and servers with different versions cannot connect. Change it whenever a payload changes. */
    private static final String VERSION = "1";

    private ModPayloads() {
    }

    /** A dedicated server has to know the payloads it sends, but never receives them. */
    @SubscribeEvent
    static void registerOnDedicatedServer(RegisterPayloadHandlersEvent event) {
        registerToClient(event, (payload, context) -> {
        });
    }

    /**
     * Registers the payloads from the server to the client. The client calls this with its own handlers, so that common
     * code does not have to reference client classes.
     */
    public static void registerToClient(
            RegisterPayloadHandlersEvent event, IPayloadHandler<BlueprintListPayload> blueprintListHandler) {
        PayloadRegistrar registrar = event.registrar(VERSION);
        registrar.playToClient(BlueprintListPayload.TYPE, BlueprintListPayload.STREAM_CODEC, blueprintListHandler);
    }
}
