package io.github.ducklearnit.vaeloria.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.ducklearnit.vaeloria.platform.EventBus;
import io.github.ducklearnit.vaeloria.platform.TickEvent;
import io.github.ducklearnit.vaeloria.platform.client.InputEvent;
import io.github.ducklearnit.vaeloria.platform.client.LeaveWorldEvent;
import io.github.ducklearnit.vaeloria.world.Continent;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Nhịp vẽ và hai nút chuột, đúng chỗ và đúng luật như bản Forge. */
@Mixin(Minecraft.class)
abstract class MinecraftMixin {
    @Shadow
    public LocalPlayer player;

    @Shadow
    public ClientLevel level;

    /** Cú đánh đang xử lý có vung tay hay không. */
    @Unique
    private boolean vaeloria$swing = true;

    @WrapOperation(method = "runTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;render(Lnet/minecraft/client/DeltaTracker;Z)V"))
    private void vaeloria$frame(GameRenderer renderer, DeltaTracker tracker, boolean tick, Operation<Void> render) {
        float partial = tracker.getGameTimeDeltaPartialTick(true);
        EventBus.post(new TickEvent.RenderTickEvent(TickEvent.Phase.START, partial));
        render.call(renderer, tracker, tick);
        EventBus.post(new TickEvent.RenderTickEvent(TickEvent.Phase.END, partial));
    }

    @Inject(method = "disconnect(Lnet/minecraft/client/gui/screens/Screen;Z)V", at = @At("HEAD"))
    private void vaeloria$leave(Screen next, boolean transfer, CallbackInfo info) {
        if (level != null) {
            EventBus.post(new LeaveWorldEvent());
            Continent.seen = false;
        }
    }

    @Inject(method = "startAttack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/HitResult;getType()Lnet/minecraft/world/phys/HitResult$Type;"), cancellable = true)
    private void vaeloria$attack(CallbackInfoReturnable<Boolean> info) {
        InputEvent.InteractionKeyMappingTriggered event = EventBus.post(new InputEvent.InteractionKeyMappingTriggered(true, InteractionHand.MAIN_HAND, true));
        vaeloria$swing = event.shouldSwingHand();
        if (event.isCanceled()) {
            if (vaeloria$swing) {
                player.swing(InteractionHand.MAIN_HAND);
            }
            info.setReturnValue(false);
        }
    }

    @Inject(method = "continueAttack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/BlockHitResult;getDirection()Lnet/minecraft/core/Direction;"), cancellable = true)
    private void vaeloria$mine(boolean down, CallbackInfo info, @Local BlockPos pos) {
        InputEvent.InteractionKeyMappingTriggered event = EventBus.post(new InputEvent.InteractionKeyMappingTriggered(true, InteractionHand.MAIN_HAND, true));
        vaeloria$swing = event.shouldSwingHand();
        if (event.isCanceled()) {
            if (vaeloria$swing) {
                player.swing(InteractionHand.MAIN_HAND);
            }
            info.cancel();
        }
    }

    @WrapOperation(method = {"startAttack", "continueAttack"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;swing(Lnet/minecraft/world/InteractionHand;)V"))
    private void vaeloria$swing(LocalPlayer who, InteractionHand hand, Operation<Void> swing) {
        if (vaeloria$swing) {
            swing.call(who, hand);
        }
    }

    @WrapOperation(method = "continueAttack", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/particle/ParticleEngine;crack(Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;)V"))
    private void vaeloria$crack(ParticleEngine engine, BlockPos pos, Direction side, Operation<Void> crack) {
        if (vaeloria$swing) {
            crack.call(engine, pos, side);
        }
    }

    @Inject(method = "startUseItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getItemInHand(Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/item/ItemStack;"), cancellable = true)
    private void vaeloria$use(CallbackInfo info, @Local InteractionHand hand) {
        InputEvent.InteractionKeyMappingTriggered event = EventBus.post(new InputEvent.InteractionKeyMappingTriggered(false, hand, true));
        if (event.isCanceled()) {
            if (event.shouldSwingHand()) {
                player.swing(hand);
            }
            info.cancel();
        }
    }
}
