package io.github.ducklearnit.vaeloria.client;

import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import io.github.ducklearnit.vaeloria.npc.NpcData;
import io.github.ducklearnit.vaeloria.rpg.RpgData;
import io.github.ducklearnit.vaeloria.story.Interacts;
import io.github.ducklearnit.vaeloria.story.Quests;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** Sổ tay: quản lý nhiệm vụ, văn bản đã tìm thấy, các nút tùy chỉnh và thẻ dẫn sang sổ của từng nghề. */
final class JournalScreen extends Sheet {
    private static final int QUESTS = 0;
    private static final int PAPERS = 1;
    private static final int SETTINGS = 2;
    private static final int ROW = 15;
    private static final int ROW_TALL = 25;
    private static int filter;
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
    private String tip = "";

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

    // ---- nhiệm vụ: cột trái là danh sách gom theo hồi, cột phải là việc đang xem

    /** Nhiệm vụ mở đầu mỗi hồi và tên hồi. Các nhiệm vụ chính sau đó thuộc hồi này cho tới nhiệm vụ mở đầu kế tiếp. */
    private static final Map<String, String> CHAPTERS = Map.of("dem", "Hồi 1: Dưới Giếng Sâu", "bong_lua", "Hồi 2: Đồi Đá Trắng");
    private static final Icon[] FILTERS = {Icon.ALL, Icon.MAIN, Icon.SIDE, Icon.GIVER};
    private static final String[] FILTER_NAMES = {"Tất cả", "Cốt truyện", "Việc phụ", "Có người cần giúp"};

    private void quests(GuiGraphics g, int mouseX, int mouseY) {
        RpgData data = ClientState.DATA;
        Map<String, List<String>> groups = new LinkedHashMap<>();
        List<String> done = new ArrayList<>(), side = new ArrayList<>(), offers = new ArrayList<>();
        String chapter = "Cốt truyện";
        for (var entry : Quests.ALL.entrySet()) {
            String id = entry.getKey();
            Quests.Quest quest = entry.getValue();
            chapter = CHAPTERS.getOrDefault(id, chapter);
            if (data.done(id)) {
                if (showDone) {
                    groups.computeIfAbsent(quest.main() ? chapter : "Việc phụ", k -> new ArrayList<>()).add(id);
                }
                done.add(id);
            } else if (!showDone && data.active(id)) {
                if (!quest.main()) {
                    side.add(id);
                } else if (filter < 2) {
                    groups.computeIfAbsent(chapter, k -> new ArrayList<>()).add(id);
                }
            } else if (!showDone && Quests.offered(data, ClientState::world, id) && NpcData.NPCS.containsKey(quest.giver()) && Goals.home(data, quest.giver()) != null) {
                offers.add(id);
            }
        }
        if (!side.isEmpty() && (filter == 0 || filter == 2)) {
            groups.put("Việc phụ", side);
        }
        if (!offers.isEmpty() && (filter == 0 || filter == 3)) {
            groups.put("Có người cần giúp", offers);
        }
        List<String> all = groups.values().stream().flatMap(List::stream).toList();
        if (!all.contains(picked)) {
            picked = all.contains(data.tracked) ? data.tracked : all.isEmpty() ? "" : all.get(0);
            read = 0;
        }
        int bar = top + 30, x = left + 10;
        for (int i = 0; i < FILTERS.length; i++) {
            int which = i;
            boolean on = !showDone && filter == i, over = spot(x, bar, 20, 17, mouseX, mouseY, () -> {
                filter = which;
                showDone = false;
                scroll = 0;
            });
            if (on || over) {
                g.fill(x, bar, x + 20, bar + 17, on ? 0x40E0B563 : 0x20E0B563);
            }
            if (on) {
                g.fill(x, bar + 16, x + 20, bar + 17, Ui.GOLD);
            }
            FILTERS[i].draw(g, x + 10, bar + 8, 14, on || over ? 1 : 0.6f, 0);
            if (over) {
                tip = FILTER_NAMES[i];
            }
            x += 23;
        }
        String finished = "Đã xong " + done.size();
        int fx = left + 6 + list - font.width(finished);
        boolean on = spot(fx - 4, bar, font.width(finished) + 8, 17, mouseX, mouseY, () -> {
            showDone = !showDone;
            scroll = 0;
        });
        g.drawString(font, finished, fx, bar + 5, showDone ? Ui.GOLD : on ? Ui.INK : Ui.MUTED);
        if (showDone) {
            g.fill(fx, bar + 16, fx + font.width(finished), bar + 17, Ui.GOLD);
        }
        int y0 = bar + 22, y1 = top + tall - 8, y = y0 - scroll;
        clip(g, left + 6, y0, left + list + 8, y1);
        for (var group : groups.entrySet()) {
            if (y > y0 - 17 && y < y1) {
                g.fillGradient(left + 8, y, left + 8 + list, y + 16, 0xFF3A3122, 0xFF2C2619);
                g.fill(left + 8, y + 15, left + 8 + list, y + 16, 0x80E0B563);
                g.drawString(font, font.plainSubstrByWidth(group.getKey(), list - 12), left + 14, y + 4, Ui.GOLD);
            }
            y += 18;
            for (String id : group.getValue()) {
                row(g, data, id, y, y0, y1, mouseX, mouseY);
                y += ROW_TALL + 2;
            }
            y += 5;
        }
        g.disableScissor();
        most = Math.max(0, y + scroll - y1);
        scroll = Mth.clamp(scroll, 0, most);
        bar(g, left + list + 9, y0, y1, scroll, most);
        g.fill(left + list + 13, top + 30, left + list + 14, y1, 0x608C6A3A);
        if (picked.isEmpty()) {
            Ui.centered(g, font, showDone ? "Chưa xong việc nào." : "Không có việc nào ở mục này.", left + list + (wide - list) / 2, top + tall / 2, Ui.MUTED);
        } else {
            detail(g, data, picked, left + list + 24, top + 32, wide - list - 38, y1, mouseX, mouseY);
        }
        if (!tip.isEmpty()) {
            int tw = font.width(tip) + 8;
            g.fill(mouseX + 8, mouseY - 4, mouseX + 8 + tw, mouseY + 9, 0xF0101218);
            g.drawString(font, tip, mouseX + 12, mouseY - 1, Ui.INK);
            tip = "";
        }
    }

    private static boolean inside(int y, int y0, int y1) {
        return y > y0 - ROW && y < y1 - 2;
    }

    private void row(GuiGraphics g, RpgData data, String id, int y, int y0, int y1, int mouseX, int mouseY) {
        int y2 = Math.min(y + ROW_TALL, y1), from = Math.max(y, y0);
        if (y2 - from < 3) {
            return;
        }
        Quests.Quest quest = Quests.ALL.get(id);
        boolean over = spot(left + 8, from, list, y2 - from, mouseX, mouseY, () -> {
            picked = id;
            read = 0;
        }), on = id.equals(picked), active = data.active(id), follow = active && id.equals(data.tracked);
        int x = left + 8;
        g.fill(x, y, x + list, y + ROW_TALL, on ? 0xFFEADDBE : over ? 0xFF3A3D48 : 0xFF262932);
        if (follow) {
            g.fill(x, y, x + 2, y + ROW_TALL, quest.main() ? Ui.GOLD : Ui.TEAL);
        }
        Goals.Goal goal = active ? Goals.of(data, id) : null;
        int ink = on ? 0xFF2A1C0E : data.done(id) ? Ui.MUTED : 0xFFF4EBD6, soft = on ? 0xFF7A6444 : 0xFF9A927E;
        if (active) {
            Icon.quest(g, goal == null ? Goals.Kind.GO : goal.kind(), quest.main(), x + 13, y + ROW_TALL / 2f, 15, 1);
        } else {
            (data.done(id) ? Icon.DONE : Icon.GIVER).draw(g, x + 13, y + ROW_TALL / 2f, 13);
        }
        String below = goal != null ? Goals.far(goal.at()) + (follow ? ", đang ghim" : "") : data.done(id) ? "Đã xong" : active ? "" : NpcData.NPCS.get(quest.giver()).name();
        plain(g, font.plainSubstrByWidth(quest.name(), list - 30), x + 25, y + (below.isEmpty() ? 8 : 4), 0, ink);
        plain(g, below, x + 25, y + 15, -1, soft);
    }

    /** Chữ không bóng, cho nền sáng. */
    private void plain(GuiGraphics g, String text, int x, int y, int by, int color) {
        float s = step(by);
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(s, s, 1);
        g.drawString(font, text, 0, 0, color, false);
        g.pose().popPose();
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
        Vec3 at = goal != null ? goal.at() : fresh ? Goals.home(data, quest.giver()) : null;
        int buttons = y1 - 15, gifts = quest.xp() > 0 || quest.copper() > 0 || quest.items() != null ? (done ? y1 : buttons - 7) - 41 : done ? y1 : buttons - 6;
        int bottom = gifts - 4, y = y0 - read;
        clip(g, x - 4, y0 - 2, x + room + 8, bottom);
        float big = step(1);
        for (FormattedCharSequence line : font.split(Component.literal(quest.name()), (int) (room / big))) {
            g.pose().pushPose();
            g.pose().translate(x, y, 0);
            g.pose().scale(big, big, 1);
            g.drawString(font, line, 0, 0, quest.main() ? 0xFFF6D48A : 0xFF9ADFDA);
            g.pose().popPose();
            y += Math.round(11 * big);
        }
        y += 1;
        if (at != null) {
            Icon.PIN.draw(g, x + 4, y + 4, 10);
            y = lines(g, Goals.place(at) + ", " + Goals.way(at), x + 12, y, room - 12, 0xFFB8B09C);
        }
        if (quest.level() > 1 && !done) {
            g.drawString(font, "Nên từ cấp " + quest.level(), x, y, quest.level() > data.level ? 0xFFE08A6A : 0xFF8E8672);
            y += 11;
        }
        y += 4;
        if (active) {
            Quests.Stage stage = Quests.stage(data, id);
            String count = stage.amount() > 1 ? Math.min(stage.amount(), QuestHud.count(data, stage)) + "/" + stage.amount() : "";
            y = todo(g, stage.text(), count, x, y, room, quest.main() ? Ui.GOLD : Ui.TEAL);
            if (stage.take() != null) {
                for (String entry : stage.take()) {
                    ItemStack want = Quests.parse(entry);
                    int have = Math.min(want.getCount(), minecraft.player.getInventory().countItem(want.getItem()));
                    y = item(g, want, have + "/" + want.getCount(), x + 8, y, have >= want.getCount() ? 0xFF9AC878 : 0xFFE0A07A);
                }
                y += 3;
            }
        } else if (fresh) {
            y = todo(g, "Gặp " + NpcData.NPCS.get(quest.giver()).name() + " để nhận việc", "", x, y, room, Ui.TEAL);
        }
        if (!fresh) {
            y = lines(g, quest.about(), x, y, room, 0xFFC8C0AC) + 7;
        }
        int past = done ? quest.stages().size() : active ? data.quests.get(id) : 0;
        if (past > 0) {
            g.drawString(font, "Các bước đã làm", x, y, 0xFF8E8672);
            y += 12;
            for (int i = past - 1; i >= 0; i--) { // việc mới làm xong nằm trên
                Icon.DONE.draw(g, x + 4, y + 4, 8, 0.8f, 0);
                y = lines(g, quest.stages().get(i).text(), x + 12, y, room - 12, 0xFF8A8472);
            }
        }
        g.disableScissor();
        readMost = Math.max(0, y + read - bottom);
        read = Mth.clamp(read, 0, readMost);
        bar(g, x + room + 4, y0, bottom, read, readMost);
        if (gifts < buttons - 20) {
            gifts(g, quest, x, gifts, room, mouseX, mouseY);
        }
        if (!done) {
            buttons(g, data, id, at, x, buttons, active, mouseX, mouseY);
        }
    }

    /** Dải tối với việc cần làm ngay. */
    private int todo(GuiGraphics g, String text, String count, int x, int y, int room, int color) {
        List<FormattedCharSequence> lines = font.split(Component.literal(text), room - 22 - (count.isEmpty() ? 0 : font.width(count) + 8));
        int tall = lines.size() * 11 + 7;
        g.fill(x, y, x + room, y + tall, 0xB00C0E13);
        g.fill(x, y, x + 2, y + tall, color);
        g.drawString(font, "▶", x + 7, y + 5, color);
        for (int i = 0; i < lines.size(); i++) {
            g.drawString(font, lines.get(i), x + 17, y + 5 + i * 11, 0xFFFFF3DC);
        }
        if (!count.isEmpty()) {
            g.drawString(font, count, x + room - 6 - font.width(count), y + 5, color);
        }
        return y + tall + 7;
    }

    private void gifts(GuiGraphics g, Quests.Quest quest, int x, int y, int room, int mouseX, int mouseY) {
        g.fill(x, y, x + room, y + 1, 0x508C6A3A);
        g.drawString(font, "Thưởng", x, y + 4, 0xFF8E8672);
        int at = x;
        if (quest.xp() > 0) {
            at = gift(g, Icon.STAR, null, "" + quest.xp(), "Kinh nghiệm", at, y + 15, mouseX, mouseY);
        }
        if (quest.copper() > 0) {
            at = gift(g, Icon.COIN, null, "" + quest.copper(), "Đồng", at, y + 15, mouseX, mouseY);
        }
        if (quest.items() != null) {
            for (String entry : quest.items()) {
                ItemStack stack = Quests.parse(entry);
                at = gift(g, null, stack, "" + stack.getCount(), stack.getHoverName().getString(), at, y + 15, mouseX, mouseY);
            }
        }
    }

    private int gift(GuiGraphics g, Icon icon, ItemStack stack, String count, String name, int x, int y, int mouseX, int mouseY) {
        g.fill(x, y, x + 24, y + 26, 0xFF8C6A3A);
        g.fillGradient(x + 1, y + 1, x + 23, y + 17, 0xFF4A4234, 0xFF6A583A);
        g.fill(x + 1, y + 17, x + 23, y + 25, 0xFFEADDBE);
        if (icon != null) {
            icon.draw(g, x + 12, y + 9, 15);
        } else {
            g.renderItem(stack, x + 4, y + 1);
        }
        plain(g, count, x + 12 - Math.round(font.width(count) * step(-1) / 2), y + (step(-1) < 1 ? 19 : 18), -1, 0xFF2A1C0E);
        if (mouseX >= x && mouseX < x + 24 && mouseY >= y && mouseY < y + 26) {
            tip = name;
        }
        return x + 28;
    }

    private void buttons(GuiGraphics g, RpgData data, String id, Vec3 at, int x, int y, boolean active, int mouseX, int mouseY) {
        boolean follow = active && id.equals(data.tracked);
        if (active) {
            x += button(g, follow ? "Đang ghim" : "Ghim việc này", x, y, follow, mouseX, mouseY, follow ? null : () -> VaeloriaNetwork.sendToServer(new VaeloriaNetwork.Request("track", id))) + 5;
        }
        if (at != null) {
            x += button(g, "Xem bản đồ", x, y, false, mouseX, mouseY, () -> minecraft.setScreen(new MapScreen(at))) + 5;
            button(g, "Chỉ đường", x, y, false, mouseX, mouseY, () -> {
                if (active && !follow) {
                    VaeloriaNetwork.sendToServer(new VaeloriaNetwork.Request("track", id));
                }
                Guide.to(active ? null : new Guide.Detour(at, NpcData.NPCS.get(Quests.ALL.get(id).giver()).name()));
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
