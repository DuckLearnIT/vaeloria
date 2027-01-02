package io.github.ducklearnit.vaeloria.mixin.client;

import io.github.ducklearnit.vaeloria.client.ClientHooks;
import io.github.ducklearnit.vaeloria.platform.EventBus;
import io.github.ducklearnit.vaeloria.platform.client.RenderGuiEvent;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
abstract class GuiMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void vaeloria$before(GuiGraphics g, DeltaTracker tracker, CallbackInfo info) {
        if (EventBus.post(new RenderGuiEvent.Pre(g, tracker.getGameTimeDeltaPartialTick(true))).isCanceled()) {
            info.cancel();
        }
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void vaeloria$after(GuiGraphics g, DeltaTracker tracker, CallbackInfo info) {
        ClientHooks.hud(g, tracker.getGameTimeDeltaPartialTick(true));
    }

    // Máu, giáp, đói, kinh nghiệm và máu ngựa của game gốc nhường chỗ cho thanh của mod. Bong bóng khí vẫn còn.

    @Inject(method = "renderHearts", at = @At("HEAD"), cancellable = true)
    private void vaeloria$hearts(CallbackInfo info) {
        info.cancel();
    }

    @Inject(method = "renderArmor", at = @At("HEAD"), cancellable = true)
    private static void vaeloria$armor(CallbackInfo info) {
        info.cancel();
    }

    @Inject(method = "renderFood", at = @At("HEAD"), cancellable = true)
    private void vaeloria$food(CallbackInfo info) {
        info.cancel();
    }

    @Inject(method = "renderVehicleHealth", at = @At("HEAD"), cancellable = true)
    private void vaeloria$vehicle(CallbackInfo info) {
        info.cancel();
    }

    @Inject(method = "renderJumpMeter", at = @At("HEAD"), cancellable = true)
    private void vaeloria$jump(CallbackInfo info) {
        info.cancel();
    }

    @Inject(method = "renderExperienceBar", at = @At("HEAD"), cancellable = true)
    private void vaeloria$experience(CallbackInfo info) {
        info.cancel();
    }

    @Inject(method = "renderExperienceLevel", at = @At("HEAD"), cancellable = true)
    private void vaeloria$level(CallbackInfo info) {
        info.cancel();
    }
}
