package io.github.ducklearnit.vaeloria.platform.client;

import io.github.ducklearnit.vaeloria.platform.Event;
import net.minecraft.client.gui.components.toasts.Toast;

/** Sắp hiện một bảng thông báo góc màn hình. */
public class ToastAddEvent extends Event {
    private final Toast toast;

    public ToastAddEvent(Toast toast) {
        this.toast = toast;
    }

    public Toast getToast() {
        return toast;
    }
}
