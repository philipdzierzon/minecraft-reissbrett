package de.pdzierzon.reissbrett.client;

import de.pdzierzon.reissbrett.Reissbrett;
import de.pdzierzon.reissbrett.block.DraftingTableBlock;
import de.pdzierzon.reissbrett.client.gui.DraftingTableScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

/** Client entry point. Never loaded on a dedicated server, so it may use client-only classes. */
@Mod(value = Reissbrett.MOD_ID, dist = Dist.CLIENT)
public final class ReissbrettClient {
    public ReissbrettClient() {
        DraftingTableBlock.setScreenOpener(DraftingTableScreen::open);
    }
}
