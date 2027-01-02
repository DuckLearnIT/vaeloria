package io.github.ducklearnit.vaeloria.platform.client;

import io.github.ducklearnit.vaeloria.platform.Event;
import net.minecraft.client.gui.screens.Screen;

/** Một màn hình vừa dựng xong các nút. */
public class ScreenInitEvent extends Event {
    private final Screen screen;

    public ScreenInitEvent(Screen screen) {
        this.screen = screen;
    }

    public Screen getScreen() {
        return screen;
    }
}
