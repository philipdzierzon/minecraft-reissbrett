package de.pdzierzon.reissbrett.block;

import com.mojang.serialization.Codec;
import de.pdzierzon.reissbrett.blueprint.Blueprint;
import de.pdzierzon.reissbrett.site.Site;
import de.pdzierzon.reissbrett.site.SitePlacement;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Stores the selected blueprint of a drafting table and how its site differs from the default placement. */
public final class DraftingTableBlockEntity extends BlockEntity {
    private static final String BLUEPRINT_KEY = "blueprint";
    private static final String OFFSET_KEY = "offset";
    private static final String EXTRA_ROTATION_KEY = "extra_rotation";

    /** How far away a player can be to use the GUI of the table, in blocks. */
    private static final double REACH = 8;

    /** Set by the client, so that this class does not have to reference client classes. */
    private static ClientListener clientListener = new ClientListener() {
        @Override
        public void onLoaded(DraftingTableBlockEntity table) {
        }

        @Override
        public void onRemoved(DraftingTableBlockEntity table) {
        }
    };

    private Optional<ResourceLocation> blueprintId = Optional.empty();
    private Vec3i offset = Vec3i.ZERO;
    private Rotation extraRotation = Rotation.NONE;

    public DraftingTableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.DRAFTING_TABLE_ENTITY.get(), pos, state);
    }

    /** Only for the client: who wants to know which tables are loaded. */
    public static void setClientListener(ClientListener listener) {
        clientListener = listener;
    }

    /**
     * The table at a position, if there is one and the player is close enough to use it. Messages from clients must use
     * this, because their content can be anything.
     */
    public static Optional<DraftingTableBlockEntity> findInReach(Player player, BlockPos pos) {
        boolean inReach = player.distanceToSqr(Vec3.atCenterOf(pos)) <= REACH * REACH;
        return inReach && player.level().isLoaded(pos)
                && player.level().getBlockEntity(pos) instanceof DraftingTableBlockEntity table
                ? Optional.of(table)
                : Optional.empty();
    }

    /**
     * The selected blueprint. It may not exist, because blueprints can disappear when they are reloaded. The selection
     * is kept in that case, so that it works again when the blueprint comes back.
     */
    public Optional<ResourceLocation> blueprintId() {
        return blueprintId;
    }

    /** Selects a blueprint or, if empty, removes the selection. */
    public void setBlueprintId(Optional<ResourceLocation> blueprintId) {
        if (!this.blueprintId.equals(blueprintId)) {
            this.blueprintId = blueprintId;
            onChanged();
        }
    }

    /** Moves the site along the world axes, relative to its default placement. */
    public Vec3i offset() {
        return offset;
    }

    /** Rotates the building, relative to its default placement. */
    public Rotation extraRotation() {
        return extraRotation;
    }

    /**
     * The site of this table.
     *
     * @param blueprint the content of the selected blueprint, from the server or from the cache of the client
     */
    public Site computeSite(Blueprint blueprint) {
        return SitePlacement.compute(
                getBlockPos(), getBlockState().getValue(DraftingTableBlock.FACING), blueprint, offset, extraRotation);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && level.isClientSide) {
            clientListener.onLoaded(this);
        }
    }

    /** Also called when the chunk is unloaded. */
    @Override
    public void setRemoved() {
        super.setRemoved();
        if (level != null && level.isClientSide) {
            clientListener.onRemoved(this);
        }
    }

    private void onChanged() {
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        blueprintId.ifPresent(id -> tag.putString(BLUEPRINT_KEY, id.toString()));
        // Always written, because clients ignore an empty update and would keep a removed selection.
        tag.put(OFFSET_KEY, Vec3i.CODEC.encodeStart(NbtOps.INSTANCE, offset).getOrThrow());
        tag.putString(EXTRA_ROTATION_KEY, extraRotation.getSerializedName());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        blueprintId = read(tag, BLUEPRINT_KEY, ResourceLocation.CODEC);
        offset = read(tag, OFFSET_KEY, Vec3i.CODEC).orElse(Vec3i.ZERO);
        extraRotation = read(tag, EXTRA_ROTATION_KEY, Rotation.CODEC).orElse(Rotation.NONE);
    }

    /** Missing and invalid values are both empty. */
    private static <T> Optional<T> read(CompoundTag tag, String key, Codec<T> codec) {
        return Optional.ofNullable(tag.get(key)).flatMap(value -> codec.parse(NbtOps.INSTANCE, value).result());
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    /** Learns which tables exist in the level of the client. Not told when the client leaves a level. */
    public interface ClientListener {
        void onLoaded(DraftingTableBlockEntity table);

        void onRemoved(DraftingTableBlockEntity table);
    }
}
