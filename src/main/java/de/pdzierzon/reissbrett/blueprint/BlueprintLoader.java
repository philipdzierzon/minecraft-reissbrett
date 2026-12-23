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
import java.util.TreeMap;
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
 * Reads all blueprint files from the mod, from datapacks and from the local folder. A file that cannot be used is
 * skipped with exactly one error in the log.
 */
final class BlueprintLoader {
    /** Namespace of the blueprints from the local folder. */
    static final String LOCAL_NAMESPACE = "local";

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final FileToIdConverter DATA_FILES = FileToIdConverter.json("reissbrett/blueprint");
    private static final String EXTENSION = ".json";

    private BlueprintLoader() {
    }

    /** Returns the usable blueprints, ordered by id. */
    static Map<ResourceLocation, Blueprint> load(ResourceManager resources, Path localFolder) {
        Map<ResourceLocation, Blueprint> blueprints = new TreeMap<>();
        DATA_FILES.listMatchingResources(resources).forEach((file, resource) ->
                read(blueprints, DATA_FILES.fileToId(file), resource::openAsReader));
        for (Path file : listLocalFiles(localFolder)) {
            ResourceLocation id = localId(file);
            if (id == null) {
                LOGGER.error(
                        "Skipped blueprint file {}: the names of files and folders may only contain a-z, 0-9, _, - and .",
                        file);
                continue;
            }
            Path fullPath = localFolder.resolve(file);
            read(blueprints, id, () -> Files.newBufferedReader(fullPath, StandardCharsets.UTF_8));
        }
        return Collections.unmodifiableMap(blueprints);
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

    private static void read(Map<ResourceLocation, Blueprint> blueprints, ResourceLocation id, Source source) {
        try (BufferedReader reader = source.open()) {
            switch (BlueprintParser.parse(id, JsonParser.parseReader(reader), BuiltInRegistries.BLOCK.asLookup())) {
                case BlueprintParseResult.Success(Blueprint blueprint, List<String> warnings) -> {
                    warnings.forEach(LOGGER::warn);
                    if (blueprints.put(id, blueprint) != null) {
                        LOGGER.warn("Blueprint {}: the local file replaces the one from a datapack", id);
                    }
                }
                case BlueprintParseResult.Failure(String error) -> LOGGER.error("Skipped: {}", error);
            }
        } catch (JsonIOException e) {
            LOGGER.error("Skipped: Blueprint {}: could not be read as UTF-8 text: {}", id, e.getMessage());
        } catch (JsonParseException e) {
            LOGGER.error("Skipped: Blueprint {}: not valid JSON: {}", id, e.getMessage());
        } catch (IOException | RuntimeException e) {
            // Whatever is wrong with this file must not affect the others.
            LOGGER.error("Skipped: Blueprint {}: could not be read: {}", id, e.toString());
        }
    }

    @FunctionalInterface
    private interface Source {
        BufferedReader open() throws IOException;
    }
}
