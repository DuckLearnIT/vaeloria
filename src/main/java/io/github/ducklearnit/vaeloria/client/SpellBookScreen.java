package io.github.ducklearnit.vaeloria.client;

import io.github.ducklearnit.vaeloria.client.fx.FxConfig;
import io.github.ducklearnit.vaeloria.core.Element;
import io.github.ducklearnit.vaeloria.core.Glyph;
import io.github.ducklearnit.vaeloria.core.Strokes;
import io.github.ducklearnit.vaeloria.item.StaffItem;
import io.github.ducklearnit.vaeloria.magic.Magic;
import io.github.ducklearnit.vaeloria.magic.Spell;
import io.github.ducklearnit.vaeloria.magic.Spellcraft;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import io.github.ducklearnit.vaeloria.rpg.RpgData;
import io.github.ducklearnit.vaeloria.story.Trade;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/** Sổ phép: nét của từng phép, bậc thành thạo, biến thể, nét tắt và phép khắc vào trượng. */
final class SpellBookScreen extends Screen {
    private static final int ROW = 17;
    /** Trang đang mở: 0 tới 7 là tám hệ, 8 là hòa hệ. */
    private static int page;
    private static String picked = "hoa_cau";

    /** Một chỗ bấm được ở trang bên phải. */
    private record Spot(int x, int y, int w, int h, Runnable act) {}

    private final List<Spot> spots = new ArrayList<>();
    private int left;
    private int top;
    private int wide;
    private int tall;
    private int scroll;
    /** Đang đặt nét tắt: các điểm đã vẽ trên khung. */
    private boolean signing;
    private final List<Double> pen = new ArrayList<>();

    SpellBookScreen() {
        super(Component.literal("Sổ phép"));
    }

    @Override
    protected void init() {
        wide = Math.min(430, width - 20);
        tall = Math.min(240, height - 24);
        left = (width - wide) / 2;
        top = (height - tall) / 2;
    }

    private static List<Map.Entry<String, Spell>> spells() {
        return Spell.ALL.entrySet().stream().filter(e -> page == 8 ? e.getValue().fused() : !e.getValue().fused() && e.getValue().element() == Element.values()[page]).toList();
    }

    private static boolean known(String id) {
        return ClientState.DATA.mastery.containsKey("p:" + id);
    }

    private static Glyph sign(Element element) {
        return Glyph.valueOf(element.name());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderTransparentBackground(g);
        Ui.panel(g, left, top, wide, tall);
        spots.clear();
        g.drawString(font, "Nhiệm vụ", left + 12, top + 10, Ui.MUTED);
        g.drawString(font, "Văn bản đã tìm thấy", left + 84, top + 10, Ui.MUTED);
        g.drawString(font, "Sổ phép", left + 200, top + 10, Ui.GOLD);
        g.fill(left + 200, top + 21, left + 200 + font.width("Sổ phép"), top + 23, Ui.GOLD);
        g.fill(left + 8, top + 24, left + wide - 8, top + 25, Ui.BRONZE);
        for (int i = 0; i < 9; i++) {
            int x = left + 9 + i * 18, y = top + 28, tab = i;
            boolean over = mouseX >= x && mouseX < x + 17 && mouseY >= y && mouseY < y + 17;
            g.fill(x, y, x + 17, y + 17, i == page ? 0x80E0B563 : over ? 0x50E0B563 : 0x60262932);
            if (i < 8) {
                Ui.stroke(g, sign(Element.values()[i]).shape(), x + 8.5f, y + 8.5f, 5.5f, 1.3f, Element.values()[i].color | 0xFF000000);
            } else {
                Ui.stroke(g, sign(Element.FIRE).shape(), x + 6, y + 8.5f, 4, 1.1f, Element.FIRE.color | 0xFF000000);
                Ui.stroke(g, sign(Element.ICE).shape(), x + 11.5f, y + 8.5f, 4, 1.1f, Element.ICE.color | 0xFF000000);
            }
            spots.add(new Spot(x, y, 17, 17, () -> {
                page = tab;
                scroll = 0;
                picked = spells().get(0).getKey();
                signing = false;
            }));
        }
        List<Map.Entry<String, Spell>> spells = spells();
        int visible = (tall - 56) / ROW;
        scroll = Mth.clamp(scroll, 0, Math.max(0, spells.size() - visible));
        for (int i = 0; i < visible && i + scroll < spells.size(); i++) {
            String id = spells.get(i + scroll).getKey();
            Spell spell = spells.get(i + scroll).getValue();
            int x = left + 9, y = top + 50 + i * ROW;
            boolean over = mouseX >= x && mouseX < x + 162 && mouseY >= y && mouseY < y + ROW, known = known(id);
            if (over || id.equals(picked)) {
                g.fill(x, y, x + 162, y + ROW - 1, over ? 0x50E0B563 : 0x30E0B563);
            }
            Ui.stroke(g, spell.glyph().shape(), x + 10, y + 8, 5, 1.2f, spell.element().color & 0xFFFFFF | (known ? 0xFF : 0x70) << 24);
            g.drawString(font, known || !spell.fused() ? spell.name() : spell.element().title + " và " + spell.other().title, x + 22, y + 4, known ? Ui.INK : 0xFF7E7868);
            for (int k = 0, rank = Magic.rank(ClientState.DATA, id); known && k < 4; k++) {
                g.fill(x + 138 + k * 5, y + 6, x + 141 + k * 5, y + 10, k < rank ? Ui.GOLD : 0xFF3A3D46);
            }
            spots.add(new Spot(x, y, 162, ROW, () -> {
                picked = id;
                signing = false;
            }));
        }
        g.fill(left + 176, top + 30, left + 177, top + tall - 8, 0x608C6A3A);
        detail(g, left + 184, top + 31, wide - 194, mouseX, mouseY);
        for (int i = 0, x = left + 8; i < 3; i++) { // mức hiệu ứng, cho máy yếu hoặc người ngại rung, chớp
            String text = FxConfig.text(i);
            int w = font.width(text) + 10, y = top + tall, which = i;
            boolean over = mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + 12;
            g.fill(x, y, x + w, y + 12, 0xF0181A20);
            g.fill(x, y + 11, x + w, y + 12, over ? Ui.GOLD : Ui.BRONZE);
            g.drawString(font, text, x + 5, y + 2, over ? Ui.INK : Ui.MUTED);
            spots.add(new Spot(x, y, w, 12, () -> FxConfig.press(which)));
            x += w + 4;
        }
    }

    private void detail(GuiGraphics g, int x, int y, int w, int mouseX, int mouseY) {
        Spell spell = Spell.ALL.get(picked);
        RpgData data = ClientState.DATA;
        boolean known = known(picked);
        int rank = Magic.rank(data, picked);
        g.drawString(font, known || !spell.fused() ? spell.name() : "Phép chưa biết", x, y, spell.element().color | 0xFF000000);
        String no = "Số " + spell.no();
        g.drawString(font, no, x + w - font.width(no), y, 0xFF6E6858);
        y += 13;
        // Các nét phải vẽ, theo thứ tự.
        List<Glyph> strokes = new ArrayList<>(spell.elements().stream().map(e -> Glyph.valueOf(e.toUpperCase(java.util.Locale.ROOT))).sorted(java.util.Comparator.comparing(k -> k != Glyph.WIND)).toList());
        strokes.add(spell.glyph());
        boolean hidden = !known && spell.fused();
        for (int i = 0; i < strokes.size(); i++) {
            int bx = x + i * 52;
            g.fillGradient(bx, y, bx + 44, y + 40, 0xFF20232B, 0xFF14161B);
            if (i == strokes.size() - 1 && hidden) {
                Ui.centered(g, font, "?", bx + 22, y + 13, Ui.MUTED);
                Ui.centered(g, font, "Thử xem", bx + 22, y + 30, Ui.MUTED);
                continue;
            }
            Glyph glyph = strokes.get(i);
            int color = (glyph.element ? Element.of(glyph.id()) : spell.element()).color;
            double[] shape = glyph.shape();
            Ui.glow(g, shape, bx + 22, y + 15, 11, 1.8f, color, 240);
            // Chấm trắng chạy theo nét cho biết chiều vẽ gợi ý.
            double at = (System.currentTimeMillis() % 1800) / 1800.0 * (shape.length / 2 - 1);
            int k = (int) at;
            double t = at - k;
            float px = bx + 22 + 11 * (float) (shape[k * 2] + (shape[k * 2 + 2] - shape[k * 2]) * t), py = y + 15 + 11 * (float) (shape[k * 2 + 1] + (shape[k * 2 + 3] - shape[k * 2 + 1]) * t);
            g.fill(Math.round(px) - 1, Math.round(py) - 1, Math.round(px) + 2, Math.round(py) + 2, 0xFFFFFFFF);
            Ui.centered(g, font, glyph.title, bx + 22, y + 30, Ui.INK);
        }
        y += 46;
        for (FormattedCharSequence row : font.split(Component.literal(hidden ? "Hòa " + spell.element().title + " với " + spell.other().title + ". Chưa ai dạy bạn nét hình, hãy thử vẽ." : spell.about()), w)) {
            g.drawString(font, row, x, y, Ui.MUTED);
            y += 10;
        }
        y += 4;
        if (signing) {
            pad(g, x, y, w);
            return;
        }
        boolean bare = Magic.staff(minecraft.player).isEmpty();
        g.drawString(font, "Mana " + Math.round(Magic.cost(data, picked, 1, bare)) + (bare ? " (tay không)" : "") + "   Hồi " + Ui.seconds(Magic.cooldown(data, picked)) + "   Hao trượng " + (spell.wear() == 0 ? "không" : String.valueOf(spell.wear())), x, y, Ui.INK);
        y += 13;
        if (!known) {
            g.drawString(font, spell.fused() && !(Magic.knows(data, spell.element()) && Magic.knows(data, spell.other())) ? "Cần mỗi hệ hai phép đã Quen tay." : "Chưa từng ra được phép này.", x, y, 0xFF8A8474);
        } else {
            int uses = data.mastery.get("p:" + picked), from = Magic.STEPS[rank], to = rank + 1 < Magic.STEPS.length ? Magic.STEPS[rank + 1] : uses;
            g.drawString(font, Magic.RANKS[rank], x, y, Ui.GOLD);
            String text = rank + 1 < Magic.STEPS.length ? uses + "/" + to : uses + " lần";
            g.drawString(font, text, x + w - font.width(text), y, Ui.MUTED);
            Ui.bar(g, x, y + 11, w, 3, rank + 1 < Magic.STEPS.length ? (uses - from) / (float) (to - from) : 1, 0xFFE0B563, 0xFF8C6A3A);
        }
        y += 20;
        ItemStack staff = minecraft.player.getMainHandItem();
        boolean holds = staff.getItem() instanceof StaffItem;
        if (rank >= 3) {
            int bx = x, chosen = data.variants.getOrDefault(picked, 0);
            for (int i = 0; i < Spellcraft.VARIANTS.length; i++) {
                int variant = i;
                bx += button(g, bx, y, Spellcraft.VARIANTS[i], i == chosen, mouseX, mouseY, () -> send("spell", picked + ":" + variant)) + 4;
            }
            y += 15;
            g.drawString(font, font.plainSubstrByWidth(Spellcraft.VARIANT_ABOUT[chosen], w), x, y, Ui.MUTED);
            y += 13;
        }
        if (rank >= 2 && holds) {
            boolean on = StaffItem.engraved(staff).equals(picked);
            int used = button(g, x, y, on ? "Đã khắc vào trượng" : "Khắc vào trượng", on, mouseX, mouseY, () -> send("engrave", picked));
            g.drawString(font, "bấm " + ClientSetup.SKILL.getTranslatedKeyMessage().getString() + " để dùng", x + used + 6, y + 2, Ui.MUTED);
            y += 16;
        }
        if (rank >= 4) {
            int used = button(g, x, y, data.shortcuts.containsKey(picked) ? "Đổi nét tắt" : "Đặt nét tắt", false, mouseX, mouseY, () -> {
                signing = true;
                pen.clear();
            });
            if (data.shortcuts.containsKey(picked)) {
                button(g, x + used + 4, y, "Bỏ", false, mouseX, mouseY, () -> send("forget_sign", picked));
                Ui.stroke(g, fit(Strokes.unpack(data.shortcuts.get(picked))), x + used + 50, y + 6, 8, 1.4f, spell.element().color | 0xFF000000);
            }
        }
        if (holds && StaffItem.worn(staff) > 0) {
            String text = "Quấn lại trượng bằng 2 Sợi Sậy";
            boolean enough = Trade.has(minecraft.player, Spellcraft.WRAP);
            button(g, x, top + tall - 20, text, false, mouseX, mouseY, enough ? () -> send("wrap", "") : null);
        }
    }

    /** Đưa một nét về khung từ -1 tới 1. */
    private static double[] fit(double[] p) {
        double big = 1e-6, mx = 0, my = 0;
        for (int i = 0; i < p.length; i += 2) {
            mx += p[i] * 2 / p.length;
            my += p[i + 1] * 2 / p.length;
        }
        for (int i = 0; i < p.length; i += 2) {
            big = Math.max(big, Math.max(Math.abs(p[i] - mx), Math.abs(p[i + 1] - my)));
        }
        double[] out = new double[p.length];
        for (int i = 0; i < p.length; i += 2) {
            out[i] = (p[i] - mx) / big;
            out[i + 1] = (p[i + 1] - my) / big;
        }
        return out;
    }

    private void pad(GuiGraphics g, int x, int y, int w) {
        g.drawString(font, "Giữ chuột và vẽ một nét của riêng bạn:", x, y, Ui.GOLD);
        g.fillGradient(x, y + 12, x + w, top + tall - 10, 0xFF20232B, 0xFF14161B);
        double[] p = pen.stream().mapToDouble(v -> v).toArray();
        if (p.length > 2) {
            Ui.glow(g, p, 0, 0, 1, 2.4f, Spell.ALL.get(picked).element().color, 240);
        }
    }

    private int button(GuiGraphics g, int x, int y, String text, boolean on, int mouseX, int mouseY, Runnable act) {
        int w = font.width(text) + 8;
        boolean over = act != null && mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + 12;
        g.fill(x, y, x + w, y + 12, on ? 0xFF6A5426 : over ? 0xFF4A3A1E : 0xFF2A2D36);
        g.drawString(font, text, x + 4, y + 2, act == null ? 0xFF6E6858 : on ? 0xFFFFE9B8 : Ui.INK);
        if (act != null) {
            spots.add(new Spot(x, y, w, 12, act));
        }
        return w;
    }

    private static void send(String verb, String arg) {
        VaeloriaNetwork.sendToServer(new VaeloriaNetwork.Request(verb, arg));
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
        if (signing && x > left + 184) {
            pen.clear();
            pen.add(x);
            pen.add(y);
        }
        return true;
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        if (signing && !pen.isEmpty() && pen.size() < 480 && Math.hypot(x - pen.get(pen.size() - 2), y - pen.get(pen.size() - 1)) > 1) {
            pen.add(x);
            pen.add(y);
        }
        return true;
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        if (signing && pen.size() > 12) {
            float[] points = new float[pen.size()];
            for (int i = 0; i < points.length; i++) {
                points[i] = pen.get(i).floatValue();
            }
            VaeloriaNetwork.sendToServer(new VaeloriaNetwork.Stroke(picked, points));
            signing = false;
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double sideways, double amount) {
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
