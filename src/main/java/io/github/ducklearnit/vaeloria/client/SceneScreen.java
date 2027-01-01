package io.github.ducklearnit.vaeloria.client;

import io.github.ducklearnit.vaeloria.story.Scenes;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

/** Đoạn kể trên nền tối. Bấm để sang câu kế. */
final class SceneScreen extends Screen {
    private final List<String> lines;
    private int line;
    private long since = System.currentTimeMillis();

    SceneScreen(String id) {
        super(Component.empty());
        lines = Scenes.ALL.get(id).lines();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        float age = (System.currentTimeMillis() - since) / 1000f;
        g.fill(0, 0, width, height, line == 0 ? Mth.clamp((int) (age * 320), 0, 245) << 24 : 0xF5000000);
        List<FormattedCharSequence> text = font.split(Component.literal(lines.get(line)), Math.min(340, width - 60));
        int alpha = Mth.clamp((int) ((age - (line == 0 ? 0.7f : 0.1f)) * 300), 4, 255) << 24;
        for (int i = 0; i < text.size(); i++) {
            g.drawString(font, text.get(i), (width - font.width(text.get(i))) / 2, height / 2 - text.size() * 7 + i * 14, 0xF2E9D8 | alpha);
        }
        g.fill(width / 2 - 30, height / 2 + 44, width / 2 + 30, height / 2 + 45, 0x8C6A3A | alpha);
        if (age > 1.6f) {
            Ui.centered(g, font, line + 1 < lines.size() ? "bấm để đọc tiếp" : "bấm để trở lại", width / 2, height - 30, 0xFF6E6656);
        }
    }

    private void next() {
        if (System.currentTimeMillis() - since < 500) {
            return;
        }
        since = System.currentTimeMillis();
        if (++line >= lines.size()) {
            onClose();
        }
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        next();
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        next();
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
