package de.pdzierzon.reissbrett.client;

import de.pdzierzon.reissbrett.Reissbrett;
import de.pdzierzon.reissbrett.block.DraftingTableBlock;
import de.pdzierzon.reissbrett.block.DraftingTableBlockEntity;
import de.pdzierzon.reissbrett.client.gui.DraftingTableScreen;
import de.pdzierzon.reissbrett.item.BlueprintItem;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

/** Client entry point. Never loaded on a dedicated server, so it may use client-only classes. */
@Mod(value = Reissbrett.MOD_ID, dist = Dist.CLIENT)
public final class ReissbrettClient {
    public ReissbrettClient(ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        DraftingTableBlock.setScreenOpener(DraftingTableScreen::open);
        BlueprintItem.setClientHandler(new BlueprintControls());
        DraftingTableBlockEntity.setClientListener(new DraftingTableBlockEntity.ClientListener() {
            @Override
            public void onLoaded(DraftingTableBlockEntity table) {
                ClientSiteTracker.add(table);
            }

            @Override
            public void onRemoved(DraftingTableBlockEntity table) {
                ClientSiteTracker.remove(table);
            }
        });
    }
}
