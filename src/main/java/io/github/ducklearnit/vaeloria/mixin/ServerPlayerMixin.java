package io.github.ducklearnit.vaeloria.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import io.github.ducklearnit.vaeloria.platform.EventBus;
import io.github.ducklearnit.vaeloria.platform.ItemTossEvent;
import io.github.ducklearnit.vaeloria.platform.LivingDeathEvent;
import io.github.ducklearnit.vaeloria.platform.PlayerEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
abstract class ServerPlayerMixin {
    @Unique
    private ServerPlayer vaeloria$self() {
        return (ServerPlayer) (Object) this;
    }

    /** ServerPlayer không gọi lại die của lớp cha. */
    @Inject(method = "die", at = @At("HEAD"), cancellable = true)
    private void vaeloria$die(DamageSource source, CallbackInfo info) {
        if (EventBus.post(new LivingDeathEvent(vaeloria$self(), source)).isCanceled()) {
            info.cancel();
        }
    }

    @Inject(method = "restoreFrom", at = @At("TAIL"))
    private void vaeloria$clone(ServerPlayer old, boolean alive, CallbackInfo info) {
        EventBus.post(new PlayerEvent.Clone(vaeloria$self(), old));
    }

    /** {@code thrown} chỉ đúng khi người chơi tự vứt; rơi đồ lúc chết thì không. */
    @Inject(method = "drop(Lnet/minecraft/world/item/ItemStack;ZZ)Lnet/minecraft/world/entity/item/ItemEntity;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"), cancellable = true)
    private void vaeloria$toss(ItemStack stack, boolean scatter, boolean thrown, CallbackInfoReturnable<ItemEntity> info, @Local ItemEntity item) {
        if (thrown && EventBus.post(new ItemTossEvent(item, vaeloria$self())).isCanceled()) {
            info.setReturnValue(null);
        }
    }
}
