package io.github.ducklearnit.vaeloria.client;

import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import io.github.ducklearnit.vaeloria.npc.NpcData;
import io.github.ducklearnit.vaeloria.rpg.RpgData;
import io.github.ducklearnit.vaeloria.story.Interacts;
import io.github.ducklearnit.vaeloria.story.Quests;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/** Sổ tay: quản lý nhiệm vụ, văn bản đã tìm thấy, các nút tùy chỉnh và thẻ dẫn sang sổ của từng nghề. */
final class JournalScreen extends Sheet {
    private static final int QUESTS = 0;
    private static final int PAPERS = 1;
    private static final int SETTINGS = 2;
    private static final int ROW = 15;
    private static int tab;
    private static boolean showDone;
    private int left;
    private int top;
    private int wide;
    private int tall;
    private int list;
    private int scroll;
    private int most;
    private int read;
    private int readMost;
    private String picked = "";

    JournalScreen(boolean papers) {
        this();
        tab = papers ? PAPERS : QUESTS;
    }

    JournalScreen() {
        super(Component.translatable("key.vaeloria.journal"));
        picked = ClientState.DATA.tracked;
    }

    @Override
    void fit() {
        wide = Math.min(560, w - 14);
        tall = Math.min(312, h - 14);
        left = (w - wide) / 2;
        top = (h - tall) / 2;
        list = Mth.clamp(wide * 2 / 5, 150, 206);
    }

    @Override
    void paint(GuiGraphics g, int mouseX, int mouseY) {
        g.fill(0, 0, w, h, 0xA0080A0E);
        Ui.panel(g, left, top, wide, tall);
        int x = left + 12;
        x = tab(g, "Nhiệm vụ", x, tab == QUESTS, mouseX, mouseY, () -> turn(QUESTS));
        x = tab(g, "Văn bản", x, tab == PAPERS, mouseX, mouseY, () -> turn(PAPERS));
        for (Tabs.Tab other : Tabs.shown()) {
            x = tab(g, other.name(), x, false, mouseX, mouseY, () -> minecraft.setScreen(other.open().get()));
        }
        tab(g, "Tùy chỉnh", left + wide - 24 - font.width("Tùy chỉnh"), tab == SETTINGS, mouseX, mouseY, () -> turn(SETTINGS));
        g.fill(left + 8, top + 25, left + wide - 8, top + 26, Ui.BRONZE);
        switch (tab) {
            case PAPERS -> papers(g, mouseX, mouseY);
            case SETTINGS -> settings(g, mouseX, mouseY);
            default -> quests(g, mouseX, mouseY);
        }
    }

    private void turn(int to) {
        tab = to;
        scroll = read = 0;
    }

    private int tab(GuiGraphics g, String text, int x, boolean on, int mouseX, int mouseY, Runnable act) {
        boolean over = spot(x - 5, top + 5, font.width(text) + 10, 20, mouseX, mouseY, act);
        g.drawString(font, text, x, top + 11, on ? Ui.GOLD : over ? Ui.INK : Ui.MUTED);
        if (on) {
            g.fill(x, top + 23, x + font.width(text), top + 25, Ui.GOLD);
        }
        return x + font.width(text) + 15;
    }

    // ---- nhiệm vụ

    private void quests(GuiGraphics g, int mouseX, int mouseY) {
        RpgData data = ClientState.DATA;
        List<String> main = new ArrayList<>(), side = new ArrayList<>(), done = new ArrayList<>(), fresh = new ArrayList<>();
        Quests.ALL.forEach((id, quest) -> {
            if (data.active(id)) {
                (quest.main() ? main : side).add(id);
            } else if (data.done(id)) {
                done.add(0, id);
            } else if (Quests.offered(data, ClientState::world, id) && NpcData.NPCS.containsKey(quest.giver()) && Goals.home(data, quest.giver()) != null) {
                fresh.add(id);
            }
        });
        if (!Quests.ALL.containsKey(picked) || !data.quests.containsKey(picked) && !fresh.contains(picked)) {
            picked = !data.tracked.isEmpty() ? data.tracked : !main.isEmpty() ? main.get(0) : !side.isEmpty() ? side.get(0) : !fresh.isEmpty() ? fresh.get(0) : "";
        }
        int y0 = top + 30, y1 = top + tall - 8, y = y0 - scroll;
        clip(g, left + 6, y0, left + list + 8, y1);
        y = group(g, "Cốt truyện", main, y, y0, y1, mouseX, mouseY);
        y = group(g, "Việc phụ", side, y, y0, y1, mouseX, mouseY);
        y = group(g, "Có người cần giúp", fresh, y, y0, y1, mouseX, mouseY);
        if (!done.isEmpty()) {
            boolean over = inside(y, y0, y1) && spot(left + 8, y, list, ROW, mouseX, mouseY, () -> showDone = !showDone);
            g.drawString(font, (showDone ? "▼ " : "▶ ") + "Đã xong (" + done.size() + ")", left + 12, y + 4, over ? Ui.INK : Ui.MUTED);
            y += ROW;
            if (showDone) {
                for (String id : done) {
                    row(g, id, y, y0, y1, mouseX, mouseY);
                    y += ROW;
                }
            }
        }
        g.disableScissor();
        most = Math.max(0, y + scroll - y1);
        scroll = Mth.clamp(scroll, 0, most);
        bar(g, left + list + 9, y0, y1, scroll, most);
        g.fill(left + list + 13, y0, left + list + 14, y1, 0x608C6A3A);
        if (picked.isEmpty()) {
            Ui.centered(g, font, "Chưa nhận việc nào.", left + list + (wide - list) / 2, top + tall / 2, Ui.MUTED);
        } else {
            detail(g, data, picked, left + list + 22, y0 + 2, wide - list - 34, y1, mouseX, mouseY);
        }
    }

    private static boolean inside(int y, int y0, int y1) {
        return y > y0 - ROW && y < y1 - 2;
    }

    private int group(GuiGraphics g, String name, List<String> ids, int y, int y0, int y1, int mouseX, int mouseY) {
        if (ids.isEmpty()) {
            return y;
        }
        g.drawString(font, name, left + 12, y + 4, 0xFF8E8672);
        y += ROW;
        for (String id : ids) {
            row(g, id, y, y0, y1, mouseX, mouseY);
            y += ROW;
        }
        return y + 5;
    }

    private void row(GuiGraphics g, String id, int y, int y0, int y1, int mouseX, int mouseY) {
        if (!inside(y, y0, y1)) {
            return;
        }
        RpgData data = ClientState.DATA;
        Quests.Quest quest = Quests.ALL.get(id);
        boolean over = spot(left + 8, Math.max(y, y0), list, ROW - 1, mouseX, mouseY, () -> {
            picked = id;
            read = 0;
        });
        if (over || id.equals(picked)) {
            g.fill(left + 8, y, left + 8 + list, y + ROW - 1, id.equals(picked) ? 0x48E0B563 : 0x28E0B563);
        }
        boolean active = data.active(id), follow = active && id.equals(data.tracked);
        String far = "";
        if (active) {
            Goals.Goal goal = Goals.of(data, id);
            far = goal == null ? "" : Goals.far(goal.at());
            Icon.quest(g, goal == null ? Goals.Kind.GO : goal.kind(), quest.main(), left + 16, y + 7, 12, follow ? 1 : 0.65f);
        } else if (data.done(id)) {
            g.drawString(font, "✔", left + 13, y + 4, 0xFF6E8A5A);
        } else {
            Icon.GIVER.draw(g, left + 16, y + 7, 12);
        }
        int room = list - 24 - (far.isEmpty() ? 0 : font.width(far) + 6);
        g.drawString(font, font.plainSubstrByWidth(quest.name(), room), left + 26, y + 4, follow ? 0xFFFFE9B8 : active ? Ui.INK : Ui.MUTED);
        if (!far.isEmpty()) {
            g.drawString(font, far, left + 4 + list - font.width(far), y + 4, follow ? Ui.GOLD : 0xFF8E8672);
        }
    }

    private int lines(GuiGraphics g, String text, int x, int y, int room, int color) {
        for (FormattedCharSequence line : font.split(Component.literal(text), room)) {
            g.drawString(font, line, x, y, color);
            y += 11;
        }
        return y;
    }

    private void detail(GuiGraphics g, RpgData data, String id, int x, int y0, int room, int y1, int mouseX, int mouseY) {
        Quests.Quest quest = Quests.ALL.get(id);
        boolean active = data.active(id), done = data.done(id), fresh = !active && !done;
        Goals.Goal goal = active ? Goals.of(data, id) : null;
        int bottom = y1 - (active || fresh ? 22 : 0), y = y0 - read;
        clip(g, x - 4, y0 - 2, x + room + 8, bottom);
        y = lines(g, quest.name(), x, y, room, quest.main() ? Ui.GOLD : Ui.TEAL);
        g.drawString(font, (quest.main() ? "Cốt truyện" : "Việc phụ") + (quest.level() > 1 ? ", nên từ cấp " + quest.level() : "") + (done ? ", đã xong" : ""), x, y, quest.level() > data.level ? 0xFFE08A6A : 0xFF8E8672);
        y += 15;
        if (active) {
            Quests.Stage stage = Quests.stage(data, id);
            int from = y;
            y += 6;
            g.drawString(font, "Việc cần làm", x + 8, y, 0xFF8E8672);
            y = lines(g, stage.text(), x + 8, y + 12, room - 16, 0xFFFFF3DC) + 2;
            if (stage.amount() > 1) {
                int have = Math.min(stage.amount(), QuestHud.count(data, stage));
                Ui.bar(g, x + 8, y + 2, 90, 5, have / (float) stage.amount(), 0xFFF0C860, 0xFFB08440);
                g.drawString(font, have + "/" + stage.amount(), x + 104, y, Ui.GOLD);
                y += 13;
            }
            if (goal != null) {
                g.drawString(font, "Nơi tới", x + 8, y, 0xFF8E8672);
                y = lines(g, Goals.place(goal.at()) + ", " + Goals.way(goal.at()), x + 50, y, room - 58, Ui.INK);
            }
            if (stage.take() != null) {
                g.drawString(font, "Cần có", x + 8, y, 0xFF8E8672);
                for (String entry : stage.take()) {
                    ItemStack want = Quests.parse(entry);
                    int have = Math.min(want.getCount(), minecraft.player.getInventory().countItem(want.getItem()));
                    y = item(g, want, have + "/" + want.getCount(), x + 50, y, have >= want.getCount() ? 0xFF9AC878 : 0xFFE0A07A);
                }
            }
            y += 4;
            g.fill(x, from, x + 2, y, quest.main() ? Ui.GOLD : Ui.TEAL);
            g.fill(x + 2, from, x + room, y, 0x18FFFFFF);
            y += 7;
        } else if (fresh) {
            NpcData.Npc who = NpcData.NPCS.get(quest.giver());
            net.minecraft.world.phys.Vec3 at = Goals.home(data, quest.giver());
            y = lines(g, "Gặp " + who.name() + " để nhận việc. " + Goals.place(at) + ", " + Goals.way(at) + ".", x, y, room, 0xFFFFF3DC) + 7;
        }
        if (!fresh) {
            y = lines(g, quest.about(), x, y, room, Ui.MUTED) + 6;
        }
        if (quest.xp() > 0 || quest.copper() > 0 || quest.items() != null) {
            g.drawString(font, "Thưởng", x, y, 0xFF8E8672);
            y = lines(g, quest.xp() + " kinh nghiệm" + (quest.copper() > 0 ? ", " + quest.copper() + " đồng" : ""), x + 44, y, room - 44, Ui.INK);
            if (quest.items() != null) {
                for (String entry : quest.items()) {
                    ItemStack stack = Quests.parse(entry);
                    y = item(g, stack, stack.getCount() > 1 ? "x" + stack.getCount() : "", x + 44, y, Ui.INK);
                }
            }
            y += 6;
        }
        if (active || done) {
            int stage = done ? quest.stages().size() : data.quests.get(id);
            if (stage > 0) {
                g.drawString(font, "Đã làm", x, y, 0xFF8E8672);
                y += 12;
                for (int i = stage - 1; i >= 0; i--) { // việc mới làm xong nằm trên
                    g.drawString(font, "✔", x, y, 0xFF6E8A5A);
                    y = lines(g, quest.stages().get(i).text(), x + 11, y, room - 11, 0xFF7E7868);
                }
            }
        }
        g.disableScissor();
        readMost = Math.max(0, y + read - bottom);
        read = Mth.clamp(read, 0, readMost);
        bar(g, x + room + 4, y0, bottom, read, readMost);
        int by = y1 - 17, bx = x;
        if (active) {
            boolean follow = id.equals(data.tracked);
            bx += button(g, follow ? "Đang theo" : "Theo việc này", bx, by, follow, mouseX, mouseY, follow ? null : () -> VaeloriaNetwork.sendToServer(new VaeloriaNetwork.Request("track", id))) + 5;
            if (goal != null) {
                bx += button(g, "Xem bản đồ", bx, by, false, mouseX, mouseY, () -> minecraft.setScreen(new MapScreen(goal.at()))) + 5;
                button(g, "Chỉ đường", bx, by, false, mouseX, mouseY, () -> {
                    if (!follow) {
                        VaeloriaNetwork.sendToServer(new VaeloriaNetwork.Request("track", id));
                    }
                    Guide.to(null);
                    onClose();
                });
            }
        } else if (fresh) {
            net.minecraft.world.phys.Vec3 at = Goals.home(data, quest.giver());
            bx += button(g, "Xem bản đồ", bx, by, false, mouseX, mouseY, () -> minecraft.setScreen(new MapScreen(at))) + 5;
            button(g, "Chỉ đường", bx, by, false, mouseX, mouseY, () -> {
                Guide.to(new Guide.Detour(at, NpcData.NPCS.get(quest.giver()).name()));
                onClose();
            });
        }
    }

    private int item(GuiGraphics g, ItemStack stack, String count, int x, int y, int color) {
        g.pose().pushPose();
        g.pose().translate(x, y - 2, 0);
        g.pose().scale(0.75f, 0.75f, 1);
        g.renderItem(stack, 0, 0);
        g.pose().popPose();
        g.drawString(font, font.plainSubstrByWidth(stack.getHoverName().getString(), 150) + (count.isEmpty() ? "" : " " + count), x + 15, y, color);
        return y + 13;
    }

    private void bar(GuiGraphics g, int x, int y0, int y1, int at, int most) {
        if (most > 0) {
            int room = y1 - y0, size = Math.max(14, room * room / (room + most));
            g.fill(x, y0, x + 2, y1, 0x30FFFFFF);
            g.fill(x, y0 + (room - size) * at / most, x + 2, y0 + (room - size) * at / most + size, Ui.BRONZE);
        }
    }

    // ---- văn bản

    private void papers(GuiGraphics g, int mouseX, int mouseY) {
        List<String> rows = Interacts.DOCS.keySet().stream().filter(id -> ClientState.DATA.flags.contains("doc:" + id)).toList();
        int y0 = top + 30, y1 = top + tall - 8, y = y0 - scroll;
        if (rows.isEmpty()) {
            Ui.centered(g, font, "Chưa tìm thấy tờ giấy nào.", left + wide / 2, top + tall / 2 - 8, Ui.INK);
            Ui.centered(g, font, "Để ý bia đá, sổ sách và những chỗ có ánh sáng nhẹ.", left + wide / 2, top + tall / 2 + 5, Ui.MUTED);
        }
        clip(g, left + 6, y0, left + wide - 6, y1);
        for (String id : rows) {
            Interacts.Doc doc = Interacts.DOCS.get(id);
            if (inside(y, y0, y1)) {
                boolean over = spot(left + 8, Math.max(y, y0), wide - 20, ROW, mouseX, mouseY, () -> minecraft.setScreen(new DocScreen(id, this)));
                if (over) {
                    g.fill(left + 8, y, left + wide - 12, y + ROW, 0x38E0B563);
                }
                Icon.READ.draw(g, left + 17, y + 7, 13);
                g.drawString(font, doc.title(), left + 28, y + 4, Ui.INK);
                if (doc.place() != null) {
                    g.drawString(font, doc.place(), left + wide - 18 - font.width(doc.place()), y + 4, Ui.MUTED);
                }
            }
            y += ROW + 1;
        }
        g.disableScissor();
        most = Math.max(0, y + scroll - y1);
        scroll = Mth.clamp(scroll, 0, most);
        bar(g, left + wide - 9, y0, y1, scroll, most);
    }

    // ---- tùy chỉnh

    private void settings(GuiGraphics g, int mouseX, int mouseY) {
        int y = top + 34, line = Math.min(32, (tall - 62) / GuideConfig.COUNT);
        for (int i = 0; i < GuideConfig.COUNT; i++) {
            String[] text = GuideConfig.text(i);
            int which = i, button = font.width(text[1]) + 12;
            g.drawString(font, text[0], left + 16, y + 3, Ui.INK);
            button(g, text[1], left + wide - 18 - button, y, false, mouseX, mouseY, () -> {
                GuideConfig.press(which, 1);
                init();
            });
            if (line > 24) {
                g.drawString(font, font.plainSubstrByWidth(text[2], wide - 40), left + 16, y + 15, 0xFF8E8672);
            }
            y += line;
        }
        g.drawString(font, font.plainSubstrByWidth("Đổi phím thao tác (đang là " + Use.key() + ") trong Cài đặt, Điều khiển, mục Vaeloria.", wide - 30), left + 16, top + tall - 18, Ui.MUTED);
    }

    @Override
    boolean wheel(double x, double y, double amount) {
        int step = (int) Math.round(-amount * 22);
        if (tab == QUESTS && x > left + list + 12) {
            read = Mth.clamp(read + step, 0, readMost);
        } else {
            scroll = Mth.clamp(scroll + step, 0, most);
        }
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (ClientSetup.JOURNAL.matches(key, scan) || minecraft.options.keyInventory.matches(key, scan)) {
            onClose();
            return true;
        }
        if (ClientSetup.MAP.matches(key, scan)) {
            minecraft.setScreen(new MapScreen());
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }
}
