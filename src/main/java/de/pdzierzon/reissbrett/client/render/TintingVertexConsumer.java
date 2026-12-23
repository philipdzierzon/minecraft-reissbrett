package de.pdzierzon.reissbrett.client.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.FastColor;
import net.neoforged.neoforge.client.model.pipeline.VertexConsumerWrapper;

/** Multiplies the color and opacity of all vertices with a fixed color. */
final class TintingVertexConsumer extends VertexConsumerWrapper {
    private final int tint;

    /** @param tint color as {@code 0xAARRGGBB} */
    TintingVertexConsumer(VertexConsumer parent, int tint) {
        super(parent);
        this.tint = tint;
    }

    @Override
    public VertexConsumer setColor(int red, int green, int blue, int alpha) {
        int color = FastColor.ARGB32.multiply(FastColor.ARGB32.color(alpha, red, green, blue), tint);
        super.setColor(
                FastColor.ARGB32.red(color),
                FastColor.ARGB32.green(color),
                FastColor.ARGB32.blue(color),
                FastColor.ARGB32.alpha(color));
        return this;
    }
}
