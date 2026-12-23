package de.pdzierzon.reissbrett.block;

import com.mojang.serialization.MapCodec;
import de.pdzierzon.reissbrett.blueprint.BlueprintManager;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The drafting table. Provides a blueprint, whose site is behind the table. */
public final class DraftingTableBlock extends BaseEntityBlock {
    /** Points to the player who places the table. The low edge of the board is on this side. */
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    private static final MapCodec<DraftingTableBlock> CODEC = simpleCodec(DraftingTableBlock::new);
    private static final Map<Direction, VoxelShape> SHAPES = createShapes();

    public DraftingTableBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<DraftingTableBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DraftingTableBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel serverLevel
                && level.getBlockEntity(pos) instanceof DraftingTableBlockEntity table) {
            player.displayClientMessage(describeSelection(serverLevel, table), false);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static Component describeSelection(ServerLevel level, DraftingTableBlockEntity table) {
        ResourceLocation id = table.blueprintId().orElse(null);
        if (id == null) {
            return Component.translatable("block.reissbrett.drafting_table.no_blueprint");
        }
        return BlueprintManager.get(level)
                .get(id)
                .map(blueprint -> Component.translatable(
                        "block.reissbrett.drafting_table.selected_blueprint", blueprint.name()))
                // The file may be gone since the selection.
                .orElseGet(() -> Component.translatable(
                        "block.reissbrett.drafting_table.missing_blueprint", id.toString()));
    }

    /** Four legs and the sloped board, approximated by steps that rise towards the back. */
    private static Map<Direction, VoxelShape> createShapes() {
        Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            shapes.put(facing, Shapes.or(
                    box(facing, 1, 0, 1, 3, 8, 3),
                    box(facing, 13, 0, 1, 15, 8, 3),
                    box(facing, 1, 0, 13, 3, 13, 15),
                    box(facing, 13, 0, 13, 15, 13, 15),
                    box(facing, 0, 6.5, 0, 16, 10, 4),
                    box(facing, 0, 8, 4, 16, 11.5, 8),
                    box(facing, 0, 10, 8, 16, 13, 12),
                    box(facing, 0, 11.5, 12, 16, 15, 16)));
        }
        return shapes;
    }

    /** A box of the model, which faces north, rotated to another direction. */
    private static VoxelShape box(
            Direction facing, double x1, double y1, double z1, double x2, double y2, double z2) {
        return switch (facing) {
            case EAST -> Block.box(16 - z2, y1, x1, 16 - z1, y2, x2);
            case SOUTH -> Block.box(16 - x2, y1, 16 - z2, 16 - x1, y2, 16 - z1);
            case WEST -> Block.box(z1, y1, 16 - x2, z2, y2, 16 - x1);
            default -> Block.box(x1, y1, z1, x2, y2, z2);
        };
    }
}
