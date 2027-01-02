package io.github.ducklearnit.vaeloria.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalDoubleRef;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import io.github.ducklearnit.vaeloria.platform.CommonHooks;
import io.github.ducklearnit.vaeloria.platform.EventBus;
import io.github.ducklearnit.vaeloria.platform.ItemFinishEvent;
import io.github.ducklearnit.vaeloria.platform.LivingAttackEvent;
import io.github.ducklearnit.vaeloria.platform.LivingDeathEvent;
import io.github.ducklearnit.vaeloria.platform.LivingFallEvent;
import io.github.ducklearnit.vaeloria.platform.LivingKnockBackEvent;
import io.github.ducklearnit.vaeloria.platform.LivingVisibilityEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
abstract class LivingEntityMixin {
    @Unique
    private LivingEntity vaeloria$self() {
        return (LivingEntity) (Object) this;
    }

    /** Người chơi có chỗ gọi riêng ở PlayerMixin, trước khi game chỉnh sát thương theo độ khó. */
    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void vaeloria$attacked(DamageSource source, float amount, CallbackInfoReturnable<Boolean> info) {
        if (!(vaeloria$self() instanceof Player) && EventBus.post(new LivingAttackEvent(vaeloria$self(), source, amount)).isCanceled()) {
            info.setReturnValue(false);
        }
    }

    @Inject(method = "actuallyHurt", at = @At("HEAD"), cancellable = true)
    private void vaeloria$hurt(DamageSource source, float amount, CallbackInfo info, @Local(argsOnly = true) LocalFloatRef value) {
        if (!vaeloria$self().isInvulnerableTo(source)) {
            float now = CommonHooks.hurt(vaeloria$self(), source, amount);
            if (now <= 0) {
                info.cancel();
            }
            value.set(now);
        }
    }

    @Inject(method = "actuallyHurt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getCombatTracker()Lnet/minecraft/world/damagesource/CombatTracker;"), cancellable = true)
    private void vaeloria$damaged(DamageSource source, float amount, CallbackInfo info, @Local(argsOnly = true) LocalFloatRef value) {
        value.set(CommonHooks.damage(vaeloria$self(), source, value.get()));
        if (value.get() <= 0) {
            info.cancel();
        }
    }

    @Inject(method = "die", at = @At("HEAD"), cancellable = true)
    private void vaeloria$die(DamageSource source, CallbackInfo info) {
        if (EventBus.post(new LivingDeathEvent(vaeloria$self(), source)).isCanceled()) {
            info.cancel();
        }
    }

    @Inject(method = "knockback", at = @At("HEAD"), cancellable = true)
    private void vaeloria$knockback(double strength, double x, double z, CallbackInfo info, @Local(argsOnly = true, ordinal = 0) LocalDoubleRef value) {
        LivingKnockBackEvent event = EventBus.post(new LivingKnockBackEvent(vaeloria$self(), strength));
        if (event.isCanceled()) {
            info.cancel();
        }
        value.set(event.getStrength());
    }

    @Inject(method = "causeFallDamage", at = @At("HEAD"), cancellable = true)
    private void vaeloria$fall(float distance, float multiplier, DamageSource source, CallbackInfoReturnable<Boolean> info) {
        if (EventBus.post(new LivingFallEvent(vaeloria$self())).isCanceled()) {
            info.setReturnValue(false);
        }
    }

    @ModifyReturnValue(method = "getVisibilityPercent", at = @At("RETURN"))
    private double vaeloria$seen(double visibility, Entity looking) {
        return EventBus.post(new LivingVisibilityEvent(vaeloria$self(), looking, visibility)).getVisibility();
    }

    @WrapOperation(method = "completeUsingItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;finishUsingItem(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack vaeloria$finished(ItemStack stack, Level level, LivingEntity user, Operation<ItemStack> finish) {
        ItemStack before = stack.copy();
        ItemStack after = finish.call(stack, level, user);
        EventBus.post(new ItemFinishEvent(user, before));
        return after;
    }
}
