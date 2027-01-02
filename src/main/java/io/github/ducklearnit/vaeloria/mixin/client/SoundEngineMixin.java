package io.github.ducklearnit.vaeloria.mixin.client;

import io.github.ducklearnit.vaeloria.platform.EventBus;
import io.github.ducklearnit.vaeloria.platform.client.PlaySoundEvent;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SoundEngine.class)
abstract class SoundEngineMixin {
    @Inject(method = "play", at = @At("HEAD"), cancellable = true)
    private void vaeloria$play(SoundInstance sound, CallbackInfo info) {
        if (EventBus.post(new PlaySoundEvent(sound)).getSound() == null) {
            info.cancel();
        }
    }
}
