package io.github.ducklearnit.vaeloria.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import io.github.ducklearnit.vaeloria.platform.AttackEntityEvent;
import io.github.ducklearnit.vaeloria.platform.CommonHooks;
import io.github.ducklearnit.vaeloria.platform.CriticalHitEvent;
import io.github.ducklearnit.vaeloria.platform.Event;
import io.github.ducklearnit.vaeloria.platform.EventBus;
import io.github.ducklearnit.vaeloria.platform.LivingAttackEvent;
import io.github.ducklearnit.vaeloria.platform.TickEvent;
import io.github.ducklearnit.vaeloria.rpg.PlayerRpg;
import io.github.ducklearnit.vaeloria.rpg.RpgData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
abstract class PlayerMixin implements PlayerRpg.Holder {
    @Unique
    private final RpgData vaeloria$data = new RpgData();

    @Override
    public RpgData vaeloria$data() {
        return vaeloria$data;
    }

    @Unique
    private Player vaeloria$self() {
        return (Player) (Object) this;
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void vaeloria$save(CompoundTag tag, CallbackInfo info) {
        PlayerRpg.save(vaeloria$self(), tag);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void vaeloria$load(CompoundTag tag, CallbackInfo info) {
        PlayerRpg.load(vaeloria$self(), tag);
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void vaeloria$tickStart(CallbackInfo info) {
        EventBus.post(new TickEvent.PlayerTickEvent(TickEvent.Phase.START, vaeloria$self()));
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void vaeloria$tickEnd(CallbackInfo info) {
        EventBus.post(new TickEvent.PlayerTickEvent(TickEvent.Phase.END, vaeloria$self()));
    }

    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void vaeloria$attacked(DamageSource source, float amount, CallbackInfoReturnable<Boolean> info) {
        if (EventBus.post(new LivingAttackEvent(vaeloria$self(), source, amount)).isCanceled()) {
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

    @Inject(method = "actuallyHurt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getCombatTracker()Lnet/minecraft/world/damagesource/CombatTracker;"), cancellable = true)
    private void vaeloria$damaged(DamageSource source, float amount, CallbackInfo info, @Local(argsOnly = true) LocalFloatRef value) {
        value.set(CommonHooks.damage(vaeloria$self(), source, value.get()));
        if (value.get() <= 0) {
            info.cancel();
        }
    }

    @Inject(method = "attack", at = @At("HEAD"), cancellable = true)
    private void vaeloria$attack(Entity target, CallbackInfo info) {
        if (EventBus.post(new AttackEntityEvent(vaeloria$self(), target)).isCanceled()) {
            info.cancel();
        }
    }

    /** Đang leo thang thì game gốc không tính chí mạng, nên mượn đúng điều kiện đó để tắt nó. */
    @ModifyExpressionValue(method = "attack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;onClimbable()Z"))
    private boolean vaeloria$noCrit(boolean climbing) {
        return climbing || EventBus.post(new CriticalHitEvent(vaeloria$self())).getResult() == Event.Result.DENY;
    }
}
