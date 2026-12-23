package de.pdzierzon.reissbrett.client.render;

import de.pdzierzon.reissbrett.site.BlockStatus;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/**
 * One translucent block to draw.
 *
 * @param pos          position in the world
 * @param state        the state whose model is drawn. This is not always the planned state, see
 *                     {@link GhostScene#NEUTRAL_CUBE} and {@link GhostScene#MARK_CUBE}.
 * @param status       why the block is drawn, which determines its look. Never {@link BlockStatus#CORRECT} or
 *                     {@link BlockStatus#EMPTY}.
 * @param visibleFaces the sides of the block that are not covered by a neighboring ghost block. Parts of a model that
 *                     do not lie on a side of the block are always visible.
 * @param inCube       whether to also draw {@link GhostScene#MARK_CUBE} around it, because the model alone could be
 *                     hidden within the real block
 */
public record GhostBlock(
        BlockPos pos, BlockState state, BlockStatus status, Set<Direction> visibleFaces, boolean inCube) {
}
