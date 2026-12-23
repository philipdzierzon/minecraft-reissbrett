package de.pdzierzon.reissbrett;

import com.mojang.brigadier.context.CommandContext;
import de.pdzierzon.reissbrett.blueprint.Blueprint;
import de.pdzierzon.reissbrett.blueprint.BlueprintManager;
import de.pdzierzon.reissbrett.network.BlueprintSync;
import java.util.Collection;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** The command {@code /reissbrett}. */
@EventBusSubscriber(modid = Reissbrett.MOD_ID)
public final class ReissbrettCommand {
    private ReissbrettCommand() {
    }

    @SubscribeEvent
    static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal(Reissbrett.MOD_ID)
                .then(Commands.literal("list")
                        .executes(ReissbrettCommand::list))
                .then(Commands.literal("reload")
                        .requires(source -> source.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .executes(ReissbrettCommand::reload)));
    }

    private static int list(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        Collection<Blueprint> blueprints = BlueprintManager.get(source.getServer()).all();
        if (blueprints.isEmpty()) {
            source.sendSuccess(() -> Component.translatable("commands.reissbrett.list.empty"), false);
        }
        for (Blueprint blueprint : blueprints) {
            source.sendSuccess(() -> describe(blueprint), false);
        }
        return blueprints.size();
    }

    private static Component describe(Blueprint blueprint) {
        Vec3i size = blueprint.size();
        return Component.translatable(
                "commands.reissbrett.list.entry",
                blueprint.name(),
                blueprint.id().toString(),
                size.getX(),
                size.getY(),
                size.getZ(),
                blueprint.blockCount());
    }

    private static int reload(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        MinecraftServer server = source.getServer();
        BlueprintManager manager = BlueprintManager.get(server);
        manager.reload(server.getResourceManager());
        BlueprintSync.sendToAll(server);
        int count = manager.all().size();
        source.sendSuccess(() -> Component.translatable("commands.reissbrett.reload.success", count), true);
        return count;
    }
}
