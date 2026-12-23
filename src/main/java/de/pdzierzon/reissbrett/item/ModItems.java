package de.pdzierzon.reissbrett.item;

import de.pdzierzon.reissbrett.Reissbrett;
import de.pdzierzon.reissbrett.block.ModBlocks;
import de.pdzierzon.reissbrett.site.BlueprintView;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The items of the mod. */
public final class ModItems {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Reissbrett.MOD_ID);

    public static final DeferredItem<BlockItem> DRAFTING_TABLE = ITEMS.registerSimpleBlockItem(ModBlocks.DRAFTING_TABLE);

    public static final DeferredItem<BlueprintItem> BLUEPRINT = ITEMS.registerItem(
            "blueprint",
            properties -> new BlueprintItem(properties.component(ModDataComponents.VIEW, BlueprintView.DEFAULT)),
            new Item.Properties().stacksTo(1));

    private ModItems() {
    }

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
        modBus.addListener(ModItems::addToCreativeTabs);
    }

    private static void addToCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(DRAFTING_TABLE);
        } else if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(BLUEPRINT);
        }
    }
}
