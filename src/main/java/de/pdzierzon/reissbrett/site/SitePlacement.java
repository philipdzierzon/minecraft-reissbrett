package de.pdzierzon.reissbrett.site;

import de.pdzierzon.reissbrett.blueprint.Blueprint;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/** Computes where the building of a drafting table stands. */
public final class SitePlacement {
    /** Distance from the drafting table to the front row of the building. Leaves one block free. */
    private static final int FRONT_DISTANCE = 2;

    private SitePlacement() {
    }

    /**
     * Places a blueprint behind a drafting table, with its front towards the table and centered on it. If the width is
     * even, the center is half a block to the left, as seen by a player in front of the table.
     *
     * @param boardFacing   where the front of the table points, away from the building
     * @param offset        moves the site along the world axes
     * @param extraRotation rotates the building around the center of its default footprint, before the offset
     */
    public static Site compute(
            BlockPos boardPos, Direction boardFacing, Blueprint blueprint, Vec3i offset, Rotation extraRotation) {
        Direction back = boardFacing.getOpposite();
        Direction right = back.getClockWise();
        Vec3i size = blueprint.size();

        // The footprint as seen from the table: width from left to right, depth away from the table.
        boolean frontAlongX = blueprint.front().getAxis() == Direction.Axis.Z;
        int defaultWidth = frontAlongX ? size.getX() : size.getZ();
        int defaultDepth = frontAlongX ? size.getZ() : size.getX();
        boolean swapped = extraRotation == Rotation.CLOCKWISE_90 || extraRotation == Rotation.COUNTERCLOCKWISE_90;
        int width = swapped ? defaultDepth : defaultWidth;
        int depth = swapped ? defaultWidth : defaultDepth;

        int left = -(width / 2);
        // Keeps the center of the default footprint. A remaining half block goes away from the table.
        int near = FRONT_DISTANCE + Math.ceilDiv(defaultDepth - depth, 2);
        BlockPos nearLeft = boardPos.below(blueprint.groundLevel())
                .relative(right, left)
                .relative(back, near)
                .offset(offset);
        BlockPos farRight = nearLeft.relative(right, width - 1).relative(back, depth - 1).above(size.getY() - 1);
        BoundingBox bounds = BoundingBox.fromCorners(nearLeft, farRight);

        Rotation rotation = rotationBetween(blueprint.front(), boardFacing).getRotated(extraRotation);
        return new Site(blueprint.id(), origin(bounds, rotation), rotation, bounds);
    }

    /** The rotation around the y axis that turns one horizontal direction into another. */
    private static Rotation rotationBetween(Direction from, Direction to) {
        for (Rotation rotation : Rotation.values()) {
            if (rotation.rotate(from) == to) {
                return rotation;
            }
        }
        throw new IllegalArgumentException("Not horizontal: " + from + ", " + to);
    }

    /** The corner of the bounds where the rotated blueprint has its position {@code [0, 0, 0]}. */
    private static BlockPos origin(BoundingBox bounds, Rotation rotation) {
        boolean maxX = rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.CLOCKWISE_180;
        boolean maxZ = rotation == Rotation.CLOCKWISE_180 || rotation == Rotation.COUNTERCLOCKWISE_90;
        return new BlockPos(
                maxX ? bounds.maxX() : bounds.minX(), bounds.minY(), maxZ ? bounds.maxZ() : bounds.minZ());
    }
}
