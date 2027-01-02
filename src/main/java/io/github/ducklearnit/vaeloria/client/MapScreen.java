package io.github.ducklearnit.vaeloria.client;

import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import io.github.ducklearnit.vaeloria.npc.NpcData;
import io.github.ducklearnit.vaeloria.rpg.RpgData;
import io.github.ducklearnit.vaeloria.story.Quests;
import io.github.ducklearnit.vaeloria.story.Travel;
import io.github.ducklearnit.vaeloria.world.Continent;
import io.github.ducklearnit.vaeloria.world.WorldMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

/** Bản đồ lớn: kéo để di chuyển, lăn chuột để phóng, bấm vào hình để xem nơi đó, chuột phải để cắm cờ. */
final class MapScreen extends Sheet {
    private static final String[] FILTERS = {"Nhiệm vụ", "Việc mới", "Đền nghỉ", "Khu dân cư", "Địa danh", "Cờ của bạn", "Tên vùng"};
    private static final Icon[] FILTER_ICONS = {Icon.MAIN, Icon.GIVER, Icon.SHRINE, Icon.TOWN, Icon.LANDMARK, Icon.PIN, null};
    private static final boolean[] SHOWN = {true, true, true, true, true, true, true};
    private static final int CARD = 176;
    private static double zoom = 1.3;

    /** Một thứ trên bản đồ. {@code rank} nhỏ thì tên được xếp chỗ trước. */
    private record Mark(Icon icon, Vec3 at, String name, String note, float size, int rank, String shrine, String quest, Pins.Pin pin) {
        static Mark of(Icon icon, Vec3 at, String name, String note, float size, int rank) {
            return new Mark(icon, at, name, note, size, rank, null, null, null);
        }
    }

    private final Vec3 focus;
    private final List<Mark> marks = new ArrayList<>();
    private double centerX = -1;
    private double centerZ;
    private double pressX;
    private double pressY;
    private boolean moved;
    private Mark picked;

    /** Mở bản đồ, chỉ có nghĩa khi đang ở lục địa. */
    static void show(net.minecraft.client.Minecraft mc) {
        if (Continent.is(mc.level)) {
            mc.setScreen(new MapScreen());
        } else {
            mc.player.displayClientMessage(Component.translatable("rule.vaeloria.no_map"), true);
        }
    }

    MapScreen() {
        this(null);
    }

    /** Mở bản đồ với điểm này ở giữa. */
    MapScreen(Vec3 focus) {
        super(Component.translatable("key.vaeloria.map"));
        this.focus = focus;
    }

    @Override
    void fit() {
        if (centerX < 0) {
            Vec3 at = focus != null ? focus : minecraft.player.position();
            centerX = MapArt.u(at.x);
            centerZ = MapArt.u(at.z);
            if (focus != null) {
                zoom = Math.max(zoom, 1.6);
            }
        }
        clamp();
    }

    private float sx(Vec3 at) {
        return (float) (w / 2.0 + (MapArt.u(at.x) - centerX) * zoom);
    }

    private float sy(Vec3 at) {
        return (float) (h / 2.0 + (MapArt.u(at.z) - centerZ) * zoom);
    }

    private double least() {
        return Math.max(w, h) / (double) MapArt.PIXELS;
    }

    private void clamp() {
        zoom = Mth.clamp(zoom, least(), 5);
        double halfW = w / 2.0 / zoom, halfH = h / 2.0 / zoom;
        centerX = Mth.clamp(centerX, Math.min(halfW, MapArt.PIXELS / 2.0), Math.max(MapArt.PIXELS - halfW, MapArt.PIXELS / 2.0));
        centerZ = Mth.clamp(centerZ, Math.min(halfH, MapArt.PIXELS / 2.0), Math.max(MapArt.PIXELS - halfH, MapArt.PIXELS / 2.0));
    }

    private void gather() {
        RpgData data = ClientState.DATA;
        marks.clear();
        if (SHOWN[3]) {
            WorldMap.get().towns().forEach((id, town) -> {
                if (town.kingdom().equals("aurelia")) {
                    boolean capital = town.kind().equals("capital");
                    marks.add(Mark.of(capital ? Icon.CAPITAL : Icon.TOWN, new Vec3(town.x(), town.y() + 1, town.z()), town.name(), "", capital ? 20 : 16, 2));
                }
            });
        }
        if (SHOWN[4]) {
            for (Map.Entry<String, Travel.Landmark> entry : Travel.LANDMARKS.entrySet()) {
                Vec3 at = NpcData.position(entry.getValue().at());
                if (at != null && data.places.contains(entry.getKey())) {
                    marks.add(Mark.of(Icon.LANDMARK, at, entry.getValue().name(), entry.getValue().note(), 12, 5));
                }
            }
        }
        if (SHOWN[2]) {
            for (Map.Entry<String, String> entry : Travel.SHRINES.entrySet()) {
                Vec3 at = NpcData.position(entry.getKey());
                if (at != null) {
                    boolean open = data.places.contains(entry.getKey());
                    marks.add(new Mark(open ? Icon.SHRINE : Icon.SHRINE_SHUT, at, entry.getValue(), open ? "Đã mở. Dịch chuyển tới được." : "Chưa mở. Tới gần một lần là dùng được.", 14, 4, open ? entry.getKey() : null, null, null));
                }
            }
        }
        if (SHOWN[1]) {
            Quests.ALL.forEach((id, quest) -> {
                if (Quests.offered(data, ClientState::world, id)) {
                    Vec3 at = QuestHud.giver(data, quest);
                    if (at != null) {
                        marks.add(new Mark(Icon.GIVER, at, NpcData.NPCS.get(quest.giver()).name(), "Có việc cho bạn: " + quest.name(), 15, 3, null, null, null));
                    }
                }
            });
        }
        if (SHOWN[5]) {
            for (Pins.Pin pin : Pins.all()) {
                marks.add(new Mark(Icon.PIN, pin.at(), pin.name(), "", 15, 6, null, null, pin));
            }
        }
        if (SHOWN[0]) {
            for (String id : data.quests.keySet()) {
                Goals.Goal goal = data.active(id) && !id.equals(data.tracked) ? Goals.of(data, id) : null;
                if (goal != null) {
                    marks.add(new Mark(goal.kind().icon, goal.at(), Quests.ALL.get(id).name(), Quests.stage(data, id).text(), 15, 1, null, id, null));
                }
            }
        }
        Goals.Goal goal = Guide.goal(); // việc đang theo luôn hiện, nằm trên cùng
        if (goal != null && Quests.ALL.containsKey(data.tracked)) {
            marks.add(new Mark(goal.kind().icon, goal.at(), Quests.ALL.get(data.tracked).name(), Quests.stage(data, data.tracked).text(), 20, 0, null, data.tracked, null));
        }
    }

    @Override
    void paint(GuiGraphics g, int mouseX, int mouseY) {
        clamp();
        gather();
        MapArt.soften();
        g.fill(0, 0, w, h, 0xFF8FB0B8);
        g.pose().pushPose();
        g.pose().translate(w / 2.0 - centerX * zoom, h / 2.0 - centerZ * zoom, 0);
        g.pose().scale((float) zoom, (float) zoom, 1);
        g.blit(MapArt.SHEET, 0, 0, 0, 0, MapArt.PIXELS, MapArt.PIXELS, MapArt.PIXELS, MapArt.PIXELS);
        g.pose().popPose();
        g.fillGradient(0, 0, w, 34, 0x80101218, 0);
        g.fillGradient(0, h - 30, w, h, 0, 0x80101218);

        List<float[]> taken = new ArrayList<>();
        Vec3 me = minecraft.player.position();
        taken.add(new float[] {sx(me) - 8, sy(me) - 8, sx(me) + 8, sy(me) + 8});
        for (Mark mark : marks) {
            float s = mark.size / 2 - 2;
            taken.add(new float[] {sx(mark.at) - s, sy(mark.at) - s, sx(mark.at) + s, sy(mark.at) + s});
        }
        Mark over = panels(mouseX, mouseY) ? null : at(mouseX, mouseY);
        List<Mark> order = new ArrayList<>(marks);
        order.sort(java.util.Comparator.comparingInt(Mark::rank));
        if (SHOWN[6]) {
            regions(g, taken);
        }
        for (int i = order.size() - 1; i >= 0; i--) {
            draw(g, order.get(i), order.get(i) == over || same(order.get(i), picked));
        }
        for (Mark mark : order) {
            boolean force = mark == over || same(mark, picked) || mark.rank == 0;
            if (force || mark.rank <= 2 || mark.rank == 4 && zoom > 1 || zoom > 1.25) {
                name(g, mark, taken, force);
            }
        }
        float yaw = minecraft.player.getYRot() + 180;
        Icon.CONE.draw(g, sx(me), sy(me), 60, 0.9f, yaw);
        Icon.PLAYER.draw(g, sx(me), sy(me), 18, 1, yaw);
        if (Guide.detour() != null) {
            float beat = 1 + 0.1f * Mth.sin(System.currentTimeMillis() % 100000 / 220f);
            Icon.PIN.draw(g, sx(Guide.detour().at()), sy(Guide.detour().at()) - 7, 19 * beat);
        }
        head(g, mouseX, mouseY);
        filters(g, mouseX, mouseY);
        tools(g, mouseX, mouseY);
        if (picked != null) {
            card(g, mouseX, mouseY);
        } else {
            tracked(g, mouseX, mouseY);
        }
    }

    private static boolean same(Mark a, Mark b) {
        return b != null && a.at.distanceToSqr(b.at) < 0.1 && a.name.equals(b.name) && a.rank == b.rank;
    }

    private void draw(GuiGraphics g, Mark mark, boolean lit) {
        float x = sx(mark.at), y = sy(mark.at), size = mark.size * (lit ? 1.25f : 1);
        if (x < -20 || y < -20 || x > w + 20 || y > h + 20) {
            return;
        }
        if (mark.quest != null) {
            boolean main = Quests.ALL.get(mark.quest).main();
            if (mark.rank == 0) { // vòng sáng đập nhẹ để tìm thấy ngay
                float t = System.currentTimeMillis() % 1600 / 1600f;
                Ui.circle(g, x, y, 8 + 12 * t, 1.6f, (main ? 0xFFE3A0 : 0xB4ECE8) | (int) (200 * (1 - t)) << 24, 28, 0);
            }
            (main ? Icon.MAIN : Icon.SIDE).draw(g, x, y, size);
            mark.icon.draw(g, x, y, size * 0.62f);
        } else {
            mark.icon.draw(g, x, mark.icon == Icon.PIN ? y - size / 2 + 1 : y, size);
        }
    }

    /** Đặt tên ở chỗ trống quanh hình: dưới, trên, phải, trái. Hết chỗ thì thôi, rê chuột vào vẫn thấy. */
    private void name(GuiGraphics g, Mark mark, List<float[]> taken, boolean force) {
        float x = sx(mark.at), y = sy(mark.at), s = mark.size / 2, wide = font.width(mark.name);
        float[][] spots = {{x - wide / 2, y + s + 2}, {x - wide / 2, y - s - 11}, {x + s + 4, y - 4}, {x - s - 4 - wide, y - 4}};
        for (int i = 0; i < 4; i++) {
            float[] p = spots[i], box = {p[0] - 3, p[1] - 2, p[0] + wide + 3, p[1] + 10};
            boolean clash = taken.stream().anyMatch(t -> t[0] < box[2] && t[2] > box[0] && t[1] < box[3] && t[3] > box[1]);
            if (!clash || force && i == 3) {
                if (clash) {
                    p = spots[0];
                }
                taken.add(new float[] {p[0] - 3, p[1] - 2, p[0] + wide + 3, p[1] + 10});
                g.pose().pushPose();
                g.pose().translate(p[0], p[1], 1);
                g.fill(-3, -2, (int) wide + 3, 10, mark.rank == 0 ? 0xE0241A10 : 0xB8241A10);
                g.drawString(font, mark.name, 0, 0, mark.rank == 0 ? 0xFFFFE3A0 : mark.rank <= 2 ? 0xFFFFF6E0 : 0xFFE8D8B4, false);
                g.pose().popPose();
                return;
            }
        }
    }

    /** Tên vùng viết mờ giữa vùng, chỉ khi nhìn từ xa vừa phải. */
    private void regions(GuiGraphics g, List<float[]> taken) {
        if (zoom > 3) {
            return;
        }
        for (Region region : Region.all()) {
            WorldMap.Region info = WorldMap.get().region(region.id);
            float x = sx(region.at), y = sy(region.at);
            String level = "cấp " + info.min() + " đến " + info.max();
            int wide = font.width(info.name());
            if (x < -60 || x > w + 60 || y < 20 || y > h) {
                continue;
            }
            float[] box = {x - wide * 0.6f, y - 6, x + wide * 0.6f, y + 16};
            taken.add(box);
            g.pose().pushPose();
            g.pose().translate(x, y, 0);
            g.pose().pushPose();
            g.pose().scale(1.15f, 1.15f, 1);
            g.drawString(font, info.name(), -wide / 2, -4, 0xB03A2814, false);
            g.pose().popPose();
            g.drawString(font, level, -font.width(level) / 2, 8, info.min() > ClientState.DATA.level + 3 ? 0xC0982818 : 0x903A2814, false);
            g.pose().popPose();
        }
    }

    /** Điểm giữa của từng vùng đất Aurelia, tính một lần từ bản đồ biome. */
    private record Region(String id, Vec3 at) {
        private static List<Region> all;

        static List<Region> all() {
            if (all == null) {
                WorldMap map = WorldMap.get();
                Map<String, double[]> sums = new java.util.LinkedHashMap<>();
                for (int x = -WorldMap.HALF; x < WorldMap.HALF; x += 16) {
                    for (int z = -WorldMap.HALF; z < WorldMap.HALF; z += 16) {
                        String id = map.regionId(x, z);
                        WorldMap.Region info = map.region(id);
                        if (info != null && info.kingdom().equals("aurelia")) {
                            double[] s = sums.computeIfAbsent(id, k -> new double[3]);
                            s[0] += x;
                            s[1] += z;
                            s[2]++;
                        }
                    }
                }
                all = sums.entrySet().stream().filter(e -> e.getValue()[2] > 20).map(e -> new Region(e.getKey(), new Vec3(e.getValue()[0] / e.getValue()[2], 0, e.getValue()[1] / e.getValue()[2]))).toList();
            }
            return all;
        }
    }

    // ---- các bảng nhỏ quanh bản đồ

    private void box(GuiGraphics g, int x, int y, int wide, int tall) {
        g.fill(x, y, x + wide, y + tall, 0xE0161920);
        g.fill(x, y, x + wide, y + 1, Ui.BRONZE);
        g.fill(x, y + tall - 1, x + wide, y + tall, 0xFF4A3A20);
    }

    private void head(GuiGraphics g, int mouseX, int mouseY) {
        double wx = MapArt.world(centerX + (mouseX - w / 2.0) / zoom), wz = MapArt.world(centerZ + (mouseY - h / 2.0) / zoom);
        String place = Goals.place(new Vec3(wx, WorldMap.get().height((int) wx, (int) wz) + 1, wz)), at = (int) wx + ", " + (int) wz;
        box(g, 6, 7, font.width(title) + font.width(place) + font.width(at) + 32, 17);
        g.drawString(font, title, 14, 12, Ui.GOLD);
        g.drawString(font, place, 22 + font.width(title), 12, Ui.INK);
        g.drawString(font, at, 30 + font.width(title) + font.width(place), 12, Ui.MUTED);
    }

    private void filters(GuiGraphics g, int mouseX, int mouseY) {
        int wide = 0;
        for (String name : FILTERS) {
            wide = Math.max(wide, font.width(name) + 28);
        }
        int x = w - wide - 6, y = 7;
        box(g, x, y, wide, FILTERS.length * 14 + 6);
        for (int i = 0; i < FILTERS.length; i++) {
            int row = y + 3 + i * 14, which = i;
            boolean over = spot(x, row, wide, 14, mouseX, mouseY, () -> SHOWN[which] = !SHOWN[which]);
            if (over) {
                g.fill(x + 1, row, x + wide - 1, row + 14, 0x30E0B563);
            }
            float alpha = SHOWN[i] ? 1 : 0.3f;
            if (FILTER_ICONS[i] != null) {
                FILTER_ICONS[i].draw(g, x + 12, row + 7, 12, alpha, 0);
            } else {
                g.drawString(font, "A", x + 9, row + 3, SHOWN[i] ? Ui.MUTED : 0xFF55503F);
            }
            g.drawString(font, FILTERS[i], x + 22, row + 3, SHOWN[i] ? Ui.INK : 0xFF7A7464);
        }
    }

    private void tools(GuiGraphics g, int mouseX, int mouseY) {
        int y = h - 21, x = w - 6;
        x -= font.width("Chỗ của bạn") + 12;
        button(g, "Chỗ của bạn", x, y, false, mouseX, mouseY, () -> show(minecraft.player.position()));
        x -= 20;
        button(g, "+", x, y, false, mouseX, mouseY, () -> scale(1.4, w / 2.0, h / 2.0));
        x -= 20;
        button(g, "-", x, y, false, mouseX, mouseY, () -> scale(1 / 1.4, w / 2.0, h / 2.0));
        String help = "Chuột phải: cắm cờ";
        if (x - font.width(help) - 12 > CARD + 20) {
            g.drawString(font, help, x - font.width(help) - 10, y + 4, 0xFFE8DCC0);
        }
    }

    private void show(Vec3 at) {
        centerX = MapArt.u(at.x);
        centerZ = MapArt.u(at.z);
        zoom = Math.max(zoom, 1.3);
        clamp();
    }

    private int cardTop;

    /** Thẻ việc đang theo, góc trái dưới. */
    private void tracked(GuiGraphics g, int mouseX, int mouseY) {
        RpgData data = ClientState.DATA;
        Quests.Quest quest = Quests.ALL.get(data.tracked);
        Quests.Stage stage = Quests.stage(data, data.tracked);
        cardTop = h;
        if (quest == null || stage == null) {
            return;
        }
        List<FormattedCharSequence> lines = font.split(Component.literal(stage.text()), CARD - 16);
        Goals.Goal goal = Guide.goal();
        int tall = 20 + lines.size() * 10 + (goal == null ? 4 : 34), y = h - 6 - tall, x = 6;
        cardTop = y;
        box(g, x, y, CARD, tall);
        spot(x, y, CARD, tall, mouseX, mouseY, null);
        g.drawString(font, font.plainSubstrByWidth(quest.name(), CARD - 16), x + 8, y + 6, quest.main() ? Ui.GOLD : Ui.TEAL);
        for (int i = 0; i < lines.size(); i++) {
            g.drawString(font, lines.get(i), x + 8, y + 18 + i * 10, Ui.INK);
        }
        if (goal != null) {
            int line = y + 20 + lines.size() * 10;
            g.drawString(font, font.plainSubstrByWidth(Goals.way(goal.at()), CARD - 16), x + 8, line, Ui.MUTED);
            int bx = x + 8 + button(g, "Xem chỗ đó", x + 8, line + 12, false, mouseX, mouseY, () -> show(goal.at())) + 5;
            button(g, "Chỉ đường", bx, line + 12, false, mouseX, mouseY, () -> {
                Guide.to(null);
                onClose();
            });
        }
    }

    /** Thẻ của nơi vừa bấm vào. */
    private void card(GuiGraphics g, int mouseX, int mouseY) {
        Mark mark = picked;
        List<FormattedCharSequence> lines = mark.note.isEmpty() ? List.of() : font.split(Component.literal(mark.note), CARD - 16);
        int tall = 51 + lines.size() * 10 + (lines.isEmpty() ? 0 : 2), y = h - 6 - tall, x = 6;
        cardTop = y;
        box(g, x, y, CARD, tall);
        spot(x, y, CARD, tall, mouseX, mouseY, null);
        g.drawString(font, font.plainSubstrByWidth(mark.name, CARD - 28), x + 8, y + 6, Ui.GOLD);
        boolean over = spot(x + CARD - 16, y + 2, 14, 14, mouseX, mouseY, () -> picked = null);
        g.drawString(font, "x", x + CARD - 12, y + 5, over ? Ui.GOLD : Ui.MUTED);
        for (int i = 0; i < lines.size(); i++) {
            g.drawString(font, lines.get(i), x + 8, y + 18 + i * 10, Ui.INK);
        }
        int line = y + 18 + lines.size() * 10 + (lines.isEmpty() ? 0 : 2), bx = x + 8;
        g.drawString(font, font.plainSubstrByWidth(Goals.way(mark.at), CARD - 16), x + 8, line, Ui.MUTED);
        line += 13;
        if (mark.shrine != null) {
            bx += button(g, "Đi tới đây", bx, line, false, mouseX, mouseY, () -> {
                VaeloriaNetwork.sendToServer(new VaeloriaNetwork.Request("travel", mark.shrine));
                onClose();
            }) + 5;
        }
        boolean led = Guide.detour() != null && Guide.detour().at().distanceToSqr(mark.at) < 0.1;
        bx += button(g, led ? "Thôi chỉ đường" : "Chỉ đường", bx, line, led, mouseX, mouseY, () -> {
            if (led) {
                Guide.to(null);
            } else if (mark.quest != null) {
                VaeloriaNetwork.sendToServer(new VaeloriaNetwork.Request("track", mark.quest));
                Guide.to(null);
                onClose();
            } else {
                Guide.to(new Guide.Detour(mark.at, mark.name));
                onClose();
            }
        }) + 5;
        if (mark.pin != null) {
            button(g, "Nhổ cờ", bx, line, false, mouseX, mouseY, () -> {
                Pins.remove(mark.pin);
                picked = null;
            });
        }
    }

    /** Chuột đang ở trên một bảng chứ không phải trên bản đồ. */
    private boolean panels(double x, double y) {
        return x < CARD + 8 && y > cardTop || x > w - 96 && y < FILTERS.length * 14 + 14 || y > h - 24 && x > w - 140;
    }

    private Mark at(double x, double y) {
        Mark best = null;
        double least = 1e9;
        for (Mark mark : marks) {
            double far = Math.hypot(sx(mark.at) - x, sy(mark.at) - (mark.icon == Icon.PIN ? mark.size / 2 : 0) - y) + mark.rank * 0.5;
            if (far < mark.size / 2 + 5 + mark.rank * 0.5 && far < least) {
                least = far;
                best = mark;
            }
        }
        return best;
    }

    // ---- chuột và phím

    private void scale(double by, double x, double y) {
        double before = zoom;
        zoom = Mth.clamp(zoom * by, least(), 5);
        centerX += (x - w / 2.0) * (1 / before - 1 / zoom);
        centerZ += (y - h / 2.0) * (1 / before - 1 / zoom);
        clamp();
    }

    @Override
    boolean press(double x, double y, int button) {
        pressX = x;
        pressY = y;
        moved = false;
        if (button == 1 && !panels(x, y)) {
            Mark mark = at(x, y);
            if (mark != null && mark.pin != null) {
                Pins.remove(mark.pin);
                picked = null;
            } else {
                double wx = MapArt.world(centerX + (x - w / 2.0) / zoom), wz = MapArt.world(centerZ + (y - h / 2.0) / zoom);
                Pins.Pin pin = Pins.add(new Vec3(Math.floor(wx) + 0.5, Math.max(WorldMap.SEA_LEVEL, WorldMap.get().height((int) Math.floor(wx), (int) Math.floor(wz)) + 1), Math.floor(wz) + 0.5));
                if (pin != null) {
                    SHOWN[5] = true;
                    picked = new Mark(Icon.PIN, pin.at(), pin.name(), "", 15, 6, null, null, pin);
                    click();
                }
            }
        }
        return true;
    }

    @Override
    boolean release(double x, double y, int button) {
        if (button == 0 && !moved && !panels(x, y) && Math.hypot(x - pressX, y - pressY) < 4) {
            picked = at(x, y);
        }
        return true;
    }

    @Override
    boolean drag(double x, double y, double dx, double dy) {
        if (panels(pressX, pressY)) {
            return true;
        }
        moved |= Math.hypot(x - pressX, y - pressY) > 3;
        centerX -= dx / zoom;
        centerZ -= dy / zoom;
        clamp();
        return true;
    }

    @Override
    boolean wheel(double x, double y, double amount) {
        scale(Math.pow(1.25, amount), x, y);
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (ClientSetup.MAP.matches(key, scan)) {
            onClose();
            return true;
        }
        if (ClientSetup.JOURNAL.matches(key, scan)) {
            minecraft.setScreen(new JournalScreen(false));
            return true;
        }
        double step = 40 / zoom;
        switch (key) {
            case GLFW.GLFW_KEY_LEFT -> centerX -= step;
            case GLFW.GLFW_KEY_RIGHT -> centerX += step;
            case GLFW.GLFW_KEY_UP -> centerZ -= step;
            case GLFW.GLFW_KEY_DOWN -> centerZ += step;
            case GLFW.GLFW_KEY_EQUAL, GLFW.GLFW_KEY_KP_ADD -> scale(1.25, w / 2.0, h / 2.0);
            case GLFW.GLFW_KEY_MINUS, GLFW.GLFW_KEY_KP_SUBTRACT -> scale(0.8, w / 2.0, h / 2.0);
            default -> {
                return super.keyPressed(key, scan, modifiers);
            }
        }
        return true;
    }
}
