package io.github.ducklearnit.vaeloria.client;

import io.github.ducklearnit.vaeloria.Vaeloria;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/** Hình nhỏ dùng chung cho bản đồ, dấu nhiệm vụ và la bàn. Thứ tự ô do tools/art/icons.py đặt. */
enum Icon {
    TALK, USE, READ, FIGHT, GO, GIVER, SHRINE, TOWN, CAPITAL, LANDMARK, PIN, PLAYER, SHRINE_SHUT, CONE, MAIN, SIDE, STAR, COIN, ALL, DONE;

    private static final ResourceLocation SHEET = Vaeloria.id("textures/gui/icons.png");
    private static final int CELL = 48;
    private static boolean smooth;

    /** Vẽ giữa điểm (x, y), cạnh {@code size}. */
    void draw(GuiGraphics g, float x, float y, float size) {
        draw(g, x, y, size, 1, 0);
    }

    void draw(GuiGraphics g, float x, float y, float size, float alpha, float turn) {
        if (!smooth) {
            Minecraft.getInstance().getTextureManager().getTexture(SHEET).setFilter(true, false);
            smooth = true;
        }
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        if (turn != 0) {
            g.pose().mulPose(Axis.ZP.rotationDegrees(turn));
        }
        float k = size / CELL;
        g.pose().scale(k, k, 1);
        RenderSystem.enableBlend();
        g.setColor(1, 1, 1, alpha);
        // Nón tầm nhìn xòe ra từ mắt người chơi: đỉnh nón ở mép dưới ô nên lấy mép đó làm tâm xoay.
        g.blit(SHEET, -CELL / 2, this == CONE ? -CELL : -CELL / 2, ordinal() % 8 * CELL, ordinal() / 8 * CELL, CELL, CELL, CELL * 8, CELL * 3);
        g.setColor(1, 1, 1, 1);
        g.pose().popPose();
    }

    /** Dấu nhiệm vụ: viên thoi vàng (cốt truyện) hoặc xanh (việc phụ) với hình việc cần làm ở giữa. */
    static void quest(GuiGraphics g, Goals.Kind kind, boolean main, float x, float y, float size, float alpha) {
        (main ? MAIN : SIDE).draw(g, x, y, size, alpha, 0);
        kind.icon.draw(g, x, y, size * 0.62f, alpha, 0);
    }

    static void reset() {
        smooth = false;
    }
}
