package io.github.ducklearnit.vaeloria.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.ducklearnit.vaeloria.platform.BlockEvent;
import io.github.ducklearnit.vaeloria.platform.EventBus;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FarmBlock.class)
abstract class FarmBlockMixin {
    @WrapOperation(method = "fallOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/FarmBlock;turnToDirt(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V"))
    private void vaeloria$trample(Entity entity, BlockState state, Level level, BlockPos pos, Operation<Void> turn) {
        if (!EventBus.post(new BlockEvent.FarmlandTrampleEvent(level, pos)).isCanceled()) {
            turn.call(entity, state, level, pos);
        }
    }
}
