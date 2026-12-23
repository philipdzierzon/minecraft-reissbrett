package de.pdzierzon.reissbrett.site;

/** Decides which positions of a site a view shows. */
public final class ViewFilter {
    private ViewFilter() {
    }

    /**
     * Whether the view shows a position.
     *
     * @param layer  index of the layer of the position in the blueprint
     * @param status the current status of the position
     */
    public static boolean shows(BlueprintView view, int layer, BlockStatus status) {
        if (!view.visible()) {
            return false;
        }
        return switch (view.mode()) {
            case ALL -> true;
            // Mistakes in finished layers stay visible, otherwise players would build on top of them.
            case LAYER -> layer == view.layer()
                    ? status.isPlanned()
                    : layer < view.layer() && status.isPlanned() && status.isDeviation();
        };
    }
}
