package de.pdzierzon.reissbrett.site;

import de.pdzierzon.reissbrett.block.ModBlockTags;
import de.pdzierzon.reissbrett.blueprint.Blueprint;
import de.pdzierzon.reissbrett.blueprint.BlueprintBlock;
import de.pdzierzon.reissbrett.blueprint.PaletteEntry;
import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/** An immutable snapshot of how a site differs from its blueprint. Used by the client and the server. */
public final class SiteDiff {
    private final BoundingBox bounds;
    /** One status per position of the bounds, see {@link #cell}. */
    private final BlockStatus[] statuses;
    /** Indexed by the ordinal of the status. */
    private final int[] counts = new int[BlockStatus.values().length];

    private SiteDiff(BoundingBox bounds, BlockStatus[] statuses) {
        this.bounds = bounds;
        this.statuses = statuses;
        for (BlockStatus status : statuses) {
            counts[status.ordinal()]++;
        }
    }

    /**
     * Compares all positions within the bounds of a site with the world. The ground below is not checked. Empty cells
     * below the ground level of the blueprint are never obstructed, because the ground there can stay.
     *
     * @param blueprint the blueprint the site was computed for
     */
    public static SiteDiff compute(Site site, Blueprint blueprint, BlockGetter world) {
        BoundingBox bounds = site.bounds();
        int groundY = bounds.minY() + blueprint.groundLevel();
        BlockStatus[] statuses = new BlockStatus[bounds.getXSpan() * bounds.getYSpan() * bounds.getZSpan()];
        for (BlueprintBlock block : blueprint.blocks()) {
            BlockPos pos = site.toWorld(block.pos());
            statuses[cell(bounds, pos)] =
                    plannedStatus(site, blueprint.paletteEntry(block), world.getBlockState(pos));
        }
        for (BlockPos pos : BlockPos.betweenClosed(
                bounds.minX(), bounds.minY(), bounds.minZ(), bounds.maxX(), bounds.maxY(), bounds.maxZ())) {
            int cell = cell(bounds, pos);
            if (statuses[cell] == null) {
                boolean free = pos.getY() < groundY || isReplaceable(world.getBlockState(pos));
                statuses[cell] = free ? BlockStatus.EMPTY : BlockStatus.OBSTRUCTED;
            }
        }
        return new SiteDiff(bounds, statuses);
    }

    /** @throws IllegalArgumentException if the position is outside of the site */
    public BlockStatus statusAt(BlockPos worldPos) {
        if (!bounds.isInside(worldPos)) {
            throw new IllegalArgumentException("Outside of the site: " + worldPos);
        }
        return statuses[cell(bounds, worldPos)];
    }

    /** The number of positions with a status. */
    public int count(BlockStatus status) {
        return counts[status.ordinal()];
    }

    private static BlockStatus plannedStatus(Site site, PaletteEntry planned, BlockState worldState) {
        if (site.isBuilt(planned, worldState)) {
            return BlockStatus.CORRECT;
        }
        // The placeholder of an unknown block says nothing about the planned block.
        if (!planned.isUnknown() && worldState.is(planned.state().getBlock())) {
            return BlockStatus.WRONG_STATE;
        }
        if (isMaterialOf(planned, worldState)) {
            return BlockStatus.WRONG_STATE;
        }
        return isReplaceable(worldState) ? BlockStatus.MISSING : BlockStatus.WRONG_BLOCK;
    }

    /** Whether the world already has what the blueprint tells to place first, for example dirt for a dirt path. */
    private static boolean isMaterialOf(PaletteEntry planned, BlockState worldState) {
        Block placed = worldState.is(Blocks.GRASS_BLOCK) ? Blocks.DIRT : worldState.getBlock();
        return !worldState.isAir()
                && planned.item().filter(BuiltInRegistries.ITEM.getKey(placed.asItem())::equals).isPresent();
    }

    private static boolean isReplaceable(BlockState worldState) {
        return worldState.canBeReplaced() || worldState.is(ModBlockTags.IGNORED_OBSTRUCTIONS);
    }

    private static int cell(BoundingBox bounds, BlockPos pos) {
        int x = pos.getX() - bounds.minX();
        int y = pos.getY() - bounds.minY();
        int z = pos.getZ() - bounds.minZ();
        return (y * bounds.getZSpan() + z) * bounds.getXSpan() + x;
    }

    @Override
    public boolean equals(Object other) {
        return this == other
                || other instanceof SiteDiff that
                && bounds.equals(that.bounds)
                && Arrays.equals(statuses, that.statuses);
    }

    @Override
    public int hashCode() {
        return 31 * bounds.hashCode() + Arrays.hashCode(statuses);
    }

    @Override
    public String toString() {
        return "SiteDiff[" + bounds + ", counts " + Arrays.toString(counts) + "]";
    }
}
