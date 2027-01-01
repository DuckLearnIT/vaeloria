package io.github.ducklearnit.vaeloria.block;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Một món nội thất có hướng. Hình dạng và độ sáng lấy từ furniture.json. */
public final class FurnitureBlock extends Block {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    /** {@code kind}: solid chắn đường, soft đi xuyên được, seat ngồi được, table là bàn nối nhau. */
    public record Spec(String kind, int light, List<Double> shape) {}

    private final Spec spec;
    private final Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);

    public FurnitureBlock(Properties properties, Spec spec) {
        super(properties);
        this.spec = spec;
        List<Double> s = spec.shape;
        double x0 = s.get(0), y0 = s.get(1), z0 = s.get(2), x1 = s.get(3), y1 = s.get(4), z1 = s.get(5);
        shapes.put(Direction.NORTH, box(x0, y0, z0, x1, y1, z1));
        shapes.put(Direction.EAST, box(16 - z1, y0, x0, 16 - z0, y1, x1));
        shapes.put(Direction.SOUTH, box(16 - x1, y0, 16 - z1, 16 - x0, y1, 16 - z0));
        shapes.put(Direction.WEST, box(z0, y0, 16 - x1, z1, y1, 16 - x0));
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    /** Món này ngồi lên được. */
    public boolean seat() {
        return spec.kind.equals("seat");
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
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapes.get(state.getValue(FACING));
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return spec.kind.equals("soft") ? Shapes.empty() : getShape(state, level, pos, context);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!spec.kind.equals("seat") || player.isPassenger() || player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            SeatEntity.sit(player, pos, spec.shape.get(4) / 16, state.getValue(FACING).toYRot());
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public boolean isPathfindable(BlockState state, BlockGetter level, BlockPos pos, PathComputationType type) {
        return false;
    }
}
