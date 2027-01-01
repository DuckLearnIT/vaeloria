package io.github.ducklearnit.vaeloria.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/** Mặt nước bị phép Băng làm đông: đi qua được một lúc, nứt dần rồi trở lại đúng khối nước cũ. Lịch tan nằm trong bản lưu của game nên thoát ra vào lại vẫn tan. */
public final class SpellIceBlock extends Block {
    public static final IntegerProperty AGE = BlockStateProperties.AGE_3;
    private static final int WHOLE = 340;
    private static final int CRACK = 40;

    public SpellIceBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(AGE, 0));
    }

    public static void put(ServerLevel level, BlockPos pos, Block ice) {
        level.setBlock(pos, ice.defaultBlockState(), 3);
        level.scheduleTick(pos, ice, WHOLE + level.random.nextInt(70));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int age = state.getValue(AGE);
        if (age < 3) {
            level.setBlock(pos, state.setValue(AGE, age + 1), 2);
            level.scheduleTick(pos, this, CRACK + random.nextInt(20));
            if (random.nextInt(4) == 0) {
                level.playSound(null, pos, SoundEvents.GLASS_HIT, SoundSource.BLOCKS, 0.5f, 0.7f);
            }
        } else {
            level.setBlock(pos, Blocks.WATER.defaultBlockState(), 3);
        }
    }

    /** Lỡ mất lịch tan thì hẹn lại. */
    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!level.getBlockTicks().hasScheduledTick(pos, this)) {
            level.scheduleTick(pos, this, CRACK);
        }
    }

    @Override
    public boolean skipRendering(BlockState state, BlockState next, Direction side) {
        return next.is(this) || super.skipRendering(state, next, side);
    }

    @Override
    public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }
}
