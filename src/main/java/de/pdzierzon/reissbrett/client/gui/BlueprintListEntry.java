package de.pdzierzon.reissbrett.client.gui;

import de.pdzierzon.reissbrett.blueprint.BlueprintSummary;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.SortedSet;
import java.util.stream.Collectors;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * One row in the list of blueprints.
 *
 * @param size   empty if the blueprint is not available
 * @param chosen selected at the drafting table
 */
record BlueprintListEntry(
        ResourceLocation id, Component name, Optional<Vec3i> size, Status status, boolean chosen) {
    enum Status {
        /** The file is valid. */
        CURRENT,
        /** The file is broken, this is its last valid version. */
        OUTDATED,
        /** The file is broken and there is no older version. */
        BROKEN,
        /** There is no such file. */
        MISSING;

        /** Whether there is a blueprint to look at and to select. */
        boolean isAvailable() {
            return this == CURRENT || this == OUTDATED;
        }
    }

    /**
     * All rows. A selected blueprint that is not available comes first, so that players see what is wrong with their
     * table. The other broken files without an older version come last, so that authors see that their file was found.
     *
     * @param brokenFiles ids of all broken files, in the order in which they are listed
     */
    static List<BlueprintListEntry> createAll(
            Collection<BlueprintSummary> blueprints,
            Optional<ResourceLocation> chosen,
            SortedSet<ResourceLocation> brokenFiles) {
        List<BlueprintListEntry> entries = new ArrayList<>();
        Set<ResourceLocation> available =
                blueprints.stream().map(BlueprintSummary::id).collect(Collectors.toSet());
        chosen.filter(id -> !available.contains(id))
                .ifPresent(id -> entries.add(
                        unavailable(id, brokenFiles.contains(id) ? Status.BROKEN : Status.MISSING, true)));
        for (BlueprintSummary blueprint : blueprints) {
            entries.add(new BlueprintListEntry(
                    blueprint.id(),
                    blueprint.name(),
                    Optional.of(blueprint.size()),
                    blueprint.outdated() ? Status.OUTDATED : Status.CURRENT,
                    chosen.equals(Optional.of(blueprint.id()))));
        }
        for (ResourceLocation id : brokenFiles) {
            if (!available.contains(id) && !chosen.equals(Optional.of(id))) {
                entries.add(unavailable(id, Status.BROKEN, false));
            }
        }
        return List.copyOf(entries);
    }

    private static BlueprintListEntry unavailable(ResourceLocation id, Status status, boolean chosen) {
        return new BlueprintListEntry(id, Component.literal(id.toString()), Optional.empty(), status, chosen);
    }

    /** Whether the name or the id contains the text, ignoring case and surrounding spaces. */
    boolean matches(String search) {
        String text = search.strip().toLowerCase(Locale.ROOT);
        return name.getString().toLowerCase(Locale.ROOT).contains(text) || id.toString().contains(text);
    }
}
