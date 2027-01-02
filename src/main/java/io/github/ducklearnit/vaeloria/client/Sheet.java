package io.github.ducklearnit.vaeloria.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import java.util.ArrayList;
import java.util.List;

/**
 * Màn hình có cỡ chữ riêng, không lệ thuộc mục Cỡ giao diện của game: chữ luôn to bằng một số nguyên lần điểm ảnh thật nên
 * không nhòe, và cửa sổ nào cũng có chừng 640x360 ô để bày. Lớp con vẽ bằng {@link #paint} với tọa độ {@link #w}, {@link #h}.
 */
abstract class Sheet extends Screen {
    /** Một vùng bấm được của khung hình vừa vẽ. */
    private record Spot(int x, int y, int w, int h, Runnable act) {}

    private final List<Spot> spots = new ArrayList<>();
    int w;
    int h;
    private float k = 1;

    Sheet(Component title) {
        super(title);
    }

    /** Một ô chữ của mod chiếm bao nhiêu ô của game. */
    static float scale() {
        Minecraft mc = Minecraft.getInstance();
        int wide = mc.getWindow().getWidth(), tall = mc.getWindow().getHeight();
        int px = (int) (Math.min(tall / 360f, wide / 640f) + 0.4f);
        px = Math.max(tall >= 440 && wide >= 760 ? 2 : 1, px);
        px += GuideConfig.text() - 1;
        px = Math.max(tall >= 440 ? 2 : 1, px);
        while (px > 1 && (tall / px < 225 || wide / px < 400)) {
            px--;
        }
        return (float) (px / mc.getWindow().getGuiScale());
    }

    /** Hệ số để chữ to hơn hay nhỏ hơn đúng một bậc điểm ảnh, nhờ vậy vẫn sắc nét. Chữ đã nhỏ sẵn thì không nhỏ thêm. */
    static float step(int by) {
        int px = Math.round(scale() * (float) Minecraft.getInstance().getWindow().getGuiScale());
        return Math.max(Math.min(px, 2), px + by) / (float) px;
    }

    /** Chữ lệch cỡ một bậc, trả về bề rộng. */
    int text(GuiGraphics g, String text, int x, int y, int by, int color) {
        float s = step(by);
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(s, s, 1);
        g.drawString(font, text, 0, 0, color);
        g.pose().popPose();
        return Math.round(font.width(text) * s);
    }

    @Override
    protected void init() {
        k = scale();
        w = (int) (width / k);
        h = (int) (height / k);
        fit();
    }

    /** Tính lại chỗ đặt khi cửa sổ hay cỡ chữ đổi. */
    void fit() {}

    abstract void paint(GuiGraphics g, int mouseX, int mouseY);

    @Override
    public final void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        if (Math.abs(k - scale()) > 1e-4) {
            init();
        }
        spots.clear();
        g.pose().pushPose();
        g.pose().scale(k, k, 1);
        paint(g, (int) (mouseX / k), (int) (mouseY / k));
        g.pose().popPose();
    }

    void clip(GuiGraphics g, int x0, int y0, int x1, int y1) {
        g.enableScissor((int) Math.floor(x0 * k), (int) Math.floor(y0 * k), (int) Math.ceil(x1 * k), (int) Math.ceil(y1 * k));
    }

    /** Thêm vùng bấm, trả về chuột có đang ở trong không. Vùng thêm sau nằm trên. */
    boolean spot(int x, int y, int wide, int tall, int mouseX, int mouseY, Runnable act) {
        spots.add(new Spot(x, y, wide, tall, act));
        return mouseX >= x && mouseX < x + wide && mouseY >= y && mouseY < y + tall;
    }

    /** Nút chữ, trả về bề rộng. {@code act} null là nút tắt. */
    int button(GuiGraphics g, String text, int x, int y, boolean on, int mouseX, int mouseY, Runnable act) {
        int wide = font.width(text) + 12;
        boolean over = act != null && spot(x, y, wide, 15, mouseX, mouseY, act);
        g.fill(x, y, x + wide, y + 15, on ? 0xFFB08440 : over ? Ui.GOLD : 0xFF5E4A2C);
        g.fillGradient(x + 1, y + 1, x + wide - 1, y + 14, on ? 0xFF6A5126 : over ? 0xFF4A3A1E : 0xFF2A2D36, on ? 0xFF513C1A : over ? 0xFF382B16 : 0xFF1F2129);
        g.drawString(font, text, x + 6, y + 4, act == null && !on ? 0xFF7A7464 : on || over ? 0xFFFFE9B8 : Ui.INK);
        return wide;
    }

    void click() {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 1.2f));
    }

    /** Bấm chuột vào chỗ không có vùng nào. */
    boolean press(double x, double y, int button) {
        return true;
    }

    boolean drag(double x, double y, double dx, double dy) {
        return true;
    }

    boolean release(double x, double y, int button) {
        return true;
    }

    boolean wheel(double x, double y, double amount) {
        return true;
    }

    @Override
    public final boolean mouseClicked(double x, double y, int button) {
        x /= k;
        y /= k;
        if (button == 0) {
            for (int i = spots.size() - 1; i >= 0; i--) {
                Spot s = spots.get(i);
                if (x >= s.x && x < s.x + s.w && y >= s.y && y < s.y + s.h) {
                    if (s.act != null) {
                        click();
                        s.act.run();
                    }
                    return true;
                }
            }
        }
        return press(x, y, button);
    }

    @Override
    public final boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        return drag(x / k, y / k, dx / k, dy / k);
    }

    @Override
    public final boolean mouseReleased(double x, double y, int button) {
        return release(x / k, y / k, button);
    }

    @Override
    public final boolean mouseScrolled(double x, double y, double sideways, double amount) {
        return wheel(x / k, y / k, amount);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
