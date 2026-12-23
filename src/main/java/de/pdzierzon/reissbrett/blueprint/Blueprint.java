package de.pdzierzon.reissbrett.blueprint;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** An immutable, unrotated building plan. The format is described in {@code docs/bauplan-format.md}. */
public final class Blueprint {
    /** Largest allowed size in each direction. */
    public static final int MAX_SIZE = 64;

    private final ResourceLocation id;
    private final Component name;
    private final Optional<Component> description;
    private final Optional<String> author;
    private final Vec3i size;
    private final Direction front;
    private final int groundLevel;
    private final List<PaletteEntry> palette;
    private final List<LayerInfo> layerInfos;
    private final List<Phase> phases;

    private final List<BlueprintBlock> blocks;
    private final List<List<BlueprintBlock>> blocksByLayer;
    /** For each position the index into {@link #blocks} plus one, or 0 if the position is empty. */
    private final int[] blockIndices;

    /**
     * @throws IllegalArgumentException if a block is outside of the size, shares its position with another block, or has
     *                                  a palette or phase index that does not fit
     */
    public Blueprint(
            ResourceLocation id,
            Component name,
            Optional<Component> description,
            Optional<String> author,
            Vec3i size,
            Direction front,
            int groundLevel,
            List<PaletteEntry> palette,
            List<LayerInfo> layerInfos,
            List<Phase> phases) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.author = author;
        // Copied because a Vec3i can be a mutable BlockPos.
        this.size = new Vec3i(size.getX(), size.getY(), size.getZ());
        this.front = front;
        this.groundLevel = groundLevel;
        this.palette = List.copyOf(palette);
        this.layerInfos = List.copyOf(layerInfos);
        this.phases = List.copyOf(phases);

        blockIndices = new int[size.getX() * size.getY() * size.getZ()];
        List<BlueprintBlock> allBlocks = new ArrayList<>();
        List<List<BlueprintBlock>> layers = new ArrayList<>();
        for (int y = 0; y < size.getY(); y++) {
            layers.add(new ArrayList<>());
        }
        for (int phaseIndex = 0; phaseIndex < this.phases.size(); phaseIndex++) {
            for (BlueprintBlock block : this.phases.get(phaseIndex).blocks()) {
                if (block.phaseIndex() != phaseIndex
                        || block.paletteIndex() < 0
                        || block.paletteIndex() >= this.palette.size()
                        || !contains(block.pos())
                        || blockIndices[cell(block.pos())] != 0) {
                    throw new IllegalArgumentException("Invalid block in blueprint " + id + ": " + block);
                }
                allBlocks.add(block);
                blockIndices[cell(block.pos())] = allBlocks.size();
                layers.get(block.pos().getY()).add(block);
            }
        }
        blocks = List.copyOf(allBlocks);
        blocksByLayer = layers.stream().map(List::copyOf).toList();
    }

    public ResourceLocation id() {
        return id;
    }

    public Component name() {
        return name;
    }

    public Optional<Component> description() {
        return description;
    }

    public Optional<String> author() {
        return author;
    }

    public Vec3i size() {
        return size;
    }

    /** The side of the building that faces the drafting table. */
    public Direction front() {
        return front;
    }

    /** Index of the layer at the height of the drafting table. */
    public int groundLevel() {
        return groundLevel;
    }

    public List<PaletteEntry> palette() {
        return palette;
    }

    /** The layers that have a name or description, in the order of the file. */
    public List<LayerInfo> layerInfos() {
        return layerInfos;
    }

    /** The phases in building order. */
    public List<Phase> phases() {
        return phases;
    }

    /** All blocks, ordered by phase. */
    public List<BlueprintBlock> blocks() {
        return blocks;
    }

    public int blockCount() {
        return blocks.size();
    }

    /** Number of layers, including empty ones. Equals the height. */
    public int layerCount() {
        return size.getY();
    }

    /** The block at a position in blueprint coordinates. Empty for empty cells and for positions outside. */
    public Optional<BlueprintBlock> blockAt(BlockPos pos) {
        if (!contains(pos)) {
            return Optional.empty();
        }
        int index = blockIndices[cell(pos)];
        return index == 0 ? Optional.empty() : Optional.of(blocks.get(index - 1));
    }

    /** @throws IndexOutOfBoundsException if there is no such layer */
    public List<BlueprintBlock> blocksInLayer(int y) {
        return blocksByLayer.get(y);
    }

    /** @throws IndexOutOfBoundsException if there is no such phase */
    public List<BlueprintBlock> blocksInPhase(int phaseIndex) {
        return phases.get(phaseIndex).blocks();
    }

    /** The palette entry of a block of this blueprint. */
    public PaletteEntry paletteEntry(BlueprintBlock block) {
        return palette.get(block.paletteIndex());
    }

    private boolean contains(BlockPos pos) {
        return pos.getX() >= 0 && pos.getX() < size.getX()
                && pos.getY() >= 0 && pos.getY() < size.getY()
                && pos.getZ() >= 0 && pos.getZ() < size.getZ();
    }

    private int cell(BlockPos pos) {
        return (pos.getY() * size.getZ() + pos.getZ()) * size.getX() + pos.getX();
    }

    @Override
    public boolean equals(Object other) {
        return this == other
                || other instanceof Blueprint that
                && id.equals(that.id)
                && name.equals(that.name)
                && description.equals(that.description)
                && author.equals(that.author)
                && size.equals(that.size)
                && front == that.front
                && groundLevel == that.groundLevel
                && palette.equals(that.palette)
                && layerInfos.equals(that.layerInfos)
                && phases.equals(that.phases);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, description, author, size, front, groundLevel, palette, layerInfos, phases);
    }

    @Override
    public String toString() {
        return "Blueprint[" + id + ", " + blocks.size() + " blocks]";
    }
}
