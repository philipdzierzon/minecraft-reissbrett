package de.pdzierzon.reissbrett.site;

import de.pdzierzon.reissbrett.blueprint.Blueprint;
import de.pdzierzon.reissbrett.blueprint.PaletteEntry;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * A blueprint placed in the world. Computed by {@link SitePlacement}.
 *
 * @param blueprintId id of the placed blueprint
 * @param origin      world position of the blueprint position {@code [0, 0, 0]}. Depending on the rotation this is a
 *                    different corner of the bounds.
 * @param rotation    how the blueprint is rotated around the y axis
 * @param bounds      all world positions covered by the blueprint, including its empty cells. Mutable in Vanilla, but
 *                    must not be changed.
 */
public record Site(ResourceLocation blueprintId, BlockPos origin, Rotation rotation, BoundingBox bounds) {
    /** How far around the bounds a player still counts as being on the site, in blocks. */
    private static final double MARGIN = 8;

    public Site {
        origin = origin.immutable();
    }

    /** Whether a player at this position is on the site: within the bounds or at most {@link #MARGIN} blocks away. */
    public boolean isOnSite(Vec3 position) {
        return AABB.of(bounds).inflate(MARGIN).contains(position);
    }

    /** Converts a position in blueprint coordinates to the world. */
    public BlockPos toWorld(BlockPos blueprintPos) {
        return origin.offset(blueprintPos.rotate(rotation));
    }

    /** Converts a world position to blueprint coordinates. The result is outside of the blueprint if the position is. */
    public BlockPos toBlueprint(BlockPos worldPos) {
        return worldPos.subtract(origin).rotate(inverse(rotation));
    }

    /**
     * The planned state at a world position, rotated like the site. Empty for empty cells and outside of the site.
     * Unknown blocks yield their placeholder, see {@link de.pdzierzon.reissbrett.blueprint.PaletteEntry#isUnknown()}.
     *
     * @param blueprint the blueprint this site was computed for
     */
    public Optional<BlockState> plannedState(Blueprint blueprint, BlockPos worldPos) {
        return blueprint.blockAt(toBlueprint(worldPos))
                .map(block -> blueprint.paletteEntry(block).state().rotate(rotation));
    }

    /**
     * Whether the world has the planned block at a position of this site. Only the block and the properties named in the
     * blueprint have to match. A grass block also counts as dirt, because grass grows on dirt by itself. Never true for
     * unknown blocks.
     */
    public boolean isBuilt(PaletteEntry planned, BlockState worldState) {
        if (!planned.isUnknown() && planned.state().is(Blocks.DIRT) && worldState.is(Blocks.GRASS_BLOCK)) {
            return true;
        }
        if (planned.isUnknown() || !worldState.is(planned.state().getBlock())) {
            return false;
        }
        // Rotates the world back instead of the plan, because a rotation also moves values between properties, for
        // example from "north" to "east". The named properties are those of the unrotated plan.
        BlockState unrotated = worldState.rotate(inverse(rotation));
        return planned.namedProperties().stream()
                .allMatch(property -> unrotated.getValue(property).equals(planned.state().getValue(property)));
    }

    private static Rotation inverse(Rotation rotation) {
        return switch (rotation) {
            case NONE -> Rotation.NONE;
            case CLOCKWISE_90 -> Rotation.COUNTERCLOCKWISE_90;
            case CLOCKWISE_180 -> Rotation.CLOCKWISE_180;
            case COUNTERCLOCKWISE_90 -> Rotation.CLOCKWISE_90;
        };
    }
}
