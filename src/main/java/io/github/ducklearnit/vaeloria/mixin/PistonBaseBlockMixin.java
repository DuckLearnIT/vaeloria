package io.github.ducklearnit.vaeloria.mixin;

import io.github.ducklearnit.vaeloria.platform.EventBus;
import io.github.ducklearnit.vaeloria.platform.PistonEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PistonBaseBlock.class)
abstract class PistonBaseBlockMixin {
    @Inject(method = "triggerEvent", at = @At("HEAD"), cancellable = true)
    private void vaeloria$push(BlockState state, Level level, BlockPos pos, int id, int param, CallbackInfoReturnable<Boolean> info) {
        if (EventBus.post(new PistonEvent(level, pos, state.getValue(DirectionalBlock.FACING))).isCanceled()) {
            info.setReturnValue(false);
        }
    }
}
