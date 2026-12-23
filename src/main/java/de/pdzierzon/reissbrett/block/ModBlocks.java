package de.pdzierzon.reissbrett.block;

import de.pdzierzon.reissbrett.Reissbrett;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The blocks and block entities of the mod. */
public final class ModBlocks {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Reissbrett.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Reissbrett.MOD_ID);

    public static final DeferredBlock<DraftingTableBlock> DRAFTING_TABLE = BLOCKS.registerBlock(
            "drafting_table",
            DraftingTableBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .instrument(NoteBlockInstrument.BASS)
                    .strength(2.5F)
                    .sound(SoundType.WOOD)
                    .ignitedByLava()
                    .noOcclusion());

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DraftingTableBlockEntity>>
            DRAFTING_TABLE_ENTITY = BLOCK_ENTITIES.register(
                    "drafting_table",
                    () -> BlockEntityType.Builder.of(DraftingTableBlockEntity::new, DRAFTING_TABLE.get()).build(null));

    private ModBlocks() {
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
    }
}
