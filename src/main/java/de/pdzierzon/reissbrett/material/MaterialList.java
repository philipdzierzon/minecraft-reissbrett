package de.pdzierzon.reissbrett.material;

import de.pdzierzon.reissbrett.blueprint.Blueprint;
import de.pdzierzon.reissbrett.blueprint.BlueprintBlock;
import de.pdzierzon.reissbrett.blueprint.PaletteEntry;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/**
 * The materials needed for a blueprint or a part of it. Maps item ids to counts, in the order in which the materials are
 * first used. Ids instead of items, because blueprints may need blocks and items of mods that are not installed.
 *
 * @param required materials of the blocks that count towards the progress
 * @param optional materials of the optional blocks
 */
public record MaterialList(Map<ResourceLocation, Long> required, Map<ResourceLocation, Long> optional) {
    public MaterialList {
        required = Collections.unmodifiableMap(new LinkedHashMap<>(required));
        optional = Collections.unmodifiableMap(new LinkedHashMap<>(optional));
    }

    /** Counts the materials of the blocks selected by the filter. */
    public static MaterialList of(Blueprint blueprint, Filter filter) {
        Map<ResourceLocation, Long> required = new LinkedHashMap<>();
        Map<ResourceLocation, Long> optional = new LinkedHashMap<>();
        for (BlueprintBlock block : filter.select(blueprint)) {
            PaletteEntry entry = blueprint.paletteEntry(block);
            long count = entry.itemCount().orElse(1);
            Optional<ResourceLocation> item = itemOf(entry);
            if (count > 0 && item.isPresent()) {
                (entry.optional() ? optional : required).merge(item.get(), count, Long::sum);
            }
        }
        return new MaterialList(required, optional);
    }

    /** Orders one of the maps by count, largest first. Equal counts keep their order. */
    public static List<Map.Entry<ResourceLocation, Long>> byCount(Map<ResourceLocation, Long> materials) {
        return materials.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .toList();
    }

    /** Empty for blocks without an item. Unknown blocks are listed with the id of the block. */
    private static Optional<ResourceLocation> itemOf(PaletteEntry entry) {
        if (entry.item().isPresent()) {
            return entry.item();
        }
        if (entry.isUnknown()) {
            return Optional.of(entry.blockId());
        }
        Item item = entry.state().getBlock().asItem();
        return item == Items.AIR ? Optional.empty() : Optional.of(BuiltInRegistries.ITEM.getKey(item));
    }

    /** Selects the part of a blueprint to count. */
    public sealed interface Filter {
        /** The whole blueprint. */
        Filter ALL = new All();

        List<BlueprintBlock> select(Blueprint blueprint);

        /** The whole blueprint. */
        record All() implements Filter {
            @Override
            public List<BlueprintBlock> select(Blueprint blueprint) {
                return blueprint.blocks();
            }
        }

        /** One layer. */
        record Layer(int y) implements Filter {
            @Override
            public List<BlueprintBlock> select(Blueprint blueprint) {
                return blueprint.blocksInLayer(y);
            }
        }

        /** One phase, by its index. */
        record Phase(int index) implements Filter {
            @Override
            public List<BlueprintBlock> select(Blueprint blueprint) {
                return blueprint.blocksInPhase(index);
            }
        }
    }
}
