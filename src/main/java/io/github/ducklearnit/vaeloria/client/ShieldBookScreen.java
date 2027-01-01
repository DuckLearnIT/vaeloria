package io.github.ducklearnit.vaeloria.client;

import io.github.ducklearnit.vaeloria.combat.Blade;
import io.github.ducklearnit.vaeloria.combat.Bulwark;
import io.github.ducklearnit.vaeloria.core.Art;
import io.github.ducklearnit.vaeloria.mob.MobKind;
import io.github.ducklearnit.vaeloria.rpg.RpgData;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/** Sổ khiên: chiêu của năm loại vũ khí, bốn thế chân, và những đòn của quái mà người này đã quen đỡ. */
final class ShieldBookScreen extends ArtBookScreen {
    private static final Set<String> TAUGHT = Set.of("tra_bua", "dong_coc", "cam_khien", "phong_giao");
    private static final String[][] STANCES = {
        {"Trụ, đứng yên", "Chặn trọn đòn, dồn đủ lực."},
        {"Ép, giữ phím tiến", "Đẩy con quái ra và làm nó chao, nhưng tốn hơi hơn."},
        {"Nhường, giữ phím lùi", "Đỡ rất nhẹ hơi, chỉ dồn được nửa lực."},
        {"Lái, giữ phím sang bên", "Hất đòn sang con đứng bên đó."}};
    private static int last;

    ShieldBookScreen() {
        super("Sổ khiên", new String[] {Bulwark.HAMMER, Bulwark.TOWER, Bulwark.FIST, Bulwark.FLAIL, Bulwark.AXE}, new String[] {"Khiên búa", "Khiên giáo", "Găng sắt", "Xích chùy", "Rìu chiến", "Thế chân"}, last, Bulwark.held(Minecraft.getInstance().player));
    }

    static boolean open() {
        RpgData data = ClientState.DATA;
        return data.job.equals("tien_phong") || data.side.equals("tien_phong") || Bulwark.held(Minecraft.getInstance().player) != null;
    }

    @Override
    void turn(int to) {
        super.turn(to);
        last = to;
    }

    @Override
    Set<String> usable(RpgData data, String style) {
        return Bulwark.usable(data, style);
    }

    @Override
    String hint(RpgData data, Art art, int page) {
        if (page > 1 && !data.flags.contains(Blade.YARD)) {
            return "Đồ của nước khác. Hỏi mượn ông Harek ở Cửa Đập Cổ để dùng thử.";
        }
        int seen = data.studies.getOrDefault("hold:" + art.id(), 0);
        return "Muốn học: làm đúng như trên ba lần" + (seen > 0 ? " (đã " + seen + ")" : "") + (TAUGHT.contains(art.id()) ? ", hoặc hỏi ông Harek ở Cửa Đập Cổ." : ".");
    }

    @Override
    void extra(GuiGraphics g, int mouseX, int mouseY) {
        int y = top + 50;
        g.drawString(font, "Giữ chuột phải để thủ", left + 14, y, Ui.GOLD);
        y += 14;
        for (String[] stance : STANCES) {
            g.drawString(font, stance[0], left + 14, y, Ui.INK);
            y = text(g, stance[1], left + 14, y + 10, 156, Ui.MUTED);
        }
        int x = left + 184;
        y = top + 50;
        g.drawString(font, "Đòn đã gặp", x, y, Ui.GOLD);
        y = text(g, "Đỡ cùng một đòn ba lần thì quen, từ đó đỡ nhẹ hơi hơn. Vòng đỏ của trùm thì không đỡ được.", x, y + 14, wide - 194, Ui.MUTED);
        List<String> rows = new ArrayList<>();
        for (MobKind kind : MobKind.values()) {
            int met = 0, used = 0;
            for (MobKind.Move move : kind.moves) {
                int times = ClientState.DATA.studies.getOrDefault("chan:" + kind.id() + ":" + move.id(), 0);
                met += times > 0 ? 1 : 0;
                used += times >= 3 ? 1 : 0;
            }
            if (met > 0) {
                rows.add(kind.title + ": quen " + used + " đòn" + (met > used ? ", mới gặp " + (met - used) : ""));
            }
        }
        if (rows.isEmpty()) {
            text(g, "Chưa đỡ đòn nào.", x, y, wide - 194, 0xFF7E7868);
        }
        int room = Math.max(1, (top + tall - 12 - y) / 11);
        scroll = Math.max(0, Math.min(scroll, rows.size() - room));
        for (int i = scroll; i < Math.min(rows.size(), scroll + room); i++, y += 11) {
            g.drawString(font, font.plainSubstrByWidth(rows.get(i), wide - 194), x, y, Ui.INK);
        }
    }
}
