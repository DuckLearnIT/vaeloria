package io.github.ducklearnit.vaeloria.client;

import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.npc.NpcData;
import io.github.ducklearnit.vaeloria.rpg.RpgData;
import io.github.ducklearnit.vaeloria.story.Travel;
import io.github.ducklearnit.vaeloria.world.WorldMap;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Tờ bản đồ vẽ sẵn, dùng chung cho màn hình bản đồ lớn và bản đồ nhỏ ở góc. */
final class MapArt {
    static final ResourceLocation SHEET = Vaeloria.id("textures/gui/map.png");
    /** Ảnh vuông, mỗi điểm ảnh là 2 khối. */
    static final int PIXELS = WorldMap.SIZE / 2;
    private static final int RADIUS = 34;

    private MapArt() {}

    static float u(double x) {
        return (float) ((x + WorldMap.HALF) / WorldMap.SIZE * PIXELS);
    }

    static void arrow(GuiGraphics g, float x, float y, float yaw, float size) {
        g.pose().pushPose();
        g.pose().translate(x, y, 10);
        g.pose().mulPose(Axis.ZP.rotationDegrees(yaw + 180));
        g.pose().scale(size, size, 1);
        for (int i = 0; i < 5; i++) {
            g.fill(-i / 2 - 1, i - 3, i / 2 + 1, i - 2, 0xFF2A1A0C);
        }
        for (int i = 0; i < 4; i++) {
            g.fill(-(i + 1) / 2, i - 2, (i + 1) / 2 + (i % 2 == 0 ? 1 : 0), i - 1, 0xFFE8483A);
        }
        g.pose().popPose();
    }

    static void shrine(GuiGraphics g, int x, int y, boolean open) {
        int c = open ? 0xFF5AD8D0 : 0xFF8A8478;
        g.fill(x - 3, y - 2, x + 3, y + 3, 0xFF22303A);
        g.fill(x - 2, y - 3, x + 2, y + 4, 0xFF22303A);
        g.fill(x - 1, y - 2, x + 1, y + 2, c);
        g.fill(x - 2, y - 1, x + 2, y + 1, c);
    }

    /** Bản đồ nhỏ góc phải trên, xoay theo hướng bắc cố định. */
    static void mini(GuiGraphics g, Minecraft mc, LocalPlayer player, RpgData data, int width, float partial) {
        int size = RADIUS * 2, x = width - size - 8, y = 8;
        Vec3 at = player.getPosition(partial);
        g.fill(x - 2, y - 2, x + size + 2, y + size + 2, 0xFF2A1E12);
        g.fill(x - 1, y - 1, x + size + 1, y + size + 1, Ui.BRONZE);
        g.fill(x, y, x + size, y + size, 0xFF2C4A5E);
        g.enableScissor(x, y, x + size, y + size);
        float scale = 1;
        g.pose().pushPose();
        g.pose().translate(x + RADIUS - u(at.x) * scale, y + RADIUS - u(at.z) * scale, 0);
        g.pose().scale(scale, scale, 1);
        int left = (int) u(at.x) - RADIUS - 1, top = (int) u(at.z) - RADIUS - 1;
        g.blit(SHEET, left, top, left, top, size + 2, size + 2, PIXELS, PIXELS);
        for (String id : Travel.SHRINES.keySet()) {
            Vec3 where = NpcData.position(id);
            if (where != null) {
                shrine(g, Math.round(u(where.x)), Math.round(u(where.z)), data.places.contains(id));
            }
        }
        g.pose().popPose();
        arrow(g, x + RADIUS, y + RADIUS, player.getViewYRot(partial), 0.8f);
        g.disableScissor();
        Font font = mc.font;
        g.pose().pushPose();
        g.pose().translate(x + size / 2f, y + size + 4, 0);
        g.pose().scale(0.7f, 0.7f, 1);
        String text = Mth.floor(at.x) + ", " + Mth.floor(at.z);
        g.drawString(font, text, -font.width(text) / 2, 0, Ui.MUTED);
        g.pose().popPose();
    }
}
