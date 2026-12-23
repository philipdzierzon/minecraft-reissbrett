package de.pdzierzon.reissbrett.client.render;

import de.pdzierzon.reissbrett.client.ClientSiteTracker.TrackedSite;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;

/** Keeps the {@link GhostScene} of each site near the camera up to date. Only for the client main thread. */
public final class GhostScenes {
    private static Map<TrackedSite, GhostScene> scenes = new IdentityHashMap<>();

    private GhostScenes() {
    }

    /** The scenes to draw. A scene stays the same object until something changes. */
    static Collection<GhostScene> all() {
        return scenes.values();
    }

    /**
     * Computes the scenes of new sites and forgets those that are gone or too far away.
     *
     * @param compareWorld whether to also compare the known sites with the world again
     */
    public static void update(
            Collection<TrackedSite> sites, BlockGetter world, Vec3 camera, double viewDistance, boolean compareWorld) {
        Map<TrackedSite, GhostScene> updated = new IdentityHashMap<>();
        for (TrackedSite site : sites) {
            if (distanceSquared(site.site().bounds(), camera) > viewDistance * viewDistance) {
                continue;
            }
            GhostScene scene = scenes.get(site);
            if (scene == null || compareWorld) {
                GhostScene computed = GhostScene.compute(site.blueprint(), site.site(), world);
                scene = computed.equals(scene) ? scene : computed;
            }
            updated.put(site, scene);
        }
        scenes = updated;
    }

    public static void clear() {
        scenes = new IdentityHashMap<>();
    }

    /** From a point to the closest point of a box. The upper bounds are inclusive, so they end one block later. */
    static double distanceSquared(BoundingBox box, Vec3 point) {
        double dx = Math.max(0, Math.max(box.minX() - point.x, point.x - (box.maxX() + 1)));
        double dy = Math.max(0, Math.max(box.minY() - point.y, point.y - (box.maxY() + 1)));
        double dz = Math.max(0, Math.max(box.minZ() - point.z, point.z - (box.maxZ() + 1)));
        return dx * dx + dy * dy + dz * dz;
    }
}
