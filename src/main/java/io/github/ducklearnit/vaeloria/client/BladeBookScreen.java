package io.github.ducklearnit.vaeloria.client;

import io.github.ducklearnit.vaeloria.client.fx.FxConfig;
import io.github.ducklearnit.vaeloria.combat.Blade;
import io.github.ducklearnit.vaeloria.core.Art;
import io.github.ducklearnit.vaeloria.core.CombatData;
import io.github.ducklearnit.vaeloria.mob.MobKind;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import io.github.ducklearnit.vaeloria.rpg.RpgData;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** Sổ kiếm: chuỗi nhát của từng chiêu, bậc thuần thục, chỗ học, và kiếm lộ tự đặt. */
final class BladeBookScreen extends Screen {
    private static final int ROW = 17;
    private static final String[] STYLES = {Blade.LONG, Blade.WILLOW, Blade.DRAWN, Blade.TWIN, Blade.GREAT};
    private static final String[] TABS = {"Trường", "Liễu", "Rút vỏ", "Song", "Đại"};
    private static final String OWN = "+";
    private static int page;
    private static String picked = "tam_lien_tram";

    private record Spot(int x, int y, int w, int h, Runnable act) {}

    private final List<Spot> spots = new ArrayList<>();
    private int left;
    private int top;
    private int wide;
    private int tall;
    private String chain = "";
    private String base = "";
    private EditBox name;

    BladeBookScreen() {
        super(Component.literal("Sổ kiếm"));
        String held = Blade.held(net.minecraft.client.Minecraft.getInstance().player);
        for (int i = 0; i < STYLES.length; i++) {
            if (STYLES[i].equals(held) && i != page) {
                turn(i);
            }
        }
    }

    private static void turn(int to) {
        page = to;
        picked = Art.of(STYLES[to]).get(0).id();
    }

    @Override
    protected void init() {
        wide = Math.min(430, width - 20);
        tall = Math.min(240, height - 24);
        left = (width - wide) / 2;
        top = (height - tall) / 2;
        String old = name == null ? "" : name.getValue();
        name = new EditBox(font, left + 190, top + 64, 120, 14, Component.literal("Tên kiếm lộ"));
        name.setMaxLength(24);
        name.setValue(old);
        name.setVisible(false);
        addRenderableWidget(name);
    }

    private boolean button(GuiGraphics g, String text, int x, int y, boolean on, int mouseX, int mouseY, Runnable act) {
        int w = font.width(text) + 10;
        boolean over = mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + 13;
        g.fill(x, y, x + w, y + 13, on ? 0x80E0B563 : over ? 0x50E0B563 : 0xA0262932);
        g.drawString(font, text, x + 5, y + 3, on || over ? Ui.INK : Ui.MUTED);
        spots.add(new Spot(x, y, w, 13, act));
        return over;
    }

    /** Nền đã vẽ trong {@link #render}; để game vẽ nữa thì nó che mất bảng. */
    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {}

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderTransparentBackground(g);
        Ui.panel(g, left, top, wide, tall);
        spots.clear();
        g.drawString(font, "Nhiệm vụ", left + 12, top + 10, Ui.MUTED);
        g.drawString(font, "Văn bản đã tìm thấy", left + 84, top + 10, Ui.MUTED);
        g.drawString(font, "Sổ kiếm", left + 200, top + 10, Ui.GOLD);
        g.fill(left + 200, top + 21, left + 200 + font.width("Sổ kiếm"), top + 23, Ui.GOLD);
        g.fill(left + 8, top + 24, left + wide - 8, top + 25, Ui.BRONZE);
        int tx = left + 9;
        for (int i = 0; i < 5; i++) {
            int to = i;
            button(g, TABS[i], tx, top + 29, i == page, mouseX, mouseY, () -> turn(to));
            tx += font.width(TABS[i]) + 12;
        }
        RpgData data = ClientState.DATA;
        String style = STYLES[page];
        Set<String> usable = Blade.usable(data, style);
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
        if (!style.equals(Blade.DRAWN) && page < 2) {
            Art own = Blade.own(data, style);
            row(g, OWN, y, mouseX, mouseY);
            g.drawString(font, own == null ? "Kiếm lộ riêng" : own.name(), left + 14, y + 4, own == null ? 0xFF7E7868 : Ui.TEAL);
        }
        g.fill(left + 176, top + 46, left + 177, top + tall - 8, 0x608C6A3A);
        name.setVisible(false);
        int x = left + 184, w = wide - 194;
        if (picked.equals(OWN)) {
            own(g, x, top + 50, w, style, mouseX, mouseY);
        } else {
            detail(g, x, top + 50, w, style, usable);
        }
        for (int i = 0, bx = left + 8; i < 4; i++) {
            int which = i == 2 ? 3 : i == 3 ? 2 : i;
            String text = FxConfig.text(which);
            int bw = font.width(text) + 10;
            boolean over = mouseX >= bx && mouseX < bx + bw && mouseY >= top + tall && mouseY < top + tall + 12;
            g.fill(bx, top + tall, bx + bw, top + tall + 12, 0xF0181A20);
            g.fill(bx, top + tall + 11, bx + bw, top + tall + 12, over ? Ui.GOLD : Ui.BRONZE);
            g.drawString(font, text, bx + 5, top + tall + 2, over ? Ui.INK : Ui.MUTED);
            spots.add(new Spot(bx, top + tall, bw, 12, () -> FxConfig.press(which)));
            bx += bw + 4;
        }
        super.render(g, mouseX, mouseY, partial);
    }

    private void row(GuiGraphics g, String id, int y, int mouseX, int mouseY) {
        boolean over = mouseX >= left + 9 && mouseX < left + 171 && mouseY >= y && mouseY < y + ROW;
        if (over || id.equals(picked)) {
            g.fill(left + 9, y, left + 171, y + ROW - 1, over ? 0x50E0B563 : 0x30E0B563);
        }
        spots.add(new Spot(left + 9, y, 162, ROW, () -> picked = id));
    }

    private int text(GuiGraphics g, String text, int x, int y, int w, int color) {
        for (FormattedCharSequence line : font.split(Component.literal(text), w)) {
            g.drawString(font, line, x, y, color);
            y += 10;
        }
        return y + 4;
    }

    private void detail(GuiGraphics g, int x, int y, int w, String style, Set<String> usable) {
        Art art = Art.ALL.get(picked);
        if (art == null || !art.style().equals(style)) {
            return;
        }
        RpgData data = ClientState.DATA;
        boolean known = usable.contains(art.id()) || data.arts.containsKey(art.id()), seen = data.flags.contains("pho:" + art.id()), yard = page > 1 && !data.flags.contains(Blade.YARD) && !known;
        g.drawString(font, art.name(), x, y, art.ultimate() ? Ui.GOLD : Ui.INK);
        y += 14;
        if (art.ultimate()) {
            y = text(g, "Bấm phím tuyệt kỹ khi đủ một nửa thanh Vân.", x, y, w, Ui.MUTED);
        } else {
            g.fillGradient(x, y, x + Math.max(70, art.keys().length() * 18 + 12), y + 20, 0xFF20232B, 0xFF14161B);
            List<Character> keys = new ArrayList<>();
            art.keys().chars().forEach(c -> keys.add((char) c));
            if (!known && seen) {
                java.util.Collections.sort(keys); // hình khắc không cho biết thứ tự
            }
            for (int i = 0; i < keys.size(); i++) {
                if (known || seen) {
                    Fence.symbol(g, font, style, keys.get(i), x + 15 + i * 18, y + 10, known ? 0xFFFFE9B8 : 0xFF9A9078);
                } else {
                    Ui.centered(g, font, "?", x + 15 + i * 18, y + 6, 0xFF6E6858);
                }
            }
            y = text(g, known ? spell(style, art.keys()) : seen ? "Đủ nhát nhưng chưa rõ thứ tự. Tự chém thử cho đúng." : "", x, y + 25, w, Ui.MUTED);
        }
        if (known || art.ultimate()) {
            y = text(g, art.about(), x, y, w, Ui.INK);
            if (!art.ultimate()) {
                int uses = data.arts.getOrDefault(art.id(), 0);
                g.drawString(font, "Thể lực " + Math.round(art.stamina()), x, y, 0xFFB8D86A);
                y += 13;
                g.drawString(font, Art.RANKS[Art.rank(uses)], x, y, Ui.GOLD);
                Ui.bar(g, x + 54, y + 2, 90, 4, Art.toward(uses), 0xFFE0B563, 0xFF8C6A3A);
            }
        } else if (yard) {
            text(g, "Kiếm của nước khác. Hỏi mượn người lính ở Trại Lính Đào Ngũ để dùng thử.", x, y, w, Ui.MUTED);
        } else if (!seen) {
            text(g, source(art), x, y, w, Ui.MUTED);
        }
    }

    /** Học chiêu này ở đâu. */
    private static String source(Art art) {
        List<String> from = new ArrayList<>();
        for (String key : art.learn()) {
            String[] part = key.split(":");
            for (MobKind kind : MobKind.values()) {
                if (kind.id().equals(part[0]) && kind != MobKind.RORIK && kind != MobKind.SERVITOR && kind != MobKind.SICK_STAG) {
                    from.add("đỡ trúng 3 lần đường kiếm này của " + kind.title);
                }
            }
        }
        if (Set.of("pha_thu", "lieu_ru", "lui_bong").contains(art.id())) {
            from.add("hỏi người lính ở Trại Lính Đào Ngũ");
        }
        if (io.github.ducklearnit.vaeloria.story.Interacts.DOCS.containsKey("pho_" + art.id())) {
            from.add("tìm hình khắc ở " + io.github.ducklearnit.vaeloria.story.Interacts.DOCS.get("pho_" + art.id()).place());
        }
        return from.isEmpty() ? "Chưa biết học ở đâu." : "Muốn học: " + String.join(", hoặc ", from) + ".";
    }

    private static String spell(String style, String keys) {
        List<String> words = new ArrayList<>();
        for (char c : keys.toCharArray()) {
            words.add(style.equals(Blade.TWIN) ? c == 'P' ? "tay phải" : "tay trái" : switch (c) {
                case 'T' -> "trái";
                case 'P' -> "phải";
                case 'B' -> "bổ xuống";
                case 'H' -> "hất lên";
                case 'D' -> "đâm";
                case '<' -> "né trái";
                case '>' -> "né phải";
                case '^' -> "né tới";
                case 'v' -> "né lùi";
                case '*' -> "rút đúng lúc nó ra đòn";
                case '!' -> "bấm nhanh chuột phải";
                default -> "tra vỏ ngay sau nhát trúng";
            });
        }
        String text = String.join(", ", words);
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }

    private void own(GuiGraphics g, int x, int y, int w, String style, int mouseX, int mouseY) {
        RpgData data = ClientState.DATA;
        Art own = Blade.own(data, style);
        if (!Blade.master(data, style)) {
            g.drawString(font, "Kiếm lộ riêng", x, y, Ui.INK);
            text(g, "Luyện một chiêu " + CombatData.STYLES.get(style).name().toLowerCase(java.util.Locale.ROOT) + " tới Nhập thần thì tự đặt được một kiếm lộ: chuỗi nhát của bạn, tên của bạn.", x, y + 14, w, Ui.MUTED);
            return;
        }
        if (own != null) {
            g.drawString(font, own.name(), x, y, Ui.TEAL);
            y = text(g, spell(style, own.keys()) + ". Ra thế " + Art.ALL.get(own.id()).name() + ".", x, y + 14, w, Ui.MUTED);
            button(g, "Bỏ, đặt lại", x, y, false, mouseX, mouseY, () -> VaeloriaNetwork.sendToServer(new VaeloriaNetwork.Request("form", style + ":")));
            return;
        }
        name.setX(x);
        name.setY(y + 12);
        name.setVisible(true);
        g.drawString(font, "Tên", x, y, Ui.MUTED);
        y += 32;
        g.drawString(font, style.equals(Blade.WILLOW) ? "Chuỗi: một lần né rồi ba nhát" : "Chuỗi bốn nhát", x, y, Ui.MUTED);
        y += 11;
        boolean step = style.equals(Blade.WILLOW) && chain.isEmpty();
        String keys = step ? "<>^v" : "TPBHD";
        for (int i = 0; i < keys.length(); i++) {
            int bx = x + i * 20, by = y;
            char key = keys.charAt(i);
            boolean over = mouseX >= bx && mouseX < bx + 18 && mouseY >= by && mouseY < by + 16;
            g.fill(bx, by, bx + 18, by + 16, over ? 0x50E0B563 : 0xA0262932);
            Fence.symbol(g, font, style, key, bx + 9, by + 8, 0xFFFFE9B8);
            spots.add(new Spot(bx, by, 18, 16, () -> chain = chain.length() < 4 ? chain + key : chain));
        }
        for (int i = 0; i < chain.length(); i++) {
            Fence.symbol(g, font, style, chain.charAt(i), x + 118 + i * 14, y + 8, 0xFFFFFFFF);
        }
        y += 20;
        button(g, "Xóa chuỗi", x, y, false, mouseX, mouseY, () -> chain = "");
        y += 18;
        g.drawString(font, "Ra thế của chiêu", x, y, Ui.MUTED);
        y += 11;
        int bx = x;
        for (Art art : Art.of(style)) {
            if (data.arts.containsKey(art.id())) {
                int bw = font.width(art.name()) + 12;
                if (bx + bw > x + w) {
                    bx = x;
                    y += 15;
                }
                button(g, art.name(), bx, y, art.id().equals(base), mouseX, mouseY, () -> base = art.id());
                bx += bw;
            }
        }
        y += 20;
        boolean full = chain.length() == 4, fits = full && Blade.fits(style, chain);
        if (full && !fits) {
            g.drawString(font, "Chuỗi này trùng với chiêu có sẵn.", x, y, 0xFFFF7A5A);
        } else if (fits && !base.isEmpty() && !name.getValue().isBlank()) {
            button(g, "Đặt", x, y, true, mouseX, mouseY, () -> {
                VaeloriaNetwork.sendToServer(new VaeloriaNetwork.Request("form", style + ":" + name.getValue().replace("|", "") + "|" + chain + "|" + base));
                chain = "";
            });
        }
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (y > top + 4 && y < top + 24 && x < left + 196) {
            minecraft.setScreen(new JournalScreen(x > left + 78));
            return true;
        }
        for (Spot spot : List.copyOf(spots)) {
            if (x >= spot.x && x < spot.x + spot.w && y >= spot.y && y < spot.y + spot.h) {
                spot.act.run();
                return true;
            }
        }
        return super.mouseClicked(x, y, button);
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (!(name.isVisible() && name.isFocused()) && (ClientSetup.JOURNAL.matches(key, scan) || minecraft.options.keyInventory.matches(key, scan))) {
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
