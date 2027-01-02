package io.github.ducklearnit.vaeloria.client;

import io.github.ducklearnit.vaeloria.platform.SubscribeEvent;
import io.github.ducklearnit.vaeloria.platform.client.ScreenInitEvent;
import io.github.ducklearnit.vaeloria.platform.client.ToastAddEvent;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.toasts.RecipeToast;
import net.minecraft.client.gui.screens.BackupConfirmScreen;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;

/** Bản đồ riêng làm game hiện bảng "thế giới thử nghiệm" mỗi lần tạo hoặc mở. Mod tự bấm tiếp tục giúp. */
final class SkipWarning {
    private SkipWarning() {}

    @SubscribeEvent
    public static void onInit(ScreenInitEvent event) {
        Screen screen = event.getScreen();
        String title = screen.getTitle().getString();
        boolean opening = title.equals(I18n.get("selectWorld.backupQuestion.experimental"));
        if (screen instanceof ConfirmScreen && (opening || title.equals(I18n.get("selectWorld.warning.experimental.title")))) {
            press(event, 0);
        } else if (screen instanceof BackupConfirmScreen && opening) {
            press(event, 1);
        }
    }

    /** Bảng "mở khóa công thức" của game gốc chỉ gây rối vì đồ của mod rèn ở lò. */
    @SubscribeEvent
    public static void onToast(ToastAddEvent event) {
        if (event.getToast() instanceof RecipeToast) {
            event.setCanceled(true);
        }
    }

    private static void press(ScreenInitEvent event, int index) {
        Screens.getButtons(event.getScreen()).stream().filter(Button.class::isInstance).map(Button.class::cast).skip(index).findFirst()
                .ifPresent(button -> net.minecraft.client.Minecraft.getInstance().tell(button::onPress));
    }
}
