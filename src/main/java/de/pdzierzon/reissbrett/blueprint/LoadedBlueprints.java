package de.pdzierzon.reissbrett.blueprint;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import net.minecraft.resources.ResourceLocation;

/**
 * Result of reading all blueprint files. A blueprint whose file is broken can still be usable, in the last valid version
 * from before.
 *
 * @param blueprints  the usable blueprints, ordered by id
 * @param brokenFiles ids of the files that exist but are not valid, whether there is an older version or not
 */
record LoadedBlueprints(Map<ResourceLocation, Blueprint> blueprints, Set<ResourceLocation> brokenFiles) {
    static final LoadedBlueprints EMPTY = new LoadedBlueprints(Map.of(), Set.of());

    LoadedBlueprints {
        blueprints = Collections.unmodifiableMap(new TreeMap<>(blueprints));
        brokenFiles = Collections.unmodifiableSet(new TreeSet<>(brokenFiles));
    }
}
