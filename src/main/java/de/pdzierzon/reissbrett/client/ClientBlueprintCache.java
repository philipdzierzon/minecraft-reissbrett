package de.pdzierzon.reissbrett.client;

import com.mojang.logging.LogUtils;
import de.pdzierzon.reissbrett.blueprint.Blueprint;
import de.pdzierzon.reissbrett.blueprint.BlueprintSummary;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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

    private ClientBlueprintCache() {
    }

    /** All blueprints of the server, ordered by id. */
    public static Collection<BlueprintSummary> summaries() {
        return BLUEPRINTS.values().stream().map(BlueprintSummary::of).toList();
    }

    /**
     * The content of a blueprint. Empty if the server does not have it or if it has not arrived yet, so ask again later
     * instead of remembering an empty result.
     */
    public static Optional<Blueprint> get(ResourceLocation id) {
        return Optional.ofNullable(BLUEPRINTS.get(id));
    }

    static void replaceAll(List<Blueprint> blueprints) {
        BLUEPRINTS.clear();
        blueprints.forEach(blueprint -> BLUEPRINTS.put(blueprint.id(), blueprint));
        LOGGER.debug("Received {} blueprints from the server", blueprints.size());
    }

    static void clear() {
        BLUEPRINTS.clear();
    }
}
