package io.github.ducklearnit.vaeloria.mixin.client;

import com.mojang.blaze3d.systems.RenderSystem;
import io.github.ducklearnit.vaeloria.platform.EventBus;
import io.github.ducklearnit.vaeloria.platform.client.ViewportEvent;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FogRenderer.class)
abstract class FogRendererMixin {
    @Shadow
    private static float fogRed;

    @Shadow
    private static float fogGreen;

    @Shadow
    private static float fogBlue;

    @Inject(method = "setupColor", at = @At("TAIL"))
    private static void vaeloria$color(Camera camera, float partial, ClientLevel level, int distance, float darkness, CallbackInfo info) {
        ViewportEvent.ComputeFogColor event = EventBus.post(new ViewportEvent.ComputeFogColor(partial, fogRed, fogGreen, fogBlue));
        fogRed = event.getRed();
        fogGreen = event.getGreen();
        fogBlue = event.getBlue();
        RenderSystem.clearColor(fogRed, fogGreen, fogBlue, 0);
    }

    @Inject(method = "setupFog", at = @At("TAIL"))
    private static void vaeloria$fog(Camera camera, FogRenderer.FogMode mode, float far, boolean thick, float partial, CallbackInfo info) {
        ViewportEvent.RenderFog event = EventBus.post(new ViewportEvent.RenderFog(partial, camera.getFluidInCamera(), RenderSystem.getShaderFogStart(), RenderSystem.getShaderFogEnd(), RenderSystem.getShaderFogShape()));
        if (event.isCanceled()) { // hủy nghĩa là dùng số của mod
            RenderSystem.setShaderFogStart(event.getNearPlaneDistance());
            RenderSystem.setShaderFogEnd(event.getFarPlaneDistance());
            RenderSystem.setShaderFogShape(event.getFogShape());
        }
    }
}
