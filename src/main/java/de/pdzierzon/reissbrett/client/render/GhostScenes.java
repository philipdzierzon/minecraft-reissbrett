package de.pdzierzon.reissbrett.client.render;

import de.pdzierzon.reissbrett.client.ClientSiteTracker.TrackedSite;
import de.pdzierzon.reissbrett.site.BlueprintView;
import de.pdzierzon.reissbrett.site.SiteDiff;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;

/** Keeps the {@link GhostScene} of each site near the camera up to date. Only for the client main thread. */
public final class GhostScenes {
    private static Map<TrackedSite, ComparedSite> scenes = new IdentityHashMap<>();

    private GhostScenes() {
    }

    /** @param scene computed from the diff and the view, so it only has to be replaced together with them */
    private record ComparedSite(SiteDiff diff, BlueprintView view, GhostScene scene) {
    }

    /** The scenes to draw. A scene stays the same object until something changes. */
    static Collection<GhostScene> all() {
        return scenes.values().stream().map(ComparedSite::scene).toList();
    }

    /**
     * Computes the scenes of new sites and of those whose view has changed. Forgets those that are gone or too far away.
     *
     * @param views        how the player looks at each site
     * @param compareWorld whether to also compare the known sites with the world again
     */
    public static void update(
            Collection<TrackedSite> sites,
            Function<TrackedSite, BlueprintView> views,
            BlockGetter world,
            Vec3 camera,
            double viewDistance,
            boolean compareWorld) {
        Map<TrackedSite, ComparedSite> updated = new IdentityHashMap<>();
        for (TrackedSite site : sites) {
            if (distanceSquared(site.site().bounds(), camera) > viewDistance * viewDistance) {
                continue;
            }
            updated.put(site, refresh(
                    site, views.apply(site).clampTo(site.blueprint()), world, scenes.get(site), compareWorld));
        }
        scenes = updated;
    }

    private static ComparedSite refresh(
            TrackedSite site,
            BlueprintView view,
            BlockGetter world,
            @Nullable ComparedSite known,
            boolean compareWorld) {
        SiteDiff diff = known == null || compareWorld
                ? SiteDiff.compute(site.site(), site.blueprint(), world)
                : known.diff();
        return known != null && known.diff().equals(diff) && known.view().equals(view)
                ? known
                : new ComparedSite(diff, view, GhostScene.compute(site.blueprint(), site.site(), diff, view));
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
