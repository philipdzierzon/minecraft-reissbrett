package de.pdzierzon.reissbrett.site;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import de.pdzierzon.reissbrett.blueprint.Blueprint;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;

/**
 * How a player looks at a site. Stored on the blueprint item. What it shows is decided by {@link ViewFilter}.
 *
 * @param layer   index of the layer to show, also remembered while another mode is active. Never negative, but can be
 *                too high for the blueprint, see {@link #clampTo}.
 * @param phase   index of the phase, with the same rules as the layer. No mode uses it yet.
 * @param visible whether anything is shown at all
 */
public record BlueprintView(ViewMode mode, int layer, int phase, boolean visible) {
    /** Everything is visible. This is also what players without a blueprint item see. */
    public static final BlueprintView DEFAULT = new BlueprintView(ViewMode.ALL, 0, 0, true);

    /** Missing fields get their default value. */
    public static final Codec<BlueprintView> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ViewMode.CODEC.optionalFieldOf("mode", DEFAULT.mode).forGetter(BlueprintView::mode),
            Codec.INT.optionalFieldOf("layer", DEFAULT.layer).forGetter(BlueprintView::layer),
            Codec.INT.optionalFieldOf("phase", DEFAULT.phase).forGetter(BlueprintView::phase),
            Codec.BOOL.optionalFieldOf("visible", DEFAULT.visible).forGetter(BlueprintView::visible)
    ).apply(instance, BlueprintView::new));

    public static final StreamCodec<ByteBuf, BlueprintView> STREAM_CODEC = StreamCodec.composite(
            ViewMode.STREAM_CODEC, BlueprintView::mode,
            ByteBufCodecs.VAR_INT, BlueprintView::layer,
            ByteBufCodecs.VAR_INT, BlueprintView::phase,
            ByteBufCodecs.BOOL, BlueprintView::visible,
            BlueprintView::new);

    public BlueprintView {
        layer = Math.max(layer, 0);
        phase = Math.max(phase, 0);
    }

    public BlueprintView withMode(ViewMode mode) {
        return new BlueprintView(mode, layer, phase, visible);
    }

    public BlueprintView withLayer(int layer) {
        return new BlueprintView(mode, layer, phase, visible);
    }

    public BlueprintView withVisible(boolean visible) {
        return new BlueprintView(mode, layer, phase, visible);
    }

    /** Limits the layer and the phase to those that the blueprint has. */
    public BlueprintView clampTo(Blueprint blueprint) {
        return new BlueprintView(
                mode,
                Mth.clamp(layer, 0, blueprint.layerCount() - 1),
                Mth.clamp(phase, 0, blueprint.phases().size() - 1),
                visible);
    }
}
