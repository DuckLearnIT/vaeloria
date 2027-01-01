package io.github.ducklearnit.vaeloria.client.fx;

import static io.github.ducklearnit.vaeloria.client.fx.Mesh.*;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.ducklearnit.vaeloria.combat.Hunt;
import io.github.ducklearnit.vaeloria.combat.Shaft;
import io.github.ducklearnit.vaeloria.combat.Snare;
import io.github.ducklearnit.vaeloria.core.Tip;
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
 * Hình cung, nỏ, phi đao, lao, tên và bẫy. Gốc ở chỗ tay nắm, một đơn vị là một khối.
 * Cung dựng đứng theo trục y, tên chỉ về -z và dây nằm phía +z. Tên, dao, lao dựng theo trục y, mũi ở trên.
 */
public final class Bows extends BlockEntityWithoutLevelRenderer {
    /**
     * Dáng riêng của từng cây cung.
     *
     * @param limb dài của một cánh, {@code curl} độ vểnh của đầu cánh, {@code body} ô ảnh của thân
     */
    record Look(String kind, float limb, float curl, int body, int wood, int wrap, int metal, int grip, int hue) {}

    private static final int STEPS = 10;
    private static final Map<String, Look> LOOKS = new HashMap<>();
    private static final Map<String, Mesh> MADE = new HashMap<>();
    private static Bows made;

    static {
        LOOKS.put("ash_longbow", new Look("long", 0.84f, 0.25f, WOOD, 0xD8B47C, 0x8C4A38, 0xA89878, 0x7A4E34, 0));
        LOOKS.put("solbrook_longbow", new Look("lantern", 0.88f, 0.5f, WOOD, 0x9A5430, 0xF0A850, 0xE0985C, 0x6C3A28, 0xFF9A40));
        LOOKS.put("whitestone_longbow", new Look("crown", 0.92f, 0.62f, BONE, 0xF6F2E6, 0x6C90D8, 0xFFDC88, 0x5878C0, 0x8AE8F4));
        LOOKS.put("hunter_shortbow", new Look("horn", 0.56f, 1.15f, BONE, 0xCBB08A, 0x7C3C2C, 0xB08860, 0x6A3E2C, 0));
        LOOKS.put("whitestone_shortbow", new Look("crest", 0.6f, 1.25f, BONE, 0xF4F0E4, 0x58B0A0, 0xFFE094, 0x3C7C78, 0xA0F0E0));
    }

    private Bows() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    public static Bows get() {
        return made == null ? made = new Bows() : made;
    }

    /** @return thứ tự loại vũ khí Cung Thủ trong tay, -1 nếu không phải */
    static int style(ItemStack stack) {
        return stack.getItem() instanceof RpgWeaponBase weapon && Hunt.is(weapon.styleId()) ? switch (weapon.styleId()) {
            case Hunt.BOW -> 0;
            case Hunt.SHORT -> 1;
            case Hunt.KNIFE -> 2;
            case Hunt.CROSS -> 3;
            default -> 4;
        } : -1;
    }

    private static Look look(ItemStack stack) {
        Look k = LOOKS.get(Swords.id(stack));
        return k != null ? k : LOOKS.get(style(stack) == 1 ? "hunter_shortbow" : "ash_longbow");
    }

    private static Vector3f v(float x, float y, float z) {
        return new Vector3f(x, y, z);
    }

    private static Vector3f[] arc(int n, Function<Float, Vector3f> at) {
        Vector3f[] p = new Vector3f[n];
        for (int i = 0; i < n; i++) {
            p[i] = at.apply(i / (n - 1f));
        }
        return p;
    }

    // ---- cung

    /** Sống của một cánh cung: điểm thứ i là y, z. Kéo càng căng thì cánh càng gập về phía người. */
    private static float[][] spine(Look k, float pull, int n) {
        float[][] p = new float[n + 1][2];
        float y = 0.1f, z = 0;
        p[0][0] = y;
        for (int i = 1; i <= n; i++) {
            float s = (i - 0.5f) / n, flick = Mth.clamp((s - 0.66f) / 0.34f, 0, 1);
            float a = -0.1f * k.curl + (0.34f + 0.2f * k.curl) * s + pull * (0.16f + 0.86f * s) - k.curl * (1.05f - 0.25f * pull) * flick;
            y += Mth.cos(a) * k.limb / n;
            z += Mth.sin(a) * k.limb / n;
            p[i][0] = y;
            p[i][1] = z;
        }
        return p;
    }

    /** Chỗ buộc dây, và chỗ gài tên khi dây đang kéo. */
    static float brace(ItemStack stack) {
        float[][] p = spine(look(stack), 0, 14);
        return p[14][1];
    }

    static float nock(ItemStack stack, float pull) {
        Look k = look(stack);
        return brace(stack) + pull * (k.limb > 0.7f ? 0.58f : 0.46f);
    }

    private static Mesh bow(Look k, float pull, float fat) {
        Mesh m = new Mesh();
        RandomSource g = RandomSource.create(5);
        int n = 14;
        float[][] p = spine(k, pull, n);
        for (int s = -1; s < 2; s += 2) {
            for (int i = 0; i < n; i++) { // cánh dẹt, rộng ở gốc, mảnh ở đầu
                float t0 = i / (float) n, t1 = (i + 1) / (float) n;
                Vector3f[] a = cut(p, i, t0, s, k, fat), b = cut(p, i + 1, t1, s, k, fat);
                boolean wrap = k.kind.equals("long") ? i == 2 || i == 9 : i == 1 || i == 2 || i == 8 || i == 11;
                int cell = wrap ? LEATHER : k.body, color = wrap ? k.wrap : shade(k.wood, 1.06f - 0.16f * t0);
                Vector3f mid = v(0, s * p[i][0], p[i][1]);
                for (int j = 0; j < 6; j++) {
                    int q = (j + 1) % 6;
                    m.outward(a[j], a[q], b[q], b[j], mid, cell, j == 3 || j == 4 ? shade(color, 1.2f) : color);
                }
            }
            tipped(m, k, p, s, g);
        }
        riser(m, k, g);
        if (fat > 1) {
            m.tube(new Vector3f[] {v(0, -0.15f, 0), v(0, 0.15f, 0)}, 0.05f, 0.05f, 6, LEATHER, k.grip);
            for (int s = -1; s < 2; s += 2) {
                m.tube(new Vector3f[] {v(0, s * 0.14f, 0), v(0, s * 0.2f, 0)}, 0.062f, 0.055f, 6, METAL, k.metal);
            }
        }
        // dây
        float back = p[n][1], full = back + pull * (k.limb > 0.7f ? 0.58f : 0.46f);
        for (int s = -1; s < 2; s += 2) {
            m.tube(new Vector3f[] {v(0, s * p[n][0], back), v(0, 0, full)}, 0.0055f * fat, 0.0055f * fat, 4, BONE, 0xF4ECDC);
        }
        m.tube(new Vector3f[] {v(0, -0.06f, full - pull * 0.02f), v(0, 0.06f, full - pull * 0.02f)}, 0.0085f, 0.0085f, 5, LEATHER, k.wrap);
        return m;
    }

    private static Vector3f[] cut(float[][] p, int i, float t, int s, Look k, float fat) {
        float w = 0.034f * (1 - 0.62f * t) * (k.limb > 0.7f ? 1 : 1.25f), d = 0.021f * (1 - 0.45f * t) * (k.limb > 0.7f ? 1 : 1.15f) * fat, y = s * p[i][0], z = p[i][1];
        return new Vector3f[] {v(-w, y, z), v(-w * 0.6f, y, z - d), v(w * 0.6f, y, z - d), v(w, y, z), v(w * 0.6f, y, z + d), v(-w * 0.6f, y, z + d)};
    }

    /** Đầu cánh: khấc buộc dây, và hoa văn riêng của từng nơi. */
    private static void tipped(Mesh m, Look k, float[][] p, int s, RandomSource g) {
        int n = p.length - 1;
        float y = p[n][0], z = p[n][1], dy = p[n][0] - p[n - 1][0], dz = p[n][1] - p[n - 1][1], l = Mth.sqrt(dy * dy + dz * dz);
        float uy = dy / l, uz = dz / l;
        switch (k.kind) {
            case "lantern", "crown", "crest" -> m.tube(arc(8, t -> v(0, s * (y - 0.03f * uy + (0.1f * t) * uy), z - 0.03f * uz + 0.1f * t * uz - 0.05f * t * t)), 0.016f, 0.004f, 5, METAL, k.metal);
            default -> m.tube(new Vector3f[] {v(0, s * (y - 0.03f * uy), z - 0.03f * uz), v(0, s * (y + 0.035f * uy), z + 0.035f * uz)}, 0.014f, 0.008f, 5, BONE, 0xE8D8B8);
        }
    }

    private static void riser(Mesh m, Look k, RandomSource g) {
        float h = 0.12f;
        m.tube(arc(9, t -> v(0, Mth.lerp(t, -h, h), 0.004f - 0.012f * Mth.sin(t * Mth.PI))), 0.027f, 0.027f, 8, LEATHER, k.grip);
        for (int i = 0; i < 9; i++) { // dây quấn chuôi
            float y = -0.075f + i * 0.019f;
            m.tube(arc(9, t -> v(0.029f * Mth.cos(t * Mth.TWO_PI), y + 0.008f * Mth.sin(t * Mth.TWO_PI), -0.006f + 0.029f * Mth.sin(t * Mth.TWO_PI))), 0.0035f, 0.0035f, 3, LEATHER, shade(k.grip, 1.35f));
        }
        m.tube(new Vector3f[] {v(-0.05f, 0.085f, -0.01f), v(0.006f, 0.08f, -0.012f)}, 0.008f, 0.01f, 5, METAL, k.metal); // bệ tựa tên
        for (int s = -1; s < 2; s += 2) {
            m.tube(new Vector3f[] {v(0, s * 0.1f, 0), v(0, s * 0.13f, 0)}, 0.034f, 0.03f, 8, METAL, k.metal);
        }
        switch (k.kind) {
            case "lantern" -> { // lửa đồng ôm gốc cánh
                for (int s = -1; s < 2; s += 2) {
                    int up = s;
                    for (int j = -1; j < 2; j += 2) {
                        int side = j;
                        m.tube(arc(8, t -> v(side * (0.03f - 0.02f * t + 0.014f * Mth.sin(t * 6)), up * (0.12f + 0.2f * t), -0.02f + 0.02f * t)), 0.008f, 0.002f, 4, METAL, k.metal);
                    }
                }
            }
            case "crown" -> { // cánh chim xòe hai bên tay nắm
                for (int s = -1; s < 2; s += 2) {
                    int up = s;
                    for (int i = 0; i < 3; i++) {
                        float far = 0.13f - i * 0.03f, high = 0.13f + i * 0.045f;
                        m.tube(arc(8, t -> v(0, up * (high + 0.07f * t), -0.02f - far * Mth.sin(t * 1.5f) + 0.05f * t * t)), 0.012f, 0.003f, 5, METAL, shade(k.metal, 1 - i * 0.1f));
                    }
                }
            }
            case "crest" -> {
                for (int s = -1; s < 2; s += 2) {
                    int up = s;
                    m.tube(arc(8, t -> v(0, up * (0.12f + 0.1f * t), -0.02f - 0.07f * Mth.sin(t * 2.6f))), 0.011f, 0.004f, 5, METAL, k.metal);
                }
            }
            case "horn" -> {
                for (int i = 0; i < 3; i++) { // tua da
                    float x = -0.012f + i * 0.012f;
                    m.tube(new Vector3f[] {v(x, -0.13f, -0.02f), v(x * 2.4f, -0.2f - i * 0.02f, -0.045f)}, 0.0045f, 0.003f, 3, LEATHER, k.wrap);
                }
            }
            default -> { }
        }
    }

    private static Mesh gem(Look k) {
        Mesh m = new Mesh();
        m.bright = m.clear = true;
        m.rock(0, 0.155f, -0.032f, 0.017f, 0.024f, 0.014f, 0, GEM, k.hue, RandomSource.create(3));
        m.rock(0, -0.155f, -0.032f, 0.017f, 0.024f, 0.014f, 0, GEM, k.hue, RandomSource.create(4));
        return m;
    }

    /** Vẽ cây cung ở gốc của {@code pose}; {@code nocked} khác null thì có mũi tên trên dây. */
    static void bow(ItemStack stack, PoseStack pose, MultiBufferSource buffers, int light, float pull, Tip nocked, float shake) {
        Look k = look(stack);
        int step = Math.round(Mth.clamp(pull, 0, 1) * STEPS);
        MADE.computeIfAbsent("cung" + k.kind + step, x -> bow(k, step / (float) STEPS, 1)).put(pose, buffers, light);
        if (k.hue != 0) {
            MADE.computeIfAbsent("ngoc" + k.kind, x -> gem(k)).put(pose, buffers, light);
        }
        if (nocked != null) {
            pose.pushPose();
            pose.translate(-0.012, shake + 0.09, nock(stack, step / (float) STEPS));
            pose.mulPose(Axis.XP.rotationDegrees(-90));
            arrow(nocked, k.limb < 0.7f, pose, buffers, light);
            pose.popPose();
        }
    }

    // ---- tên

    private static final int[] FLETCH = {0xF2EEE4, 0x9CACE0, 0xE0786C, 0xD8BC90, 0xFFDC84, 0xC4CCD4, 0xD09850, 0xF0BC60};

    static final float ARROW = 0.84f;

    static void arrow(Tip tip, boolean small, PoseStack pose, MultiBufferSource buffers, int light) {
        MADE.computeIfAbsent("ten" + tip + small, x -> arrow(tip, small ? 0.66f : ARROW)).put(pose, buffers, light);
        if (tip == Tip.SAP || tip == Tip.OIL) {
            MADE.computeIfAbsent("dau" + tip + small, x -> blob(tip, small ? 0.66f : ARROW)).put(pose, buffers, light);
        }
    }

    private static Mesh blob(Tip tip, float len) {
        Mesh m = new Mesh();
        m.clear = true;
        m.rock(0, len - 0.03f, 0, 0.03f, 0.042f, 0.03f, 0.08f, GEM, tip == Tip.SAP ? 0xFFC050 : 0x8A5A24, RandomSource.create(8));
        return m;
    }

    /** Gốc ở khấc đuôi, mũi ở trên. */
    private static Mesh arrow(Tip tip, float len) {
        Mesh m = new Mesh();
        RandomSource g = RandomSource.create(6);
        int feather = FLETCH[tip.ordinal()];
        m.tube(new Vector3f[] {v(0, 0, 0), v(0, len, 0)}, 0.0105f, 0.0105f, 6, WOOD, 0xC89C68);
        m.tube(new Vector3f[] {v(0, -0.012f, 0), v(0, 0.025f, 0)}, 0.014f, 0.012f, 6, LEATHER, shade(feather, 0.7f));
        for (int i = 0; i < 3; i++) { // ba cánh lông
            float a = i * 2.094f + 0.5f, c = Mth.cos(a), s = Mth.sin(a);
            m.quad(v(c * 0.008f, 0.04f, s * 0.008f), v(c * 0.008f, 0.2f, s * 0.008f), v(c * 0.03f, 0.165f, s * 0.03f), v(c * 0.045f, 0.03f, s * 0.045f), BONE, i == 0 ? shade(feather, 0.8f) : feather);
        }
        m.tube(new Vector3f[] {v(0, 0.205f, 0), v(0, 0.235f, 0)}, 0.0125f, 0.0125f, 5, LEATHER, feather);
        int steel = 0xE4EAF0;
        switch (tip) {
            case STEEL -> leaf(m, len, 0.15f, 0.034f, steel, false);
            case PIERCE -> {
                m.prism(0, len - 0.02f, 0, 0.05f, 0.02f, 0.018f, 0.16f, 4, 0.78f, 0, 0, METAL, 0xB4C0E4, g);
                m.tube(new Vector3f[] {v(0, len - 0.05f, 0), v(0, len, 0)}, 0.016f, 0.022f, 6, METAL, 0x8890B0);
            }
            case SAW -> leaf(m, len, 0.16f, 0.048f, 0xF0D4CC, true);
            case ROPE -> {
                leaf(m, len, 0.11f, 0.04f, steel, true);
                for (int i = 0; i < 5; i++) {
                    float y = len - 0.1f - i * 0.02f;
                    m.tube(arc(9, t -> v(0.026f * Mth.cos(t * 6.3f), y + 0.01f * t, 0.026f * Mth.sin(t * 6.3f))), 0.0085f, 0.0085f, 4, BARK, 0xD8B880);
                }
            }
            case BELL -> {
                m.rock(0, len + 0.01f, 0, 0.042f, 0.046f, 0.042f, 0, METAL, 0xFFD060, g);
                m.tube(arc(9, t -> v(0.043f * Mth.cos(t * 6.3f), len + 0.005f, 0.043f * Mth.sin(t * 6.3f))), 0.006f, 0.006f, 4, METAL, 0xC88C30);
                leaf(m, len + 0.05f, 0.05f, 0.014f, steel, false);
            }
            case SMOKE -> {
                m.rock(0, len - 0.02f, 0, 0.04f, 0.055f, 0.04f, 0.12f, LEATHER, 0xA8B0B8, g);
                m.tube(new Vector3f[] {v(0, len - 0.075f, 0), v(0, len - 0.06f, 0)}, 0.022f, 0.022f, 6, BARK, 0xE0C890);
                leaf(m, len + 0.03f, 0.06f, 0.014f, steel, false);
            }
            case OIL, SAP -> {
                for (int i = 0; i < 3; i++) { // gọng đồng giữ bầu
                    float a = i * 2.094f, c = Mth.cos(a), s = Mth.sin(a);
                    m.tube(arc(7, t -> v(c * 0.036f * Mth.sin(t * 3.1f), len - 0.08f + 0.1f * t, s * 0.036f * Mth.sin(t * 3.1f))), 0.005f, 0.004f, 3, METAL, 0xC89050);
                }
                leaf(m, len + 0.015f, 0.07f, 0.016f, steel, false);
            }
        }
        return m;
    }

    private static void leaf(Mesh m, float y, float len, float wide, int steel, boolean barb) {
        for (int i = 0; i < 2; i++) {
            float c = i == 0 ? 1 : 0, s = 1 - c;
            for (int k = -1; k < 2; k += 2) {
                Vector3f low = v(c * wide * 0.3f * k, y - 0.01f, s * wide * 0.3f * k), out = v(c * wide * k, y + (barb ? -0.03f : 0.025f), s * wide * k), mid = v(c * wide * 0.72f * k, y + len * 0.4f, s * wide * 0.72f * k), top = v(0, y + len, 0), in = v(0, y, 0);
                m.quad(in, low, out, mid, METAL, steel);
                m.quad(in, mid, top, top, METAL, shade(steel, 0.9f));
            }
        }
    }

    // ---- phi đao

    private static Mesh knife() {
        Mesh m = new Mesh();
        RandomSource g = RandomSource.create(9);
        // lưỡi hẹp, hai cánh én ở gốc
        for (int k = -1; k < 2; k += 2) {
            for (int s = -1; s < 2; s += 2) {
                Vector3f spine0 = v(0, 0.03f, s * 0.011f), spine1 = v(0, 0.3f, s * 0.008f), tip = v(0, 0.43f, 0);
                Vector3f a = v(k * 0.03f, 0.05f, 0), b = v(k * 0.036f, 0.2f, 0), c = v(k * 0.022f, 0.33f, 0);
                m.outward(spine0, a, b, spine1, v(0, 0.2f, -s), METAL, k < 0 ? 0xE8F0F4 : 0xC8D4DC);
                m.outward(spine1, b, c, tip, v(0, 0.2f, -s), METAL, k < 0 ? 0xFFFFFF : 0xDCE6EC);
                m.outward(spine0, v(k * 0.075f, -0.03f, 0), v(k * 0.05f, 0.05f, 0), v(k * 0.02f, 0.07f, 0), v(0, 0, -s), METAL, 0x6CB4B0);
            }
        }
        m.tube(new Vector3f[] {v(0, -0.14f, 0), v(0, 0.035f, 0)}, 0.013f, 0.015f, 7, LEATHER, 0x2E4C5C);
        m.tube(arc(13, t -> v(0.028f * Mth.cos(t * 6.3f), -0.17f + 0.028f * Mth.sin(t * 6.3f), 0)), 0.0065f, 0.0065f, 5, METAL, 0xD8E0E4);
        for (int i = 0; i < 2; i++) { // dải lụa ở vòng
            float x = -0.01f + i * 0.02f;
            m.quad(v(x - 0.012f, -0.19f, 0), v(x + 0.012f, -0.19f, 0), v(x * 2.2f + 0.01f, -0.31f + i * 0.03f, 0.02f), v(x * 2.2f - 0.01f, -0.31f + i * 0.03f, 0.02f), LEATHER, 0xE05848);
        }
        return m;
    }

    static void knife(PoseStack pose, MultiBufferSource buffers, int light) {
        MADE.computeIfAbsent("dao", x -> knife()).put(pose, buffers, light);
    }

    /** Mấy con dao còn lại xòe trong tay. */
    static void hand(int count, PoseStack pose, MultiBufferSource buffers, int light) {
        for (int i = 0; i < count; i++) {
            pose.pushPose();
            pose.mulPose(Axis.ZP.rotationDegrees((i - (count - 1) / 2f) * 15));
            pose.translate(0, 0.16, i * 0.008);
            knife(pose, buffers, light);
            pose.popPose();
        }
    }

    // ---- nỏ

    /** Thân nỏ dọc theo -z, tay cầm ở gốc. {@code wound} từ 0 tới 1 là dây đã kéo được bao nhiêu. */
    private static Mesh crossbow(float wound) {
        Mesh m = new Mesh();
        RandomSource g = RandomSource.create(11);
        int wood = 0x8A4E2C, brass = 0xE8B860, steel = 0xB8C0C8;
        // báng và thân
        plank(m, 0.034f, 0.045f, 0.34f, -0.02f, 0.03f, 0.055f, -0.1f, 0.03f, WOOD, wood);
        plank(m, 0.03f, 0.05f, -0.1f, 0.03f, 0.026f, 0.036f, -0.62f, 0.035f, WOOD, shade(wood, 1.1f));
        plank(m, 0.02f, 0.03f, -0.02f, -0.02f, 0.018f, 0.022f, 0.06f, -0.15f, LEATHER, 0x5A3424);
        plank(m, 0.014f, 0.008f, 0.0f, 0.088f, 0.014f, 0.008f, -0.6f, 0.08f, METAL, brass); // máng tên
        m.tube(arc(10, t -> v(0, -0.02f - 0.06f * Mth.sin(t * 3.14f), 0.03f - 0.11f * t)), 0.006f, 0.006f, 4, METAL, brass);
        for (int i = 0; i < 3; i++) { // ba khấc của cần nạp
            m.prism(0, 0.085f, -0.08f - i * 0.09f, 0.022f, 0.016f, 0.012f, 0.006f, 6, 0, 0, 0, METAL, brass, g);
        }
        // trống nạp hai bên
        for (int s = -1; s < 2; s += 2) {
            int side = s;
            m.tube(new Vector3f[] {v(side * 0.03f, 0.03f, -0.02f), v(side * 0.07f, 0.03f, -0.02f)}, 0.042f, 0.042f, 9, METAL, brass);
            float turn = wound * 14;
            m.tube(new Vector3f[] {v(side * 0.075f, 0.03f, -0.02f), v(side * 0.075f, 0.03f + 0.1f * Mth.cos(turn), -0.02f + 0.1f * Mth.sin(turn)), v(side * 0.12f, 0.03f + 0.1f * Mth.cos(turn), -0.02f + 0.1f * Mth.sin(turn))}, 0.009f, 0.009f, 5, METAL, steel);
        }
        // cánh nỏ bằng thép, cong về sau khi nạp
        float nock = -0.5f + wound * 0.42f, tipX = 0.36f - 0.06f * wound, tipZ = -0.47f + 0.13f * wound;
        for (int s = -1; s < 2; s += 2) {
            int side = s;
            m.tube(arc(9, t -> v(side * tipX * t, 0.065f, -0.6f + (tipZ + 0.6f) * t * t)), 0.026f, 0.011f, 6, METAL, steel);
            m.tube(arc(7, t -> v(side * (tipX * 0.55f) * t, 0.068f, -0.625f + (tipZ + 0.6f) * 0.3f * t * t)), 0.018f, 0.006f, 5, METAL, brass);
            m.tube(new Vector3f[] {v(side * tipX, 0.07f, tipZ), v(0, 0.092f, nock)}, 0.0065f, 0.0065f, 4, BONE, 0xF4ECDC);
            m.tube(new Vector3f[] {v(side * 0.03f, 0.02f, -0.63f), v(side * 0.045f, -0.02f, -0.68f), v(0, -0.03f, -0.71f)}, 0.01f, 0.01f, 5, METAL, brass); // bàn đạp
        }
        return m;
    }

    /** Thanh gỗ nối hai tiết diện chữ nhật; tham số là nửa rộng, nửa cao, z, tâm y của mỗi đầu. */
    private static void plank(Mesh m, float w0, float h0, float z0, float y0, float w1, float h1, float z1, float y1, int cell, int color) {
        Vector3f[] a = {v(-w0, y0 - h0, z0), v(w0, y0 - h0, z0), v(w0, y0 + h0, z0), v(-w0, y0 + h0, z0)}, b = {v(-w1, y1 - h1, z1), v(w1, y1 - h1, z1), v(w1, y1 + h1, z1), v(-w1, y1 + h1, z1)};
        Vector3f mid = v(0, (y0 + y1) / 2, (z0 + z1) / 2);
        for (int i = 0; i < 4; i++) {
            int j = (i + 1) % 4;
            m.outward(a[i], a[j], b[j], b[i], mid, cell, i == 2 ? shade(color, 1.12f) : i == 0 ? shade(color, 0.8f) : color);
        }
        m.outward(a[0], a[1], a[2], a[3], mid, cell, color);
        m.outward(b[0], b[1], b[2], b[3], mid, cell, color);
    }

    /** @param wound 0 tới 1, {@code notch} số nấc đã lên: nấc ba thì mũi hổ phách nằm trên máng */
    static void crossbow(float wound, int notch, boolean twin, Tip tip, PoseStack pose, MultiBufferSource buffers, int light) {
        int step = Math.round(Mth.clamp(wound, 0, 1) * STEPS);
        MADE.computeIfAbsent("no" + step, x -> crossbow(step / (float) STEPS)).put(pose, buffers, light);
        for (int i = 0; i < (notch == 0 ? 0 : twin ? 2 : 1); i++) {
            pose.pushPose();
            pose.translate(twin ? (i - 0.5) * 0.05 : 0, 0.112, -0.5 + step / (float) STEPS * 0.42);
            pose.mulPose(Axis.XP.rotationDegrees(-90));
            bolt(notch >= 3, pose, buffers, light);
            pose.popPose();
        }
    }

    private static Mesh bolt(boolean amber) {
        Mesh m = new Mesh();
        RandomSource g = RandomSource.create(12);
        float len = 0.42f;
        m.tube(new Vector3f[] {v(0, 0, 0), v(0, len, 0)}, 0.015f, 0.015f, 6, WOOD, 0x7A4A2C);
        for (int i = 0; i < 2; i++) {
            float s = i == 0 ? 1 : -1;
            m.quad(v(s * 0.012f, 0.02f, 0), v(s * 0.012f, 0.15f, 0), v(s * 0.035f, 0.12f, 0), v(s * 0.045f, 0, 0), LEATHER, 0xD8683C);
        }
        m.tube(new Vector3f[] {v(0, len - 0.06f, 0), v(0, len, 0)}, 0.021f, 0.021f, 6, METAL, 0xE8B860);
        if (!amber) {
            m.prism(0, len, 0, 0.03f, 0.022f, 0.026f, 0.1f, 4, 0.78f, 0, 0, METAL, 0xC8CCD4, g);
        }
        return m;
    }

    private static Mesh amber() {
        Mesh m = new Mesh();
        m.bright = m.clear = true;
        m.prism(0, 0.42f, 0, 0.05f, 0.026f, 0.038f, 0.13f, 6, 0.3f, 0, 0, GEM, 0xFFB040, RandomSource.create(13));
        return m;
    }

    static void bolt(boolean amber, PoseStack pose, MultiBufferSource buffers, int light) {
        MADE.computeIfAbsent("mui" + amber, x -> bolt(amber)).put(pose, buffers, light);
        if (amber) {
            MADE.computeIfAbsent("ho_phach", x -> amber()).put(pose, buffers, light);
        }
    }

    // ---- lao

    private static Mesh spear() {
        Mesh m = new Mesh();
        RandomSource g = RandomSource.create(14);
        m.tube(arc(12, t -> v(0.006f * Mth.sin(t * 5), Mth.lerp(t, -0.72f, 0.72f), 0)), 0.018f, 0.017f, 7, WOOD, 0xA47850);
        m.tube(new Vector3f[] {v(0, -0.78f, 0), v(0, -0.7f, 0)}, 0.008f, 0.022f, 6, METAL, 0x7C848C);
        for (int i = 0; i < 2; i++) {
            float y = -0.08f + i * 0.16f;
            m.tube(new Vector3f[] {v(0, y, 0), v(0, y + 0.1f, 0)}, 0.021f, 0.021f, 7, LEATHER, 0x5C4030);
        }
        // mũi lao có ngạnh
        for (int k = -1; k < 2; k += 2) {
            for (int s = -1; s < 2; s += 2) {
                Vector3f r0 = v(0, 0.7f, s * 0.017f), r1 = v(0, 0.88f, s * 0.014f), tip = v(0, 1.06f, 0), a = v(k * 0.055f, 0.77f, 0), b = v(k * 0.04f, 0.9f, 0);
                m.outward(r0, a, b, r1, v(0, 0.85f, -s), METAL, k < 0 ? 0xDCE4EC : 0xB4BEC8);
                m.outward(r1, b, tip, tip, v(0, 0.85f, -s), METAL, k < 0 ? 0xFFFFFF : 0xD4DCE4);
                m.outward(r0, v(k * 0.07f, 0.68f, 0), a, r1, v(0, 0.8f, -s), METAL, 0x8C98A4);
            }
        }
        for (int i = 0; i < 10; i++) { // cổ lông thú
            float a = i * 0.628f, c = Mth.cos(a), s = Mth.sin(a);
            m.quad(v(c * 0.018f - s * 0.012f, 0.7f, s * 0.018f + c * 0.012f), v(c * 0.018f + s * 0.012f, 0.7f, s * 0.018f - c * 0.012f), v(c * 0.05f + s * 0.006f, 0.57f + (i % 3) * 0.02f, s * 0.05f - c * 0.006f), v(c * 0.05f - s * 0.006f, 0.57f + (i % 3) * 0.02f, s * 0.05f + c * 0.006f), BONE, i % 2 == 0 ? 0xE8E4DC : 0xC4BCB0);
        }
        for (int i = 0; i < 4; i++) { // cuộn dây buộc ở cán
            float y = -0.34f + i * 0.022f;
            m.tube(arc(10, t -> v(0.03f * Mth.cos(t * 6.3f), y, 0.03f * Mth.sin(t * 6.3f))), 0.009f, 0.009f, 4, BARK, 0xD8BC88);
        }
        return m;
    }

    static void spear(PoseStack pose, MultiBufferSource buffers, int light) {
        MADE.computeIfAbsent("lao", x -> spear()).put(pose, buffers, light);
    }

    // ---- ống tên

    private static Mesh quiver(Tip tip) {
        Mesh m = new Mesh();
        int hide = 0x8A5436;
        m.tube(new Vector3f[] {v(0, 0, 0), v(0, 0.02f, 0), v(0, 0.46f, 0)}, 0.066f, 0.088f, 9, LEATHER, hide);
        m.prism(0, 0.005f, 0, 0.001f, 0.066f, 0.066f, 0.001f, 9, 0, 0, 0, LEATHER, shade(hide, 0.7f), RandomSource.create(1));
        for (float y : new float[] {0.04f, 0.24f, 0.45f}) {
            float r = 0.068f + 0.044f * y;
            m.tube(arc(13, t -> v(r * Mth.cos(t * 6.3f), y, r * Mth.sin(t * 6.3f))), 0.009f, 0.009f, 4, y == 0.24f ? LEATHER : METAL, y == 0.24f ? shade(hide, 1.5f) : 0xD8A868);
        }
        RandomSource g = RandomSource.create(4);
        for (int i = 0; i < 7; i++) {
            float a = i * 0.9f, r = i == 0 ? 0 : 0.05f, x = r * Mth.cos(a), z = r * Mth.sin(a), h = 0.56f + 0.06f * g.nextFloat(), lx = x * 0.35f, lz = z * 0.35f;
            int feather = i % 3 == 1 ? FLETCH[0] : FLETCH[tip.ordinal()];
            m.tube(new Vector3f[] {v(x, 0.3f, z), v(x + lx, h, z + lz)}, 0.0085f, 0.0085f, 4, WOOD, 0xC89C68);
            for (int k = 0; k < 3; k++) {
                float b = k * 2.094f + i, c = Mth.cos(b) * 0.03f, s = Mth.sin(b) * 0.03f;
                m.quad(v(x + lx * 0.5f, h - 0.13f, z + lz * 0.5f), v(x + lx, h - 0.01f, z + lz), v(x + lx + c, h, z + lz + s), v(x + lx * 0.5f + c, h - 0.1f, z + lz * 0.5f + s), BONE, k == 0 ? shade(feather, 0.82f) : feather);
            }
        }
        return m;
    }

    static void quiver(Tip tip, PoseStack pose, MultiBufferSource buffers, int light) {
        MADE.computeIfAbsent("ong" + tip, x -> quiver(tip)).put(pose, buffers, light);
    }

    // ---- thứ đang bay và bẫy, gọi từ bộ vẽ thực thể

    /** Vẽ một mũi đang bay hay đang cắm: mũi ở gốc tọa độ, thân lùi về phía sau theo trục -y. */
    public static void flying(Shaft shaft, PoseStack pose, MultiBufferSource buffers, int light) {
        switch (shaft.look()) {
            case ARROW, SHORT -> {
                boolean small = shaft.look() == Shaft.Look.SHORT;
                pose.translate(0, -(small ? 0.66f : ARROW) - 0.06, 0);
                arrow(shaft.tip(), small, pose, buffers, light);
            }
            case KNIFE -> {
                pose.scale(1.15f, 1.15f, 1.15f);
                pose.translate(0, -0.3, 0);
                knife(pose, buffers, light);
            }
            case SPEAR -> {
                pose.translate(0, -0.9, 0);
                spear(pose, buffers, light);
            }
            default -> {
                float size = shaft.look() == Shaft.Look.SUN ? 1.7f : 1.15f;
                pose.scale(size, size, size);
                pose.translate(0, -0.45, 0);
                bolt(shaft.look() != Shaft.Look.BOLT, pose, buffers, light);
            }
        }
    }

    private static Mesh jaw(boolean shut) {
        Mesh m = new Mesh();
        RandomSource g = RandomSource.create(15);
        int iron = 0x8C9298;
        m.prism(0, 0.01f, 0, 0.03f, 0.09f, 0.08f, 0.001f, 8, 0, 0, 0, METAL, 0xB0703C, g);
        m.tube(new Vector3f[] {v(-0.34f, 0.03f, 0), v(0.34f, 0.03f, 0)}, 0.018f, 0.018f, 5, METAL, shade(iron, 0.8f));
        for (int s = -1; s < 2; s += 2) {
            int side = s;
            float open = shut ? 1.45f : 0.12f;
            Function<Float, Vector3f> rim = t -> {
                float a = t * Mth.PI, x = 0.33f * Mth.cos(a), out = 0.33f * Mth.sin(a);
                return v(x, 0.035f + out * Mth.sin(open), side * out * Mth.cos(open));
            };
            m.tube(arc(13, rim), 0.017f, 0.017f, 5, METAL, iron);
            for (int i = 1; i < 10; i++) { // răng
                Vector3f at = rim.apply(i / 10f), in = shut ? v(0, 0.02f, -side * 0.07f) : v(0, 0.075f, -side * 0.02f);
                m.tube(new Vector3f[] {at, new Vector3f(at).add(in)}, 0.014f, 0.001f, 4, METAL, 0xDCE2E8);
            }
        }
        for (int i = 0; i < 4; i++) { // xích neo
            float x = 0.38f + i * 0.055f;
            m.tube(arc(8, t -> v(x + 0.03f * Mth.cos(t * 6.3f), 0.025f, 0.018f * Mth.sin(t * 6.3f))), 0.007f, 0.007f, 4, METAL, iron);
        }
        return m;
    }

    private static Mesh noose(float tall, boolean shut) {
        Mesh m = new Mesh();
        int rope = 0xD8BC88;
        if (!shut) {
            for (int i = 0; i < 2; i++) {
                float r = 0.36f - i * 0.03f;
                m.tube(arc(20, t -> v(r * Mth.cos(t * 6.3f), 0.03f, r * Mth.sin(t * 6.3f))), 0.014f, 0.014f, 4, BARK, shade(rope, 1 - i * 0.15f));
            }
            m.tube(arc(8, t -> v(0.36f - 0.1f * t, 0.03f + (tall - 0.05f) * t, 0.08f * Mth.sin(t * 3.14f))), 0.012f, 0.012f, 4, BARK, rope);
            for (int i = 0; i < 3; i++) { // que gài
                float a = i * 2.1f;
                m.tube(new Vector3f[] {v(0.36f * Mth.cos(a), 0, 0.36f * Mth.sin(a)), v(0.36f * Mth.cos(a), 0.12f, 0.36f * Mth.sin(a))}, 0.012f, 0.008f, 4, WOOD, 0xB08858);
            }
        }
        return m;
    }

    private static Mesh pit(boolean shut) {
        Mesh m = new Mesh();
        RandomSource g = RandomSource.create(17);
        for (int i = 0; i < 16; i++) { // mép hố
            float a = i * 0.3927f + g.nextFloat() * 0.2f, r = 0.52f + 0.08f * g.nextFloat();
            m.rock(r * Mth.cos(a), 0.02f, r * Mth.sin(a), 0.08f, 0.05f, 0.08f, 0.2f, SOIL, 0xA07850, g);
        }
        for (int i = 0; i < 24; i++) { // lòng hố tối
            float a = i * 0.2618f, b = a + 0.2618f;
            m.quad(v(0, 0.012f, 0), v(0.52f * Mth.cos(a), 0.016f, 0.52f * Mth.sin(a)), v(0.52f * Mth.cos(b), 0.016f, 0.52f * Mth.sin(b)), v(0, 0.012f, 0), SOIL, 0x2A2018);
        }
        for (int i = 0; i < 11; i++) {
            float a = i * 2.4f, r = 0.13f * Mth.sqrt(i);
            m.prism(r * Mth.cos(a), 0, r * Mth.sin(a), shut ? 0.3f : 0.07f, 0.03f, 0.022f, 0.09f, 5, a, 0, 0, WOOD, 0xD8B080, g);
        }
        if (!shut) { // cành lá che
            for (int i = 0; i < 12; i++) {
                float a = i * 2.4f, r = 0.14f * Mth.sqrt(i);
                m.tuft(r * Mth.cos(a), 0.09f, r * Mth.sin(a), 0.17f, 0x8CA860, g);
            }
        }
        return m;
    }

    private static Mesh bait() {
        Mesh m = new Mesh();
        RandomSource g = RandomSource.create(18);
        m.tube(new Vector3f[] {v(0, 0, 0), v(0.02f, 0.62f, 0), v(0.16f, 0.68f, 0)}, 0.02f, 0.012f, 5, WOOD, 0xA07848);
        m.tube(new Vector3f[] {v(0.16f, 0.68f, 0), v(0.16f, 0.5f, 0)}, 0.006f, 0.006f, 4, BARK, 0xE0C890);
        m.rock(0.16f, 0.41f, 0, 0.085f, 0.1f, 0.085f, 0.1f, LEATHER, 0xB4623C, g);
        m.tube(arc(9, t -> v(0.16f + 0.05f * Mth.cos(t * 6.3f), 0.5f, 0.05f * Mth.sin(t * 6.3f))), 0.01f, 0.01f, 4, BARK, 0xE0C890);
        for (int i = 0; i < 5; i++) {
            m.rock(0.06f * Mth.cos(i * 1.3f), 0.03f, 0.06f * Mth.sin(i * 1.3f), 0.032f, 0.03f, 0.032f, 0, CAP, 0xD04050, g);
        }
        return m;
    }

    public static void snare(Snare snare, PoseStack pose, MultiBufferSource buffers, int light) {
        boolean shut = snare.sprung();
        (switch (snare.kind()) {
            case JAW -> MADE.computeIfAbsent("kep" + shut, x -> jaw(shut));
            case NOOSE -> noose(snare.tall(), shut);
            case PIT -> MADE.computeIfAbsent("ho" + shut, x -> pit(shut));
            case BAIT -> MADE.computeIfAbsent("moi", x -> bait());
        }).put(pose, buffers, light);
    }

    // ---- món đồ trong ô, trên đất, trong khung

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (Motion.live != null && (context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND)) {
            return; // Arms vẽ thay
        }
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        boolean flat = context == ItemDisplayContext.GUI || context == ItemDisplayContext.FIXED || context == ItemDisplayContext.GROUND;
        switch (style(stack)) {
            case 0, 1 -> {
                float size = flat ? style(stack) == 0 ? 0.62f : 0.84f : 0.86f;
                pose.scale(size, size, size);
                if (flat) {
                    pose.mulPose(Axis.YP.rotationDegrees(90));
                    pose.translate(0, 0, -0.16);
                }
                if (flat) { // trong ô nhỏ thì cung phải đậm nét hơn và cong rõ hơn
                    Look k = look(stack);
                    MADE.computeIfAbsent("hinh" + k.kind, x -> bow(k, 0.3f, 2.4f)).put(pose, buffers, light);
                } else {
                    bow(stack, pose, buffers, light, 0, null, 0);
                }
            }
            case 2 -> {
                float size = flat ? 1.25f : 0.9f;
                pose.scale(size, size, size);
                pose.translate(0, flat ? -0.16 : 0, 0);
                hand(3, pose, buffers, light);
            }
            case 3 -> {
                if (flat) {
                    pose.scale(0.98f, 0.98f, 0.98f);
                    pose.mulPose(Axis.XP.rotationDegrees(62)); // nhìn từ trên xuống cho thấy cả hai cánh
                    pose.translate(0, 0, 0.16);
                }
                crossbow(0.55f, 1, false, Tip.STEEL, pose, buffers, light);
            }
            default -> {
                float size = flat ? 0.58f : 0.9f;
                pose.scale(size, size, size);
                pose.translate(0, flat ? -0.12 : 0, 0);
                spear(pose, buffers, light);
            }
        }
        pose.popPose();
    }

    public static boolean is(ItemStack stack) {
        return style(stack) >= 0;
    }
}
