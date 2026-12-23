package de.pdzierzon.reissbrett.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.pdzierzon.reissbrett.site.BlockStatus;
import java.util.Arrays;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

class OutlinePatternTest {
    @Test
    void eachDeviationHasItsOwnPattern() {
        for (BlockStatus status : BlockStatus.values()) {
            assertEquals(status.isDeviation(), OutlinePattern.of(status).isPresent());
        }
        assertEquals(3, Arrays.stream(BlockStatus.values())
                .map(OutlinePattern::of)
                .flatMap(Optional::stream)
                .collect(Collectors.toSet())
                .size());
    }

    @Test
    void solidDrawsEachEdgeOnce() {
        assertEquals(12, Set.copyOf(OutlinePattern.SOLID.lines()).size());
        assertEquals(12, OutlinePattern.SOLID.lines().size());
        assertEquals(12, totalLength(OutlinePattern.SOLID), 1e-9);
    }

    @Test
    void dashesLeaveGapsButReachTheCorners() {
        assertEquals(48, OutlinePattern.DASHED.lines().size());
        assertEquals(12 * 4 / 7.0, totalLength(OutlinePattern.DASHED), 1e-9);
        for (int corner = 0; corner <= 1; corner++) {
            Vec3 point = new Vec3(corner, corner, corner);
            assertTrue(OutlinePattern.DASHED.lines().stream()
                    .anyMatch(line -> line.from().equals(point) || line.to().equals(point)));
        }
    }

    @Test
    void crossHasBothDiagonalsOfEachSide() {
        assertEquals(12, Set.copyOf(OutlinePattern.CROSS.lines()).size());
        assertEquals(12 * Math.sqrt(2), totalLength(OutlinePattern.CROSS), 1e-9);
    }

    private static double totalLength(OutlinePattern pattern) {
        return pattern.lines().stream().mapToDouble(line -> line.from().distanceTo(line.to())).sum();
    }
}
