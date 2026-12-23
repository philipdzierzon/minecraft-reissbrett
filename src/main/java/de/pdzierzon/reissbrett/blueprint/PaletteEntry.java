package de.pdzierzon.reissbrett.blueprint;

import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

/**
 * A block state used by a blueprint, with its material information.
 *
 * @param state           the planned state. Properties that the file does not name have their default value.
 *                        {@link #PLACEHOLDER_STATE} if the state is unknown, see {@link #isUnknown()}.
 * @param namedProperties the properties named explicitly in the file. Only these are compared with the world.
 * @param item            id of the item for the material list, if it differs from the item of the block.
 *                        The item may be missing from the registry, for example if its mod is not installed.
 * @param itemCount       items per block, empty if the file does not name a count
 * @param optional        whether the block is decoration that does not count towards the progress
 * @param hint            short hint for the player
 * @param unknownState    the original text of the state if this game does not know it, otherwise empty
 */
public record PaletteEntry(
        BlockState state,
        Set<Property<?>> namedProperties,
        Optional<ResourceLocation> item,
        OptionalInt itemCount,
        boolean optional,
        Optional<Component> hint,
        Optional<String> unknownState) {
    /**
     * Stands in for unknown states. Visible and not obtainable in survival. It says nothing about the planned block, so
     * check {@link #isUnknown()} before comparing with the world.
     */
    public static final BlockState PLACEHOLDER_STATE = Blocks.BEDROCK.defaultBlockState();

    public PaletteEntry {
        namedProperties = Set.copyOf(namedProperties);
    }

    /** Whether the planned state does not exist in this game, for example because its mod is not installed. */
    public boolean isUnknown() {
        return unknownState.isPresent();
    }

    /** The id of the planned block, also for unknown blocks. */
    public ResourceLocation blockId() {
        return unknownState
                .map(text -> ResourceLocation.parse(text.split("\\[", 2)[0]))
                .orElseGet(() -> BuiltInRegistries.BLOCK.getKey(state.getBlock()));
    }
}
