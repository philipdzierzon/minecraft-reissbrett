package de.pdzierzon.reissbrett.gametest;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import de.pdzierzon.reissbrett.Reissbrett;
import de.pdzierzon.reissbrett.blueprint.Blueprint;
import de.pdzierzon.reissbrett.blueprint.BlueprintManager;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.neoforged.fml.loading.FMLPaths;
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

    /** Both ways to reload keep the last valid version of a file that has become broken. */
    @GameTest(template = "empty")
    public static void brokenFileKeepsTheLastValidVersion(GameTestHelper helper)
            throws CommandSyntaxException, IOException {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath("local", "gametest_broken_file");
        Path folder = FMLPaths.CONFIGDIR.get().resolve(Reissbrett.MOD_ID).resolve("blueprints");
        Path file = folder.resolve(id.getPath() + ".json");
        try {
            Files.writeString(file, blueprintOfHeight(1));
            reloadBlueprints(helper);
            assertVersion(helper, id, 1, false);

            Files.writeString(file, "{");
            reloadBlueprints(helper);
            assertVersion(helper, id, 1, true);
            reloadServerResources(helper);
            assertVersion(helper, id, 1, true);

            Files.writeString(file, blueprintOfHeight(2));
            reloadServerResources(helper);
            assertVersion(helper, id, 2, false);

            Files.writeString(file, "{");
            reloadServerResources(helper);
            assertVersion(helper, id, 2, true);
        } finally {
            Files.deleteIfExists(file);
            reloadServerResources(helper);
        }
        BlueprintManager manager = BlueprintManager.get(helper.getLevel());
        helper.assertTrue(manager.get(id).isEmpty(), "deleting the file must remove the blueprint");
        helper.assertFalse(manager.brokenFiles().contains(id), "a deleted file is not broken");
        helper.succeed();
    }

    private static String blueprintOfHeight(int height) {
        String blocks = IntStream.range(0, height).mapToObj("[0,%d,0,0]"::formatted).collect(Collectors.joining(","));
        return """
                {
                  "format_version": 1,
                  "name": "Test",
                  "size": [1, %d, 1],
                  "palette": ["minecraft:stone"],
                  "phases": [{ "id": "all", "name": "All", "blocks": [%s] }]
                }
                """.formatted(height, blocks);
    }

    private static void reloadBlueprints(GameTestHelper helper) throws CommandSyntaxException {
        MinecraftServer server = helper.getLevel().getServer();
        run(server, server.createCommandSourceStack().withSuppressedOutput(), "reissbrett reload");
    }

    /** Like {@code /reload}, but waits for the end. */
    private static void reloadServerResources(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        BlueprintManager before = BlueprintManager.get(server);
        server.reloadResources(server.getPackRepository().getSelectedIds()).join();
        helper.assertTrue(BlueprintManager.get(server) != before, "the manager must be a new one");
    }

    private static void assertVersion(GameTestHelper helper, ResourceLocation id, int blockCount, boolean outdated) {
        BlueprintManager manager = BlueprintManager.get(helper.getLevel());
        helper.assertValueEqual(manager.get(id).map(Blueprint::blockCount), Optional.of(blockCount), "blocks");
        helper.assertValueEqual(manager.brokenFiles().contains(id), outdated, "file is broken");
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
