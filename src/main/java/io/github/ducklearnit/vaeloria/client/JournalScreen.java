package io.github.ducklearnit.vaeloria.client;

import io.github.ducklearnit.vaeloria.magic.Magic;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import io.github.ducklearnit.vaeloria.rpg.RpgData;
import io.github.ducklearnit.vaeloria.story.Interacts;
import io.github.ducklearnit.vaeloria.story.Quests;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

/** Sổ tay: việc đang làm, việc đã xong và những văn bản đã tìm thấy. */
final class JournalScreen extends Screen {
    private static final int ROW = 16;
    private static boolean papers;
    private int left;
    private int top;
    private int wide;
    private int tall;
    private int scroll;
    private String picked = "";

    JournalScreen(boolean papers) {
        this();
        JournalScreen.papers = papers;
    }

    JournalScreen() {
        super(Component.translatable("key.vaeloria.journal"));
    }

    @Override
    protected void init() {
        wide = Math.min(430, width - 20);
        tall = Math.min(240, height - 24);
        left = (width - wide) / 2;
        top = (height - tall) / 2;
        if (picked.isEmpty()) {
            picked = ClientState.DATA.tracked;
        }
    }

    private static boolean mage() {
        return Magic.mage(ClientState.DATA);
    }

    private List<String> rows() {
        RpgData data = ClientState.DATA;
        List<String> rows = new ArrayList<>();
        if (papers) {
            Interacts.DOCS.keySet().stream().filter(id -> data.flags.contains("doc:" + id)).forEach(rows::add);
            return rows;
        }
        data.quests.keySet().stream().filter(id -> Quests.ALL.containsKey(id) && data.active(id)).forEach(rows::add);
        List<String> done = new ArrayList<>(Quests.ALL.keySet().stream().filter(data::done).toList());
        java.util.Collections.reverse(done);
        rows.addAll(done);
        return rows;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderBackground(g);
        Ui.panel(g, left, top, wide, tall);
        tab(g, "Nhiệm vụ", left + 12, !papers);
        tab(g, "Văn bản đã tìm thấy", left + 84, papers);
        if (mage()) {
            tab(g, "Sổ phép", left + 200, false);
        }
        if (fencer()) {
            tab(g, "Sổ kiếm", left + (mage() ? 252 : 200), false);
        }
        if (HunterBookScreen.open()) {
            tab(g, "Sổ thợ săn", hunter(), false);
        }
        if (ShieldBookScreen.open()) {
            tab(g, "Sổ khiên", shield(), false);
        }
        g.fill(left + 8, top + 24, left + wide - 8, top + 25, Ui.BRONZE);
        List<String> rows = rows();
        int list = papers ? wide - 20 : 158, visible = (tall - 36) / ROW;
        scroll = Mth.clamp(scroll, 0, Math.max(0, rows.size() - visible));
        for (int i = 0; i < visible && i + scroll < rows.size(); i++) {
            String id = rows.get(i + scroll);
            int y = top + 30 + i * ROW;
            boolean hover = mouseX >= left + 8 && mouseX < left + 8 + list && mouseY >= y && mouseY < y + ROW;
            if (hover || !papers && id.equals(picked)) {
                g.fill(left + 8, y, left + 8 + list, y + ROW - 1, hover ? 0x50E0B563 : 0x30E0B563);
            }
            if (papers) {
                Interacts.Doc doc = Interacts.DOCS.get(id);
                g.drawString(font, doc.title(), left + 14, y + 4, Ui.INK);
                if (doc.place() != null) {
                    g.drawString(font, doc.place(), left + wide - 16 - font.width(doc.place()), y + 4, Ui.MUTED);
                }
            } else {
                boolean done = ClientState.DATA.done(id), main = Quests.ALL.get(id).main();
                g.fill(left + 12, y + 5, left + 16, y + 9, done ? 0xFF5A5850 : main ? Ui.GOLD : Ui.TEAL);
                g.drawString(font, font.plainSubstrByWidth(Quests.ALL.get(id).name(), list - 22), left + 21, y + 4, done ? 0xFF8A8474 : Ui.INK);
            }
        }
        if (rows.isEmpty()) {
            Ui.centered(g, font, papers ? "Chưa tìm thấy tờ giấy nào. Hãy để ý bia đá, sổ sách và đồ vật ven đường." : "Chưa nhận việc nào.", left + wide / 2, top + tall / 2, Ui.MUTED);
        }
        Quests.Quest quest = papers ? null : Quests.ALL.get(picked);
        if (quest != null && ClientState.DATA.quests.containsKey(picked)) {
            int x = left + 178, y = top + 32, w = wide - 192;
            g.fill(left + 170, top + 30, left + 171, top + tall - 8, 0x608C6A3A);
            for (FormattedCharSequence line : font.split(Component.literal(quest.name()), w)) {
                g.drawString(font, line, x, y, quest.main() ? Ui.GOLD : Ui.TEAL);
                y += 11;
            }
            y += 3;
            for (FormattedCharSequence line : font.split(Component.literal(quest.about()), w)) {
                g.drawString(font, line, x, y, Ui.MUTED);
                y += 10;
            }
            y += 6;
            int stage = ClientState.DATA.quests.get(picked);
            for (int i = 0; i < quest.stages().size() && i <= stage; i++) {
                boolean now = i == stage;
                for (FormattedCharSequence line : font.split(Component.literal((now ? "• " : "✔ ") + quest.stages().get(i).text()), w)) {
                    if (y < top + tall - 24) {
                        g.drawString(font, line, x, y, now ? Ui.INK : 0xFF7E7868);
                        y += 10;
                    }
                }
            }
            if (ClientState.DATA.active(picked)) {
                boolean tracked = picked.equals(ClientState.DATA.tracked);
                String text = tracked ? "Đang theo dõi" : "Bấm để theo dõi";
                g.drawString(font, text, x, top + tall - 16, tracked ? Ui.TEAL : Ui.GOLD);
            }
        }
    }

    private int hunter() {
        return left + 200 + (mage() ? 52 : 0) + (fencer() ? 52 : 0);
    }

    private int shield() {
        return hunter() + (HunterBookScreen.open() ? 64 : 0);
    }

    private static boolean fencer() {
        return ClientState.DATA.arts.keySet().stream().anyMatch(id -> io.github.ducklearnit.vaeloria.core.Art.ALL.containsKey(id) && io.github.ducklearnit.vaeloria.core.Art.sword(io.github.ducklearnit.vaeloria.core.Art.ALL.get(id).style())) || io.github.ducklearnit.vaeloria.combat.Blade.held(net.minecraft.client.Minecraft.getInstance().player) != null;
    }

    private void tab(GuiGraphics g, String text, int x, boolean on) {
        g.drawString(font, text, x, top + 10, on ? Ui.GOLD : Ui.MUTED);
        if (on) {
            g.fill(x, top + 21, x + font.width(text), top + 23, Ui.GOLD);
        }
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (y > top + 4 && y < top + 24) {
            if (x > shield() - 4 && ShieldBookScreen.open()) {
                minecraft.setScreen(new ShieldBookScreen());
                return true;
            }
            if (x > hunter() - 4 && HunterBookScreen.open()) {
                minecraft.setScreen(new HunterBookScreen());
                return true;
            }
            if (x > left + (mage() ? 248 : 196) && fencer()) {
                minecraft.setScreen(new BladeBookScreen());
                return true;
            }
            if (x > left + 196 && mage()) {
                minecraft.setScreen(new SpellBookScreen());
                return true;
            }
            papers = x > left + 78;
            scroll = 0;
            return true;
        }
        int row = (int) ((y - top - 30) / ROW) + scroll;
        List<String> rows = rows();
        if (y > top + 30 && row < rows.size() && x > left + 8 && x < left + (papers ? wide : 166)) {
            if (papers) {
                minecraft.setScreen(new DocScreen(rows.get(row), this));
            } else {
                picked = rows.get(row);
            }
        } else if (!papers && x > left + 176 && y > top + tall - 22 && ClientState.DATA.active(picked)) {
            VaeloriaNetwork.sendToServer(new VaeloriaNetwork.Request("track", picked));
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double amount) {
        scroll -= (int) Math.signum(amount);
        return true;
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
