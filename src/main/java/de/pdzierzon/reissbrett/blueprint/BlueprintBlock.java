package de.pdzierzon.reissbrett.blueprint;

import net.minecraft.core.BlockPos;

/**
 * One planned block.
 *
 * @param pos          position in blueprint coordinates
 * @param paletteIndex index into {@link Blueprint#palette()}
 * @param phaseIndex   index into {@link Blueprint#phases()}
 */
public record BlueprintBlock(BlockPos pos, int paletteIndex, int phaseIndex) {
    public BlueprintBlock {
        pos = pos.immutable();
    }
}
