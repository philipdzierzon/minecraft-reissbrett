package de.pdzierzon.reissbrett.blueprint;

import com.google.gson.JsonIOException;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import javax.annotation.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.slf4j.Logger;

/**
 * Reads all blueprint files from the mod, from datapacks and from the local folder. A file that cannot be used causes
 * exactly one error in the log. Its last valid version stays in use if there is one.
 */
final class BlueprintLoader {
    /** Namespace of the blueprints from the local folder. Not allowed in datapacks, so that ids cannot collide. */
    static final String LOCAL_NAMESPACE = "local";

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final FileToIdConverter DATA_FILES = FileToIdConverter.json("reissbrett/blueprint");
    private static final String EXTENSION = ".json";

    private final LoadedBlueprints previous;
    private final Map<ResourceLocation, Blueprint> blueprints = new TreeMap<>();
    private final Set<ResourceLocation> brokenFiles = new TreeSet<>();

    private BlueprintLoader(LoadedBlueprints previous) {
        this.previous = previous;
    }

    /** @param previous result of the last time, provides the replacement for files that have become broken */
    static LoadedBlueprints load(ResourceManager resources, Path localFolder, LoadedBlueprints previous) {
        BlueprintLoader loader = new BlueprintLoader(previous);
        loader.readAll(resources, localFolder);
        return new LoadedBlueprints(loader.blueprints, loader.brokenFiles);
    }

    private void readAll(ResourceManager resources, Path localFolder) {
        DATA_FILES.listMatchingResources(resources).forEach((file, resource) -> {
            ResourceLocation id = DATA_FILES.fileToId(file);
            if (id.getNamespace().equals(LOCAL_NAMESPACE)) {
                brokenFiles.add(id);
                LOGGER.error(
                        "Skipped: Blueprint {} from datapack {}: the namespace '{}' is reserved for the config folder",
                        id,
                        resource.sourcePackId(),
                        LOCAL_NAMESPACE);
            } else {
                read(id, resource::openAsReader);
            }
        });
        for (Path file : listLocalFiles(localFolder)) {
            ResourceLocation id = localId(file);
            if (id == null) {
                LOGGER.error(
                        "Skipped blueprint file {}: the names of files and folders may only contain a-z, 0-9, _, - and .",
                        file);
                continue;
            }
            Path fullPath = localFolder.resolve(file);
            read(id, () -> Files.newBufferedReader(fullPath, StandardCharsets.UTF_8));
        }
    }

    /** Returns null if the path is not a valid id. */
    @Nullable
    private static ResourceLocation localId(Path relativeFile) {
        if (relativeFile.getFileName().toString().equals(EXTENSION)) {
            return null;
        }
        // Ids always use slashes, paths on Windows do not.
        String path = StreamSupport.stream(relativeFile.spliterator(), false)
                .map(Path::toString)
                .collect(Collectors.joining("/"));
        return ResourceLocation.tryBuild(LOCAL_NAMESPACE, path.substring(0, path.length() - EXTENSION.length()));
    }

    /**
     * Lists the files in the folder and its subfolders, relative to the folder. Creates the folder if necessary, so that
     * players find where to put their files.
     */
    private static List<Path> listLocalFiles(Path folder) {
        List<Path> files = new ArrayList<>();
        try {
            Files.createDirectories(folder);
            // The folder itself may be a link, which walk would not follow.
            Path root = folder.toRealPath();
            try (Stream<Path> stream = Files.walk(root)) {
                stream.filter(file -> file.getFileName().toString().endsWith(EXTENSION) && Files.isRegularFile(file))
                        .map(root::relativize)
                        .forEach(files::add);
            }
        } catch (IOException | RuntimeException e) {
            LOGGER.error("Could not read the local blueprint folder {}: {}", folder, e.toString());
        }
        Collections.sort(files);
        return files;
    }

    /** Reads one file. */
    private void read(ResourceLocation id, Source source) {
        try (BufferedReader reader = source.open()) {
            switch (BlueprintParser.parse(id, JsonParser.parseReader(reader), BuiltInRegistries.BLOCK.asLookup())) {
                case BlueprintParseResult.Success(Blueprint blueprint, List<String> warnings) -> {
                    warnings.forEach(LOGGER::warn);
                    brokenFiles.remove(id);
                    blueprints.put(id, blueprint);
                }
                case BlueprintParseResult.Failure(String error) -> reportBroken(id, error);
            }
        } catch (JsonIOException e) {
            reportBroken(id, "Blueprint " + id + ": could not be read as UTF-8 text: " + e.getMessage());
        } catch (JsonParseException e) {
            reportBroken(id, "Blueprint " + id + ": not valid JSON: " + e.getMessage());
        } catch (IOException | RuntimeException e) {
            // Whatever is wrong with this file must not affect the others.
            reportBroken(id, "Blueprint " + id + ": could not be read: " + e);
        }
    }

    private void reportBroken(ResourceLocation id, String error) {
        brokenFiles.add(id);
        Blueprint lastValid = previous.blueprints().get(id);
        if (lastValid == null) {
            LOGGER.error("Skipped: {}", error);
        } else {
            blueprints.put(id, lastValid);
            LOGGER.error("Kept the last valid version: {}", error);
        }
    }

    @FunctionalInterface
    private interface Source {
        BufferedReader open() throws IOException;
    }
}
