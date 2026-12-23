package de.pdzierzon.reissbrett;

import de.pdzierzon.reissbrett.block.ModBlocks;
import de.pdzierzon.reissbrett.item.ModDataComponents;
import de.pdzierzon.reissbrett.item.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

/** Common entry point of the mod, loaded on both client and server. */
@Mod(Reissbrett.MOD_ID)
public final class Reissbrett {
    /** Must match {@code mod_id} in {@code gradle.properties}. */
    public static final String MOD_ID = "reissbrett";

    public Reissbrett(IEventBus modBus) {
        ModBlocks.register(modBus);
        ModDataComponents.register(modBus);
        ModItems.register(modBus);
    }

    /** Creates a {@link ResourceLocation} in the namespace of this mod. */
    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
