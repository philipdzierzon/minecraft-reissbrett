package de.pdzierzon.reissbrett.client;

import com.mojang.logging.LogUtils;
import de.pdzierzon.reissbrett.blueprint.Blueprint;
import de.pdzierzon.reissbrett.blueprint.BlueprintSummary;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

/**
 * The blueprints of the current server, as far as the client knows them. Empty outside of a world. Only for the client
 * main thread.
 *
 * <p>The overview in {@link #summaries()} is separate from the content in {@link #get}, because the content will be
 * loaded on demand later. Callers must already handle a listed blueprint whose content is not there yet.
 */
public final class ClientBlueprintCache {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Map<ResourceLocation, Blueprint> BLUEPRINTS = new LinkedHashMap<>();
    private static final SortedSet<ResourceLocation> BROKEN_FILES = new TreeSet<>();

    private ClientBlueprintCache() {
    }

    /** All blueprints of the server, ordered by id. */
    public static Collection<BlueprintSummary> summaries() {
        return BLUEPRINTS.values().stream()
                .map(blueprint -> BlueprintSummary.of(blueprint, isFileBroken(blueprint.id())))
                .toList();
    }

    /**
     * The content of a blueprint. Empty if the server does not have it or if it has not arrived yet, so ask again later
     * instead of remembering an empty result.
     */
    public static Optional<Blueprint> get(ResourceLocation id) {
        return Optional.ofNullable(BLUEPRINTS.get(id));
    }

    /**
     * Whether the file of a blueprint exists on the server but is not valid. The blueprint is then either an older
     * version or not available at all.
     */
    public static boolean isFileBroken(ResourceLocation id) {
        return BROKEN_FILES.contains(id);
    }

    /** Ids of all blueprints whose file is not valid, ordered. Some of them still have an older version. */
    public static SortedSet<ResourceLocation> brokenFiles() {
        return Collections.unmodifiableSortedSet(BROKEN_FILES);
    }

    static void replaceAll(List<Blueprint> blueprints, Set<ResourceLocation> brokenFiles) {
        clear();
        BROKEN_FILES.addAll(brokenFiles);
        blueprints.forEach(blueprint -> BLUEPRINTS.put(blueprint.id(), blueprint));
        LOGGER.debug("Received {} blueprints from the server", blueprints.size());
    }

    static void clear() {
        BLUEPRINTS.clear();
        BROKEN_FILES.clear();
    }
}
