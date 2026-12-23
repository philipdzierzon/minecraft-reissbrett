package de.pdzierzon.reissbrett.client.gui;

import de.pdzierzon.reissbrett.blueprint.BlueprintSummary;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Predicate;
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
     * table.
     */
    static List<BlueprintListEntry> createAll(
            Collection<BlueprintSummary> blueprints,
            Optional<ResourceLocation> chosen,
            Predicate<ResourceLocation> isFileBroken) {
        List<BlueprintListEntry> entries = new ArrayList<>();
        if (chosen.isPresent() && blueprints.stream().noneMatch(blueprint -> blueprint.id().equals(chosen.get()))) {
            ResourceLocation id = chosen.get();
            entries.add(new BlueprintListEntry(
                    id,
                    Component.literal(id.toString()),
                    Optional.empty(),
                    isFileBroken.test(id) ? Status.BROKEN : Status.MISSING,
                    true));
        }
        for (BlueprintSummary blueprint : blueprints) {
            entries.add(new BlueprintListEntry(
                    blueprint.id(),
                    blueprint.name(),
                    Optional.of(blueprint.size()),
                    blueprint.outdated() ? Status.OUTDATED : Status.CURRENT,
                    chosen.equals(Optional.of(blueprint.id()))));
        }
        return List.copyOf(entries);
    }

    /** Whether the name or the id contains the text, ignoring case and surrounding spaces. */
    boolean matches(String search) {
        String text = search.strip().toLowerCase(Locale.ROOT);
        return name.getString().toLowerCase(Locale.ROOT).contains(text) || id.toString().contains(text);
    }
}
