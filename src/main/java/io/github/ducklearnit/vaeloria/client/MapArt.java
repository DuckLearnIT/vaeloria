package io.github.ducklearnit.vaeloria.client;

import com.mojang.blaze3d.systems.RenderSystem;
import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.npc.NpcData;
import io.github.ducklearnit.vaeloria.rpg.RpgData;
import io.github.ducklearnit.vaeloria.story.Quests;
import io.github.ducklearnit.vaeloria.story.Travel;
import io.github.ducklearnit.vaeloria.world.WorldMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Tờ bản đồ vẽ sẵn, dùng chung cho màn hình bản đồ lớn và bản đồ nhỏ ở góc. */
final class MapArt {
    static final ResourceLocation SHEET = Vaeloria.id("textures/gui/map.png");
    /** Cạnh ảnh bản đồ, mỗi điểm ảnh là 2 khối. Lấy theo cỡ thế giới để đổi cỡ map thì không phải sửa ở đây. */
    static final int PIXELS = io.github.ducklearnit.vaeloria.world.WorldMap.SIZE / 2;
    private static final int RADIUS = 42;
    private static boolean smooth;

    private MapArt() {}

    static float u(double x) {
        return (float) ((x + WorldMap.HALF) / WorldMap.SIZE * PIXELS);
    }

    static double world(double u) {
        return u / PIXELS * WorldMap.SIZE - WorldMap.HALF;
    }

    /** Làm mượt ảnh khi phóng to. */
    static void soften() {
        if (!smooth) {
            Minecraft.getInstance().getTextureManager().getTexture(SHEET).setFilter(true, false);
            smooth = true;
        }
    }

    /** Nạp lại gói hình thì ảnh mới phải được làm mượt lại. */
    static void reset() {
        smooth = false;
        Icon.reset();
        Terrain.reset();
    }

    /** Bản đồ nhỏ góc trái trên, hướng bắc cố định. Trả về mép dưới. */
    static int mini(GuiGraphics g, Minecraft mc, LocalPlayer player, RpgData data, int w, float k, float partial) {
        soften();
        Terrain.update(mc);
        // Mỗi khối chiếm số điểm ảnh nguyên trên màn hình và vị trí cũng làm tròn theo điểm ảnh, nhờ vậy hình không nhòe.
        float pixels = Math.max(1, Math.round(k * (float) mc.getWindow().getGuiScale()));
        int per = Math.max(2, Math.round(pixels * 0.67f));
        float block = per / pixels, zoom = block * 2;
        int size = RADIUS * 2, x = 8, y = 8, cx = x + RADIUS, cy = y + RADIUS;
        Vec3 at = player.getPosition(partial);
        double px = Math.floor(at.x * per) / per, pz = Math.floor(at.z * per) / per;
        float mu = u(px), mv = u(pz);
        g.fill(x, y, x + size, y + size, 0xFF2C4A5E);
        g.enableScissor((int) Math.floor(x * k), (int) Math.floor(y * k), (int) Math.ceil((x + size) * k), (int) Math.ceil((y + size) * k));
        int reach = (int) (RADIUS / zoom) + 2, left = (int) mu - reach, top = (int) mv - reach;
        g.pose().pushPose();
        g.pose().translate(cx - mu * zoom, cy - mv * zoom, 0);
        g.pose().scale(zoom, zoom, 1);
        g.blit(SHEET, left, top, left, top, reach * 2 + 1, reach * 2 + 1, PIXELS, PIXELS);
        g.pose().popPose();
        int half = (int) (RADIUS / block) + 2, bx = Mth.floor(px) - half, bz = Mth.floor(pz) - half, wide = half * 2 + 1;
        g.pose().pushPose();
        g.pose().translate((float) (cx + (bx - px) * block), (float) (cy + (bz - pz) * block), 0);
        g.pose().scale(block, block, 1);
        RenderSystem.enableBlend();
        g.blit(Terrain.TEXTURE, 0, 0, bx & Terrain.SIZE - 1, bz & Terrain.SIZE - 1, wide, wide, Terrain.SIZE, Terrain.SIZE);
        g.pose().popPose();
        for (String id : Travel.SHRINES.keySet()) {
            Vec3 where = NpcData.position(id);
            if (where != null) {
                put(g, data.places.contains(id) ? Icon.SHRINE : Icon.SHRINE_SHUT, where, mu, mv, zoom, cx, cy, 9, false);
            }
        }
        for (Pins.Pin pin : Pins.all()) {
            put(g, Icon.PIN, pin.at(), mu, mv, zoom, cx, cy, 9, false);
        }
        for (var entry : Quests.ALL.entrySet()) { // ai đang có việc mới
            if (Quests.offered(data, ClientState::world, entry.getKey())) {
                Vec3 where = QuestHud.giver(data, entry.getValue());
                if (where != null) {
                    put(g, Icon.GIVER, where, mu, mv, zoom, cx, cy, 9, false);
                }
            }
        }
        Goals.Goal goal = Guide.goal();
        Quests.Quest quest = Quests.ALL.get(data.tracked);
        if (goal != null && quest != null) {
            float[] p = edge(goal.at(), mu, mv, zoom, cx, cy);
            Icon.quest(g, goal.kind(), quest.main(), p[0], p[1], 11, 1);
        }
        if (Guide.detour() != null) {
            put(g, Icon.PIN, Guide.detour().at(), mu, mv, zoom, cx, cy, 12, true);
        }
        Icon.CONE.draw(g, cx, cy, 44, 0.8f, player.getViewYRot(partial) + 180);
        Icon.PLAYER.draw(g, cx, cy, 11, 1, player.getViewYRot(partial) + 180);
        g.disableScissor();
        frame(g, mc, x, y, size);
        return y + size + 4;
    }

    /** Khung đồng vẽ đè lên mép bản đồ, góc vàng, chữ B chỉ hướng bắc. */
    private static void frame(GuiGraphics g, Minecraft mc, int x, int y, int size) {
        for (int i = 0; i < 4; i++) { // mép trong tối dần cho bản đồ lõm xuống
            g.renderOutline(x + i, y + i, size - i * 2, size - i * 2, 0x48 - i * 0x12 << 24 | 0x1A120A);
        }
        g.renderOutline(x - 1, y - 1, size + 2, size + 2, 0xFF2A1E12);
        g.renderOutline(x - 2, y - 2, size + 4, size + 4, Ui.BRONZE);
        g.renderOutline(x - 3, y - 3, size + 6, size + 6, 0xFF2A1E12);
        int a = x - 3, b = y - 3, c = x + size + 3, d = y + size + 3;
        for (int i = 0; i < 4; i++) {
            boolean right = i % 2 == 1, low = i > 1;
            g.fill(right ? c - 9 : a, low ? d - 2 : b, right ? c : a + 9, low ? d : b + 2, Ui.GOLD);
            g.fill(right ? c - 2 : a, low ? d - 9 : b, right ? c : a + 2, low ? d : b + 9, Ui.GOLD);
        }
        int cx = x + size / 2;
        g.fill(cx - 6, y - 3, cx + 6, y + 8, Ui.BRONZE);
        g.fill(cx - 5, y - 2, cx + 5, y + 7, 0xFF2A1E12);
        g.drawString(mc.font, "B", cx - mc.font.width("B") / 2, y - 1, Ui.GOLD, false);
    }

    private static float[] edge(Vec3 at, float mu, float mv, float zoom, int cx, int cy) {
        float dx = (u(at.x) - mu) * zoom, dy = (u(at.z) - mv) * zoom, most = Math.max(Math.abs(dx), Math.abs(dy)), k = most > RADIUS - 6 ? (RADIUS - 6) / most : 1;
        return new float[] {cx + dx * k, cy + dy * k};
    }

    private static void put(GuiGraphics g, Icon icon, Vec3 at, float mu, float mv, float zoom, int cx, int cy, float size, boolean stick) {
        float[] p = stick ? edge(at, mu, mv, zoom, cx, cy) : new float[] {cx + (u(at.x) - mu) * zoom, cy + (u(at.z) - mv) * zoom};
        if (Math.abs(p[0] - cx) < RADIUS + size && Math.abs(p[1] - cy) < RADIUS + size) {
            icon.draw(g, p[0], p[1], size);
        }
    }
}
