package de.pdzierzon.reissbrett.network;

import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import de.pdzierzon.reissbrett.Reissbrett;
import de.pdzierzon.reissbrett.blueprint.Blueprint;
import de.pdzierzon.reissbrett.blueprint.BlueprintParseResult;
import de.pdzierzon.reissbrett.blueprint.BlueprintParser;
import de.pdzierzon.reissbrett.blueprint.BlueprintWriter;
import io.netty.handler.codec.DecoderException;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: all blueprints with their content. Replaces what the client knew before.
 *
 * <p>The size of the message is not limited here, because NeoForge splits large packets.
 *
 * @param brokenFiles ids of the files that are not valid. A blueprint with such an id is an older version.
 */
public record BlueprintListPayload(List<Blueprint> blueprints, Set<ResourceLocation> brokenFiles)
        implements CustomPacketPayload {
    public static final Type<BlueprintListPayload> TYPE = new Type<>(Reissbrett.id("blueprint_list"));

    /** Uses the file format, which keeps everything, including block states that are unknown to this game. */
    private static final StreamCodec<FriendlyByteBuf, Blueprint> BLUEPRINT_CODEC =
            StreamCodec.of(BlueprintListPayload::writeBlueprint, BlueprintListPayload::readBlueprint);

    public static final StreamCodec<FriendlyByteBuf, BlueprintListPayload> STREAM_CODEC = StreamCodec.composite(
            BLUEPRINT_CODEC.apply(ByteBufCodecs.list()), BlueprintListPayload::blueprints,
            ResourceLocation.STREAM_CODEC.apply(ByteBufCodecs.collection(HashSet::new)),
            payload -> new HashSet<>(payload.brokenFiles()),
            BlueprintListPayload::new);

    public BlueprintListPayload {
        blueprints = List.copyOf(blueprints);
        brokenFiles = Set.copyOf(brokenFiles);
    }

    @Override
    public Type<BlueprintListPayload> type() {
        return TYPE;
    }

    private static void writeBlueprint(FriendlyByteBuf buffer, Blueprint blueprint) {
        buffer.writeResourceLocation(blueprint.id());
        // Not writeUtf, because it only allows short texts.
        buffer.writeByteArray(BlueprintWriter.write(blueprint).toString().getBytes(StandardCharsets.UTF_8));
    }

    private static Blueprint readBlueprint(FriendlyByteBuf buffer) {
        ResourceLocation id = buffer.readResourceLocation();
        String json = new String(buffer.readByteArray(), StandardCharsets.UTF_8);
        try {
            // The server has already logged the warnings.
            return switch (BlueprintParser.parse(id, JsonParser.parseString(json), BuiltInRegistries.BLOCK.asLookup())) {
                case BlueprintParseResult.Success success -> success.blueprint();
                case BlueprintParseResult.Failure failure -> throw new DecoderException(failure.error());
            };
        } catch (JsonParseException e) {
            throw new DecoderException("Invalid JSON for blueprint " + id, e);
        }
    }
}
