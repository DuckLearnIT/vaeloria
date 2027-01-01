package io.github.ducklearnit.vaeloria.block;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/** Vỉa tài nguyên: chuột phải để lấy, xám đi rồi hồi lại sau 2 ngày trong game. Không đào được. */
public final class VeinBlock extends Block {
    public static final BooleanProperty READY = BooleanProperty.create("ready");
    private static final int REGROW = 48000;
    private final Supplier<Item> yield;

    public VeinBlock(Properties properties, Supplier<Item> yield) {
        super(properties);
        this.yield = yield;
        registerDefaultState(stateDefinition.any().setValue(READY, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(READY);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!state.getValue(READY)) {
            return InteractionResult.PASS;
        }
        if (player instanceof ServerPlayer && level instanceof ServerLevel server) {
            ItemStack stack = new ItemStack(yield.get());
            if (!player.getInventory().add(stack)) {
                player.drop(stack, false);
            }
            level.setBlockAndUpdate(pos, state.setValue(READY, false));
            level.scheduleTick(pos, this, REGROW);
            level.playSound(null, pos, SoundEvents.DEEPSLATE_BREAK, SoundSource.BLOCKS, 1, 0.8f);
            level.playSound(null, pos, SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.BLOCKS, 0.6f, 1.2f);
            server.sendParticles(ParticleTypes.WAX_ON, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 10, 0.45, 0.4, 0.45, 0.1);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.setBlockAndUpdate(pos, state.setValue(READY, true));
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(READY) && random.nextInt(4) == 0) {
            level.addParticle(ParticleTypes.WAX_ON, pos.getX() - 0.1 + random.nextDouble() * 1.2, pos.getY() + random.nextDouble(), pos.getZ() - 0.1 + random.nextDouble() * 1.2, 0, 0.02, 0);
        }
    }
}
