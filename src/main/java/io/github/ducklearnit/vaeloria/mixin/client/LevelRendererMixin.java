package io.github.ducklearnit.vaeloria.mixin.client;

import io.github.ducklearnit.vaeloria.platform.EventBus;
import io.github.ducklearnit.vaeloria.platform.client.RenderLevelStageEvent;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
abstract class LevelRendererMixin {
    @Inject(method = "renderLevel", at = @At(value = "INVOKE_STRING", target = "Lnet/minecraft/util/profiling/ProfilerFiller;popPush(Ljava/lang/String;)V", args = "ldc=blockentities"))
    private void vaeloria$entities(DeltaTracker tracker, boolean outline, Camera camera, GameRenderer renderer, LightTexture light, Matrix4f view, Matrix4f projection, CallbackInfo info) {
        EventBus.post(new RenderLevelStageEvent(RenderLevelStageEvent.Stage.AFTER_ENTITIES, view, projection, camera, tracker.getGameTimeDeltaPartialTick(false)));
    }

    /** Có hai chỗ vẽ hạt, tùy chất lượng hình; mỗi khung chỉ chạy một. */
    @Inject(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/particle/ParticleEngine;render(Lnet/minecraft/client/renderer/LightTexture;Lnet/minecraft/client/Camera;F)V", shift = At.Shift.AFTER))
    private void vaeloria$particles(DeltaTracker tracker, boolean outline, Camera camera, GameRenderer renderer, LightTexture light, Matrix4f view, Matrix4f projection, CallbackInfo info) {
        EventBus.post(new RenderLevelStageEvent(RenderLevelStageEvent.Stage.AFTER_PARTICLES, view, projection, camera, tracker.getGameTimeDeltaPartialTick(false)));
    }
}
