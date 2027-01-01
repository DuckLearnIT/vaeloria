package io.github.ducklearnit.vaeloria.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Nước nông tới mắt cá: đứng yên một chỗ, không chảy, lội qua thì bắn tung tóe. */
public final class ShallowWaterBlock extends Block {
    public ShallowWaterBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    public boolean skipRendering(BlockState state, BlockState next, Direction side) {
        return next.is(this) || super.skipRendering(state, next, side);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!level.isClientSide || !(entity instanceof LivingEntity) || entity.tickCount % 6 != 0) {
            return;
        }
        double speed = Math.hypot(entity.getX() - entity.xOld, entity.getZ() - entity.zOld);
        if (speed > 0.04) {
            for (int i = 0; i < 6; i++) {
                level.addParticle(ParticleTypes.SPLASH, entity.getX() + (level.random.nextDouble() - 0.5) * 0.6, pos.getY() + 0.35, entity.getZ() + (level.random.nextDouble() - 0.5) * 0.6, 0, 0.1, 0);
            }
            level.playLocalSound(entity.getX(), entity.getY(), entity.getZ(), SoundEvents.GENERIC_SWIM, entity.getSoundSource(), 0.12f, 1.2f + level.random.nextFloat() * 0.4f, false);
        }
    }
}
