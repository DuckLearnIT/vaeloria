package io.github.ducklearnit.vaeloria.client.fx;

import static io.github.ducklearnit.vaeloria.client.fx.Mesh.*;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.ducklearnit.vaeloria.combat.Bulwark;
import io.github.ducklearnit.vaeloria.combat.Edge;
import io.github.ducklearnit.vaeloria.item.RpgWeaponBase;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;

/**
 * Hình vũ khí của Tiên Phong. Gốc ở chỗ tay nắm, một đơn vị là một khối.
 * Búa, giáo, rìu, cán chùy dựng theo trục y, mặt đánh về +x. Khiên dựng theo trục y, mặt khiên nhìn về -z. Găng chĩa nắm đấm về +y, mu bàn tay về +x.
 */
public final class Bulks extends BlockEntityWithoutLevelRenderer {
    /** Màu của một bộ: thép, mặt khiên, màu phụ, viền, da quấn, ngọc, gỗ cán. */
    private record Look(String kind, int steel, int field, int other, int trim, int wrap, int gem, int wood) {}

    private static final Map<String, Look> LOOKS = new HashMap<>();
    private static final Map<String, Mesh> MADE = new HashMap<>();
    private static Bulks made;

    static {
        LOOKS.put("rough_bulwark", new Look("rough", 0xA4A8AC, 0x8C8880, 0x6E6A64, 0xB8AA94, 0x7A4E34, 0, 0x9C7448));
        LOOKS.put("solbrook_bulwark", new Look("lantern", 0xC8BEB0, 0xA84A30, 0xD08A40, 0xF0B860, 0x6C3A28, 0xFFB050, 0x8A5434));
        LOOKS.put("whitestone_bulwark", new Look("crown", 0xE8ECF0, 0xF6F2E6, 0x6C90D8, 0xFFDC88, 0x5878C0, 0x8AE8F4, 0xE0D4B8));
        LOOKS.put("willow_tower", new Look("willow", 0xB8BCB8, 0xB08A58, 0x6E8C50, 0xA8A49C, 0x6A4A30, 0, 0xA88050));
        LOOKS.put("whitestone_tower", new Look("sun", 0xECF0F4, 0xF6F2E6, 0x5C80CC, 0xFFDC88, 0x5878C0, 0x8AE8F4, 0xE4D8BC));
        LOOKS.put("yard_gauntlets", new Look("fist", 0xB4B8C0, 0x9CA0A8, 0xC88848, 0xE0A860, 0x74462E, 0, 0));
        LOOKS.put("yard_flail", new Look("flail", 0xA0A4AC, 0x8C9098, 0xC88848, 0xD8A060, 0x7C4A30, 0, 0x8A5C38));
        LOOKS.put("yard_waraxe", new Look("axe", 0xC4C8D0, 0x8C9098, 0xB04838, 0xC89860, 0x7A3A2C, 0, 0x8C6440));
    }

    private Bulks() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    public static Bulks get() {
        return made == null ? made = new Bulks() : made;
    }

    /** @return thứ tự loại vũ khí Tiên Phong trong tay, -1 nếu không phải */
    static int style(ItemStack stack) {
        return stack.getItem() instanceof RpgWeaponBase weapon && Bulwark.is(weapon.styleId()) ? switch (weapon.styleId()) {
            case Bulwark.HAMMER -> Stands.HAMMER;
            case Bulwark.TOWER -> Stands.TOWER;
            case Bulwark.FIST -> Stands.FIST;
            case Bulwark.FLAIL -> Stands.FLAIL;
            default -> Stands.AXE;
        } : -1;
    }

    private static Look look(ItemStack stack) {
        Look k = LOOKS.get(Swords.id(stack));
        return k != null ? k : LOOKS.get(switch (style(stack)) {
            case Stands.HAMMER -> "rough_bulwark";
            case Stands.TOWER -> "willow_tower";
            case Stands.FIST -> "yard_gauntlets";
            case Stands.FLAIL -> "yard_flail";
            default -> "yard_waraxe";
        });
    }

    // ---- dụng cụ dựng khối

    private static Vector3f v(float x, float y, float z) {
        return new Vector3f(x, y, z);
    }

    private static Vector3f[] line(int n, Function<Float, Vector3f> at) {
        Vector3f[] p = new Vector3f[n];
        for (int i = 0; i < n; i++) {
            p[i] = at.apply(i / (n - 1f));
        }
        return p;
    }

    /** Nối các vòng điểm thành một khối kín. */
    private static void loft(Mesh m, Vector3f[][] rings, int cell, int... color) {
        int n = rings[0].length;
        for (int i = 0; i + 1 < rings.length; i++) {
            Vector3f mid = new Vector3f();
            for (int j = 0; j < n; j++) {
                mid.add(rings[i][j]).add(rings[i + 1][j]);
            }
            mid.div(n * 2);
            for (int j = 0; j < n; j++) {
                int k = (j + 1) % n;
                m.outward(rings[i][j], rings[i][k], rings[i + 1][k], rings[i + 1][j], mid, cell, color[i % color.length]);
            }
        }
        for (int end = 0; end < 2; end++) {
            Vector3f[] ring = rings[end == 0 ? 0 : rings.length - 1];
            Vector3f mid = new Vector3f();
            for (Vector3f p : ring) {
                mid.add(p);
            }
            mid.div(n);
            for (int j = 0; j < n; j++) {
                Vector3f a = ring[j], b = ring[(j + 1) % n];
                m.quad(mid, a, b, mid, cell, shade(color[end == 0 ? 0 : (rings.length - 2) % color.length], 1.1f));
            }
        }
    }

    /** Thanh vát cạnh dọc theo trục {@code axis} (0 là x, 1 là y, 2 là z); mỗi bước gồm chỗ trên trục, nửa bề này và nửa bề kia. */
    private static void bar(Mesh m, int axis, float cx, float cy, float cz, float cut, int cell, float[][] steps, int... color) {
        Vector3f[][] rings = new Vector3f[steps.length][8];
        for (int i = 0; i < steps.length; i++) {
            float s = steps[i][0], a = steps[i][1], b = steps[i][2], c = Math.min(cut, Math.min(a, b) * 0.8f);
            float[][] q = {{a, b - c}, {a - c, b}, {c - a, b}, {-a, b - c}, {-a, c - b}, {c - a, -b}, {a - c, -b}, {a, c - b}};
            for (int j = 0; j < 8; j++) {
                rings[i][j] = axis == 0 ? v(cx + s, cy + q[j][0], cz + q[j][1]) : axis == 1 ? v(cx + q[j][0], cy + s, cz + q[j][1]) : v(cx + q[j][0], cy + q[j][1], cz + s);
            }
        }
        loft(m, rings, cell, color);
    }

    /** Quả cầu nhẵn. */
    private static void ball(Mesh m, float x, float y, float z, float r, int cell, int color) {
        int n = r > 0.08f ? 12 : 8, rows = r > 0.08f ? 8 : 5;
        Vector3f mid = v(x, y, z);
        for (int i = 0; i < rows; i++) {
            float a0 = Mth.PI * i / rows - Mth.HALF_PI, a1 = Mth.PI * (i + 1) / rows - Mth.HALF_PI;
            for (int j = 0; j < n; j++) {
                float b0 = j * Mth.TWO_PI / n, b1 = (j + 1) * Mth.TWO_PI / n;
                m.outward(round(mid, r, a0, b0), round(mid, r, a0, b1), round(mid, r, a1, b1), round(mid, r, a1, b0), mid, cell, color);
            }
        }
    }

    private static Vector3f round(Vector3f mid, float r, float up, float turn) {
        return v(mid.x + r * Mth.cos(up) * Mth.cos(turn), mid.y + r * Mth.sin(up), mid.z + r * Mth.cos(up) * Mth.sin(turn));
    }

    /** Thép nóng dần theo lực: từ màu gốc sang đỏ rồi cam sáng. */
    private static int heat(int color, int load) {
        if (load <= 0) {
            return color;
        }
        int[] glow = {0xA85848, 0xC84A2C, 0xE65420, 0xF8641C, 0xFF7A24};
        return Brush.mix(color, glow[Math.min(4, load - 1)], 0.22f + 0.15f * load);
    }

    // ---- búa

    private static Mesh hammer(Look k, int load) {
        Mesh m = new Mesh();
        int steel = heat(k.steel, load), face = heat(shade(k.steel, 1.1f), load), dark = heat(shade(k.steel, 0.62f), load);
        m.tube(new Vector3f[] {v(0, -0.24f, 0), v(0, 0.1f, 0), v(0, 0.56f, 0)}, 0.03f, 0.027f, 8, WOOD, k.wood);
        for (int i = 0; i < 6; i++) { // da quấn
            m.tube(new Vector3f[] {v(0, -0.17f + i * 0.045f, 0), v(0, -0.135f + i * 0.045f, 0)}, 0.039f, 0.037f, 8, LEATHER, i % 2 == 0 ? k.wrap : shade(k.wrap, 1.2f));
        }
        ball(m, 0, -0.25f, 0, 0.046f, METAL, k.trim);
        float y = 0.5f;
        switch (k.kind) {
            case "lantern" -> { // đầu búa tám cạnh, hai má có ô đèn hổ phách
                bar(m, 0, 0, y, 0, 0.045f, METAL, new float[][] {{-0.2f, 0.07f, 0.07f}, {-0.17f, 0.1f, 0.1f}, {-0.12f, 0.1f, 0.1f}, {-0.09f, 0.075f, 0.075f}, {0.09f, 0.075f, 0.075f}, {0.12f, 0.105f, 0.105f}, {0.2f, 0.105f, 0.105f}, {0.225f, 0.085f, 0.085f}}, steel, face, dark, heat(k.other, load), dark, steel, face);
                for (int s = -1; s < 2; s += 2) {
                    m.rock(0, y, s * 0.07f, 0.055f, 0.045f, 0.03f, 0, GEM, k.gem, RandomSource.create(2));
                }
                bar(m, 1, 0, y, 0, 0.02f, METAL, new float[][] {{-0.13f, 0.045f, 0.045f}, {-0.07f, 0.055f, 0.055f}}, k.trim);
                m.tube(line(7, t -> v(0.05f * Mth.sin(t * 3.14f) * (t < 0.5f ? 1 : -1), y + 0.07f + 0.1f * t, 0)), 0.02f, 0.004f, 6, METAL, k.trim);
            }
            case "crown" -> {
                bar(m, 0, 0, y, 0, 0.03f, METAL, new float[][] {{-0.21f, 0.06f, 0.06f}, {-0.19f, 0.095f, 0.095f}, {-0.15f, 0.095f, 0.095f}, {-0.13f, 0.08f, 0.08f}, {0.13f, 0.08f, 0.08f}, {0.15f, 0.1f, 0.1f}, {0.2f, 0.1f, 0.1f}, {0.22f, 0.08f, 0.08f}}, k.trim, k.trim, k.trim, face, k.trim, k.trim, face);
                for (int s = -1; s < 2; s += 2) {
                    m.rock(0, y, s * 0.08f, 0.04f, 0.055f, 0.03f, 0, GEM, k.gem, RandomSource.create(2));
                }
                for (int i = -1; i < 2; i++) { // ba mấu vương miện
                    m.tube(new Vector3f[] {v(i * 0.06f, y + 0.07f, 0), v(i * 0.075f, y + (i == 0 ? 0.2f : 0.15f), 0)}, 0.022f, 0.003f, 6, METAL, k.trim);
                }
                bar(m, 1, 0, y, 0, 0.02f, METAL, new float[][] {{-0.15f, 0.04f, 0.04f}, {-0.08f, 0.055f, 0.055f}}, k.trim);
            }
            default -> { // búa rèn chưa giũa xong, hai má còn vết búa
                bar(m, 0, 0, y, 0, 0.025f, METAL, new float[][] {{-0.2f, 0.035f, 0.075f}, {-0.1f, 0.075f, 0.08f}, {0.1f, 0.08f, 0.08f}, {0.13f, 0.095f, 0.095f}, {0.185f, 0.095f, 0.095f}, {0.205f, 0.08f, 0.08f}}, steel, dark, steel, face, face);
                for (int s = -1; s < 2; s += 2) {
                    bar(m, 1, 0, y - 0.11f, s * 0.05f, 0.005f, METAL, new float[][] {{-0.1f, 0.018f, 0.012f}, {0.05f, 0.024f, 0.034f}}, dark);
                }
                bar(m, 1, 0, y + 0.09f, 0, 0.01f, METAL, new float[][] {{-0.02f, 0.03f, 0.03f}, {0.012f, 0.018f, 0.018f}}, dark);
            }
        }
        return m;
    }

    // ---- khiên

    /** Nửa bề ngang của khiên ở độ cao t, từ chân (0) tới đỉnh (1). */
    private static float half(String kind, float t) {
        return switch (kind) {
            case "willow" -> 0.37f * (t < 0.06f ? 0.86f + t * 2.3f : t > 0.9f ? 1 - (t - 0.9f) * 1.6f : 1);
            case "sun" -> t < 0.45f ? 0.1f + 0.28f * Mth.sin(t / 0.45f * Mth.HALF_PI) : 0.38f * (t > 0.88f ? 1 - (t - 0.88f) * 2.2f : 1);
            default -> t < 0.55f ? 0.03f + 0.35f * Mth.sin(t / 0.55f * Mth.HALF_PI) : 0.38f - 0.03f * (t - 0.55f);
        };
    }

    private static float tall(String kind) {
        return switch (kind) {
            case "willow" -> 1.34f;
            case "sun" -> 1.42f;
            default -> 0.92f;
        };
    }

    private static final class Plate {
        final Look k;
        final float h;
        final float[][] dents;

        Plate(Look k, int worn) {
            this.k = k;
            h = tall(k.kind);
            dents = new float[worn * 3][];
            RandomSource g = RandomSource.create(41);
            for (int i = 0; i < dents.length; i++) {
                dents[i] = new float[] {g.nextFloat() * 1.3f - 0.65f, 0.2f + g.nextFloat() * 0.66f, 0.05f + 0.03f * g.nextFloat()};
            }
        }

        /** Điểm trên mặt khiên: u ngang từ -1 tới 1, t dọc từ 0 tới 1, {@code out} nhô ra trước. */
        Vector3f at(float u, float t, float out) {
            float w = half(k.kind, t), x = u * w, crest = k.kind.equals("willow") ? 0.14f : 0.11f, z = crest * u * u * (w / 0.38f) + (k.kind.equals("willow") ? 0 : 0.05f * (t - 0.6f) * (t - 0.6f));
            float top = k.kind.equals("crown") || k.kind.equals("lantern") || k.kind.equals("rough") ? 0.05f * (1 - Math.abs(u)) * Mth.clamp((t - 0.8f) / 0.2f, 0, 1) : k.kind.equals("sun") ? 0.09f * (1 - u * u) * Mth.clamp((t - 0.85f) / 0.15f, 0, 1) : 0;
            for (float[] d : dents) {
                float du = (u - d[0]) * 0.38f, dt = (t - d[1]) * h, q = 1 - (du * du + dt * dt) / 0.011f;
                if (q > 0) {
                    z += d[2] * q;
                }
            }
            return v(x, (t - 0.52f) * h + top, z - 0.06f - out);
        }

        float dent(float u, float t) {
            float k = 1;
            for (float[] d : dents) {
                float du = (u - d[0]) * 0.38f, dt = (t - d[1]) * h;
                if (du * du + dt * dt < 0.01f) {
                    k = 0.72f;
                }
            }
            return k;
        }
    }

    private static int paint(Look k, float u, float t, RandomSource g) {
        float w = Math.abs(u);
        return switch (k.kind) {
            case "willow" -> shade(Math.floorMod((int) Math.floor((u + 1) * 3.5f), 2) == 0 ? k.field : shade(k.field, 0.84f), 0.94f + 0.12f * g.nextFloat());
            case "lantern" -> w < 0.16f || t > 0.64f && t < 0.76f ? k.other : shade(k.field, 0.94f + 0.1f * g.nextFloat());
            case "crown" -> u * (t - 0.5f) > 0 ? k.field : k.other;
            case "sun" -> w > 0.68f || t < 0.2f ? k.other : k.field;
            default -> shade(u < 0.1f ? k.field : k.other, 0.78f + 0.44f * g.nextFloat()); // nửa đã nện phẳng, nửa còn thô
        };
    }

    private static Mesh shield(Look k, int worn, int scars, int load) {
        Mesh m = new Mesh();
        Plate p = new Plate(k, worn);
        RandomSource g = RandomSource.create(7);
        int nu = k.kind.equals("willow") ? 14 : 12, nt = p.h > 1 ? 18 : 14, front = k.kind.equals("willow") ? WOOD : METAL;
        for (int j = 0; j < nt; j++) {
            for (int i = 0; i < nu; i++) {
                float u0 = i * 2f / nu - 1, u1 = (i + 1) * 2f / nu - 1, t0 = j / (float) nt, t1 = (j + 1) / (float) nt, u = (u0 + u1) / 2, t = (t0 + t1) / 2;
                int color = shade(paint(k, u, t, g), p.dent(u, t));
                float hot = load * Mth.clamp(1 - Mth.sqrt(u * u * 0.3f + (t - 0.55f) * (t - 0.55f) * 2.4f) * 1.5f, 0, 1);
                m.outward(p.at(u0, t0, 0), p.at(u1, t0, 0), p.at(u1, t1, 0), p.at(u0, t1, 0), v(0, 0, 1), front, hot > 0.5f && front == METAL ? heat(color, Math.round(hot)) : color);
                m.outward(p.at(u0, t0, -0.03f), p.at(u1, t0, -0.03f), p.at(u1, t1, -0.03f), p.at(u0, t1, -0.03f), v(0, 0, -1), WOOD, shade(0x8A6644, 0.9f + 0.14f * (i % 2)));
            }
        }
        // viền chạy quanh mép
        int rim = heat(k.trim, load / 2);
        boolean half = k.kind.equals("rough");
        for (int s = -1; s < 2; s += 2) {
            int side = s;
            if (half && s > 0) { // mép bên này bác thợ chưa kịp bọc
                continue;
            }
            m.tube(line(18, t -> p.at(side, t, -0.012f)), 0.021f, 0.021f, 6, half ? LEATHER : METAL, half ? k.wrap : rim);
        }
        m.tube(line(11, t -> p.at(t * 2 - 1, 1, -0.012f)), 0.021f, 0.021f, 6, METAL, rim);
        if (k.kind.equals("willow")) {
            m.tube(line(9, t -> p.at(t * 2 - 1, 0, -0.012f)), 0.024f, 0.024f, 6, METAL, rim);
        }
        emblem(m, p, k, load);
        for (int i = 0; i < scars; i++) { // vết của boss: rãnh sáng chéo mặt khiên, mép cong lên
            RandomSource at = RandomSource.create(90 + i);
            float u = at.nextFloat() * 1.1f - 0.55f, t = 0.3f + at.nextFloat() * 0.45f, du = (0.25f + 0.2f * at.nextFloat()) * (i % 2 == 0 ? 1 : -1), dt = 0.12f + 0.08f * at.nextFloat();
            m.tube(line(7, q -> p.at(u + du * (q - 0.5f) * 2, t + dt * (q - 0.5f) * 2, 0.004f)), 0.013f, 0.004f, 4, LAVA, 0x50403C);
            m.tube(line(7, q -> p.at(u + du * (q - 0.5f) * 2 + 0.035f, t + dt * (q - 0.5f) * 2, 0.007f)), 0.007f, 0.002f, 4, METAL, 0xF0F0F0);
        }
        // quai nắm phía sau
        for (float y : new float[] {-0.1f, 0.1f}) {
            m.tube(line(7, t -> v(0.13f * Mth.cos(t * 3.14f), y, -0.01f + 0.085f * Mth.sin(t * 3.14f))), 0.017f, 0.017f, 5, LEATHER, k.wrap);
        }
        return m;
    }

    /** Hình nổi trên mặt khiên. */
    private static void emblem(Mesh m, Plate p, Look k, int load) {
        int gold = heat(k.trim, load / 2);
        switch (k.kind) {
            case "lantern" -> { // lá phong quanh ngọn đèn
                float[] leaf = {0, -0.62f, 0.05f, -0.3f, 0.38f, -0.42f, 0.3f, -0.18f, 0.72f, 0.02f, 0.52f, 0.12f, 0.6f, 0.38f, 0.26f, 0.26f, 0.2f, 0.56f, 0, 0.86f};
                for (int s = -1; s < 2; s += 2) {
                    Vector3f[] edge = new Vector3f[leaf.length / 2];
                    for (int i = 0; i < edge.length; i++) {
                        edge[i] = p.at(s * leaf[i * 2] * 0.78f, 0.56f + leaf[i * 2 + 1] * 0.3f, 0.008f);
                    }
                    m.tube(edge, 0.013f, 0.013f, 5, METAL, gold);
                }
                m.tube(new Vector3f[] {p.at(0, 0.34f, 0.006f), p.at(0, 0.2f, 0.006f)}, 0.014f, 0.008f, 5, METAL, gold);
                Vector3f c = p.at(0, 0.57f, 0.02f);
                m.rock(c.x, c.y, c.z, 0.062f, 0.08f, 0.04f, 0, GEM, heat(k.gem, load), RandomSource.create(2));
                m.tube(line(13, t -> v(c.x + 0.075f * Mth.cos(t * 6.29f), c.y + 0.094f * Mth.sin(t * 6.29f), c.z + 0.008f)), 0.013f, 0.013f, 5, METAL, gold);
            }
            case "crown", "sun" -> {
                float y = k.kind.equals("sun") ? 0.62f : 0.57f, tall = p.h;
                Vector3f c = p.at(0, y, 0.02f);
                for (int i = 0; i < 12; i++) { // tia nắng dài ngắn xen nhau
                    float a = i * Mth.PI / 6, r0 = 0.085f, r1 = i % 2 == 0 ? i % 6 == 3 ? 0.27f : 0.21f : 0.15f;
                    m.tube(new Vector3f[] {p.at(r0 * Mth.cos(a) / 0.37f, y + r0 * Mth.sin(a) / tall, 0.006f), p.at(r1 * Mth.cos(a) / 0.37f, y + r1 * Mth.sin(a) / tall, 0.004f)}, 0.015f, 0.003f, 5, METAL, gold);
                }
                m.rock(c.x, c.y, c.z, 0.056f, 0.056f, 0.036f, 0, GEM, heat(k.gem, load), RandomSource.create(2));
                m.tube(line(13, t -> v(c.x + 0.07f * Mth.cos(t * 6.29f), c.y + 0.07f * Mth.sin(t * 6.29f), c.z + 0.008f)), 0.014f, 0.014f, 5, METAL, gold);
                if (k.kind.equals("sun")) { // gờ giữa và hai dải chạy dọc
                    m.tube(new Vector3f[] {p.at(0, 0.4f, 0.006f), p.at(0, 0.02f, 0.006f)}, 0.02f, 0.008f, 5, METAL, gold);
                    for (int s = -1; s < 2; s += 2) {
                        int side = s;
                        m.tube(line(9, t -> p.at(side * 0.68f, 0.2f + 0.72f * t, 0.004f)), 0.009f, 0.009f, 4, METAL, gold);
                    }
                }
            }
            case "willow" -> { // đai sắt, đinh tán và nhánh liễu rủ
                for (float y : new float[] {0.16f, 0.84f}) {
                    for (float d : new float[] {-0.022f, 0, 0.022f}) {
                        m.tube(line(11, t -> p.at(t * 2 - 1, y + d, 0.002f)), 0.017f, 0.017f, 5, METAL, k.trim);
                    }
                    for (int i = 0; i < 5; i++) {
                        Vector3f c = p.at(i * 0.45f - 0.9f, y, 0.016f);
                        ball(m, c.x, c.y, c.z, 0.017f, METAL, shade(k.trim, 1.25f));
                    }
                }
                for (int i = -1; i < 2; i++) {
                    int s = i;
                    m.tube(line(9, t -> p.at(s * 0.52f * Mth.sin(t * 1.9f), 0.76f - (s == 0 ? 0.5f : 0.44f) * t, 0.007f)), 0.011f, 0.005f, 4, LEAF, k.other);
                    for (int j = 1; j < 7; j++) {
                        float t = j / 7f, u = s * 0.52f * Mth.sin(t * 1.9f), y = 0.76f - (s == 0 ? 0.5f : 0.44f) * t;
                        for (int q = -1; q < 2; q += 2) {
                            m.tube(new Vector3f[] {p.at(u, y, 0.007f), p.at(u + q * 0.1f, y - 0.035f, 0.01f), p.at(u + q * 0.13f, y - 0.07f, 0.005f)}, 0.013f, 0.002f, 4, LEAF, shade(k.other, 1.25f));
                        }
                    }
                }
                Vector3f c = p.at(0, 0.5f, 0.01f);
                ball(m, c.x, c.y, c.z + 0.02f, 0.075f, METAL, heat(k.steel, load));
            }
            default -> { // khiên rèn dở: nẹp chữ thập, đinh tán to, núm giữa
                m.tube(line(9, t -> p.at(0, 0.14f + 0.78f * t, 0.004f)), 0.022f, 0.022f, 4, METAL, heat(k.other, load));
                m.tube(line(9, t -> p.at(t * 1.5f - 0.9f, 0.66f, 0.006f)), 0.022f, 0.022f, 4, METAL, heat(k.other, load));
                Vector3f c = p.at(0, 0.66f, 0.015f);
                ball(m, c.x, c.y, c.z + 0.03f, 0.085f, METAL, heat(k.trim, load));
                for (int i = 0; i < 7; i++) {
                    Vector3f q = i < 3 ? p.at(0, 0.22f + i * 0.13f, 0.024f) : p.at(new float[] {-0.78f, -0.4f, 0.36f, 0}[i - 3], i == 6 ? 0.84f : 0.66f, 0.024f);
                    ball(m, q.x, q.y, q.z, 0.019f, METAL, shade(k.trim, 1.2f));
                }
            }
        }
    }

    // ---- giáo

    private static Mesh spear(Look k, int load) {
        Mesh m = new Mesh();
        m.tube(new Vector3f[] {v(0, -0.82f, 0), v(0, 0, 0), v(0, 0.72f, 0)}, 0.021f, 0.019f, 7, WOOD, k.wood);
        m.tube(new Vector3f[] {v(0, -0.9f, 0), v(0, -0.78f, 0)}, 0.004f, 0.028f, 7, METAL, k.trim);
        for (int i = 0; i < 5; i++) {
            m.tube(new Vector3f[] {v(0, -0.12f + i * 0.05f, 0), v(0, -0.08f + i * 0.05f, 0)}, 0.029f, 0.027f, 7, LEATHER, i % 2 == 0 ? k.wrap : shade(k.wrap, 1.2f));
        }
        m.tube(new Vector3f[] {v(0, 0.62f, 0), v(0, 0.76f, 0), v(0, 0.8f, 0)}, 0.033f, 0.022f, 7, METAL, k.trim);
        boolean sun = k.kind.equals("sun");
        int steel = heat(k.steel, load);
        float[][] blade = sun ? new float[][] {{0.78f, 0.02f}, {0.84f, 0.085f}, {0.9f, 0.055f}, {1.0f, 0.06f}, {1.2f, 0.002f}} : new float[][] {{0.78f, 0.018f}, {0.88f, 0.066f}, {0.98f, 0.05f}, {1.14f, 0.002f}};
        for (int i = 0; i + 1 < blade.length; i++) {
            for (int s = -1; s < 2; s += 2) {
                for (int q = -1; q < 2; q += 2) {
                    float y0 = blade[i][0], y1 = blade[i + 1][0], t0 = 0.018f * (1 - i / 5f), t1 = 0.018f * (1 - (i + 1) / 5f);
                    m.outward(v(0, y0, q * t0), v(s * blade[i][1], y0, 0), v(s * blade[i + 1][1], y1, 0), v(0, y1, q * t1), v(0, (y0 + y1) / 2, 0), METAL, shade(steel, s * q > 0 ? 1.1f : 0.86f));
                }
            }
        }
        if (sun) {
            m.rock(0, 0.8f, 0, 0.03f, 0.04f, 0.045f, 0, GEM, k.gem, RandomSource.create(2));
        }
        for (int s = -1; s < 2; s += 2) { // dải vải buộc dưới mũi
            int side = s;
            m.tube(line(7, t -> v(side * (0.02f + 0.07f * t), 0.64f - 0.24f * t, 0.03f * Mth.sin(t * 5))), 0.013f, 0.006f, 4, LEATHER, sun ? k.other : 0xB84C38);
        }
        return m;
    }

    // ---- găng sắt

    private static Mesh fist(Look k, int load, boolean left) {
        Mesh m = new Mesh();
        int steel = heat(k.steel, load), plate = heat(k.field, load), brass = heat(k.trim, load / 2);
        m.tube(new Vector3f[] {v(0, -0.5f, 0), v(0, -0.34f, 0), v(0, -0.12f, 0)}, 0.165f, 0.135f, 10, LEATHER, k.wrap);
        bar(m, 1, 0, 0, 0, 0.055f, METAL, new float[][] {{-0.5f, 0.19f, 0.19f}, {-0.44f, 0.172f, 0.172f}, {-0.2f, 0.145f, 0.145f}, {-0.16f, 0.158f, 0.158f}, {-0.12f, 0.158f, 0.158f}, {-0.1f, 0.14f, 0.14f}}, brass, plate, steel, brass, steel);
        bar(m, 1, 0, 0, 0, 0.045f, METAL, new float[][] {{-0.1f, 0.13f, 0.145f}, {-0.02f, 0.155f, 0.165f}, {0.13f, 0.15f, 0.168f}, {0.17f, 0.12f, 0.15f}}, plate, steel, steel);
        for (int i = 0; i < 4; i++) { // đốt ngón tay, mỗi ngón một núm đồng
            float z = -0.117f + i * 0.078f;
            bar(m, 1, -0.035f, 0, z, 0.012f, METAL, new float[][] {{0.14f, 0.1f, 0.034f}, {0.19f, 0.1f, 0.034f}, {0.21f, 0.08f, 0.024f}}, steel, shade(steel, 1.15f));
            ball(m, 0.1f, 0.18f, z, 0.043f, METAL, brass);
            m.tube(new Vector3f[] {v(0.1f, 0.19f, z), v(0.12f, 0.255f, z)}, 0.027f, 0.006f, 5, METAL, shade(steel, 1.2f));
        }
        for (int i = 0; i < 3; i++) { // vảy trên mu bàn tay
            bar(m, 1, 0.155f, -0.08f + i * 0.072f, 0, 0.01f, METAL, new float[][] {{0, 0.012f, 0.13f}, {0.075f, 0.022f, 0.122f - 0.006f * i}}, i % 2 == 0 ? plate : steel);
        }
        int s = left ? -1 : 1;
        m.tube(new Vector3f[] {v(-0.05f, -0.06f, -s * 0.16f), v(-0.1f, 0.06f, -s * 0.185f), v(-0.13f, 0.14f, -s * 0.13f)}, 0.05f, 0.04f, 7, METAL, steel);
        return m;
    }

    // ---- xích chùy

    private static Mesh handle(Look k) {
        Mesh m = new Mesh();
        m.tube(new Vector3f[] {v(0, -0.3f, 0), v(0, 0.1f, 0), v(0, 0.4f, 0)}, 0.031f, 0.027f, 8, WOOD, k.wood);
        for (int i = 0; i < 7; i++) {
            m.tube(new Vector3f[] {v(0, -0.2f + i * 0.045f, 0), v(0, -0.163f + i * 0.045f, 0)}, 0.039f, 0.037f, 8, LEATHER, i % 2 == 0 ? k.wrap : shade(k.wrap, 1.25f));
        }
        ball(m, 0, -0.31f, 0, 0.045f, METAL, k.trim);
        bar(m, 1, 0, 0, 0, 0.015f, METAL, new float[][] {{0.32f, 0.036f, 0.036f}, {0.35f, 0.045f, 0.045f}, {0.39f, 0.045f, 0.045f}, {0.42f, 0.028f, 0.028f}}, k.trim, k.steel, k.trim);
        return m;
    }

    private static Mesh link(Look k, int load) {
        Mesh m = new Mesh();
        m.tube(line(11, t -> v(0.026f * Mth.cos(t * 6.29f), 0.048f * Mth.sin(t * 6.29f), 0)), 0.0105f, 0.0105f, 5, METAL, heat(k.steel, load));
        return m;
    }

    private static Mesh head(Look k, int load) {
        Mesh m = new Mesh();
        int steel = heat(k.field, load);
        ball(m, 0, 0, 0, 0.125f, METAL, steel);
        m.tube(line(15, t -> v(0.126f * Mth.cos(t * 6.29f), 0, 0.126f * Mth.sin(t * 6.29f))), 0.018f, 0.018f, 5, METAL, heat(k.trim, load / 2));
        for (int i = 0; i < 16; i++) {
            float y = 1 - 2 * (i + 0.5f) / 16, r = Mth.sqrt(1 - y * y), a = i * 2.4f;
            Vector3f way = v(r * Mth.cos(a), y, r * Mth.sin(a));
            m.tube(new Vector3f[] {new Vector3f(way).mul(0.1f), new Vector3f(way).mul(0.2f)}, 0.034f, 0.002f, 5, METAL, heat(shade(k.steel, 1.15f), load));
        }
        return m;
    }

    /** Xích chùy: cán, dây xích cong từ đầu cán tới chùy theo hướng {@code way} (hệ của cán), dài {@code far}. */
    static void flail(ItemStack stack, int load, Vector3f way, float far, boolean gone, PoseStack pose, MultiBufferSource buffers, int light) {
        Look k = look(stack);
        make("can" + k.kind, () -> handle(k)).put(pose, buffers, light);
        if (gone) {
            return;
        }
        Vector3f from = v(0, 0.42f, 0), bend = v(0, 0.42f + far * 0.22f, 0), to = new Vector3f(way).normalize().mul(far).add(from);
        links(k, load, from, bend, to, Math.max(5, Math.round(far / 0.076f)), pose, buffers, light);
        pose.pushPose();
        pose.translate(to.x, to.y, to.z);
        pose.mulPose(new org.joml.Quaternionf().rotationTo(v(0, 1, 0), new Vector3f(way).normalize()));
        pose.translate(0, 0.12, 0);
        make("chuy" + load, () -> head(k, load)).put(pose, buffers, light);
        pose.popPose();
    }

    private static void links(Look k, int load, Vector3f from, Vector3f bend, Vector3f to, int n, PoseStack pose, MultiBufferSource buffers, int light) {
        Mesh link = make("mat" + load, () -> link(k, load));
        Vector3f old = new Vector3f(from);
        for (int i = 1; i <= n; i++) {
            float t = i / (float) n, q = 1 - t;
            Vector3f at = new Vector3f(from).mul(q * q).add(new Vector3f(bend).mul(2 * q * t)).add(new Vector3f(to).mul(t * t)), mid = new Vector3f(old).add(at).mul(0.5f), step = new Vector3f(at).sub(old);
            pose.pushPose();
            pose.translate(mid.x, mid.y, mid.z);
            pose.mulPose(new org.joml.Quaternionf().rotationTo(v(0, 1, 0), new Vector3f(step).normalize()));
            if (i % 2 == 0) {
                pose.mulPose(Axis.YP.rotationDegrees(90));
            }
            pose.scale(1, Math.max(0.5f, step.length() / 0.074f), 1);
            link.put(pose, buffers, light);
            pose.popPose();
            old = at;
        }
    }

    /** Dây xích căng giữa hai điểm, gọi lúc chùy đang bay. */
    static void chain(Vector3f to, PoseStack pose, MultiBufferSource buffers, int light) {
        Look k = LOOKS.get("yard_flail");
        float far = to.length();
        links(k, 0, v(0, 0, 0), new Vector3f(to).mul(0.5f).add(0, -far * 0.05f, 0), to, Mth.clamp(Math.round(far / 0.13f), 4, 90), pose, buffers, light);
        pose.pushPose();
        pose.translate(to.x, to.y, to.z);
        make("chuy0", () -> head(k, 0)).put(pose, buffers, light);
        pose.popPose();
    }

    // ---- rìu

    private static Mesh axe(Look k, int rage) {
        Mesh m = new Mesh();
        m.tube(line(9, t -> v(0.03f * Mth.sin(t * 5), -0.5f + 1.3f * t, 0)), 0.034f, 0.029f, 8, WOOD, k.wood);
        for (int i = 0; i < 5; i++) {
            for (float y : new float[] {-0.34f, 0.1f}) {
                float t = (y + i * 0.045f + 0.5f) / 1.3f, x = 0.03f * Mth.sin(t * 5);
                m.tube(new Vector3f[] {v(x, y + i * 0.045f, 0), v(x, y + 0.037f + i * 0.045f, 0)}, 0.042f, 0.04f, 8, LEATHER, i % 2 == 0 ? k.wrap : shade(k.wrap, 1.25f));
            }
        }
        ball(m, 0, -0.51f, 0, 0.052f, METAL, k.trim);
        float cy = 0.62f;
        int steel = blood(k.steel, rage), dark = blood(k.field, rage);
        bar(m, 1, -0.01f, cy, 0, 0.02f, METAL, new float[][] {{-0.14f, 0.045f, 0.045f}, {-0.1f, 0.06f, 0.055f}, {0.1f, 0.06f, 0.055f}, {0.14f, 0.045f, 0.045f}}, k.trim, dark, k.trim);
        int n = 14;
        for (int i = 0; i < n; i++) { // lưỡi lớn hình trăng
            float[] a = crescent(i / (float) n), b = crescent((i + 1) / (float) n);
            for (int q = -1; q < 2; q += 2) {
                float[] w = {0, 0.5f, 0.86f, 1}, thick = {0.042f, 0.026f, 0.017f, 0.001f};
                for (int j = 0; j < 3; j++) {
                    Vector3f p0 = v(Mth.lerp(w[j], a[0], a[2]), cy + Mth.lerp(w[j], a[1], a[3]), q * thick[j]), p1 = v(Mth.lerp(w[j + 1], a[0], a[2]), cy + Mth.lerp(w[j + 1], a[1], a[3]), q * thick[j + 1]);
                    Vector3f p2 = v(Mth.lerp(w[j + 1], b[0], b[2]), cy + Mth.lerp(w[j + 1], b[1], b[3]), q * thick[j + 1]), p3 = v(Mth.lerp(w[j], b[0], b[2]), cy + Mth.lerp(w[j], b[1], b[3]), q * thick[j]);
                    m.outward(p0, p1, p2, p3, v(0.15f, cy, 0), METAL, j == 2 ? shade(steel, 1.25f) : j == 1 ? steel : dark);
                }
            }
        }
        for (int q = -1; q < 2; q += 2) { // đường khắc trên má rìu
            int s = q;
            m.tube(line(9, t -> v(0.14f + 0.07f * Mth.sin(t * 3.14f), cy - 0.11f + 0.22f * t, s * 0.034f)), 0.008f, 0.008f, 4, rage > 0 ? LAVA : METAL, rage > 0 ? 0xFF5030 : k.other);
        }
        bar(m, 0, -0.1f, cy, 0, 0.015f, METAL, new float[][] {{-0.17f, 0.008f, 0.006f}, {-0.05f, 0.055f, 0.03f}, {0.06f, 0.07f, 0.045f}}, steel, dark);
        m.tube(new Vector3f[] {v(0, cy + 0.14f, 0), v(0, cy + 0.27f, 0)}, 0.03f, 0.003f, 6, METAL, steel);
        for (int s = -1; s < 2; s += 2) {
            int side = s;
            m.tube(line(7, t -> v(-0.03f - 0.03f * t, cy - 0.15f - 0.22f * t, side * (0.035f + 0.03f * Mth.sin(t * 4)))), 0.014f, 0.006f, 4, LEATHER, k.other);
        }
        return m;
    }

    private static int blood(int color, int rage) {
        return rage <= 0 ? color : Brush.mix(color, 0xE83820, 0.1f + 0.12f * rage);
    }

    /** Một lát cắt của lưỡi rìu: gốc x, y rồi mép x, y. */
    private static float[] crescent(float t) {
        float a = (t * 2 - 1) * 1.15f, y = (t * 2 - 1);
        return new float[] {0.04f, y * 0.085f, 0.05f + 0.33f * Mth.cos(a * 0.86f), 0.34f * Mth.sin(a) * (y < 0 ? 1.12f : 0.94f)};
    }

    // ---- gọi từ ngoài

    private static Mesh make(String key, java.util.function.Supplier<Mesh> how) {
        Mesh m = MADE.get(key);
        if (m == null) {
            MADE.put(key, m = how.get());
        }
        return m;
    }

    static void hammer(ItemStack stack, int load, PoseStack pose, MultiBufferSource buffers, int light) {
        Look k = look(stack);
        make("bua" + k.kind + load, () -> hammer(k, load)).put(pose, buffers, light);
    }

    static void spear(ItemStack stack, int load, PoseStack pose, MultiBufferSource buffers, int light) {
        Look k = look(stack);
        make("giao" + k.kind + load, () -> spear(k, load)).put(pose, buffers, light);
    }

    static void shield(ItemStack stack, int load, PoseStack pose, MultiBufferSource buffers, int light) {
        Look k = look(stack);
        float left = Edge.has(stack) ? Edge.left(stack) : 1;
        int worn = left > 0.8f ? 0 : left > 0.55f ? 1 : left > 0.3f ? 2 : 3, scars = Edge.scars(stack);
        make("khien" + k.kind + worn + "_" + scars + "_" + load, () -> shield(k, worn, scars, load)).put(pose, buffers, light);
    }

    static void fist(ItemStack stack, int load, boolean left, PoseStack pose, MultiBufferSource buffers, int light) {
        Look k = look(stack);
        make("gang" + load + left, () -> fist(k, load, left)).put(pose, buffers, light);
    }

    static void axe(ItemStack stack, int rage, PoseStack pose, MultiBufferSource buffers, int light) {
        Look k = look(stack);
        make("riu" + rage, () -> axe(k, rage)).put(pose, buffers, light);
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (Motion.live != null && (context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND)) {
            return; // Arms vẽ thay
        }
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        boolean flat = context == ItemDisplayContext.GUI || context == ItemDisplayContext.FIXED || context == ItemDisplayContext.GROUND;
        int style = style(stack);
        float size = switch (style) {
            case Stands.HAMMER -> 0.92f;
            case Stands.TOWER -> 0.66f;
            case Stands.FIST -> 1.15f;
            case Stands.FLAIL -> 0.86f;
            default -> 0.74f;
        };
        if (!flat) {
            size *= 0.8f;
        }
        pose.scale(size, size, size);
        switch (style) {
            case Stands.HAMMER, Stands.TOWER -> {
                pose.pushPose(); // vũ khí chéo phía sau khiên
                pose.translate(0, style == Stands.HAMMER ? -0.16 : 0, -0.16);
                pose.mulPose(Axis.ZP.rotationDegrees(style == Stands.HAMMER ? -40 : -34));
                if (style == Stands.HAMMER) {
                    pose.translate(0, 0.08, 0);
                    hammer(stack, 0, pose, buffers, light);
                } else {
                    spear(stack, 0, pose, buffers, light);
                }
                pose.popPose();
                pose.mulPose(Axis.YP.rotationDegrees(180 - 16));
                pose.scale(0.9f, 0.9f, 0.9f);
                shield(stack, 0, pose, buffers, light);
            }
            case Stands.FIST -> {
                for (int s = -1; s < 2; s += 2) {
                    pose.pushPose();
                    pose.translate(s * 0.17, 0.08 - s * 0.03, s * 0.1);
                    pose.mulPose(Axis.ZP.rotationDegrees(s * 16));
                    pose.mulPose(Axis.YP.rotationDegrees(-90 + s * 20));
                    pose.scale(0.82f, 0.82f, 0.82f);
                    fist(stack, 0, s < 0, pose, buffers, light);
                    pose.popPose();
                }
            }
            case Stands.FLAIL -> {
                pose.mulPose(Axis.ZP.rotationDegrees(34));
                pose.translate(0.02, -0.06, 0);
                flail(stack, 0, v(0.72f, -0.62f, 0), 0.36f, false, pose, buffers, light);
            }
            default -> {
                pose.mulPose(Axis.ZP.rotationDegrees(-38));
                pose.translate(-0.08, -0.16, 0);
                axe(stack, 0, pose, buffers, light);
            }
        }
        pose.popPose();
    }

    public static boolean is(ItemStack stack) {
        return style(stack) >= 0;
    }
}
