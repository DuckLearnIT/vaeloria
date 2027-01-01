package io.github.ducklearnit.vaeloria.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Bàn dài: các ô liền nhau chung mặt bàn, chỉ góc ngoài có chân. Hướng nối do bản dựng ghi sẵn. */
public final class TableBlock extends Block {
    private static final VoxelShape TOP = box(0, 11, 0, 16, 16, 16);

    public TableBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(PipeBlock.NORTH, false).setValue(PipeBlock.EAST, false)
                .setValue(PipeBlock.SOUTH, false).setValue(PipeBlock.WEST, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PipeBlock.NORTH, PipeBlock.EAST, PipeBlock.SOUTH, PipeBlock.WEST);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        BlockState turned = state;
        for (var side : net.minecraft.core.Direction.Plane.HORIZONTAL) {
            turned = turned.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(rotation.rotate(side)), state.getValue(PipeBlock.PROPERTY_BY_DIRECTION.get(side)));
        }
        return turned;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return TOP;
    }
}
