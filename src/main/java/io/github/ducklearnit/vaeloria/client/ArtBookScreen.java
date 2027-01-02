package io.github.ducklearnit.vaeloria.client;

import io.github.ducklearnit.vaeloria.core.Art;
import io.github.ducklearnit.vaeloria.rpg.RpgData;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** Khung chung cho sổ chiêu của một nghề: năm trang vũ khí, và một trang riêng ở cuối do từng sổ tự vẽ. */
abstract class ArtBookScreen extends Screen {
    static final int ROW = 17;
    private final String[] styles;
    private final String[] tabs;
    int page;
    String picked;

    private record Zone(int x, int y, int w, int h, Runnable act) {}

    private final List<Zone> zones = new ArrayList<>();
    int left;
    int top;
    int wide;
    int tall;
    int scroll;

    ArtBookScreen(String title, String[] styles, String[] tabs, int page, String held) {
        super(Component.literal(title));
        this.styles = styles;
        this.tabs = tabs;
        for (int i = 0; i < styles.length; i++) {
            page = styles[i].equals(held) ? i : page;
        }
        turn(page);
    }

    abstract Set<String> usable(RpgData data, String style);

    /** Chưa biết chiêu này thì học ở đâu. */
    abstract String hint(RpgData data, Art art, int page);

    /** Trang cuối. */
    abstract void extra(GuiGraphics g, int mouseX, int mouseY);

    void turn(int to) {
        page = to;
        picked = to >= styles.length ? "" : Art.of(styles[to]).get(0).id();
    }

    @Override
    protected void init() {
        wide = Math.min(430, width - 20);
        tall = Math.min(240, height - 24);
        left = (width - wide) / 2;
        top = (height - tall) / 2;
    }

    void button(GuiGraphics g, String text, int x, int y, boolean on, int mouseX, int mouseY, Runnable act) {
        int w = font.width(text) + 10;
        boolean over = mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + 13;
        g.fill(x, y, x + w, y + 13, on ? 0x80E0B563 : over ? 0x50E0B563 : 0xA0262932);
        g.drawString(font, text, x + 5, y + 3, on || over ? Ui.INK : Ui.MUTED);
        zones.add(new Zone(x, y, w, 13, act));
    }

    void row(GuiGraphics g, String id, int y, int mouseX, int mouseY) {
        boolean over = mouseX >= left + 9 && mouseX < left + 171 && mouseY >= y && mouseY < y + ROW;
        if (over || id.equals(picked)) {
            g.fill(left + 9, y, left + 171, y + ROW - 1, over ? 0x50E0B563 : 0x30E0B563);
        }
        zones.add(new Zone(left + 9, y, 162, ROW, () -> picked = id));
    }

    int text(GuiGraphics g, String text, int x, int y, int w, int color) {
        for (FormattedCharSequence line : font.split(Component.literal(text), w)) {
            g.drawString(font, line, x, y, color);
            y += 10;
        }
        return y + 4;
    }

    /** Nền đã vẽ trong {@link #render}; để game vẽ nữa thì nó che mất bảng. */
    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {}

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderTransparentBackground(g);
        Ui.panel(g, left, top, wide, tall);
        zones.clear();
        g.drawString(font, "Nhiệm vụ", left + 12, top + 10, Ui.MUTED);
        g.drawString(font, "Văn bản đã tìm thấy", left + 84, top + 10, Ui.MUTED);
        g.drawString(font, title.getString(), left + 200, top + 10, Ui.GOLD);
        g.fill(left + 200, top + 21, left + 200 + font.width(title.getString()), top + 23, Ui.GOLD);
        g.fill(left + 8, top + 24, left + wide - 8, top + 25, Ui.BRONZE);
        int tx = left + 9;
        for (int i = 0; i < tabs.length; i++) {
            int to = i;
            button(g, tabs[i], tx, top + 29, i == page, mouseX, mouseY, () -> {
                turn(to);
                scroll = 0;
            });
            tx += font.width(tabs[i]) + 12;
        }
        g.fill(left + 176, top + 46, left + 177, top + tall - 8, 0x608C6A3A);
        if (page >= styles.length) {
            extra(g, mouseX, mouseY);
        } else {
            arts(g, mouseX, mouseY);
        }
        super.render(g, mouseX, mouseY, partial);
    }

    // ---- chiêu

    private void arts(GuiGraphics g, int mouseX, int mouseY) {
        RpgData data = ClientState.DATA;
        String style = styles[page];
        Set<String> usable = usable(data, style);
        List<Art> arts = new ArrayList<>(Art.of(style));
        arts.add(Art.ultimate(style));
        int y = top + 47;
        for (Art art : arts) {
            boolean known = data.arts.containsKey(art.id()) || usable.contains(art.id()) || art.ultimate();
            row(g, art.id(), y, mouseX, mouseY);
            g.drawString(font, art.name(), left + 14, y + 4, art.ultimate() ? Ui.GOLD : known ? Ui.INK : 0xFF7E7868);
            if (!art.ultimate() && data.arts.containsKey(art.id())) {
                for (int k = 0, rank = Art.rank(data.arts.get(art.id())); k < 4; k++) {
                    g.fill(left + 147 + k * 5, y + 6, left + 150 + k * 5, y + 10, k < rank ? Ui.GOLD : 0xFF3A3D46);
                }
            }
            y += ROW;
        }
        Art art = Art.ALL.get(picked);
        if (art == null || !art.style().equals(style)) {
            return;
        }
        int x = left + 184, w = wide - 194;
        y = top + 50;
        g.drawString(font, art.name(), x, y, art.ultimate() ? Ui.GOLD : Ui.INK);
        y = text(g, art.ultimate() ? "Bấm phím tuyệt kỹ khi đủ một nửa thanh Vân." : art.keys() + ".", x, y + 14, w, 0xFFFFE9B8);
        y = text(g, art.about(), x, y, w, Ui.INK);
        if (art.ultimate()) {
            return;
        }
        boolean known = data.arts.containsKey(art.id());
        if (known) {
            int uses = data.arts.get(art.id());
            g.drawString(font, Art.RANKS[Art.rank(uses)], x, y, Ui.GOLD);
            Ui.bar(g, x + 54, y + 2, 90, 4, Art.toward(uses), 0xFFE0B563, 0xFF8C6A3A);
        } else if (usable.contains(art.id())) {
            text(g, "Đồ mượn nên dùng được mọi chiêu.", x, y, w, Ui.MUTED);
        } else {
            text(g, hint(data, art, page), x, y, w, Ui.MUTED);
        }
    }

    @Override
    public boolean mouseScrolled(double x, double y, double sideways, double by) {
        scroll -= (int) Math.signum(by);
        return true;
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (y > top + 4 && y < top + 24 && x < left + 196) {
            minecraft.setScreen(new JournalScreen(x > left + 78));
            return true;
        }
        for (Zone zone : List.copyOf(zones)) {
            if (x >= zone.x && x < zone.x + zone.w && y >= zone.y && y < zone.y + zone.h) {
                zone.act.run();
                return true;
            }
        }
        return super.mouseClicked(x, y, button);
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (ClientSetup.JOURNAL.matches(key, scan) || minecraft.options.keyInventory.matches(key, scan)) {
            onClose();
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
