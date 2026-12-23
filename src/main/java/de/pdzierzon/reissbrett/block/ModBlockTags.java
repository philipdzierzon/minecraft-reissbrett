package de.pdzierzon.reissbrett.block;

import de.pdzierzon.reissbrett.Reissbrett;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

/** The block tags of the mod. */
public final class ModBlockTags {
    /**
     * Blocks that do not count as an obstacle on a site, in addition to those that a player can replace by placing a
     * block.
     */
    public static final TagKey<Block> IGNORED_OBSTRUCTIONS =
            TagKey.create(Registries.BLOCK, Reissbrett.id("ignored_obstructions"));

    private ModBlockTags() {
    }
}
