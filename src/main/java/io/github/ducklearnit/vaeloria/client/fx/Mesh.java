package io.github.ducklearnit.vaeloria.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Khối nhiều mặt dựng bằng công thức: các mặt bốn góc, mỗi góc 11 số (vị trí, ảnh, pháp tuyến, màu). Dùng cho khối của phép và cho trượng. */
final class Mesh {
    // ô trong textures/fx/mesh.png
    static final int STONE = 0;
    static final int ICE = 1;
    static final int BARK = 2;
    static final int SOIL = 3;
    static final int LEAF = 4;
    static final int LAVA = 5;
    static final int COPPER = 6;
    static final int GEM = 7;
    static final int CAP = 8;
    static final int STEM = 9;
    static final int RINGS = 10;
    static final int MOSS = 11;
    static final int WOOD = 12;
    static final int METAL = 13;
    static final int BONE = 14;
    static final int LEATHER = 15;

    float[] d = new float[11 * 4 * 64];
    int n;
    /** Trong như băng, pha lê. */
    boolean clear;
    boolean bright;
    /** Gốc ở tâm khối chứ không ở chân. */
    boolean centred;

    void vertex(Vector3f p, float u, float v, int cell, Vector3f normal, int color) {
        if (bright) { // khối tự sáng thì đánh bóng sẵn cho thấy từng mặt
            color = shade(color, 0.86f + 0.3f * (normal.x * 0.45f + normal.y * 0.75f + normal.z * 0.48f));
        }
        if (n + 11 > d.length) {
            d = java.util.Arrays.copyOf(d, d.length * 2);
        }
        d[n++] = p.x;
        d[n++] = p.y;
        d[n++] = p.z;
        d[n++] = (cell % 4 + 0.02f + u * 0.96f) / 4;
        d[n++] = (cell / 4 + 0.02f + v * 0.96f) / 4;
        d[n++] = normal.x;
        d[n++] = normal.y;
        d[n++] = normal.z;
        d[n++] = (color >> 16 & 255) / 255f;
        d[n++] = (color >> 8 & 255) / 255f;
        d[n++] = (color & 255) / 255f;
    }

    void quad(Vector3f a, Vector3f b, Vector3f c, Vector3f e, int cell, int color) {
        Vector3f normal = new Vector3f(b).sub(a).cross(new Vector3f(e).sub(a));
        if (normal.lengthSquared() < 1e-9f) {
            normal = new Vector3f(c).sub(a).cross(new Vector3f(e).sub(a));
        }
        normal.normalize();
        vertex(a, 0, 1, cell, normal, color);
        vertex(b, 1, 1, cell, normal, color);
        vertex(c, 1, 0, cell, normal, color);
        vertex(e, 0, 0, cell, normal, color);
    }

    /** Như {@link #quad} nhưng luôn để mặt sáng quay ra xa điểm {@code from}. */
    void outward(Vector3f a, Vector3f b, Vector3f c, Vector3f e, Vector3f from, int cell, int color) {
        Vector3f normal = new Vector3f(b).sub(a).cross(new Vector3f(e).sub(a));
        if (normal.dot(new Vector3f(a).add(c).mul(0.5f).sub(from)) < 0) {
            quad(b, a, e, c, cell, color);
        } else {
            quad(a, b, c, e, cell, color);
        }
    }

    void tri(Vector3f a, Vector3f b, Vector3f c, int cell, int color) {
        Vector3f normal = new Vector3f(b).sub(a).cross(new Vector3f(c).sub(a)).normalize();
        vertex(a, 0, 1, cell, normal, color);
        vertex(b, 1, 1, cell, normal, color);
        vertex(c, 0.5f, 0, cell, normal, color);
        vertex(c, 0.5f, 0, cell, normal, color);
    }

    /** Trụ nhiều cạnh, có thể thon và nhọn đầu, nghiêng theo (lx, lz). */
    void prism(float x, float y, float z, float h, float r0, float r1, float tip, int sides, float turn, float lx, float lz, int cell, int color, RandomSource random) {
        Vector3f[] low = new Vector3f[sides], high = new Vector3f[sides];
        for (int i = 0; i < sides; i++) {
            float a = turn + i * Mth.TWO_PI / sides, k = 1 + (random.nextFloat() - 0.5f) * 0.3f, c = Mth.cos(a), s = Mth.sin(a), up = h * (1 + (random.nextFloat() - 0.5f) * (tip > 0 ? 0.16f : 0.03f));
            low[i] = new Vector3f(x + c * r0 * k, y, z + s * r0 * k);
            high[i] = new Vector3f(x + c * r1 * k + lx * up, y + up, z + s * r1 * k + lz * up);
        }
        Vector3f top = new Vector3f(x + lx * (h + tip) + (random.nextFloat() - 0.5f) * r1 * 0.4f, y + h + tip, z + lz * (h + tip));
        for (int i = 0; i < sides; i++) {
            int j = (i + 1) % sides, shade = shade(color, 0.86f + 0.24f * random.nextFloat());
            quad(low[j], low[i], high[i], high[j], cell, shade);
            tri(high[j], high[i], top, cell, shade(color, 0.98f + 0.12f * random.nextFloat()));
        }
    }

    /** Tảng đá lởm chởm: khối hai mươi mặt chia nhỏ rồi xô lệch. */
    void rock(float x, float y, float z, float rx, float ry, float rz, float jag, int cell, int color, RandomSource random) {
        float t = (1 + Mth.sqrt(5)) / 2;
        float[][] base = {{-1, t, 0}, {1, t, 0}, {-1, -t, 0}, {1, -t, 0}, {0, -1, t}, {0, 1, t}, {0, -1, -t}, {0, 1, -t}, {t, 0, -1}, {t, 0, 1}, {-t, 0, -1}, {-t, 0, 1}};
        int[][] sides = {{0, 11, 5}, {0, 5, 1}, {0, 1, 7}, {0, 7, 10}, {0, 10, 11}, {1, 5, 9}, {5, 11, 4}, {11, 10, 2}, {10, 7, 6}, {7, 1, 8}, {3, 9, 4}, {3, 4, 2}, {3, 2, 6}, {3, 6, 8}, {3, 8, 9}, {4, 9, 5}, {2, 4, 11}, {6, 2, 10}, {8, 6, 7}, {9, 8, 1}};
        float sx = random.nextFloat() * 9, sy = random.nextFloat() * 9, sz = random.nextFloat() * 9;
        java.util.function.Function<Vector3f, Vector3f> push = p -> {
            p.normalize();
            float q = 1 + jag * (Mth.sin(p.x * 3.1f + sx) * Mth.sin(p.y * 2.7f + sy) + 0.6f * Mth.sin(p.z * 4.3f + sz) * Mth.sin(p.x * 5.1f + sy));
            return new Vector3f(x + p.x * rx * q, y + p.y * ry * q, z + p.z * rz * q);
        };
        for (int[] side : sides) {
            Vector3f a = new Vector3f(base[side[0]]).normalize(), b = new Vector3f(base[side[1]]).normalize(), c = new Vector3f(base[side[2]]).normalize();
            Vector3f ab = new Vector3f(a).add(b), bc = new Vector3f(b).add(c), ca = new Vector3f(c).add(a);
            Vector3f[][] parts = {{a, ab, ca}, {ab, b, bc}, {ca, bc, c}, {ab, bc, ca}};
            for (Vector3f[] part : parts) {
                tri(push.apply(new Vector3f(part[0])), push.apply(new Vector3f(part[1])), push.apply(new Vector3f(part[2])), cell, shade(color, 0.9f + 0.2f * random.nextFloat()));
            }
        }
    }

    /** Ống cong đi qua các điểm, bán kính thay đổi dọc đường. */
    void tube(Vector3f[] p, float r0, float r1, int sides, int cell, int color) {
        Vector3f[][] rings = new Vector3f[p.length][sides];
        for (int i = 0; i < p.length; i++) {
            Vector3f dir = new Vector3f(p[Math.min(i + 1, p.length - 1)]).sub(p[Math.max(0, i - 1)]).normalize();
            Vector3f a = new Vector3f(dir).cross(Math.abs(dir.y) > 0.9f ? new Vector3f(1, 0, 0) : new Vector3f(0, 1, 0)).normalize(), b = new Vector3f(a).cross(dir);
            float t = i / (p.length - 1f), r = Mth.lerp(t, r0, r1);
            for (int j = 0; j < sides; j++) {
                float w = j * Mth.TWO_PI / sides, c = Mth.cos(w) * r, s = Mth.sin(w) * r;
                rings[i][j] = new Vector3f(p[i].x + a.x * c + b.x * s, p[i].y + a.y * c + b.y * s, p[i].z + a.z * c + b.z * s);
            }
        }
        for (int i = 0; i + 1 < p.length; i++) {
            for (int j = 0; j < sides; j++) {
                int k = (j + 1) % sides;
                outward(rings[i][k], rings[i][j], rings[i + 1][j], rings[i + 1][k], p[i], cell, color);
            }
        }
    }

    /** Chùm lá: ba tấm ảnh cắt chéo nhau. */
    void tuft(float x, float y, float z, float r, int color, RandomSource random) {
        for (int i = 0; i < 3; i++) {
            float a = random.nextFloat() * 3 + i * 1.05f, c = Mth.cos(a) * r, s = Mth.sin(a) * r, t = (random.nextFloat() - 0.5f) * r;
            quad(new Vector3f(x - c, y - r * 0.8f, z - s), new Vector3f(x + c, y - r * 0.8f, z + s), new Vector3f(x + c + t, y + r * 0.8f, z + s - t), new Vector3f(x - c + t, y + r * 0.8f, z - s - t), LEAF, shade(color, 0.9f + 0.25f * random.nextFloat()));
        }
    }

    static int shade(int color, float k) {
        return (int) Math.min(255, (color >> 16 & 255) * k) << 16 | (int) Math.min(255, (color >> 8 & 255) * k) << 8 | (int) Math.min(255, (color & 255) * k);
    }

    void put(PoseStack pose, MultiBufferSource buffers, int light) {
        Matrix4f at = pose.last().pose();
        Matrix3f turn = pose.last().normal();
        VertexConsumer out = buffers.getBuffer(clear ? RenderType.entityTranslucent(Shapes.ROCK) : RenderType.entityCutoutNoCull(Shapes.ROCK));
        int shine = bright ? LightTexture.FULL_BRIGHT : LightTexture.pack(Math.max(clear ? 11 : 6, LightTexture.block(light)), LightTexture.sky(light));
        for (int i = 0; i < n; i += 11) {
            out.vertex(at, d[i], d[i + 1], d[i + 2]).color(d[i + 8], d[i + 9], d[i + 10], 1).uv(d[i + 3], d[i + 4]).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(shine);
            if (bright) { // tự sáng thì không có mặt nào tối
                out.normal(0, 1, 0).endVertex();
            } else {
                out.normal(turn, d[i + 5], d[i + 6], d[i + 7]).endVertex();
            }
        }
    }
}
