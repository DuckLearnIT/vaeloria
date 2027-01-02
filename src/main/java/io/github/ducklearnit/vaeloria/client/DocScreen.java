package io.github.ducklearnit.vaeloria.client;

import io.github.ducklearnit.vaeloria.story.Interacts;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

/** Tờ giấy, trang sổ hoặc mặt bia để đọc. Cuộn chuột hoặc bấm mũi tên để lật trang. */
final class DocScreen extends Screen {
    private final Interacts.Doc doc;
    private final Screen back;
    private final List<List<FormattedCharSequence>> leaves = new ArrayList<>();
    private int page;
    private int wide;
    private int tall;

    DocScreen(String id, Screen back) {
        super(Component.literal(Interacts.DOCS.get(id).title()));
        doc = Interacts.DOCS.get(id);
        this.back = back;
    }

    private boolean stone() {
        return "bia".equals(doc.kind());
    }

    @Override
    protected void init() {
        wide = Math.min(300, width - 40);
        tall = Math.min(224, height - 30);
        leaves.clear();
        int rows = (tall - 62) / 11;
        for (String text : doc.pages()) {
            List<FormattedCharSequence> lines = new ArrayList<>();
            for (String part : text.split("\n")) {
                lines.addAll(part.isBlank() ? List.of(FormattedCharSequence.EMPTY) : font.split(Component.literal(part), wide - 44));
            }
            for (int i = 0; i < lines.size(); i += rows) {
                leaves.add(lines.subList(i, Math.min(lines.size(), i + rows)));
            }
        }
        page = Mth.clamp(page, 0, leaves.size() - 1);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderTransparentBackground(g);
        int x = (width - wide) / 2, y = (height - tall) / 2;
        int ink = stone() ? 0xFFDAD8CE : 0xFF3B2A18, soft = stone() ? 0xFF9A9A90 : 0xFF8A6E4A;
        if (stone()) {
            g.fill(x - 2, y + 6, x + wide + 2, y + tall, 0xFF3A3D3C);
            g.fillGradient(x, y, x + wide, y + tall, 0xFF6C706C, 0xFF4A4F4C);
            java.util.Random random = new java.util.Random(doc.title().hashCode());
            for (int i = 0; i < 260; i++) { // rêu và vết sứt trên mặt đá
                int px = x + random.nextInt(wide), py = y + random.nextInt(tall), edge = Math.min(Math.min(px - x, x + wide - px), Math.min(py - y, y + tall - py));
                int c = edge < 16 && random.nextInt(3) > 0 ? 0xFF5B7040 + random.nextInt(3) * 0x050803 : 0x22000000;
                g.fill(px, py, Math.min(x + wide, px + 1 + random.nextInt(4)), Math.min(y + tall, py + 1 + random.nextInt(2)), c);
            }
        } else {
            g.fill(x + 3, y + 4, x + wide + 4, y + tall + 4, 0x70000000);
            g.fillGradient(x, y, x + wide, y + tall, 0xFFEBD9B0, 0xFFD6BC88);
            java.util.Random random = new java.util.Random(doc.title().hashCode());
            for (int i = 0; i < 120; i++) { // mép giấy sờn, vết ố
                boolean side = random.nextBoolean();
                int px = side ? random.nextBoolean() ? x + random.nextInt(4) : x + wide - 1 - random.nextInt(4) : x + random.nextInt(wide);
                int py = side ? y + random.nextInt(tall) : random.nextBoolean() ? y + random.nextInt(4) : y + tall - 1 - random.nextInt(4);
                g.fill(px, py, px + 2, py + 1, 0x60906A38);
            }
        }
        List<FormattedCharSequence> head = font.split(title, wide - 40);
        for (int i = 0; i < head.size(); i++) {
            g.drawString(font, head.get(i), x + wide / 2 - font.width(head.get(i)) / 2, y + 12 + i * 10, stone() ? 0xFFF0E6C8 : 0xFF6E2A1A, stone());
        }
        int top = y + 18 + head.size() * 10;
        g.fill(x + 40, top - 3, x + wide - 40, top - 2, soft);
        List<FormattedCharSequence> lines = leaves.get(page);
        for (int i = 0; i < lines.size(); i++) {
            int lx = stone() ? x + wide / 2 - font.width(lines.get(i)) / 2 : x + 22;
            g.drawString(font, lines.get(i), lx, top + 5 + i * 11, ink, stone());
        }
        String foot = doc.place() == null ? "" : doc.place();
        g.drawString(font, font.plainSubstrByWidth(foot, wide - 80), x + 14, y + tall - 14, soft, false);
        if (leaves.size() > 1) {
            String count = (page > 0 ? "◀ " : "") + (page + 1) + "/" + leaves.size() + (page + 1 < leaves.size() ? " ▶" : "");
            g.drawString(font, count, x + wide - 14 - font.width(count), y + tall - 14, ink, false);
        }
    }

    private void turn(int step) {
        int next = Mth.clamp(page + step, 0, leaves.size() - 1);
        if (next != page) {
            page = next;
            minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.BOOK_PAGE_TURN, 1));
        }
    }

    @Override
    public boolean mouseScrolled(double x, double y, double sideways, double amount) {
        turn(amount < 0 ? 1 : -1);
        return true;
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (x < width / 2.0 - 40 && page > 0) {
            turn(-1);
        } else if (page + 1 < leaves.size()) {
            turn(1);
        } else {
            onClose();
        }
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (key == 262 || key == 32) {
            turn(1);
            return true;
        }
        if (key == 263) {
            turn(-1);
            return true;
        }
        if (minecraft.options.keyInventory.matches(key, scan)) {
            onClose();
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(back);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
