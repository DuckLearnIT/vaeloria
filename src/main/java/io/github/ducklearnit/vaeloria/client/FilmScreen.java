package io.github.ducklearnit.vaeloria.client;

import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

/** Khung hình cutscene: hai dải đen, lời thoại, chữ bỏ qua. Là một màn hình nên mọi phím khác tự tắt, còn game không dừng. */
final class FilmScreen extends Screen {
    private static final int[] KEYS = {GLFW.GLFW_KEY_F, GLFW.GLFW_KEY_SPACE};
    /** Giữ bao lâu thì bỏ qua, tính bằng tick. */
    private static final int HOLD = 16;
    private static int held;
    private static int hint;
    private static boolean sent;
    private static String sentFor = "";

    FilmScreen() {
        super(Component.empty());
    }

    static boolean holding() {
        long window = Minecraft.getInstance().getWindow().getWindow();
        for (int key : KEYS) {
            if (GLFW.glfwGetKey(window, key) == GLFW.GLFW_PRESS) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected void init() {
        GLFW.glfwSetInputMode(minecraft.getWindow().getWindow(), GLFW.GLFW_CURSOR, GLFW.GLFW_CURSOR_HIDDEN);
        if (!sentFor.equals(String.valueOf(Film.id))) {
            sentFor = String.valueOf(Film.id);
            sent = false;
            hint = 90;
            held = holding() ? -1 : 0; // phím còn đè từ lúc nói chuyện thì chưa tính
        }
    }

    @Override
    public void removed() {
        GLFW.glfwSetInputMode(minecraft.getWindow().getWindow(), GLFW.GLFW_CURSOR, GLFW.GLFW_CURSOR_NORMAL);
    }

    @Override
    public void tick() {
        if (!Film.on()) {
            sentFor = "";
            onClose();
            return;
        }
        hint--;
        if (!holding()) {
            held = 0;
        } else if (held >= 0 && !sent) {
            hint = 40;
            if (++held >= HOLD) {
                sent = true;
                held = 0;
                VaeloriaNetwork.sendToServer(new VaeloriaNetwork.Request("film_skip", ""));
            }
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        if (!Film.filming()) {
            Film.veil(g, width, height, partial);
            return;
        }
        // Chữ của phim to nhỏ theo màn hình, không theo cỡ giao diện đang chọn, để hai dải đen lúc nào cũng vừa.
        com.mojang.blaze3d.platform.Window window = minecraft.getWindow();
        int pixel = Math.max(1, Math.round(window.getHeight() / 360f));
        float scale = pixel / (float) window.getGuiScale();
        g.pose().pushPose();
        g.pose().scale(scale, scale, 1);
        frame(g, (int) Math.ceil(window.getWidth() / (double) pixel), (int) Math.ceil(window.getHeight() / (double) pixel), partial);
        g.pose().popPose();
    }

    private void frame(GuiGraphics g, int width, int height, float partial) {
        int bar = Math.round(height * 0.115f);
        Stage.filmUnder(g, width, height, partial);
        g.fill(0, 0, width, bar, 0xFF000000);
        g.fill(0, height - bar, width, height, 0xFF000000);
        Film.veil(g, width, height, partial);
        g.pose().pushPose();
        g.pose().translate(0, 0, 500); // chữ nằm trên màn đen, để câu nói vắt qua chỗ chuyển cảnh vẫn đọc được
        Stage.filmText(g, font, width, height, bar, partial);
        String text = sent ? "Chờ mọi người cùng bỏ qua" + (Film.vote.isEmpty() ? "" : " " + Film.vote) : "Giữ F để bỏ qua";
        if (hint > 0 || held > 0 || sent && !Film.vote.isEmpty()) {
            int alpha = sent || held > 0 ? 255 : Mth.clamp(hint * 16, 5, 200), wide = font.width(text), x = width - wide - 12, y = 5 + (bar - 18) / 2;
            g.drawString(font, text, x, y, 0xD8CFBC | alpha << 24);
            if (held > 0) {
                g.fill(x, y + 11, x + wide, y + 12, 0x60FFFFFF);
                g.fill(x, y + 11, x + Math.round(wide * Math.min(1, (held + partial) / HOLD)), y + 12, Ui.GOLD);
            }
        }
        g.pose().popPose();
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (Film.dismiss()) {
            return true;
        }
        if (key == GLFW.GLFW_KEY_ESCAPE && !sent) { // Esc vẫn là tạm dừng như thường
            minecraft.setScreen(new PauseScreen(true));
            return true;
        }
        hint = Math.max(hint, 60);
        return true;
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        hint = Math.max(hint, 60);
        return true;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
