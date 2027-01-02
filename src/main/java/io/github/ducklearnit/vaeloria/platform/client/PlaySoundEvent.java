package io.github.ducklearnit.vaeloria.platform.client;

import io.github.ducklearnit.vaeloria.platform.Event;
import net.minecraft.client.resources.sounds.SoundInstance;

/** Sắp phát một tiếng. Đặt null thì im. */
public class PlaySoundEvent extends Event {
    private SoundInstance sound;

    public PlaySoundEvent(SoundInstance sound) {
        this.sound = sound;
    }

    public SoundInstance getSound() {
        return sound;
    }

    public void setSound(SoundInstance sound) {
        this.sound = sound;
    }
}
