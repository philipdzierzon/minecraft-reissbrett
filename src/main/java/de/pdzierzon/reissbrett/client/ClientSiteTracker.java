package de.pdzierzon.reissbrett.client;

import de.pdzierzon.reissbrett.block.DraftingTableBlockEntity;
import de.pdzierzon.reissbrett.blueprint.Blueprint;
import de.pdzierzon.reissbrett.site.Site;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

/**
 * Knows the loaded drafting tables of the current level and the site of each table that has a blueprint. Only for the
 * client main thread.
 */
public final class ClientSiteTracker {
    /** All loaded tables. The value is null if there is no site, because no available blueprint is selected. */
    private static final Map<DraftingTableBlockEntity, TrackedSite> TABLES = new HashMap<>();

    private ClientSiteTracker() {
    }

    /**
     * The site of one table. Stays the same object until the site or the content of the blueprint changes.
     *
     * @param tablePos  position of the drafting table
     * @param blueprint the content the site was computed for
     */
    public record TrackedSite(BlockPos tablePos, Blueprint blueprint, Site site) {
    }

    static void add(DraftingTableBlockEntity table) {
        TABLES.putIfAbsent(table, null);
    }

    static void remove(DraftingTableBlockEntity table) {
        TABLES.remove(table);
    }

    /** For leaving a level, which does not remove its tables one by one. */
    static void clear() {
        TABLES.clear();
    }

    /**
     * Recomputes the sites whose table or blueprint has changed. Has to run regularly, because a blueprint can arrive
     * after the table that uses it.
     */
    static void update(Function<ResourceLocation, Optional<Blueprint>> blueprints) {
        TABLES.replaceAll((table, old) -> table.blueprintId()
                .flatMap(blueprints)
                .map(blueprint -> track(table, blueprint, old))
                .orElse(null));
    }

    public static Collection<TrackedSite> sites() {
        return TABLES.values().stream().filter(site -> site != null).toList();
    }

    private static TrackedSite track(
            DraftingTableBlockEntity table, Blueprint blueprint, @Nullable TrackedSite old) {
        Site site = table.computeSite(blueprint);
        // The server sends new objects when it reloads, so there is no need to compare the content.
        boolean unchanged = old != null && old.blueprint() == blueprint && old.site().equals(site);
        return unchanged ? old : new TrackedSite(table.getBlockPos(), blueprint, site);
    }
}
