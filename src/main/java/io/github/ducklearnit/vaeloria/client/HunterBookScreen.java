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
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Sổ thợ săn: chiêu của năm loại vũ khí, và mỗi loài một trang, tự đầy dần theo những gì người chơi đã thấy và đã bắn trúng. */
final class HunterBookScreen extends ArtBookScreen {
    private static final Set<String> TAUGHT = Set.of("quy_ban", "da_lui", "ba_mui_lien", "nhay_ban");
    private static int last;
    private RpgMob model;

    HunterBookScreen() {
        super("Sổ thợ săn", new String[] {Hunt.BOW, Hunt.SHORT, Hunt.KNIFE, Hunt.CROSS, Hunt.TRAP}, new String[] {"Trường cung", "Đoản cung", "Phi đao", "Nỏ", "Bẫy", "Loài vật"}, last, Hunt.held(Minecraft.getInstance().player));
    }

    /** Sổ này có gì để xem chưa. */
    static boolean open() {
        RpgData data = ClientState.DATA;
        return data.job.equals("cung_thu") || data.side.equals("cung_thu") || Hunt.held(Minecraft.getInstance().player) != null;
    }

    @Override
    void turn(int to) {
        super.turn(to);
        last = to;
    }

    @Override
    Set<String> usable(RpgData data, String style) {
        return Hunt.usable(data, style);
    }

    @Override
    String hint(RpgData data, Art art, int page) {
        if (page > 1 && !data.flags.contains(Blade.YARD)) {
            return "Đồ của nước khác. Hỏi mượn Kaelen ở Tháp Canh Đổ để dùng thử.";
        }
        int seen = data.studies.getOrDefault("hunt:" + art.id(), 0);
        return "Muốn học: làm đúng như trên ba lần" + (seen > 0 ? " (đã " + seen + ")" : "") + (TAUGHT.contains(art.id()) ? ", hoặc hỏi Kaelen ở Tháp Canh Đổ." : ".");
    }

    private static boolean met(RpgData data, MobKind kind) {
        String id = kind.id();
        return data.studies.containsKey("foot:" + id) || data.studies.keySet().stream().anyMatch(k -> k.startsWith("spot:" + id + ":"));
    }

    @Override
    void extra(GuiGraphics g, int mouseX, int mouseY) {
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
        stand(g, px, py, Math.round(size), px - mouseX, py - 50 - mouseY);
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

    /** Hình quái đứng trên điểm (x, y), đầu ngoảnh theo chuột. */
    private void stand(GuiGraphics g, int x, int y, int size, float dx, float dy) {
        float turn = (float) Math.atan(dx / 40), nod = (float) Math.atan(dy / 40);
        Quaternionf tilt = new Quaternionf().rotationX(nod * 20 * Mth.DEG_TO_RAD), whole = new Quaternionf().rotationZ(Mth.PI).mul(tilt);
        float body = model.yBodyRot, yaw = model.getYRot(), pitch = model.getXRot(), headOld = model.yHeadRotO, head = model.yHeadRot;
        model.yBodyRot = 180 + turn * 20;
        model.setYRot(180 + turn * 40);
        model.setXRot(-nod * 20);
        model.yHeadRot = model.yHeadRotO = model.getYRot();
        InventoryScreen.renderEntityInInventory(g, x, y, size, new Vector3f(), whole, tilt, model);
        model.yBodyRot = body;
        model.setYRot(yaw);
        model.setXRot(pitch);
        model.yHeadRotO = headOld;
        model.yHeadRot = head;
    }
}
