package de.pdzierzon.reissbrett.material;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class StackCountTest {
    @Test
    void splitsIntoFullStacksAndRest() {
        assertEquals(new StackCount(0, 27), StackCount.of(27, 64));
        assertEquals(new StackCount(1, 0), StackCount.of(64, 64));
        assertEquals(new StackCount(1, 16), StackCount.of(80, 64));
        assertEquals(new StackCount(2, 8), StackCount.of(40, 16));
    }
}
