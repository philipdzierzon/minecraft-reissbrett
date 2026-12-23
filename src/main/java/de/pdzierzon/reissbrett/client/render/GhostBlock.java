package de.pdzierzon.reissbrett.client.render;

import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/**
 * One translucent block to draw.
 *
 * @param pos          position in the world
 * @param state        the state whose model is drawn. For blocks that have no usable model this is not the planned
 *                     state, but {@link GhostScene#NEUTRAL_CUBE}.
 * @param color        color as {@code 0xRRGGBB} that the texture is multiplied with
 * @param visibleFaces the sides of the block that are not covered by a neighboring ghost block. Parts of a model that do
 *                     not lie on a side of the block are always visible.
 */
public record GhostBlock(BlockPos pos, BlockState state, int color, Set<Direction> visibleFaces) {
}
