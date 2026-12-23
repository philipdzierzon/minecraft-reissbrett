package de.pdzierzon.reissbrett.client;

import de.pdzierzon.reissbrett.Reissbrett;
import de.pdzierzon.reissbrett.client.ClientSiteTracker.TrackedSite;
import de.pdzierzon.reissbrett.client.render.GhostScenes;
import de.pdzierzon.reissbrett.item.BlueprintItem;
import de.pdzierzon.reissbrett.site.BlueprintView;
import net.minecraft.client.Minecraft;
import net.minecraft.core.GlobalPos;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.level.LevelEvent;

/** Keeps the sites and their ghost blocks up to date while the client is in a level. */
@EventBusSubscriber(modid = Reissbrett.MOD_ID, value = Dist.CLIENT)
final class ClientSiteUpdates {
    /** How often the sites are compared with the world. Changes are visible after half a second at the latest. */
    private static final int COMPARE_INTERVAL_TICKS = 10;

    private static int ticks;

    private ClientSiteUpdates() {
    }

    @SubscribeEvent
    static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null) {
            return;
        }
        ticks++;
        ClientSiteTracker.update(ClientBlueprintCache::get);
        if (ClientConfig.SHOW_GHOST_BLOCKS.get()) {
            GhostScenes.update(
                    ClientSiteTracker.sites(),
                    site -> viewOf(minecraft, site),
                    minecraft.level,
                    minecraft.gameRenderer.getMainCamera().getPosition(),
                    ClientConfig.VIEW_DISTANCE.get(),
                    ticks % COMPARE_INTERVAL_TICKS == 0);
        } else {
            GhostScenes.clear();
        }
    }

    /** Without a blueprint of the site the player sees everything. */
    private static BlueprintView viewOf(Minecraft minecraft, TrackedSite site) {
        GlobalPos table = GlobalPos.of(minecraft.level.dimension(), site.tablePos());
        return BlueprintItem.findView(minecraft.player.getInventory(), table).orElse(BlueprintView.DEFAULT);
    }

    @SubscribeEvent
    static void onLevelUnload(LevelEvent.Unload event) {
        // In single player the levels of the server are unloaded in the same process.
        if (event.getLevel().isClientSide()) {
            ClientSiteTracker.clear();
            GhostScenes.clear();
        }
    }
}
