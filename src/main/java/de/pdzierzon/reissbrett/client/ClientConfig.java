package de.pdzierzon.reissbrett.client;

import com.google.common.collect.Maps;
import de.pdzierzon.reissbrett.site.BlockStatus;
import java.util.EnumMap;
import java.util.Map;
import java.util.regex.Pattern;
import net.neoforged.neoforge.common.ModConfigSpec;

/** The settings in {@code config/reissbrett-client.toml}. */
public final class ClientConfig {
    public static final ModConfigSpec.BooleanValue SHOW_GHOST_BLOCKS;
    public static final ModConfigSpec.DoubleValue GHOST_ALPHA;
    public static final ModConfigSpec.IntValue VIEW_DISTANCE;
    public static final ModConfigSpec.BooleanValue SHOW_OBSTRUCTIONS;

    private static final Pattern COLOR = Pattern.compile("#[0-9a-fA-F]{6}");
    /** For each status that is drawn, a color that matches {@link #COLOR}. */
    private static final Map<BlockStatus, ModConfigSpec.ConfigValue<String>> COLORS = new EnumMap<>(BlockStatus.class);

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
        SHOW_OBSTRUCTIONS = builder
                .comment("Whether to mark blocks that are in the way, because the blueprint has nothing there.")
                .define("show_obstructions", true);
        builder.pop();

        builder.comment("Colors as #RRGGBB. The texture of the planned block is multiplied with them.").push("colors");
        defineColor(builder, BlockStatus.MISSING, "missing", "#FFFFFF", "Blocks that are still to be placed.");
        defineColor(builder, BlockStatus.WRONG_BLOCK, "wrong_block", "#FF3030", "A different block is there.");
        defineColor(builder, BlockStatus.WRONG_STATE, "wrong_state", "#FF9A00",
                "The right block is there, but for example in the wrong direction.");
        defineColor(builder, BlockStatus.OBSTRUCTED, "obstructed", "#A030FF", "Blocks that are in the way.");
        builder.pop();
        SPEC = builder.build();
    }

    private ClientConfig() {
    }

    /** The current color as {@code 0xRRGGBB} of each status that is drawn. */
    public static Map<BlockStatus, Integer> colors() {
        return Maps.transformValues(COLORS, color -> Integer.parseInt(color.get().substring(1), 16));
    }

    private static void defineColor(
            ModConfigSpec.Builder builder, BlockStatus status, String name, String defaultColor, String comment) {
        COLORS.put(status, builder
                .comment(comment)
                .define(name, defaultColor, value -> value instanceof String text && COLOR.matcher(text).matches()));
    }
}
