package de.pdzierzon.reissbrett.site;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;

/** Which part of a blueprint is shown. */
public enum ViewMode implements StringRepresentable {
    /** The whole building. */
    ALL("all"),
    /** One layer, and mistakes in the layers below it. */
    LAYER("layer");

    public static final Codec<ViewMode> CODEC = StringRepresentable.fromEnum(ViewMode::values);
    public static final StreamCodec<ByteBuf, ViewMode> STREAM_CODEC = ByteBufCodecs.idMapper(
            ByIdMap.continuous(ViewMode::ordinal, values(), ByIdMap.OutOfBoundsStrategy.ZERO), ViewMode::ordinal);

    private final String name;

    ViewMode(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    /** The mode after this one, starting over after the last. */
    public ViewMode next() {
        return values()[(ordinal() + 1) % values().length];
    }
}
