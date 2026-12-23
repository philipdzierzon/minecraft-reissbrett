package de.pdzierzon.reissbrett.blueprint;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.CloseableResourceManager;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.server.packs.resources.ResourceManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.Logger;
import org.apache.logging.log4j.core.appender.AbstractAppender;
import org.apache.logging.log4j.core.config.Property;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Tests the local folder. The files of the mod and of datapacks are covered by a GameTest. */
class BlueprintLoaderTest {
    private static final ResourceLocation GOOD = ResourceLocation.fromNamespaceAndPath("local", "good");

    @TempDir
    private Path folder;

    private final List<String> messages = new ArrayList<>();
    private final AbstractAppender appender = new AbstractAppender("test", null, null, true, Property.EMPTY_ARRAY) {
        @Override
        public void append(LogEvent event) {
            messages.add(event.getLevel() + " " + event.getMessage().getFormattedMessage());
        }
    };

    @BeforeEach
    void captureLog() {
        appender.start();
        ((Logger) LogManager.getLogger(BlueprintLoader.class)).addAppender(appender);
    }

    @AfterEach
    void releaseLog() {
        ((Logger) LogManager.getLogger(BlueprintLoader.class)).removeAppender(appender);
    }

    private Map<ResourceLocation, Blueprint> load(Path localFolder) {
        return loadAfter(LoadedBlueprints.EMPTY, localFolder).blueprints();
    }

    private LoadedBlueprints loadAfter(LoadedBlueprints previous, Path localFolder) {
        return BlueprintLoader.load(ResourceManager.Empty.INSTANCE, localFolder, previous);
    }

    private void writeGoodFile() throws IOException {
        Files.writeString(folder.resolve("good.json"), TestBlueprints.stoneCubeJson().toString());
    }

    @Test
    void loadsLocalFiles() throws IOException {
        writeGoodFile();
        Files.writeString(folder.resolve("notes.txt"), "not a blueprint");

        Map<ResourceLocation, Blueprint> blueprints = load(folder);

        assertEquals(Set.of(GOOD), blueprints.keySet());
        assertEquals(27, blueprints.get(GOOD).blockCount());
        assertEquals("Steinwürfel", blueprints.get(GOOD).name().getString());
        assertEquals(List.of(), messages);
    }

    @Test
    void datapacksCannotUseTheNamespaceOfTheLocalFolder(@TempDir Path pack) throws IOException {
        writeGoodFile();
        for (String file : List.of("local/reissbrett/blueprint/good", "local/reissbrett/blueprint/other",
                "my_pack/reissbrett/blueprint/good")) {
            Path path = pack.resolve("data/" + file + ".json");
            Files.createDirectories(path.getParent());
            Files.writeString(path, TestBlueprints.row("\"minecraft:dirt\"").toString());
        }
        PackLocationInfo info =
                new PackLocationInfo("test_pack", Component.literal("Test"), PackSource.DEFAULT, Optional.empty());

        LoadedBlueprints loaded;
        try (CloseableResourceManager resources = new MultiPackResourceManager(
                PackType.SERVER_DATA, List.of(new PathPackResources(info, pack)))) {
            loaded = BlueprintLoader.load(resources, folder, LoadedBlueprints.EMPTY);
        }

        assertEquals(
                Set.of(GOOD, ResourceLocation.fromNamespaceAndPath("my_pack", "good")), loaded.blueprints().keySet());
        assertEquals(27, loaded.blueprints().get(GOOD).blockCount());
        assertEquals(Set.of(ResourceLocation.fromNamespaceAndPath("local", "other")), loaded.brokenFiles());
        assertEquals(2, messages.size(), messages.toString());
        assertTrue(messages.stream().allMatch(message -> message.contains("test_pack")), messages.toString());
    }

    @Test
    void subfoldersArePartOfTheId() throws IOException {
        writeGoodFile();
        Path nested = Files.createDirectories(folder.resolve("houses/small"));
        Files.writeString(nested.resolve("hut.json"), TestBlueprints.stoneCubeJson().toString());

        assertEquals(
                Set.of(GOOD, ResourceLocation.fromNamespaceAndPath("local", "houses/small/hut")),
                load(folder).keySet());
        assertEquals(List.of(), messages);
    }

    @ParameterizedTest
    @ValueSource(strings = {"My Houses/hut.json", "houses/.json"})
    void invalidPathInSubfolderIsReported(String path) throws IOException {
        writeGoodFile();
        Path file = folder.resolve(path);
        Files.createDirectories(file.getParent());
        Files.writeString(file, TestBlueprints.stoneCubeJson().toString());

        assertEquals(Set.of(GOOD), load(folder).keySet());

        assertEquals(1, messages.size(), messages.toString());
        assertTrue(messages.get(0).startsWith("ERROR Skipped blueprint file"), messages.get(0));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "{", "[]", "{}", "{\"format_version\": 2}", "no json at all"})
    void brokenFileCausesOneErrorAndDoesNotAffectOthers(String content) throws IOException {
        writeGoodFile();
        Files.writeString(folder.resolve("broken.json"), content);

        assertEquals(Set.of(GOOD), load(folder).keySet());

        assertEquals(1, messages.size(), messages.toString());
        assertTrue(messages.get(0).startsWith("ERROR Skipped: Blueprint local:broken"), messages.get(0));
    }

    @Test
    void wrongEncodingIsReported() throws IOException {
        writeGoodFile();
        Files.write(folder.resolve("latin.json"), "{\"name\": \"Würfel\"}".getBytes(StandardCharsets.ISO_8859_1));

        assertEquals(Set.of(GOOD), load(folder).keySet());

        assertEquals(1, messages.size(), messages.toString());
        assertTrue(messages.get(0).contains("local:latin: could not be read as UTF-8"), messages.get(0));
    }

    @Test
    void invalidFileNameIsReported() throws IOException {
        writeGoodFile();
        Files.writeString(folder.resolve("My House.json"), TestBlueprints.stoneCubeJson().toString());

        assertEquals(Set.of(GOOD), load(folder).keySet());

        assertEquals(1, messages.size(), messages.toString());
        assertTrue(messages.get(0).contains("My House.json"), messages.get(0));
    }

    @Test
    void warningsAreLoggedButTheBlueprintIsLoaded() throws IOException {
        Files.writeString(folder.resolve("good.json"), TestBlueprints.row("\"missing_mod:block\"").toString());

        assertEquals(Set.of(GOOD), load(folder).keySet());

        assertEquals(1, messages.size(), messages.toString());
        assertTrue(messages.get(0).startsWith("WARN Blueprint local:good, field palette[0]"), messages.get(0));
    }

    @Test
    void brokenFileKeepsTheLastValidVersionUntilItIsRepaired() throws IOException {
        writeGoodFile();
        LoadedBlueprints valid = loadAfter(LoadedBlueprints.EMPTY, folder);
        assertEquals(Set.of(), valid.brokenFiles());

        Files.writeString(folder.resolve("good.json"), "{");
        LoadedBlueprints broken = loadAfter(valid, folder);

        assertEquals(valid.blueprints(), broken.blueprints());
        assertEquals(Set.of(GOOD), broken.brokenFiles());
        assertEquals(1, messages.size(), messages.toString());
        assertTrue(messages.get(0).startsWith("ERROR Kept the last valid version: Blueprint local:good"), messages.toString());

        LoadedBlueprints stillBroken = loadAfter(broken, folder);

        assertEquals(broken, stillBroken);

        Files.writeString(folder.resolve("good.json"), TestBlueprints.row("\"minecraft:dirt\"").toString());
        LoadedBlueprints repaired = loadAfter(stillBroken, folder);

        assertEquals(1, repaired.blueprints().get(GOOD).blockCount());
        assertEquals(Set.of(), repaired.brokenFiles());
    }

    @Test
    void deletedFileRemovesTheBlueprintEvenIfItWasBroken() throws IOException {
        writeGoodFile();
        LoadedBlueprints valid = loadAfter(LoadedBlueprints.EMPTY, folder);
        Files.writeString(folder.resolve("good.json"), "{");
        LoadedBlueprints broken = loadAfter(valid, folder);
        Files.delete(folder.resolve("good.json"));

        assertEquals(LoadedBlueprints.EMPTY, loadAfter(valid, folder));
        assertEquals(LoadedBlueprints.EMPTY, loadAfter(broken, folder));
    }

    @Test
    void brokenFileWithoutValidVersionIsOnlyReported() throws IOException {
        Files.writeString(folder.resolve("good.json"), "{");

        LoadedBlueprints broken = loadAfter(LoadedBlueprints.EMPTY, folder);

        assertEquals(new LoadedBlueprints(Map.of(), Set.of(GOOD)), broken);
    }

    @Test
    void missingFolderIsCreated() {
        Path missing = folder.resolve("reissbrett/blueprints");

        assertEquals(Map.of(), load(missing));

        assertTrue(Files.isDirectory(missing));
        assertEquals(List.of(), messages);
    }
}
