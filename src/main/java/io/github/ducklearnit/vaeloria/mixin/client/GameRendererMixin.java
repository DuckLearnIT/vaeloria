package io.github.ducklearnit.vaeloria.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.ducklearnit.vaeloria.platform.EventBus;
import io.github.ducklearnit.vaeloria.platform.client.ViewportEvent;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Góc máy và tầm nhìn: cutscene, rung màn hình. */
@Mixin(GameRenderer.class)
abstract class GameRendererMixin {
    @Shadow
    @Final
    private Camera mainCamera;

    @Unique
    private float vaeloria$roll;

    @Inject(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setup(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/entity/Entity;ZZF)V", shift = At.Shift.AFTER))
    private void vaeloria$angles(DeltaTracker tracker, CallbackInfo info) {
        ViewportEvent.ComputeCameraAngles event = EventBus.post(new ViewportEvent.ComputeCameraAngles(tracker.getGameTimeDeltaPartialTick(true), mainCamera.getYRot(), mainCamera.getXRot(), 0));
        if (event.getYaw() != mainCamera.getYRot() || event.getPitch() != mainCamera.getXRot()) {
            mainCamera.setRotation(event.getYaw(), event.getPitch());
        }
        vaeloria$roll = event.getRoll();
    }

    @ModifyExpressionValue(method = "renderLevel", at = @At(value = "INVOKE", target = "Lorg/joml/Quaternionf;conjugate(Lorg/joml/Quaternionf;)Lorg/joml/Quaternionf;", remap = false))
    private Quaternionf vaeloria$tilt(Quaternionf view) {
        return vaeloria$roll == 0 ? view : new Quaternionf().rotationZ((float) Math.toRadians(vaeloria$roll)).mul(view);
    }

    @ModifyReturnValue(method = "getFov", at = @At("RETURN"))
    private double vaeloria$fov(double fov, Camera camera, float partial, boolean setting) {
        return EventBus.post(new ViewportEvent.ComputeFov(partial, fov)).getFOV();
    }
}
