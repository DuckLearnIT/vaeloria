package io.github.ducklearnit.vaeloria.mixin.client;

import io.github.ducklearnit.vaeloria.platform.EventBus;
import io.github.ducklearnit.vaeloria.platform.client.InputEvent;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
abstract class MouseHandlerMixin {
    @Shadow
    private double accumulatedScrollY;

    /** Chỗ đầu tiên chỉ chạy khi đang chơi, không mở màn hình nào. */
    @Inject(method = "onScroll", at = @At(value = "FIELD", target = "Lnet/minecraft/client/MouseHandler;accumulatedScrollX:D", ordinal = 0), cancellable = true)
    private void vaeloria$scroll(long window, double x, double y, CallbackInfo info) {
        if (EventBus.post(new InputEvent.MouseScrollingEvent(y)).isCanceled()) {
            accumulatedScrollY = 0;
            info.cancel();
        }
    }
}
