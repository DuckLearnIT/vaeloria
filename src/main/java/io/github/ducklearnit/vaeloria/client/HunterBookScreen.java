package io.github.ducklearnit.vaeloria.client;

import io.github.ducklearnit.vaeloria.combat.Blade;
import io.github.ducklearnit.vaeloria.combat.Edge;
import io.github.ducklearnit.vaeloria.combat.Hunt;
import io.github.ducklearnit.vaeloria.core.Art;
import io.github.ducklearnit.vaeloria.core.Spots.Spot;
import io.github.ducklearnit.vaeloria.mob.MobKind;
import io.github.ducklearnit.vaeloria.mob.RpgMob;
import io.github.ducklearnit.vaeloria.registry.ModEntities;
import io.github.ducklearnit.vaeloria.rpg.RpgData;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** Sổ thợ săn: chiêu của năm loại vũ khí, và mỗi loài một trang, tự đầy dần theo những gì người chơi đã thấy và đã bắn trúng. */
final class HunterBookScreen extends Screen {
    private static final int ROW = 17, BEASTS = 5;
    private static final String[] STYLES = {Hunt.BOW, Hunt.SHORT, Hunt.KNIFE, Hunt.CROSS, Hunt.TRAP};
    private static final String[] TABS = {"Trường cung", "Đoản cung", "Phi đao", "Nỏ", "Bẫy", "Loài vật"};
    private static final Set<String> TAUGHT = Set.of("quy_ban", "da_lui", "ba_mui_lien", "nhay_ban");
    private static int page;
    private static String picked = "nin_tho";

    private record Zone(int x, int y, int w, int h, Runnable act) {}

    private final List<Zone> zones = new ArrayList<>();
    private int left;
    private int top;
    private int wide;
    private int tall;
    private int scroll;
    private RpgMob model;

    HunterBookScreen() {
        super(Component.literal("Sổ thợ săn"));
        String held = Hunt.held(Minecraft.getInstance().player);
        for (int i = 0; i < STYLES.length; i++) {
            if (STYLES[i].equals(held) && i != page) {
                turn(i);
            }
        }
    }

    /** Sổ này có gì để xem chưa. */
    static boolean open() {
        RpgData data = ClientState.DATA;
        return data.job.equals("cung_thu") || data.side.equals("cung_thu") || Hunt.held(Minecraft.getInstance().player) != null;
    }

    private static void turn(int to) {
        page = to;
        picked = to == BEASTS ? "" : Art.of(STYLES[to]).get(0).id();
    }

    @Override
    protected void init() {
        wide = Math.min(430, width - 20);
        tall = Math.min(240, height - 24);
        left = (width - wide) / 2;
        top = (height - tall) / 2;
    }

    private void button(GuiGraphics g, String text, int x, int y, boolean on, int mouseX, int mouseY, Runnable act) {
        int w = font.width(text) + 10;
        boolean over = mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + 13;
        g.fill(x, y, x + w, y + 13, on ? 0x80E0B563 : over ? 0x50E0B563 : 0xA0262932);
        g.drawString(font, text, x + 5, y + 3, on || over ? Ui.INK : Ui.MUTED);
        zones.add(new Zone(x, y, w, 13, act));
    }

    private void row(GuiGraphics g, String id, int y, int mouseX, int mouseY) {
        boolean over = mouseX >= left + 9 && mouseX < left + 171 && mouseY >= y && mouseY < y + ROW;
        if (over || id.equals(picked)) {
            g.fill(left + 9, y, left + 171, y + ROW - 1, over ? 0x50E0B563 : 0x30E0B563);
        }
        zones.add(new Zone(left + 9, y, 162, ROW, () -> picked = id));
    }

    private int text(GuiGraphics g, String text, int x, int y, int w, int color) {
        for (FormattedCharSequence line : font.split(Component.literal(text), w)) {
            g.drawString(font, line, x, y, color);
            y += 10;
        }
        return y + 4;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderBackground(g);
        Ui.panel(g, left, top, wide, tall);
        zones.clear();
        g.drawString(font, "Nhiệm vụ", left + 12, top + 10, Ui.MUTED);
        g.drawString(font, "Văn bản đã tìm thấy", left + 84, top + 10, Ui.MUTED);
        g.drawString(font, "Sổ thợ săn", left + 200, top + 10, Ui.GOLD);
        g.fill(left + 200, top + 21, left + 200 + font.width("Sổ thợ săn"), top + 23, Ui.GOLD);
        g.fill(left + 8, top + 24, left + wide - 8, top + 25, Ui.BRONZE);
        int tx = left + 9;
        for (int i = 0; i < TABS.length; i++) {
            int to = i;
            button(g, TABS[i], tx, top + 29, i == page, mouseX, mouseY, () -> {
                turn(to);
                scroll = 0;
            });
            tx += font.width(TABS[i]) + 12;
        }
        g.fill(left + 176, top + 46, left + 177, top + tall - 8, 0x608C6A3A);
        if (page == BEASTS) {
            beasts(g, mouseX, mouseY);
        } else {
            arts(g, mouseX, mouseY);
        }
        super.render(g, mouseX, mouseY, partial);
    }

    // ---- chiêu

    private void arts(GuiGraphics g, int mouseX, int mouseY) {
        RpgData data = ClientState.DATA;
        String style = STYLES[page];
        Set<String> usable = Hunt.usable(data, style);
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
        } else if (page > 1 && !data.flags.contains(Blade.YARD)) {
            text(g, "Đồ của nước khác. Hỏi mượn Kaelen ở Tháp Canh Đổ để dùng thử.", x, y, w, Ui.MUTED);
        } else {
            int seen = data.studies.getOrDefault("hunt:" + art.id(), 0);
            text(g, "Muốn học: làm đúng như trên ba lần" + (seen > 0 ? " (đã " + seen + ")" : "") + (TAUGHT.contains(art.id()) ? ", hoặc hỏi Kaelen ở Tháp Canh Đổ." : "."), x, y, w, Ui.MUTED);
        }
    }

    // ---- loài vật

    private static boolean met(RpgData data, MobKind kind) {
        String id = kind.id();
        return data.studies.containsKey("foot:" + id) || data.studies.keySet().stream().anyMatch(k -> k.startsWith("spot:" + id + ":"));
    }

    private void beasts(GuiGraphics g, int mouseX, int mouseY) {
        RpgData data = ClientState.DATA;
        List<MobKind> kinds = java.util.Arrays.stream(MobKind.values()).filter(kind -> met(data, kind)).toList();
        if (kinds.isEmpty()) {
            text(g, "Chưa có trang nào. Nhìn kỹ dấu chân hay bắn trúng con gì thì con đó có một trang.", left + 184, top + 50, wide - 194, Ui.MUTED);
            return;
        }
        int rows = (tall - 56) / ROW;
        scroll = Math.max(0, Math.min(scroll, kinds.size() - rows));
        if (kinds.stream().noneMatch(kind -> kind.id().equals(picked))) {
            picked = kinds.get(0).id();
        }
        for (int i = 0; i < Math.min(rows, kinds.size() - scroll); i++) {
            MobKind kind = kinds.get(i + scroll);
            row(g, kind.id(), top + 47 + i * ROW, mouseX, mouseY);
            g.drawString(font, font.plainSubstrByWidth(kind.title, 155), left + 14, top + 51 + i * ROW, Ui.INK);
        }
        MobKind kind = kinds.stream().filter(k -> k.id().equals(picked)).findFirst().orElse(kinds.get(0));
        int x = left + 184, w = wide - 194;
        g.drawString(font, kind.title, x, top + 50, Ui.GOLD);
        if (model == null || model.kind() != kind) {
            model = new RpgMob(ModEntities.MOBS.get(kind).get(), minecraft.level, kind);
        }
        int px = left + wide - 62, py = top + 152;
        g.fillGradient(px - 48, top + 64, px + 48, py + 8, 0x60302A20, 0xA0181612);
        float size = Math.min(70 / kind.height, 62 / (kind.width * 1.5f));
        InventoryScreen.renderEntityInInventoryFollowsMouse(g, px, py, Math.round(size), px - mouseX, py - 50 - mouseY, model);
        int y = top + 68;
        for (Spot spot : Spot.values()) {
            String name = name(spot, kind);
            if (name == null) {
                continue;
            }
            boolean known = data.studies.containsKey("spot:" + kind.id() + ":" + (spot == Spot.EYE ? "head" : spot == Spot.FORE ? "leg" : spot.name().toLowerCase(java.util.Locale.ROOT)));
            if (known) {
                y = text(g, name + ": " + effect(spot, kind) + ".", x, y, w - 112, Ui.INK) - 1;
            } else {
                g.drawString(font, name + ": ?", x, y, 0xFF7E7868);
                y += 13;
            }
        }
        if (data.studies.containsKey("foot:" + kind.id())) {
            text(g, "Dấu để lại: " + switch (io.github.ducklearnit.vaeloria.combat.Tracks.foot(kind)) {
                case HOOF -> "móng chẻ hai, sâu ở mũi";
                case PAW -> "bàn chân có đệm, không thấy gót";
                case BOOT -> "đế giày, đi thành hàng";
                case SLIME -> "vệt nhớt kéo dài";
            } + ".", x, Math.max(y + 2, top + 166), w, Ui.MUTED);
        }
    }

    private static String name(Spot spot, MobKind kind) {
        boolean human = kind.look == MobKind.Look.HUMAN;
        var shape = io.github.ducklearnit.vaeloria.core.Spots.of(human ? "human" : kind.skin, 1);
        if (spot == Spot.EYE || spot == Spot.BODY || spot == Spot.FORE || spot == Spot.GAP && !Edge.armored(kind) || spot != Spot.GAP && !shape.has(spot) && !(spot == Spot.LEG && shape.has(Spot.FORE))) {
            return null;
        }
        return switch (spot) {
            case HEAD -> "Đầu";
            case ARM -> human ? "Tay cầm vũ khí" : "Tay";
            case LEG -> "Chân";
            case GAP -> "Khe giáp ở cổ";
            case WING -> "Cánh";
            default -> kind == MobKind.SICK_STAG ? "Tinh thể trên sừng" : "Lõi";
        };
    }

    private static String effect(Spot spot, MobKind kind) {
        boolean boss = kind.rank == io.github.ducklearnit.vaeloria.core.Balance.Rank.BOSS;
        return switch (spot) {
            case HEAD -> boss ? "đau hơn một chút" : "đau nhất, trúng mắt thì đánh loạn";
            case ARM -> boss ? "đòn kế ra chậm" : kind.hand != null ? "rơi vũ khí, phải chạy nhặt" : "đòn kế ra chậm";
            case LEG -> boss ? "chậm lại một lúc ngắn" : kind.look == MobKind.Look.HUMAN ? "đi khập khiễng" : "trúng chân trước thì ngã chúi";
            case GAP -> "mũi tên lọt qua giáp";
            case WING -> "rơi xuống đất";
            default -> kind == MobKind.SICK_STAG ? "bắn vỡ thì nó hết đau và bỏ đi" : "đau hơn khi nó đã nứt";
        };
    }

    @Override
    public boolean mouseScrolled(double x, double y, double by) {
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
