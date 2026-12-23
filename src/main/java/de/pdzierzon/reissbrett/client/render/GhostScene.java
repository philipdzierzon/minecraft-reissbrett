package de.pdzierzon.reissbrett.client.render;

import com.google.common.collect.Sets;
import de.pdzierzon.reissbrett.blueprint.Blueprint;
import de.pdzierzon.reissbrett.blueprint.BlueprintBlock;
import de.pdzierzon.reissbrett.blueprint.PaletteEntry;
import de.pdzierzon.reissbrett.site.BlockStatus;
import de.pdzierzon.reissbrett.site.BlueprintView;
import de.pdzierzon.reissbrett.site.Site;
import de.pdzierzon.reissbrett.site.SiteDiff;
import de.pdzierzon.reissbrett.site.ViewFilter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.EmptyBlockGetter;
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

    /** Drawn around blocks that are in the way or wrong. White, so that it takes on the color of the status. */
    static final BlockState MARK_CUBE = Blocks.WHITE_CONCRETE.defaultBlockState();

    private static final Set<Direction> ALL_FACES = Sets.immutableEnumSet(EnumSet.allOf(Direction.class));

    /**
     * Contains all planned blocks that are missing or wrong, and a cube for each block that is in the way. Leaves out
     * what the view does not show.
     *
     * @param diff the current comparison of this site
     */
    public static GhostScene compute(Blueprint blueprint, Site site, SiteDiff diff, BlueprintView view) {
        Map<BlockPos, BlockState> missing = new LinkedHashMap<>();
        List<GhostBlock> blocks = new ArrayList<>();
        for (BlueprintBlock block : blueprint.blocks()) {
            BlockPos pos = site.toWorld(block.pos());
            BlockStatus status = diff.statusAt(pos);
            // Before the visible faces are computed, because hidden blocks must not cover others.
            if (!ViewFilter.shows(view, block.pos().getY(), status)) {
                continue;
            }
            if (status == BlockStatus.MISSING) {
                missing.put(pos, displayState(blueprint.paletteEntry(block), site));
            } else if (status.isDeviation()) {
                // Encloses a real block, so its sides can be seen even next to other ghost blocks.
                BlockState state = displayState(blueprint.paletteEntry(block), site);
                // With a different item, the real block can be larger than the planned one, like dirt for a dirt path.
                boolean otherShape = status == BlockStatus.WRONG_BLOCK
                        || blueprint.paletteEntry(block).item().isPresent();
                boolean inCube = otherShape
                        && !state.isSolidRender(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
                blocks.add(new GhostBlock(pos, state, status, ALL_FACES, inCube));
            }
        }
        if (diff.count(BlockStatus.OBSTRUCTED) > 0) {
            BlockPos.betweenClosedStream(site.bounds())
                    .filter(pos -> diff.statusAt(pos) == BlockStatus.OBSTRUCTED)
                    .filter(pos -> ViewFilter.shows(view, site.toBlueprint(pos).getY(), BlockStatus.OBSTRUCTED))
                    .forEach(pos -> blocks.add(new GhostBlock(
                            pos.immutable(), MARK_CUBE, BlockStatus.OBSTRUCTED, ALL_FACES, false)));
        }

        // Only missing blocks cover each other. A real block in between can be smaller or transparent.
        BlockGetter ghostWorld = new GhostWorld(missing);
        missing.forEach((pos, state) -> blocks.add(
                new GhostBlock(pos, state, BlockStatus.MISSING, visibleFaces(ghostWorld, pos, state), false)));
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

    /** A world that consists only of the missing blocks. */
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
