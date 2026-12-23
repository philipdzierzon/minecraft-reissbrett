package de.pdzierzon.reissbrett.client.render;

import com.google.common.collect.Sets;
import de.pdzierzon.reissbrett.blueprint.Blueprint;
import de.pdzierzon.reissbrett.blueprint.BlueprintBlock;
import de.pdzierzon.reissbrett.blueprint.PaletteEntry;
import de.pdzierzon.reissbrett.site.Site;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

/**
 * The ghost blocks of one site, as a snapshot. Pure logic, the drawing happens in {@link GhostRenderer}.
 *
 * @param blocks in no particular order
 */
public record GhostScene(List<GhostBlock> blocks) {
    /** Drawn for unknown blocks and for blocks that the game does not draw as a block model, for example chests. */
    static final BlockState NEUTRAL_CUBE = Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState();

    private static final int NEUTRAL_COLOR = 0xFFFFFF;

    /** Contains all planned blocks that the world does not have yet. */
    public static GhostScene compute(Blueprint blueprint, Site site, BlockGetter world) {
        Map<BlockPos, BlockState> ghosts = new LinkedHashMap<>();
        for (BlueprintBlock block : blueprint.blocks()) {
            PaletteEntry planned = blueprint.paletteEntry(block);
            BlockPos pos = site.toWorld(block.pos());
            if (!site.isBuilt(planned, world.getBlockState(pos))) {
                ghosts.put(pos, displayState(planned, site));
            }
        }

        BlockGetter ghostWorld = new GhostWorld(ghosts);
        List<GhostBlock> blocks = new ArrayList<>(ghosts.size());
        ghosts.forEach((pos, state) ->
                blocks.add(new GhostBlock(pos, state, NEUTRAL_COLOR, visibleFaces(ghostWorld, pos, state))));
        return new GhostScene(List.copyOf(blocks));
    }

    private static BlockState displayState(PaletteEntry planned, Site site) {
        boolean hasModel = !planned.isUnknown() && planned.state().getRenderShape() == RenderShape.MODEL;
        return hasModel ? planned.state().rotate(site.rotation()) : NEUTRAL_CUBE;
    }

    /** Follows the rules of the game for real blocks. So the side of a stone next to glass stays visible. */
    private static Set<Direction> visibleFaces(BlockGetter ghostWorld, BlockPos pos, BlockState state) {
        return Arrays.stream(Direction.values())
                .filter(face -> Block.shouldRenderFace(state, ghostWorld, pos, face, pos.relative(face)))
                .collect(Collectors.collectingAndThen(Collectors.toSet(), Sets::immutableEnumSet));
    }

    /** A world that consists only of the ghost blocks. */
    private record GhostWorld(Map<BlockPos, BlockState> ghosts) implements BlockGetter {
        @Override
        public BlockState getBlockState(BlockPos pos) {
            return ghosts.getOrDefault(pos, Blocks.AIR.defaultBlockState());
        }

        @Override
        public FluidState getFluidState(BlockPos pos) {
            return getBlockState(pos).getFluidState();
        }

        @Nullable
        @Override
        public BlockEntity getBlockEntity(BlockPos pos) {
            return null;
        }

        /** The height does not matter here. */
        @Override
        public int getHeight() {
            return 0;
        }

        @Override
        public int getMinBuildHeight() {
            return 0;
        }
    }
}
