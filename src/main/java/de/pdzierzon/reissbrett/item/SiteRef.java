package de.pdzierzon.reissbrett.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import de.pdzierzon.reissbrett.block.DraftingTableBlockEntity;
import de.pdzierzon.reissbrett.blueprint.Blueprint;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * The drafting table that a blueprint item belongs to.
 *
 * @param table       where the table is, or was, because it can be broken in the meantime
 * @param blueprintId the blueprint that was selected when the item was taken. The site always follows the current
 *                    selection of the table, this only tells what the item is about while the table is out of reach.
 */
public record SiteRef(GlobalPos table, ResourceLocation blueprintId) {
    public static final Codec<SiteRef> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            GlobalPos.CODEC.fieldOf("table").forGetter(SiteRef::table),
            ResourceLocation.CODEC.fieldOf("blueprint").forGetter(SiteRef::blueprintId)
    ).apply(instance, SiteRef::new));

    public static final StreamCodec<ByteBuf, SiteRef> STREAM_CODEC = StreamCodec.composite(
            GlobalPos.STREAM_CODEC, SiteRef::table,
            ResourceLocation.STREAM_CODEC, SiteRef::blueprintId,
            SiteRef::new);

    /** The table, if it is in this level, loaded and still there. */
    public Optional<DraftingTableBlockEntity> findTable(Level level) {
        return level.dimension().equals(table.dimension())
                && level.isLoaded(table.pos())
                && level.getBlockEntity(table.pos()) instanceof DraftingTableBlockEntity found
                ? Optional.of(found)
                : Optional.empty();
    }

    /**
     * The blueprint that is currently built at this site, if the player is there. Only then the player can change the
     * view.
     *
     * @param blueprints the available blueprints, from the server or from the cache of the client
     */
    public Optional<Blueprint> blueprintAround(
            Player player, Function<ResourceLocation, Optional<Blueprint>> blueprints) {
        return findTable(player.level()).flatMap(found -> found.blueprintId()
                .flatMap(blueprints)
                .filter(blueprint -> found.computeSite(blueprint).isOnSite(player.position())));
    }
}
