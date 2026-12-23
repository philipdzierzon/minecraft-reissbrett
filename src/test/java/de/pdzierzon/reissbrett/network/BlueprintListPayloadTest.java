package de.pdzierzon.reissbrett.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.pdzierzon.reissbrett.Reissbrett;
import de.pdzierzon.reissbrett.blueprint.Blueprint;
import de.pdzierzon.reissbrett.blueprint.TestBlueprints;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.DecoderException;
import java.util.List;
import java.util.Set;
import net.minecraft.network.FriendlyByteBuf;
import org.junit.jupiter.api.Test;

class BlueprintListPayloadTest {
    private static BlueprintListPayload encodeAndDecode(BlueprintListPayload payload) {
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        BlueprintListPayload.STREAM_CODEC.encode(buffer, payload);
        BlueprintListPayload copy = BlueprintListPayload.STREAM_CODEC.decode(buffer);
        assertEquals(0, buffer.readableBytes());
        return copy;
    }

    @Test
    void roundTripKeepsExampleBlueprints() {
        Blueprint stoneCube = TestBlueprints.parseCleanly(TestBlueprints.stoneCubeJson());
        Blueprint logCabin = TestBlueprints.parseCleanly(TestBlueprints.docsJson("kleines_blockhaeuschen"));
        BlueprintListPayload payload = new BlueprintListPayload(
                List.of(stoneCube, logCabin), Set.of(stoneCube.id(), Reissbrett.id("lost")));

        BlueprintListPayload copy = encodeAndDecode(payload);

        assertEquals(payload, copy);
        assertEquals(329, copy.blueprints().get(1).blockCount());
    }

    @Test
    void roundTripKeepsUnknownBlockStates() {
        Blueprint blueprint =
                TestBlueprints.parseSuccessfully(TestBlueprints.row("\"missing_mod:block[a=b]\"")).blueprint();
        BlueprintListPayload payload = new BlueprintListPayload(List.of(blueprint), Set.of());

        BlueprintListPayload copy = encodeAndDecode(payload);

        assertEquals(payload, copy);
        assertTrue(copy.blueprints().get(0).palette().get(0).isUnknown());
    }

    @Test
    void roundTripKeepsEmptyList() {
        BlueprintListPayload payload = new BlueprintListPayload(List.of(), Set.of());

        assertEquals(payload, encodeAndDecode(payload));
    }

    @Test
    void rejectsInvalidContent() {
        for (String json : List.of("{", "{}")) {
            FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
            buffer.writeVarInt(1);
            buffer.writeResourceLocation(TestBlueprints.ID);
            buffer.writeByteArray(json.getBytes());

            assertThrows(DecoderException.class, () -> BlueprintListPayload.STREAM_CODEC.decode(buffer));
        }
    }
}
