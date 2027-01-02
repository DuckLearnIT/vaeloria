package io.github.ducklearnit.vaeloria.block;

import com.mojang.serialization.MapCodec;
import io.github.ducklearnit.vaeloria.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Trục của guồng nước hoặc cánh cối xay gió. Bánh lớn do máy khách vẽ và quay, khối này chỉ là cái trục. */
public final class WheelBlock extends BaseEntityBlock {
    /** Hướng mặt bánh quay ra. */
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty TURNING = BooleanProperty.create("turning");
    private static final VoxelShape SHAPE = box(4, 4, 4, 12, 12, 12);

    public final boolean water;

    public WheelBlock(Properties properties, boolean water) {
        super(properties);
        this.water = water;
        registerDefaultState(stateDefinition.any().setValue(FACING, net.minecraft.core.Direction.NORTH).setValue(TURNING, true));
    }

    @Override
    protected MapCodec<WheelBlock> codec() {
        return simpleCodec(look -> new WheelBlock(look, water));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, TURNING);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new Hub(pos, state);
    }

    public static final class Hub extends BlockEntity {
        /** Góc quay và tốc độ hiện tại, chỉ máy khách dùng. */
        public float angle;
        public float speed;
        public long lastNanos;

        public Hub(BlockPos pos, BlockState state) {
            super(ModBlocks.WHEEL.get(), pos, state);
        }
    }
}
