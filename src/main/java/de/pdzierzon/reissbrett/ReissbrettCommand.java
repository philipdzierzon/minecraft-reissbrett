package de.pdzierzon.reissbrett;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import de.pdzierzon.reissbrett.block.DraftingTableBlockEntity;
import de.pdzierzon.reissbrett.blueprint.Blueprint;
import de.pdzierzon.reissbrett.blueprint.BlueprintManager;
import de.pdzierzon.reissbrett.network.BlueprintSync;
import java.util.Collection;
import java.util.Optional;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** The command {@code /reissbrett}. */
@EventBusSubscriber(modid = Reissbrett.MOD_ID)
public final class ReissbrettCommand {
    private static final SimpleCommandExceptionType ERROR_NO_DRAFTING_TABLE = new SimpleCommandExceptionType(
            Component.translatable("commands.reissbrett.set.no_drafting_table"));
    private static final DynamicCommandExceptionType ERROR_UNKNOWN_BLUEPRINT = new DynamicCommandExceptionType(
            id -> Component.translatable("commands.reissbrett.set.unknown_blueprint", id));

    private ReissbrettCommand() {
    }

    @SubscribeEvent
    static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal(Reissbrett.MOD_ID)
                .then(Commands.literal("list")
                        .executes(ReissbrettCommand::list))
                .then(Commands.literal("reload")
                        .requires(source -> source.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .executes(ReissbrettCommand::reload))
                .then(Commands.literal("set")
                        .requires(source -> source.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .then(Commands.argument("pos", BlockPosArgument.blockPos())
                                .then(Commands.argument("blueprint", ResourceLocationArgument.id())
                                        .suggests((context, builder) -> SharedSuggestionProvider.suggestResource(
                                                BlueprintManager.get(context.getSource().getServer()).all().stream()
                                                        .map(Blueprint::id),
                                                builder))
                                        .executes(ReissbrettCommand::set)))));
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

    private static int set(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        BlockPos pos = BlockPosArgument.getLoadedBlockPos(context, "pos");
        ResourceLocation id = ResourceLocationArgument.getId(context, "blueprint");
        if (!(source.getLevel().getBlockEntity(pos) instanceof DraftingTableBlockEntity table)) {
            throw ERROR_NO_DRAFTING_TABLE.create();
        }
        Blueprint blueprint = BlueprintManager.get(source.getServer())
                .get(id)
                .orElseThrow(() -> ERROR_UNKNOWN_BLUEPRINT.create(id.toString()));
        table.setBlueprintId(Optional.of(id));
        source.sendSuccess(() -> Component.translatable("commands.reissbrett.set.success", blueprint.name()), true);
        return 1;
    }
}
