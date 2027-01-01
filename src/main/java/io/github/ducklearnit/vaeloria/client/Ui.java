package io.github.ducklearnit.vaeloria.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/** Nét vẽ chung của mọi giao diện: nền đá sẫm, viền đồng, góc vát. */
final class Ui {
    static final int INK = 0xFFF2E9D8;
    static final int MUTED = 0xFFB5A88F;
    static final int GOLD = 0xFFE0B563;
    static final int BRONZE = 0xFF8C6A3A;
    static final int TEAL = 0xFF6FC3C0;
    static final int PANEL = 0xF0191C24;
    static final int PANEL_LOW = 0xF0101218;

    private Ui() {}

    static void panel(GuiGraphics g, int x, int y, int w, int h) {
        g.fillGradient(x + 2, y + 2, x + w - 2, y + h - 2, PANEL, PANEL_LOW);
        g.fill(x + 3, y, x + w - 3, y + 1, BRONZE);
        g.fill(x + 3, y + h - 1, x + w - 3, y + h, BRONZE);
        g.fill(x, y + 3, x + 1, y + h - 3, BRONZE);
        g.fill(x + w - 1, y + 3, x + w, y + h - 3, BRONZE);
        for (int[] c : new int[][] {{x, y, 1, 1}, {x + w, y, -1, 1}, {x, y + h, 1, -1}, {x + w, y + h, -1, -1}}) {
            for (int i = 0; i < 3; i++) {
                int px = c[0] + c[2] * i - (c[2] < 0 ? 1 : 0), py = c[1] + c[3] * (2 - i) - (c[3] < 0 ? 1 : 0);
                g.fill(px, py, px + 1, py + 1, GOLD);
            }
        }
        g.fill(x + 1, y + 3, x + w - 1, y + h - 3, 0);
        g.fill(x + 5, y + 2, x + w - 5, y + 3, 0x30E0B563);
    }

    private static boolean gathering;

    /** Gom các lần vẽ chữ và ô màu liền nhau thành một lượt gửi, cho máy yếu đỡ nặng. Bên trong không được vẽ ảnh bằng blit. */
    static void gather(GuiGraphics g, Runnable draw) {
        gathering = true;
        try {
            g.drawManaged(draw);
        } finally {
            gathering = false;
        }
    }

    /** Vẽ một nét gấp khúc dày {@code wide}, các điểm x, y nhân {@code scale} tính từ (cx, cy). */
    static void stroke(GuiGraphics g, double[] p, float cx, float cy, float scale, float wide, int color) {
        com.mojang.blaze3d.vertex.VertexConsumer out = g.bufferSource().getBuffer(net.minecraft.client.renderer.RenderType.gui());
        org.joml.Matrix4f at = g.pose().last().pose();
        for (int i = 2; i < p.length; i += 2) {
            float x0 = cx + (float) p[i - 2] * scale, y0 = cy + (float) p[i - 1] * scale, x1 = cx + (float) p[i] * scale, y1 = cy + (float) p[i + 1] * scale;
            float length = (float) Math.hypot(x1 - x0, y1 - y0);
            if (length < 1e-3f) {
                continue;
            }
            float ux = (x1 - x0) / length * wide / 2, uy = (y1 - y0) / length * wide / 2;
            // Kéo dài hai đầu nửa bề dày để các đoạn nối liền nhau ở chỗ gập.
            quad(out, at, color, x0 - ux, y0 - uy, x1 + ux, y1 + uy, -uy, ux);
        }
        if (!gathering) {
            g.flush();
        }
    }

    private static void quad(com.mojang.blaze3d.vertex.VertexConsumer out, org.joml.Matrix4f at, int color, float x0, float y0, float x1, float y1, float nx, float ny) {
        out.vertex(at, x0 - nx, y0 - ny, 0).color(color).endVertex();
        out.vertex(at, x0 + nx, y0 + ny, 0).color(color).endVertex();
        out.vertex(at, x1 + nx, y1 + ny, 0).color(color).endVertex();
        out.vertex(at, x1 - nx, y1 - ny, 0).color(color).endVertex();
    }

    /** Nét phép phát sáng: quầng mờ, thân màu, lõi trắng. */
    static void glow(GuiGraphics g, double[] p, float cx, float cy, float scale, float wide, int rgb, int alpha) {
        stroke(g, p, cx, cy, scale, wide * 2.4f, rgb & 0xFFFFFF | alpha / 5 << 24);
        stroke(g, p, cx, cy, scale, wide, rgb & 0xFFFFFF | alpha << 24);
        stroke(g, p, cx, cy, scale, wide * 0.35f, 0xFFFFFF | alpha * 3 / 4 << 24);
    }

    static void circle(GuiGraphics g, float cx, float cy, float r, float wide, int color, int sides, double turn) {
        double[] p = new double[(sides + 1) * 2];
        for (int i = 0; i <= sides; i++) {
            p[i * 2] = Math.cos(turn + i * Math.PI * 2 / sides);
            p[i * 2 + 1] = Math.sin(turn + i * Math.PI * 2 / sides);
        }
        stroke(g, p, cx, cy, r, wide, color);
    }

    /** Cung tròn đầy dần theo chiều kim đồng hồ từ đỉnh. */
    static void arc(GuiGraphics g, float cx, float cy, float r, float wide, int color, float part) {
        int sides = Math.max(1, Math.round(28 * part));
        double[] p = new double[(sides + 1) * 2];
        for (int i = 0; i <= sides; i++) {
            double a = -Math.PI / 2 + Math.PI * 2 * part * i / sides;
            p[i * 2] = Math.cos(a);
            p[i * 2 + 1] = Math.sin(a);
        }
        stroke(g, p, cx, cy, r, wide, color);
    }

    static void bar(GuiGraphics g, int x, int y, int w, int h, float part, int light, int dark) {
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xC0000000);
        g.fill(x, y, x + w, y + h, 0xFF23262E);
        int fill = Math.round(w * Math.max(0, Math.min(1, part)));
        g.fillGradient(x, y, x + fill, y + h, light, dark);
        if (fill > 0) {
            g.fill(x, y, x + fill, y + 1, 0x40FFFFFF);
        }
    }

    /** Mặt nhân vật cắt từ skin, gồm cả lớp tóc và mũ. */
    static void face(GuiGraphics g, ResourceLocation skin, int x, int y, int size) {
        g.blit(skin, x, y, size, size, 8, 8, 8, 8, 64, 64);
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        g.blit(skin, x, y, size, size, 40, 8, 8, 8, 64, 64);
    }

    /** Số giây viết kiểu Việt: 1,5 giây. */
    static String seconds(int ticks) {
        return ticks % 20 == 0 ? ticks / 20 + " giây" : String.format(java.util.Locale.ROOT, "%.1f", ticks / 20f).replace('.', ',') + " giây";
    }

    static void centered(GuiGraphics g, Font font, String text, int x, int y, int color) {
        g.drawString(font, text, x - font.width(text) / 2, y, color);
    }
}
