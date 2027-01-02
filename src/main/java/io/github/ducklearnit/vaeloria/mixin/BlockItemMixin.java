package io.github.ducklearnit.vaeloria.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import io.github.ducklearnit.vaeloria.platform.BlockEvent;
import io.github.ducklearnit.vaeloria.platform.EventBus;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockItem.class)
abstract class BlockItemMixin {
    @Inject(method = "place", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/BlockItem;placeBlock(Lnet/minecraft/world/item/context/BlockPlaceContext;Lnet/minecraft/world/level/block/state/BlockState;)Z"), cancellable = true)
    private void vaeloria$place(BlockPlaceContext first, CallbackInfoReturnable<InteractionResult> info, @Local(ordinal = 1) BlockPlaceContext context, @Local BlockState state) {
        if (EventBus.post(new BlockEvent.EntityPlaceEvent(context.getLevel(), context.getClickedPos(), context.getPlayer(), state)).isCanceled()) {
            info.setReturnValue(InteractionResult.FAIL);
        }
    }
}
