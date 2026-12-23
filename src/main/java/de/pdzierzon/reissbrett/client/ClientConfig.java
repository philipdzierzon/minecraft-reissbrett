package de.pdzierzon.reissbrett.client;

import net.neoforged.neoforge.common.ModConfigSpec;

/** The settings in {@code config/reissbrett-client.toml}. */
public final class ClientConfig {
    public static final ModConfigSpec.BooleanValue SHOW_GHOST_BLOCKS;
    public static final ModConfigSpec.DoubleValue GHOST_ALPHA;
    public static final ModConfigSpec.IntValue VIEW_DISTANCE;

    static final ModConfigSpec SPEC;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.push("ghost_blocks");
        SHOW_GHOST_BLOCKS = builder
                .comment("Whether to show the planned blocks of nearby sites.")
                .define("show", true);
        GHOST_ALPHA = builder
                .comment("Opacity of the planned blocks. 0 is invisible, 1 is opaque.")
                .defineInRange("alpha", 0.55, 0, 1);
        VIEW_DISTANCE = builder
                .comment("Sites are shown if the camera is at most this many blocks away from them.")
                .defineInRange("view_distance", 64, 1, 512);
        builder.pop();
        SPEC = builder.build();
    }

    private ClientConfig() {
    }
}
