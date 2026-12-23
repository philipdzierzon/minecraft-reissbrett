package de.pdzierzon.reissbrett.blueprint;

import de.pdzierzon.reissbrett.Reissbrett;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.AddReloadListenerEvent;

/**
 * All blueprints known to the server. Clients, including the one in singleplayer, must use the synchronized copies in
 * their own cache instead.
 */
@EventBusSubscriber(modid = Reissbrett.MOD_ID)
public final class BlueprintManager extends SimplePreparableReloadListener<Map<ResourceLocation, Blueprint>> {
    /**
     * Belongs to the server resources like the managers of Vanilla. So a failed reload keeps the previous blueprints, and
     * nothing is carried over to another world.
     */
    private static final Map<ReloadableServerResources, BlueprintManager> INSTANCES =
            Collections.synchronizedMap(new WeakHashMap<>());

    private volatile Map<ResourceLocation, Blueprint> blueprints = Map.of();

    private BlueprintManager() {
    }

    @SubscribeEvent
    static void addReloadListener(AddReloadListenerEvent event) {
        BlueprintManager manager = new BlueprintManager();
        INSTANCES.put(event.getServerResources(), manager);
        event.addListener(manager);
    }

    public static BlueprintManager get(ServerLevel level) {
        return get(level.getServer());
    }

    public static BlueprintManager get(MinecraftServer server) {
        BlueprintManager manager = INSTANCES.get(server.getServerResources().managers());
        if (manager == null) {
            throw new IllegalStateException("The blueprints are not loaded yet");
        }
        return manager;
    }

    public Optional<Blueprint> get(ResourceLocation id) {
        return Optional.ofNullable(blueprints.get(id));
    }

    /** All blueprints, ordered by id. */
    public Collection<Blueprint> all() {
        return blueprints.values();
    }

    /** Loads only the blueprints again. Does not inform the clients. */
    public void reload(ResourceManager resources) {
        blueprints = BlueprintLoader.load(resources, localFolder());
    }

    @Override
    protected Map<ResourceLocation, Blueprint> prepare(ResourceManager resources, ProfilerFiller profiler) {
        return BlueprintLoader.load(resources, localFolder());
    }

    @Override
    protected void apply(
            Map<ResourceLocation, Blueprint> loaded, ResourceManager resources, ProfilerFiller profiler) {
        blueprints = loaded;
    }

    private static Path localFolder() {
        return FMLPaths.CONFIGDIR.get().resolve(Reissbrett.MOD_ID).resolve("blueprints");
    }
}
