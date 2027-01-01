package io.github.ducklearnit.vaeloria.client;

import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.npc.NpcData;
import io.github.ducklearnit.vaeloria.rpg.RpgData;
import io.github.ducklearnit.vaeloria.story.Quests;
import io.github.ducklearnit.vaeloria.story.Travel;
import io.github.ducklearnit.vaeloria.world.WorldMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

/** Tờ bản đồ vẽ sẵn, dùng chung cho màn hình bản đồ lớn và bản đồ nhỏ ở góc. */
final class MapArt {
    static final ResourceLocation SHEET = Vaeloria.id("textures/gui/map.png");
    /** Ảnh 1536x1536, mỗi điểm ảnh là 2 khối. */
    static final int PIXELS = 1536;
    private static final int RADIUS = 36;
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
    }

    /** Bản đồ nhỏ góc phải trên, hướng bắc cố định. Trả về mép dưới. */
    static int mini(GuiGraphics g, Minecraft mc, LocalPlayer player, RpgData data, int w, float k, float partial) {
        soften();
        int size = RADIUS * 2, x = w - size - 7, y = 7, cx = x + RADIUS, cy = y + RADIUS;
        Vec3 at = player.getPosition(partial);
        g.fill(x - 2, y - 2, x + size + 2, y + size + 2, 0xFF2A1E12);
        g.fill(x - 1, y - 1, x + size + 1, y + size + 1, Ui.BRONZE);
        g.fill(x, y, x + size, y + size, 0xFF2C4A5E);
        g.enableScissor((int) Math.ceil(x * k), (int) Math.ceil(y * k), (int) ((x + size) * k), (int) ((y + size) * k));
        float zoom = 1.3f, mu = u(at.x), mv = u(at.z);
        int reach = (int) (RADIUS / zoom) + 2, left = (int) mu - reach, top = (int) mv - reach;
        g.pose().pushPose();
        g.pose().translate(cx - mu * zoom, cy - mv * zoom, 0);
        g.pose().scale(zoom, zoom, 1);
        g.blit(SHEET, left, top, left, top, reach * 2 + 1, reach * 2 + 1, PIXELS, PIXELS);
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
        Font font = mc.font;
        String place = font.plainSubstrByWidth(Goals.place(at), 130);
        g.drawString(font, place, w - 7 - font.width(place), y + size + 5, Ui.MUTED);
        return y + size + 16;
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
