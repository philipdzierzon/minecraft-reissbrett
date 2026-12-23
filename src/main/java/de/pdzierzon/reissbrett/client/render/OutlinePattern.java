package de.pdzierzon.reissbrett.client.render;

import de.pdzierzon.reissbrett.site.BlockStatus;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.phys.Vec3;

/** The lines around a deviating block, so that the kinds of deviation can be told apart without seeing the color. */
enum OutlinePattern {
    /** All edges as continuous lines. */
    SOLID(edges(1)),
    /** All edges as dashed lines. */
    DASHED(edges(4)),
    /** The diagonals of all sides. */
    CROSS(diagonals());

    private final List<Line> lines;

    OutlinePattern(List<Line> lines) {
        this.lines = List.copyOf(lines);
    }

    /** A line within the unit cube. */
    record Line(Vec3 from, Vec3 to) {
    }

    /** Empty for a status that is drawn without lines. */
    static Optional<OutlinePattern> of(BlockStatus status) {
        return switch (status) {
            case WRONG_BLOCK -> Optional.of(SOLID);
            case WRONG_STATE -> Optional.of(DASHED);
            case OBSTRUCTED -> Optional.of(CROSS);
            case MISSING, CORRECT, EMPTY -> Optional.empty();
        };
    }

    List<Line> lines() {
        return lines;
    }

    /** @param dashes how many dashes each edge has, 1 for a continuous line */
    private static List<Line> edges(int dashes) {
        List<Line> lines = new ArrayList<>();
        for (int u = 0; u <= 1; u++) {
            for (int v = 0; v <= 1; v++) {
                for (int dash = 0; dash < dashes; dash++) {
                    // Dashes and gaps have the same length. A dash at both ends closes the corners.
                    double from = 2.0 * dash / (2 * dashes - 1);
                    double to = (2.0 * dash + 1) / (2 * dashes - 1);
                    lines.add(new Line(new Vec3(from, u, v), new Vec3(to, u, v)));
                    lines.add(new Line(new Vec3(u, from, v), new Vec3(u, to, v)));
                    lines.add(new Line(new Vec3(u, v, from), new Vec3(u, v, to)));
                }
            }
        }
        return lines;
    }

    private static List<Line> diagonals() {
        List<Line> lines = new ArrayList<>();
        for (int side = 0; side <= 1; side++) {
            lines.add(new Line(new Vec3(side, 0, 0), new Vec3(side, 1, 1)));
            lines.add(new Line(new Vec3(side, 1, 0), new Vec3(side, 0, 1)));
            lines.add(new Line(new Vec3(0, side, 0), new Vec3(1, side, 1)));
            lines.add(new Line(new Vec3(1, side, 0), new Vec3(0, side, 1)));
            lines.add(new Line(new Vec3(0, 0, side), new Vec3(1, 1, side)));
            lines.add(new Line(new Vec3(1, 0, side), new Vec3(0, 1, side)));
        }
        return lines;
    }
}
