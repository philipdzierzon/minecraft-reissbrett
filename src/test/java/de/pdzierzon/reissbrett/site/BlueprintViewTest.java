package de.pdzierzon.reissbrett.site;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import de.pdzierzon.reissbrett.blueprint.Blueprint;
import de.pdzierzon.reissbrett.blueprint.TestBlueprints;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.network.VarInt;
import org.junit.jupiter.api.Test;

class BlueprintViewTest {
    private static final BlueprintView CUSTOM = new BlueprintView(ViewMode.LAYER, 5, 3, false);

    @Test
    void survivesSavingAndSending() {
        JsonElement saved = BlueprintView.CODEC.encodeStart(JsonOps.INSTANCE, CUSTOM).getOrThrow();
        assertEquals(CUSTOM, BlueprintView.CODEC.parse(JsonOps.INSTANCE, saved).getOrThrow());

        ByteBuf buffer = Unpooled.buffer();
        BlueprintView.STREAM_CODEC.encode(buffer, CUSTOM);
        assertEquals(CUSTOM, BlueprintView.STREAM_CODEC.decode(buffer));
    }

    @Test
    void missingFieldsHaveDefaultValues() {
        assertEquals(BlueprintView.DEFAULT, read("{}"));
        assertEquals(BlueprintView.DEFAULT.withLayer(2), read("{\"layer\": 2}"));
    }

    @Test
    void invalidValuesFromTheNetworkBecomeValid() {
        ByteBuf buffer = Unpooled.buffer();
        VarInt.write(buffer, 99);
        VarInt.write(buffer, -1);
        VarInt.write(buffer, Integer.MIN_VALUE);
        buffer.writeBoolean(true);

        assertEquals(BlueprintView.DEFAULT, BlueprintView.STREAM_CODEC.decode(buffer));
    }

    @Test
    void isLimitedToTheBlueprint() {
        Blueprint cube = TestBlueprints.parseCleanly(TestBlueprints.stoneCubeJson());

        assertEquals(new BlueprintView(ViewMode.LAYER, 2, 0, false), CUSTOM.clampTo(cube));
        assertEquals(CUSTOM.withLayer(1).clampTo(cube), new BlueprintView(ViewMode.LAYER, 1, 0, false));
    }

    @Test
    void modesRepeat() {
        assertEquals(ViewMode.LAYER, ViewMode.ALL.next());
        assertEquals(ViewMode.ALL, ViewMode.LAYER.next());
    }

    private static BlueprintView read(String json) {
        return BlueprintView.CODEC.parse(JsonOps.INSTANCE, TestBlueprints.json(json)).getOrThrow();
    }
}
