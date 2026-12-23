package de.pdzierzon.reissbrett.blueprint;

import de.pdzierzon.reissbrett.Reissbrett;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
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
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/**
 * All blueprints known to the server. Clients, including the one in singleplayer, must use the synchronized copies in
 * their own cache instead.
 */
@EventBusSubscriber(modid = Reissbrett.MOD_ID)
public final class BlueprintManager extends SimplePreparableReloadListener<LoadedBlueprints> {
    /**
     * Belongs to the server resources like the managers of Vanilla. So a failed reload keeps the previous blueprints, and
     * nothing is carried over to another world.
     */
    private static final Map<ReloadableServerResources, BlueprintManager> INSTANCES =
            Collections.synchronizedMap(new WeakHashMap<>());

    private volatile LoadedBlueprints loaded;

    private BlueprintManager(LoadedBlueprints previous) {
        loaded = previous;
    }

    @SubscribeEvent
    static void addReloadListener(AddReloadListenerEvent event) {
        BlueprintManager manager = new BlueprintManager(currentlyLoaded());
        INSTANCES.put(event.getServerResources(), manager);
        event.addListener(manager);
    }

    /**
     * The blueprints of the running server, which {@code /reload} is about to replace. Empty while a server starts,
     * because it loads its resources before it becomes the current one. So nothing comes from the world played before.
     */
    private static LoadedBlueprints currentlyLoaded() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        BlueprintManager manager = server == null ? null : INSTANCES.get(server.getServerResources().managers());
        return manager == null ? LoadedBlueprints.EMPTY : manager.loaded;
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

    /**
     * A usable blueprint. It is the last valid version if its file has become broken since then, see
     * {@link #brokenFiles()}.
     */
    public Optional<Blueprint> get(ResourceLocation id) {
        return Optional.ofNullable(loaded.blueprints().get(id));
    }

    /** All usable blueprints, ordered by id. */
    public Collection<Blueprint> all() {
        return loaded.blueprints().values();
    }

    /** Ids of the files that exist but are not valid. {@link #get} may still have an older version of them. */
    public Set<ResourceLocation> brokenFiles() {
        return loaded.brokenFiles();
    }

    /** Loads only the blueprints again. Does not inform the clients. */
    public void reload(ResourceManager resources) {
        loaded = BlueprintLoader.load(resources, localFolder(), loaded);
    }

    @Override
    protected LoadedBlueprints prepare(ResourceManager resources, ProfilerFiller profiler) {
        return BlueprintLoader.load(resources, localFolder(), loaded);
    }

    @Override
    protected void apply(LoadedBlueprints prepared, ResourceManager resources, ProfilerFiller profiler) {
        loaded = prepared;
    }

    private static Path localFolder() {
        return FMLPaths.CONFIGDIR.get().resolve(Reissbrett.MOD_ID).resolve("blueprints");
    }
}
