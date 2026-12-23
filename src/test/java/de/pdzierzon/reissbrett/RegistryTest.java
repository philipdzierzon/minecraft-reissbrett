package de.pdzierzon.reissbrett;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.Test;

/** Proves that unit tests can use the Minecraft registries. */
class RegistryTest {
    @Test
    void stoneIsResolvable() {
        ResourceLocation stoneId = ResourceLocation.withDefaultNamespace("stone");

        // The block registry falls back to air, so an unknown id would not be the stone instance.
        assertSame(Blocks.STONE, BuiltInRegistries.BLOCK.get(stoneId));
        assertEquals(stoneId, BuiltInRegistries.BLOCK.getKey(Blocks.STONE));
    }
}
