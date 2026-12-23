package de.pdzierzon.reissbrett.network;

import de.pdzierzon.reissbrett.Reissbrett;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

/** Registers the payloads of the mod. */
@EventBusSubscriber(modid = Reissbrett.MOD_ID)
public final class ModPayloads {
    /** Clients and servers with different versions cannot connect. Change it whenever a payload changes. */
    private static final String VERSION = "3";

    private ModPayloads() {
    }

    @SubscribeEvent
    static void register(RegisterPayloadHandlersEvent event) {
        // Also on the client, because it contains the server of singleplayer. The handlers run on the main thread.
        event.registrar(VERSION)
                .playToServer(
                        SelectBlueprintPayload.TYPE,
                        SelectBlueprintPayload.STREAM_CODEC,
                        (payload, context) -> payload.handle(context.player()))
                .playToServer(
                        TakeBlueprintPayload.TYPE,
                        TakeBlueprintPayload.STREAM_CODEC,
                        (payload, context) -> payload.handle(context.player()))
                .playToServer(
                        UpdateViewPayload.TYPE,
                        UpdateViewPayload.STREAM_CODEC,
                        (payload, context) -> payload.handle(context.player()));
        if (FMLEnvironment.dist.isDedicatedServer()) {
            // A dedicated server has to know the payloads it sends, but never receives them.
            registerToClient(event, (payload, context) -> {
            });
        }
    }

    /**
     * Registers the payloads from the server to the client. The client calls this with its own handlers, so that common
     * code does not have to reference client classes.
     */
    public static void registerToClient(
            RegisterPayloadHandlersEvent event, IPayloadHandler<BlueprintListPayload> blueprintListHandler) {
        event.registrar(VERSION)
                .playToClient(BlueprintListPayload.TYPE, BlueprintListPayload.STREAM_CODEC, blueprintListHandler);
    }
}
