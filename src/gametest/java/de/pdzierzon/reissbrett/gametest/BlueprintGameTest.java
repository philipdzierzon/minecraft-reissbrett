package de.pdzierzon.reissbrett.gametest;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import de.pdzierzon.reissbrett.Reissbrett;
import de.pdzierzon.reissbrett.blueprint.Blueprint;
import de.pdzierzon.reissbrett.blueprint.BlueprintManager;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Tests that the server loads the blueprints of the mod. */
@GameTestHolder(Reissbrett.MOD_ID)
@PrefixGameTestTemplate(false)
public final class BlueprintGameTest {
    private BlueprintGameTest() {
    }

    @GameTest(template = "empty")
    public static void managerContainsStoneCube(GameTestHelper helper) {
        assertStoneCubeLoaded(helper);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void commandsListAndReload(GameTestHelper helper) throws CommandSyntaxException {
        MinecraftServer server = helper.getLevel().getServer();
        CommandSourceStack player = server.createCommandSourceStack().withSuppressedOutput().withPermission(0);
        CommandSourceStack operator = player.withPermission(2);
        int count = BlueprintManager.get(helper.getLevel()).all().size();

        helper.assertValueEqual(run(server, player, "reissbrett list"), count, "listed blueprints");
        helper.assertValueEqual(run(server, operator, "reissbrett reload"), count, "reloaded blueprints");
        assertStoneCubeLoaded(helper);
        try {
            run(server, player, "reissbrett reload");
        } catch (CommandSyntaxException e) {
            helper.succeed();
            return;
        }
        helper.fail("reload must require permission level 2");
    }

    private static int run(MinecraftServer server, CommandSourceStack source, String command)
            throws CommandSyntaxException {
        return server.getCommands().getDispatcher().execute(command, source);
    }

    private static void assertStoneCubeLoaded(GameTestHelper helper) {
        Blueprint blueprint = BlueprintManager.get(helper.getLevel())
                .get(Reissbrett.id("stone_cube"))
                .orElse(null);
        helper.assertTrue(blueprint != null, "reissbrett:stone_cube is missing");
        helper.assertValueEqual(blueprint.blockCount(), 27, "number of blocks");
    }
}
