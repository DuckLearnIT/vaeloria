package io.github.ducklearnit.vaeloria.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.github.ducklearnit.vaeloria.item.RpgWeaponBase;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import static io.github.ducklearnit.vaeloria.client.fx.Mesh.*;

/**
 * Hình năm loại kiếm. Gốc tọa độ ở chỗ tay nắm, trục y dọc theo lưỡi, bản lưỡi nằm trong mặt phẳng xy, một đơn vị là một khối.
 */
public final class Swords extends BlockEntityWithoutLevelRenderer {
    /** Dáng riêng của từng thanh. {@code len} và {@code wide} là dài và rộng của lưỡi, {@code hue} là màu sáng, 0 là không sáng. */
    record Look(String kind, float len, float wide, int steel, int edge, int guard, int grip, int hue, int gem) {}

    private static final Map<String, Look> LOOKS = new HashMap<>();
    private static final Map<String, Mesh> MADE = new HashMap<>();
    private static Swords made;

    static {
        LOOKS.put("apprentice_sword", new Look("long", 1.02f, 0.052f, 0xB4B8BC, 0xF0F4F6, 0x8A6A48, 0xA87850, 0, 0));
        LOOKS.put("solbrook_blade", new Look("lantern", 1.1f, 0.058f, 0xB8C4CC, 0xFFF4E4, 0xE0985C, 0xC05844, 0xFF9A40, 0xFFA040));
        LOOKS.put("whitestone_sword", new Look("crown", 1.16f, 0.06f, 0xF0EEE6, 0xFFFFFF, 0xFFDC88, 0x6C90D8, 0x8AE8F4, 0x8AE8F4));
        LOOKS.put("deserter_cleaver", new Look("cleaver", 0.92f, 0.1f, 0x8E8A86, 0xD8D0C8, 0x605A58, 0xA04438, 0, 0));
        LOOKS.put("willow_rapier", new Look("willow", 1.16f, 0.024f, 0xC4D4CC, 0xFFFFFF, 0xB8905C, 0x6C8C54, 0x9CE8A0, 0x9CE8A0));
        LOOKS.put("whitestone_rapier", new Look("willow", 1.24f, 0.026f, 0xF4F2EA, 0xFFFFFF, 0xFFE094, 0x88A8E8, 0xA0F0E0, 0xA0F0E0));
        LOOKS.put("hunter_knife", new Look("hunter", 0.66f, 0.05f, 0xC8D0D8, 0xFFFFFF, 0x8A6448, 0x9A5A34, 0xF08040, 0xF08040));
        LOOKS.put("yard_drawblade", new Look("drawn", 1.14f, 0.036f, 0xD0D8E4, 0xFFFFFF, 0x4A5060, 0x4868A8, 0x9CC8FF, 0));
        LOOKS.put("yard_twins", new Look("twin", 0.74f, 0.05f, 0xE4D0A8, 0xFFF8E0, 0xE8B048, 0xB85838, 0xFFC860, 0x40C8B8));
        LOOKS.put("yard_greatsword", new Look("great", 1.5f, 0.115f, 0x9CA4B0, 0xE4ECF4, 0x6C7078, 0x7A5A48, 0xA0D8FF, 0x90D0FF));
        LOOKS.put("oathbreaker", new Look("oath", 1.46f, 0.105f, 0x6C7690, 0xC8D4F4, 0x9088B8, 0x4C4660, 0xB8A8FF, 0xC0B0FF));
    }

    private Swords() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    public static Swords get() {
        return made == null ? made = new Swords() : made;
    }

    static String id(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
    }

    static Look look(ItemStack stack) {
        return LOOKS.getOrDefault(id(stack), LOOKS.get("apprentice_sword"));
    }

    // ---- dựng khối

    private static Vector3f v(float x, float y, float z) {
        return new Vector3f(x, y, z);
    }

    interface Curve {
        float at(float t);
    }

    /**
     * Lưỡi hai mặt: gờ giữa hoặc rãnh thoát, hai rim mài sáng.
     *
     * @param left  rim trái theo chiều dài, {@code right} rim phải, tính từ sống lưỡi
     * @param bend  độ lệch ngang của sống lưỡi
     * @param groove độ rộng của rãnh giữa, 0 là gờ nhọn
     */
    private static void blade(Mesh m, float y0, float y1, int n, Curve left, Curve right, Curve bend, float thick, float groove, int flat, int edge, boolean oneEdge) {
        for (int i = 0; i < n; i++) {
            float t0 = i / (float) n, t1 = (i + 1) / (float) n, ya = Mth.lerp(t0, y0, y1), yb = Mth.lerp(t1, y0, y1);
            float[] a = row(left, right, bend, t0, groove), b = row(left, right, bend, t1, groove);
            float za = thick * (1 - 0.45f * t0) * (t0 > 0.97f ? 0.4f : 1), zb = thick * (1 - 0.45f * t1) * (i == n - 1 ? 0.15f : 1);
            for (int s = -1; s < 2; s += 2) {
                // rim trái, vát trái, rãnh, vát phải, rim phải
                float[] depth = {0, 0.72f, groove > 0 ? 0.42f : 1, groove > 0 ? 0.42f : 1, 0.72f, 0};
                for (int k = 0; k < 5; k++) {
                    Vector3f p = v(a[k], ya, s * za * depth[k]), q = v(a[k + 1], ya, s * za * depth[k + 1]), r = v(b[k + 1], yb, s * zb * depth[k + 1]), u = v(b[k], yb, s * zb * depth[k]);
                    boolean rim = k == 0 || k == 4 && !oneEdge;
                    int color = rim ? edge : k == 2 ? Mesh.shade(flat, groove > 0 ? 0.66f : 1.08f) : Mesh.shade(flat, k == 1 ? 1.05f : 0.9f);
                    m.outward(p, q, r, u, v((a[2] + a[3]) / 2, ya, -s * 0.2f), METAL, color);
                }
            }
        }
    }

    private static float[] row(Curve left, Curve right, Curve bend, float t, float groove) {
        float c = bend.at(t), l = left.at(t), r = right.at(t), g = Math.min(groove, 0.5f);
        return new float[] {c - l, c - l * 0.62f, c - l * g * 0.5f, c + r * g * 0.5f, c + r * 0.62f, c + r};
    }

    /** Lưỡi thẳng hai rim thon dần, mũi nhọn ở đoạn {@code tip} cuối. */
    private static Curve taper(float wide, float waist, float tip) {
        return t -> wide * (1 - waist * t) * (t > 1 - tip ? Mth.sqrt(Math.max(0, (1 - t) / tip)) : 1);
    }

    private static void grip(Mesh m, float from, float to, float r, int color, int wire) {
        int n = Math.max(6, Math.round((to - from) / 0.022f));
        m.tube(line(from, to, 7, y -> r * 0), r, r * 0.94f, 8, LEATHER, color);
        Vector3f[] p = new Vector3f[n * 3];
        for (int i = 0; i < p.length; i++) {
            float t = i / (p.length - 1f), a = t * (to - from) * 62;
            p[i] = v(Mth.cos(a) * r * 1.06f, Mth.lerp(t, from, to), Mth.sin(a) * r * 1.06f);
        }
        m.tube(p, 0.0045f, 0.0045f, 4, METAL, wire);
    }

    private static Vector3f[] line(float from, float to, int n, Curve x) {
        Vector3f[] p = new Vector3f[n];
        for (int i = 0; i < n; i++) {
            float y = Mth.lerp(i / (n - 1f), from, to);
            p[i] = v(x.at(y), y, 0);
        }
        return p;
    }

    private static Vector3f[] arc(int n, java.util.function.Function<Float, Vector3f> at) {
        Vector3f[] p = new Vector3f[n];
        for (int i = 0; i < n; i++) {
            p[i] = at.apply(i / (n - 1f));
        }
        return p;
    }

    private static void pommel(Mesh m, float y, float r, int color, RandomSource g) {
        m.prism(0, y + r * 0.2f, 0, -r * 0.7f, r * 0.75f, r, -r * 0.3f, 8, 0, 0, 0, METAL, color, g);
        m.prism(0, y + r * 0.2f, 0, r * 0.6f, r * 0.75f, r * 0.5f, 0.001f, 8, 0, 0, 0, METAL, color, g);
    }

    /** Hai cánh chắn tay hai bên. */
    private static void wings(Mesh m, float y, float reach, float up, float thick, float end, int color) {
        for (int s = -1; s < 2; s += 2) {
            int side = s;
            m.tube(arc(9, t -> v(side * reach * t, y + up * t * t, 0)), thick, end, 6, METAL, color);
        }
    }

    private static Mesh body(Look k) {
        RandomSource g = RandomSource.create(k.kind.hashCode());
        Mesh m = new Mesh();
        Curve none = t -> 0;
        switch (k.kind) {
            case "long" -> { // kiếm tập của lò rèn: thật thà, có vết búa
                blade(m, 0.13f, 0.13f + k.len, 12, taper(k.wide, 0.3f, 0.16f), taper(k.wide, 0.3f, 0.16f), t -> 0.006f * Mth.sin(t * 5), 0.016f, 0.34f, k.steel, k.edge, false);
                wings(m, 0.11f, 0.17f, -0.012f, 0.022f, 0.028f, k.guard);
                m.prism(0, 0.085f, 0, 0.05f, 0.045f, 0.04f, 0.001f, 6, 0, 0, 0, METAL, k.guard, g);
                grip(m, -0.14f, 0.09f, 0.027f, k.grip, 0xC8A070);
                pommel(m, -0.17f, 0.043f, k.guard, g);
            }
            case "lantern" -> { // Solbrook: đốc uốn như quai đèn, vành đồng ôm viên hổ phách
                blade(m, 0.15f, 0.15f + k.len, 16, taper(k.wide, 0.34f, 0.2f), taper(k.wide, 0.34f, 0.2f), none, 0.017f, 0.3f, k.steel, k.edge, false);
                wings(m, 0.12f, 0.2f, 0.07f, 0.02f, 0.01f, k.guard);
                wings(m, 0.1f, 0.13f, -0.05f, 0.016f, 0.008f, Mesh.shade(k.guard, 0.85f));
                m.tube(arc(20, t -> v(0.05f * Mth.cos(t * Mth.TWO_PI), 0.135f + 0.058f * Mth.sin(t * Mth.TWO_PI), 0)), 0.014f, 0.014f, 5, METAL, k.guard);
                for (int s = -1; s < 2; s += 2) { // ngọn lửa khắc ở gốc lưỡi
                    int side = s;
                    m.tube(arc(8, t -> v(side * 0.028f * Mth.sin(t * 3.1f), 0.2f + 0.2f * t, 0.012f)), 0.006f, 0.002f, 4, METAL, k.guard);
                    m.tube(arc(8, t -> v(side * 0.028f * Mth.sin(t * 3.1f), 0.2f + 0.2f * t, -0.012f)), 0.006f, 0.002f, 4, METAL, k.guard);
                }
                grip(m, -0.17f, 0.085f, 0.028f, k.grip, 0xFFC888);
                pommel(m, -0.2f, 0.047f, k.guard, g);
            }
            case "crown" -> { // Bạch Thạch: lưỡi trắng, đốc như cánh chim xòe
                blade(m, 0.17f, 0.17f + k.len, 18, taper(k.wide, 0.28f, 0.22f), taper(k.wide, 0.28f, 0.22f), none, 0.018f, 0.36f, k.steel, k.edge, false);
                for (int s = -1; s < 2; s += 2) {
                    int side = s;
                    for (int i = 0; i < 3; i++) {
                        float far = 0.24f - i * 0.06f, up = 0.14f - i * 0.055f, low = 0.11f + i * 0.012f;
                        m.tube(arc(9, t -> v(side * far * Mth.sin(t * 1.5f), low + up * t * t, 0)), 0.018f - i * 0.002f, 0.004f, 5, METAL, Mesh.shade(k.guard, 1 - i * 0.1f));
                    }
                }
                m.prism(0, 0.09f, 0, 0.09f, 0.05f, 0.062f, 0.02f, 8, 0, 0, 0, METAL, k.guard, g);
                blade(m, 0.16f, 0.4f, 5, taper(0.024f, 0.2f, 0.6f), taper(0.024f, 0.2f, 0.6f), none, 0.026f, 0, k.guard, k.guard, false); // thép vàng ốp gốc lưỡi
                grip(m, -0.18f, 0.09f, 0.028f, k.grip, 0xFFE8A8);
                pommel(m, -0.21f, 0.05f, k.guard, g);
            }
            case "cleaver" -> { // đao của Rorik: bản to, một lưỡi, sống dày, mẻ
                Curve back = t -> k.wide * (0.34f + 0.1f * t) * (t > 0.86f ? (1 - t) / 0.14f : 1);
                Curve cut = t -> k.wide * (0.75f + 0.5f * t) * (t > 0.8f ? Mth.sqrt(Math.max(0, (1 - t) / 0.2f)) : 1) * (Math.abs(t - 0.42f) < 0.035f || Math.abs(t - 0.63f) < 0.03f ? 0.82f : 1);
                blade(m, 0.1f, 0.1f + k.len, 22, cut, back, t -> 0.02f * t, 0.02f, 0, k.steel, k.edge, true);
                m.prism(0, 0.07f, 0, 0.04f, 0.075f, 0.07f, 0.001f, 6, 0, 0, 0, METAL, k.guard, g);
                grip(m, -0.15f, 0.08f, 0.031f, k.grip, 0x705048);
                m.tube(arc(14, t -> v(0.04f * Mth.cos(t * Mth.TWO_PI), -0.2f + 0.04f * Mth.sin(t * Mth.TWO_PI), 0)), 0.011f, 0.011f, 5, METAL, k.guard);
            }
            case "willow" -> { // liễu kiếm: lưỡi mảnh, giỏ che tay đan như cành liễu
                blade(m, 0.13f, 0.13f + k.len, 18, taper(k.wide, 0.55f, 0.3f), taper(k.wide, 0.55f, 0.3f), t -> 0.012f * t * t, 0.014f, 0, k.steel, k.edge, false);
                wings(m, 0.1f, 0.15f, 0.02f, 0.011f, 0.014f, k.guard);
                for (int i = 0; i < 5; i++) { // những sợi ôm bàn tay
                    float turn = -0.9f + i * 0.45f, c = Mth.cos(turn), s = Mth.sin(turn), out = 0.1f - Math.abs(i - 2) * 0.008f;
                    m.tube(arc(14, t -> v(c * out * Mth.sin(t * 2.9f), 0.1f - 0.28f * t, s * out * Mth.sin(t * 2.9f))), 0.0085f, 0.006f, 4, METAL, i % 2 == 0 ? k.guard : Mesh.shade(k.guard, 0.85f));
                }
                for (int i = 0; i < 6; i++) { // lá liễu bạc
                    float t = 0.15f + i * 0.13f, turn = -0.7f + i * 0.28f, r = 0.1f * Mth.sin(t * 2.9f), c = Mth.cos(turn), s = Mth.sin(turn);
                    Vector3f at = v(c * r, 0.1f - 0.28f * t, s * r), tip = v(c * (r + 0.05f), 0.06f - 0.28f * t, s * (r + 0.05f));
                    Vector3f mid = new Vector3f(at).lerp(tip, 0.5f), side = v(-s * 0.012f, 0.008f, c * 0.012f);
                    m.quad(at, new Vector3f(mid).add(side), tip, new Vector3f(mid).sub(side), METAL, 0xD8F0C8);
                }
                m.prism(0, 0.085f, 0, 0.03f, 0.045f, 0.05f, 0.001f, 10, 0, 0, 0, METAL, k.guard, g);
                grip(m, -0.14f, 0.09f, 0.022f, k.grip, 0xE8E0B0);
                pommel(m, -0.18f, 0.036f, k.guard, g);
            }
            case "hunter" -> {
                Curve cut = t -> k.wide * (0.9f + 0.25f * Mth.sin(t * 2.6f)) * (t > 0.66f ? Mth.sqrt(Math.max(0, (1 - t) / 0.34f)) : 1);
                blade(m, 0.08f, 0.08f + k.len, 14, cut, t -> k.wide * 0.5f * (t > 0.7f ? (1 - t) / 0.3f : 1), t -> 0.03f * t * t, 0.016f, 0, k.steel, k.edge, true);
                wings(m, 0.07f, 0.07f, -0.02f, 0.018f, 0.014f, 0xC8B088);
                m.tube(line(-0.15f, 0.07f, 7, y -> 0.01f * Mth.sin(y * 20)), 0.03f, 0.033f, 7, BONE, 0xE8D4B0);
                grip(m, -0.1f, 0.03f, 0.034f, k.grip, 0x5A3A28);
                m.prism(0, -0.15f, 0, -0.03f, 0.036f, 0.03f, -0.02f, 7, 0, 0, 0, METAL, k.guard, g);
            }
            case "drawn" -> { // kiếm rút vỏ: một lưỡi cong nhẹ, chắn tay tròn, chuôi dài quấn chéo
                Curve bend = t -> 0.075f * t * t;
                blade(m, 0.13f, 0.13f + k.len, 18, t -> k.wide * 0.5f * (t > 0.93f ? (1 - t) / 0.07f : 1), t -> k.wide * (1.05f - 0.25f * t) * (t > 0.93f ? Mth.sqrt((1 - t) / 0.07f) : 1), bend, 0.014f, 0, k.steel, k.edge, false);
                m.prism(0, 0.095f, 0, 0.014f, 0.074f, 0.07f, 0.004f, 14, 0, 0, 0, METAL, k.guard, g);
                m.prism(0, 0.11f, 0, 0.03f, 0.03f, 0.026f, 0.001f, 8, 0, 0, 0, METAL, 0xE8C070, g);
                m.tube(line(-0.25f, 0.095f, 9, y -> 0), 0.026f, 0.025f, 8, LEATHER, k.grip);
                for (int i = 0; i < 7; i++) { // dây quấn bắt chéo thành hình thoi
                    float y = -0.22f + i * 0.045f;
                    for (int s = -1; s < 2; s += 2) {
                        int side = s;
                        m.tube(arc(5, t -> v((t - 0.5f) * 0.056f * side, y + t * 0.045f, 0.0265f)), 0.007f, 0.007f, 4, LEATHER, 0x7898D8);
                        m.tube(arc(5, t -> v((t - 0.5f) * 0.056f * side, y + t * 0.045f, -0.0265f)), 0.007f, 0.007f, 4, LEATHER, 0x7898D8);
                    }
                }
                m.prism(0, -0.25f, 0, -0.03f, 0.029f, 0.026f, -0.008f, 8, 0, 0, 0, METAL, k.guard, g);
            }
            case "twin" -> { // song kiếm sa mạc: lưỡi cong lớn, vòng che ngón tay
                Curve bend = t -> -0.16f * t * t + 0.05f * Mth.sin(t * 3.1f);
                blade(m, 0.1f, 0.1f + k.len, 18, t -> k.wide * (0.4f + 0.1f * t) * (t > 0.84f ? (1 - t) / 0.16f : 1), t -> k.wide * (0.8f + 0.55f * Mth.sin(t * 2.5f)) * (t > 0.78f ? Mth.sqrt((1 - t) / 0.22f) : 1), bend, 0.015f, 0.3f, k.steel, k.edge, false);
                wings(m, 0.08f, 0.1f, 0.03f, 0.016f, 0.02f, k.guard);
                m.tube(arc(14, t -> v(0.1f * Mth.sin(t * 3.05f) + 0.0f, 0.08f - 0.25f * t, 0)), 0.011f, 0.009f, 5, METAL, k.guard);
                grip(m, -0.14f, 0.08f, 0.024f, k.grip, 0xFFD890);
                pommel(m, -0.17f, 0.036f, k.guard, g);
                m.tube(arc(6, t -> v(-0.02f * t, -0.2f - 0.12f * t, 0.01f)), 0.007f, 0.014f, 5, LEATHER, 0xD85840);
            }
            case "great", "oath" -> {
                boolean oath = k.kind.equals("oath");
                Curve wide = t -> k.wide * (1 - 0.2f * t) * (t > 0.84f ? (1 - t) / 0.16f * 0.9f + 0.1f * (1 - t) / 0.16f : 1) * (t < 0.12f ? 0.72f + 2.3f * t : 1);
                Curve right = oath ? t -> wide.at(t) * (Math.abs(t - 0.38f) < 0.03f ? 0.55f : Math.abs(t - 0.71f) < 0.025f ? 0.7f : 1) : wide;
                blade(m, 0.2f, 0.2f + k.len, oath ? 26 : 20, wide, right, t -> 0, 0.026f, 0.4f, k.steel, k.edge, false);
                wings(m, 0.17f, 0.27f, oath ? 0.1f : -0.02f, 0.034f, oath ? 0.008f : 0.036f, k.guard);
                if (oath) { // hai vuốt quặp xuống, huy hiệu đã bị cạo
                    wings(m, 0.16f, 0.2f, -0.1f, 0.022f, 0.006f, Mesh.shade(k.guard, 0.8f));
                } else {
                    for (int s = -1; s < 2; s += 2) {
                        m.rock(s * 0.28f, 0.15f, 0, 0.042f, 0.05f, 0.042f, 0.1f, METAL, k.guard, g);
                    }
                }
                m.prism(0, 0.12f, 0, 0.11f, 0.07f, 0.062f, 0.02f, 8, 0, 0, 0, METAL, k.guard, g);
                grip(m, -0.3f, 0.13f, 0.033f, k.grip, oath ? 0xA098D0 : 0xC0B0A0);
                pommel(m, -0.34f, 0.06f, k.guard, g);
                for (int i = 0; i < 2 && !oath; i++) { // dải lông thú dưới đốc
                    m.tuft(0, 0.12f, 0, 0.1f, 0xC8BCA8, g);
                }
            }
            default -> throw new IllegalArgumentException(k.kind);
        }
        return m;
    }

    private static Mesh scabbard(Look k) {
        Mesh m = new Mesh();
        RandomSource g = RandomSource.create(4);
        float w = k.wide * 1.25f + 0.01f;
        Vector3f[] p = arc(12, t -> v(0.075f * t * t + 0.008f, 0.14f + (k.len + 0.03f) * t, 0));
        for (int i = 0; i + 1 < p.length; i++) { // thân dẹt sơn đen
            float a = w * (1 - 0.15f * i / 11f), b = w * (1 - 0.15f * (i + 1) / 11f), z = 0.02f;
            Vector3f[] lo = {v(p[i].x - a, p[i].y, 0), v(p[i].x - a * 0.5f, p[i].y, z), v(p[i].x + a * 0.5f, p[i].y, z), v(p[i].x + a, p[i].y, 0), v(p[i].x + a * 0.5f, p[i].y, -z), v(p[i].x - a * 0.5f, p[i].y, -z)};
            Vector3f[] hi = {v(p[i + 1].x - b, p[i + 1].y, 0), v(p[i + 1].x - b * 0.5f, p[i + 1].y, z), v(p[i + 1].x + b * 0.5f, p[i + 1].y, z), v(p[i + 1].x + b, p[i + 1].y, 0), v(p[i + 1].x + b * 0.5f, p[i + 1].y, -z), v(p[i + 1].x - b * 0.5f, p[i + 1].y, -z)};
            for (int j = 0; j < 6; j++) {
                int n = (j + 1) % 6;
                m.outward(lo[j], lo[n], hi[n], hi[j], p[i], LEATHER, 0x3A4468);
            }
        }
        m.prism(0.008f, 0.13f, 0, 0.05f, w * 1.15f, w * 1.15f, 0.001f, 8, 0, 0, 0, METAL, 0xE8C070, g);
        m.prism(0.083f, 0.15f + k.len, 0, 0.05f, w, w * 0.8f, 0.01f, 8, 0, 0, 0, METAL, 0xE8C070, g);
        for (int i = 0; i < 2; i++) { // dây buộc
            float y = 0.3f + i * 0.05f;
            m.prism(0.012f, y, 0, 0.02f, w * 1.2f, w * 1.2f, 0.001f, 8, 0, 0, 0, LEATHER, 0x88A8E8, g);
        }
        m.tube(arc(8, t -> v(0.012f + 0.05f * Mth.sin(t * 2), 0.32f - 0.2f * t, 0.03f)), 0.008f, 0.004f, 4, LEATHER, 0x88A8E8);
        return m;
    }

    private static Mesh gem(Look k) {
        Mesh m = new Mesh();
        m.bright = m.clear = true;
        RandomSource g = RandomSource.create(3);
        float y = switch (k.kind) {
            case "lantern" -> 0.135f;
            case "great", "oath" -> 0.18f;
            case "crown" -> 0.14f;
            case "twin" -> -0.17f;
            case "willow" -> -0.18f;
            default -> -0.15f;
        }, r = k.kind.equals("great") || k.kind.equals("oath") ? 0.038f : 0.028f;
        m.rock(0, y, k.kind.equals("lantern") ? 0 : 0.03f + r * 0.4f, r, r * 1.25f, r * 0.7f, 0, GEM, k.gem, g);
        if (!k.kind.equals("lantern")) {
            m.rock(0, y, -0.03f - r * 0.4f, r, r * 1.25f, r * 0.7f, 0, GEM, k.gem, g);
        }
        return m;
    }

    // ---- vẽ

    /**
     * Vẽ một thanh kiếm ở gốc của {@code pose}.
     *
     * @param sheath 0 là lưỡi trần, 1 là nằm trọn trong vỏ
     * @param shine  độ sáng của lưỡi: đúng nhịp, đã tích lực, đang chờ rút
     */
    static void draw(ItemStack stack, PoseStack pose, MultiBufferSource buffers, int light, float shine, boolean small) {
        Look k = look(stack);
        MADE.computeIfAbsent(k.kind + k.guard, x -> body(k)).put(pose, buffers, light);
        if (k.gem != 0) {
            MADE.computeIfAbsent("gem" + k.kind + k.gem, x -> gem(k)).put(pose, buffers, light);
        }
        float rest = k.hue == 0 ? 0 : small ? 0.14f : 0.2f;
        float power = Math.max(rest, shine);
        if (power > 0.02f) {
            glow(buffers.getBuffer(Staffs.Shine.TYPE), pose, k, power, shine);
        }
    }

    /** Ánh sáng ôm theo lưỡi: một dải mềm dọc thân và vệt sáng chạy từ gốc tới mũi. */
    private static void glow(VertexConsumer out, PoseStack pose, Look k, float power, float shine) {
        Matrix4f at = pose.last().pose();
        int hue = k.hue == 0 ? 0xFFF4D8 : k.hue;
        float base = k.kind.equals("great") || k.kind.equals("oath") ? 0.2f : 0.13f, w = k.wide * (2.2f + 1.6f * shine);
        for (int s = 0; s < 2; s++) {
            quad(out, at, Sprite.SOFT, v(s == 0 ? -w : 0, base, s == 0 ? 0 : -w), v(s == 0 ? w : 0, base + k.len * 1.04f, s == 0 ? 0 : w), s == 0, hue, power * (s == 0 ? 0.55f : 0.3f), 0.1f);
        }
        if (shine > 0.3f) {
            float time = (System.currentTimeMillis() % 700) / 700f, y = base + k.len * time;
            quad(out, at, Sprite.GLINT, v(-0.13f, y - 0.13f, 0.02f), v(0.13f, y + 0.13f, 0.02f), true, 0xFFFFFF, shine * Mth.sin(time * Mth.PI), 1);
        }
        if (k.gem != 0) {
            float y = k.kind.equals("lantern") ? 0.135f : k.kind.equals("great") || k.kind.equals("oath") ? 0.18f : k.kind.equals("crown") ? 0.14f : -0.17f;
            quad(out, at, Sprite.GLOW, v(-0.1f, y - 0.1f, 0.05f), v(0.1f, y + 0.1f, 0.05f), true, k.gem, 0.35f + 0.4f * shine, 0.2f);
        }
    }

    private static void quad(VertexConsumer out, Matrix4f at, Sprite sprite, Vector3f a, Vector3f b, boolean flat, int color, float alpha, float heat) {
        float u0 = sprite.u0 + 0.002f, v0 = sprite.v0 + 0.004f, u1 = sprite.u0 + 1f / Sprite.COLUMNS - 0.002f, v1 = sprite.v0 + 1f / Sprite.ROWS - 0.004f;
        Vector3f[] p = flat ? new Vector3f[] {v(a.x, a.y, a.z), v(b.x, a.y, a.z), v(b.x, b.y, a.z), v(a.x, b.y, a.z)} : new Vector3f[] {v(a.x, a.y, a.z), v(a.x, a.y, b.z), v(a.x, b.y, b.z), v(a.x, b.y, a.z)};
        float[][] uv = {{u0, v1}, {u1, v1}, {u1, v0}, {u0, v0}};
        for (int i = 0; i < 4; i++) {
            at.transformPosition(p[i]);
            out.addVertex(p[i].x, p[i].y, p[i].z).setUv(uv[i][0], uv[i][1]).setColor(color >> 16 & 255, color >> 8 & 255, color & 255, (int) (Mth.clamp(alpha, 0, 1) * 255)).setUv2(0, 20 | (int) (heat * 127) << 8);
        }
    }

    static void sheath(ItemStack stack, PoseStack pose, MultiBufferSource buffers, int light) {
        Look k = look(stack);
        MADE.computeIfAbsent("vo" + k.kind, x -> scabbard(k)).put(pose, buffers, light);
    }

    static boolean drawn(ItemStack stack) {
        return look(stack).kind.equals("drawn");
    }

    static boolean twin(ItemStack stack) {
        return look(stack).kind.equals("twin");
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        boolean small = context == ItemDisplayContext.GUI || context == ItemDisplayContext.FIXED || context == ItemDisplayContext.GROUND;
        if (!small && Motion.live != null && (context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND)) {
            return; // Arms vẽ thay
        }
        Look k = look(stack);
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        if (small) { // thanh nào cũng vừa khung
            float fit = 1.5f / (k.len + 0.42f);
            pose.scale(fit, fit, fit);
            pose.translate(0, -(k.len - 0.1f) / 2, 0);
            if (k.kind.equals("twin")) {
                for (int s = -1; s < 2; s += 2) {
                    pose.pushPose();
                    pose.translate(s * -0.13, 0.02, s * 0.05);
                    pose.mulPose(Axis.ZP.rotationDegrees(s * -16));
                    pose.scale(s, 1, 1);
                    draw(stack, pose, buffers, light, 0, true);
                    pose.popPose();
                }
            } else {
                if (k.kind.equals("drawn")) {
                    pose.pushPose();
                    pose.translate(0.13, 0.02, -0.06);
                    pose.mulPose(Axis.ZP.rotationDegrees(-9));
                    sheath(stack, pose, buffers, light);
                    pose.popPose();
                    pose.translate(-0.06, 0, 0);
                }
                draw(stack, pose, buffers, light, 0, true);
            }
        } else {
            if (context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND && k.kind.equals("drawn")) {
                sheath(stack, pose, buffers, light);
            } else {
                draw(stack, pose, buffers, light, Swings.shine(stack), false);
            }
        }
        pose.popPose();
    }

    public static boolean is(ItemStack stack) {
        return stack.getItem() instanceof RpgWeaponBase weapon && io.github.ducklearnit.vaeloria.core.Art.sword(weapon.styleId());
    }
}
