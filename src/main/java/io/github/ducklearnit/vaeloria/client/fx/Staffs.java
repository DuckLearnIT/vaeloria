package io.github.ducklearnit.vaeloria.client.fx;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.client.ClientState;
import io.github.ducklearnit.vaeloria.core.Element;
import io.github.ducklearnit.vaeloria.item.StaffItem;
import io.github.ducklearnit.vaeloria.magic.Spell;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import static io.github.ducklearnit.vaeloria.client.fx.Mesh.*;

/**
 * Hình cây trượng: thân chạm trổ, đầu lớn, tinh thể lơ lửng có vành sáng xoay quanh. Trượng sáng dần khi vẽ phép và khi giữ phép chờ phóng.
 * Gốc tọa độ ở chỗ tay nắm, trục y dọc theo thân, một đơn vị là một khối.
 */
public final class Staffs extends BlockEntityWithoutLevelRenderer {
    private static Staffs made;
    private static final Map<Integer, Mesh> BODIES = new HashMap<>();
    private static final Mesh[] GEMS = new Mesh[StaffItem.Core.values().length];
    private static final int[] WOODS = {0xC89A66, 0x9A5A3E, 0xF4ECDC};
    private static final int[] METALS = {0xB8905C, 0xE8985C, 0xFFE08C};
    private static final int[] GRIPS = {0xFFE0C0, 0xD87060, 0x88A8E0};
    /** Màu sáng của từng loại lõi. */
    private static final int[] HUES = {0xD8D0FF, 0xFFA23A, 0x8ADCFF, 0x9CF4D0, 0xFFC070, 0x9CE860};
    private static final float TOP = 0.62f;

    /** Lớp vẽ sáng dùng chung shader với hiệu ứng phép, để vẽ được cả trong tay lẫn trong túi đồ. */
    static final class Shine extends RenderType {
        static final RenderType TYPE = create("vaeloria_shine", DefaultVertexFormat.PARTICLE, VertexFormat.Mode.QUADS, 2048, false, true, CompositeState.builder()
                .setShaderState(new ShaderStateShard(() -> Brush.shader))
                .setTextureState(new TextureStateShard(Vaeloria.id("textures/fx/sprites.png"), true, true))
                .setTransparencyState(new TransparencyStateShard("vaeloria_premult", () -> {
                    RenderSystem.enableBlend();
                    RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
                }, () -> {
                    RenderSystem.disableBlend();
                    RenderSystem.defaultBlendFunc();
                }))
                .setCullState(NO_CULL).setWriteMaskState(COLOR_WRITE).createCompositeState(false));

        private Shine() {
            super("", DefaultVertexFormat.PARTICLE, VertexFormat.Mode.QUADS, 0, false, false, () -> {}, () -> {});
        }
    }

    private Staffs() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    public static Staffs get() {
        return made == null ? made = new Staffs() : made;
    }

    // ---- thân

    private static Vector3f v(float x, float y, float z) {
        return new Vector3f(x, y, z);
    }

    private static Vector3f[] path(int n, java.util.function.Function<Float, Vector3f> at) {
        Vector3f[] p = new Vector3f[n];
        for (int i = 0; i < n; i++) {
            p[i] = at.apply(i / (n - 1f));
        }
        return p;
    }

    /** Vòng kim loại ôm thân. */
    private static void band(Mesh m, float y, float r, float h, int metal, RandomSource g) {
        m.prism(0, y - h / 2, 0, h, r, r, 0.001f, 10, 0, 0, 0, METAL, metal, g);
    }

    private static Mesh body(int tier, int shaft, int head, boolean small) {
        RandomSource g = RandomSource.create(tier * 31L + shaft * 7L + head);
        Mesh m = new Mesh();
        int wood = WOODS[tier], metal = METALS[tier], grip = GRIPS[tier];
        float foot = small ? -0.62f : -1.38f, tall = TOP - foot;
        switch (StaffItem.Shaft.values()[shaft]) {
            case OAK -> { // hai thân sồi bện vào nhau
                float turns = tall * 5.2f;
                for (int k = 0; k < 2; k++) {
                    float side = k * Mth.PI;
                    m.tube(path(small ? 20 : 34, t -> {
                        float a = side + t * turns, r = 0.042f + 0.022f * Mth.sin(t * 9) * (1 - t) + (t > 0.9f ? (t - 0.9f) * 0.35f : 0);
                        return v(Mth.cos(a) * r, foot + tall * t, Mth.sin(a) * r);
                    }), 0.042f, 0.05f, 7, WOOD, k == 0 ? wood : Mesh.shade(wood, 0.76f));
                }
                m.rock(0.075f, foot + tall * 0.34f, 0.01f, 0.045f, 0.055f, 0.04f, 0.3f, WOOD, Mesh.shade(wood, 0.85f), g); // mắt gỗ
                m.rock(-0.07f, foot + tall * 0.78f, 0.02f, 0.04f, 0.05f, 0.04f, 0.3f, WOOD, wood, g);
            }
            case WILLOW -> { // thân mảnh uốn chữ S, dây bạc và lá quấn theo
                java.util.function.Function<Float, Vector3f> line = t -> v(0.075f * Mth.sin(t * Mth.TWO_PI) * (1 - t * 0.5f), foot + tall * t, 0.03f * Mth.sin(t * 4.5f) * (1 - t));
                m.tube(path(26, line), 0.036f, 0.048f, 8, WOOD, wood);
                m.tube(path(46, t -> {
                    Vector3f c = line.apply(0.12f + t * 0.88f);
                    float a = t * tall * 9;
                    return c.add(Mth.cos(a) * 0.066f, 0, Mth.sin(a) * 0.066f);
                }), 0.012f, 0.016f, 5, METAL, metal);
                for (int i = 0; i < (small ? 5 : 9); i++) {
                    float t = 0.16f + i * (0.8f / (small ? 5 : 9));
                    if (Math.abs(foot + tall * t) < 0.16f) {
                        continue;
                    }
                    Vector3f c = line.apply(t);
                    float a = i * 2.3f, x = Mth.cos(a), z = Mth.sin(a);
                    Vector3f root = v(c.x + x * 0.05f, c.y, c.z + z * 0.05f), tip = v(c.x + x * 0.17f, c.y + 0.11f, c.z + z * 0.17f), side = v(-z * 0.035f, 0.02f, x * 0.035f), mid = new Vector3f(root).lerp(tip, 0.5f);
                    m.quad(root, new Vector3f(mid).add(side), tip, new Vector3f(mid).sub(side), MOSS, i % 3 == 0 ? 0xFFF0A0 : 0xC8F0A8);
                }
            }
            case BONE -> { // đốt xương nối nhau, gai nhỏ hai bên
                int n = small ? 8 : 14;
                for (int i = 0; i < n; i++) {
                    float t = i / (float) n, y = foot + tall * t, h = tall / n, r = 0.05f + 0.012f * Mth.sin(t * 7);
                    m.prism(0, y, 0, h * 0.42f, r * 1.3f, r * 0.78f, 0, 8, i, 0, 0, BONE, i % 2 == 0 ? 0xFFF4E0 : 0xE8D8BC, g);
                    m.prism(0, y + h * 0.42f, 0, h * 0.58f, r * 0.78f, r * 1.3f, 0, 8, i, 0, 0, BONE, 0xF4E8D0, g);
                    if (Math.abs(y) > 0.14f) {
                        for (int s = -1; s < 2; s += 2) {
                            m.prism(s * r * 0.9f, y + h * 0.35f, 0, 0.02f, 0.02f, 0.016f, 0.07f + 0.05f * t, 5, 0, s * 1.3f, 0, BONE, 0xFFF8EA, g);
                        }
                    }
                }
                m.tube(path(24, t -> v(0.062f * Mth.cos(t * 11), foot + tall * (0.1f + 0.85f * t), 0.062f * Mth.sin(t * 11))), 0.008f, 0.012f, 4, METAL, metal);
            }
        }
        // tay nắm quấn da, hai vòng khóa, mũi chân
        m.tube(path(9, t -> v(0, -0.15f + 0.34f * t, 0)), 0.071f, 0.071f, 9, LEATHER, grip);
        band(m, -0.16f, 0.086f, 0.045f, metal, g);
        band(m, 0.2f, 0.086f, 0.045f, metal, g);
        if (!small) {
            band(m, foot + 0.17f, 0.082f, 0.05f, metal, g);
            m.prism(0, foot + 0.05f, 0, -0.06f, 0.075f, 0.05f, -0.16f, 8, 0, 0, 0, METAL, metal, g);
        }
        // đài đỡ đầu trượng: loe ra như đài hoa
        m.prism(0, TOP - 0.07f, 0, 0.1f, 0.06f, 0.115f, 0.02f, 10, 0, 0, 0, METAL, metal, g);
        for (int i = 0; i < 5; i++) {
            float a = i * Mth.TWO_PI / 5, c = Mth.cos(a), s = Mth.sin(a);
            m.prism(c * 0.09f, TOP - 0.05f, s * 0.09f, 0.03f, 0.025f, 0.02f, 0.11f, 4, a, c * 0.75f, s * 0.75f, METAL, metal, g);
        }
        switch (StaffItem.Head.values()[head]) {
            case POINT -> point(m, metal, wood, g);
            case RING -> ring(m, metal, g);
            case LAMP -> lamp(m, metal, g);
        }
        return m;
    }

    /** Lưỡi cong dẹt: gốc ở p[0], ngọn nhọn ở cuối. */
    private static void blade(Mesh m, Vector3f[] p, float wide, float thick, Vector3f flat, int cell, int color) {
        for (int i = 0; i + 1 < p.length; i++) {
            float t0 = i / (p.length - 1f), t1 = (i + 1) / (p.length - 1f), w0 = wide * Mth.sin(Mth.PI * (0.22f + 0.78f * t0)), w1 = wide * Mth.sin(Mth.PI * (0.22f + 0.78f * t1));
            Vector3f dir = new Vector3f(p[i + 1]).sub(p[i]).normalize(), out = new Vector3f(dir).cross(flat).normalize();
            for (int s = -1; s < 2; s += 2) {
                Vector3f f = new Vector3f(flat).mul(thick * s * (1 - t0)), f1 = new Vector3f(flat).mul(thick * s * (1 - t1));
                Vector3f a = new Vector3f(p[i]).add(f), b = new Vector3f(p[i + 1]).add(f1);
                Vector3f behind = new Vector3f(p[i]).sub(new Vector3f(flat).mul(s));
                m.outward(new Vector3f(p[i]).add(new Vector3f(out).mul(w0)), a, b, new Vector3f(p[i + 1]).add(new Vector3f(out).mul(w1)), behind, cell, color);
                m.outward(a, new Vector3f(p[i]).sub(new Vector3f(out).mul(w0 * 0.6f)), new Vector3f(p[i + 1]).sub(new Vector3f(out).mul(w1 * 0.6f)), b, behind, cell, Mesh.shade(color, 0.82f));
            }
        }
    }

    /** Đầu nhọn: hai lưỡi cong như cánh chim ôm tinh thể dài, thêm hai vuốt nhỏ trước sau. */
    private static void point(Mesh m, int metal, int wood, RandomSource g) {
        for (int s = -1; s < 2; s += 2) {
            int side = s;
            blade(m, path(12, t -> v(side * (0.06f + 0.34f * Mth.sin(t * 2.5f) - 0.03f * t), TOP + 0.02f + 0.86f * t, 0)), 0.075f, 0.022f, v(0, 0, 1), METAL, metal);
            blade(m, path(8, t -> v(side * (0.2f + 0.26f * t), TOP + 0.24f - 0.2f * Mth.sin(t * 2.2f), 0)), 0.045f, 0.016f, v(0, 0, 1), METAL, Mesh.shade(metal, 0.86f));
            m.tube(path(8, t -> v(0, TOP + 0.02f + 0.36f * t, side * (0.07f + 0.13f * Mth.sin(t * 2.7f)))), 0.026f, 0.006f, 6, METAL, metal);
        }
    }

    /** Đầu vòng: vầng trăng khuyết lớn, mép ngoài có tia nhọn, hai ngọn thon lại ở trên. */
    private static void ring(Mesh m, int metal, RandomSource g) {
        float cy = TOP + 0.43f, r = 0.36f;
        float open = 0.5f;
        for (int s = -1; s < 2; s += 2) {
            int side = s;
            float span = Mth.PI - open;
            blade(m, path(18, t -> v(side * r * Mth.sin(t * span), cy - r * Mth.cos(t * span), 0)), 0.07f, 0.026f, v(0, 0, 1), METAL, metal);
            for (int i = 1; i < 4; i++) {
                float a = i * 0.68f, c = Mth.sin(a) * side, n = -Mth.cos(a);
                m.prism(c * (r + 0.05f), cy + n * (r + 0.05f), 0, 0.001f, 0.03f, 0.03f, 0.001f, 4, 0, 0, 0, METAL, metal, g);
                m.tri(v(c * (r + 0.05f) - n * 0.04f, cy + n * (r + 0.05f) + c * 0.04f, 0), v(c * (r + 0.05f) + n * 0.04f, cy + n * (r + 0.05f) - c * 0.04f, 0), v(c * (r + 0.17f), cy + n * (r + 0.17f), 0), METAL, metal);
            }
            // chuông nhỏ treo ở hai ngọn trăng
            float tx = side * r * Mth.sin(span) * 1.02f, ty = cy - r * Mth.cos(span);
            m.tube(path(5, t -> v(side * 0.3f, cy - 0.3f - 0.16f * t, 0.01f)), 0.008f, 0.008f, 4, METAL, metal);
            m.prism(side * 0.3f, cy - 0.47f, 0.01f, -0.01f, 0.03f, 0.03f, -0.07f, 6, 0, 0, 0, GEM, 0xFFE0A0, g);
            m.rock(tx, ty, 0, 0.024f, 0.024f, 0.024f, 0, METAL, metal, g);
        }
    }

    /** Đầu đèn: lồng sáu nan cong như búp sen, mái chóp, quả sáng ở giữa; dáng lồng đèn của Aurelia. */
    private static void lamp(Mesh m, int metal, RandomSource g) {
        float y = TOP + 0.05f;
        m.prism(0, y, 0, 0.05f, 0.15f, 0.19f, 0.01f, 12, 0, 0, 0, METAL, metal, g);
        for (int i = 0; i < 6; i++) {
            float a = i * Mth.TWO_PI / 6, c = Mth.cos(a), s = Mth.sin(a);
            m.tube(path(11, t -> {
                float r = 0.16f + 0.12f * Mth.sin(t * 2.5f) - 0.05f * t;
                return v(c * r, y + 0.05f + 0.52f * t, s * r);
            }), 0.018f, 0.014f, 5, METAL, metal);
            // mũi hất ở chân mái
            m.prism(c * 0.21f, y + 0.57f, s * 0.21f, 0.01f, 0.022f, 0.018f, 0.1f, 4, a, c * 0.7f, s * 0.7f, METAL, metal, g);
        }
        m.prism(0, y + 0.55f, 0, 0.045f, 0.23f, 0.2f, 0.001f, 12, 0, 0, 0, METAL, metal, g);
        m.prism(0, y + 0.59f, 0, 0.1f, 0.19f, 0.07f, 0.02f, 12, 0, 0, 0, METAL, Mesh.shade(metal, 0.85f), g);
        m.rock(0, y + 0.72f, 0, 0.045f, 0.045f, 0.045f, 0, METAL, metal, g);
        m.prism(0, y + 0.75f, 0, 0.03f, 0.02f, 0.014f, 0.15f, 6, 0, 0, 0, METAL, metal, g);
        for (int i = 0; i < 3; i++) {
            float a = i * Mth.TWO_PI / 3 + 0.5f, c = Mth.cos(a) * 0.215f, s = Mth.sin(a) * 0.215f;
            m.tube(path(4, t -> v(c, y + 0.56f - 0.12f * t, s)), 0.006f, 0.006f, 4, METAL, metal);
            m.prism(c, y + 0.44f, s, -0.01f, 0.02f, 0.02f, -0.06f, 5, 0, 0, 0, GEM, 0xFFD890, g);
        }
    }

    // ---- lõi

    private static Mesh gem(int core) {
        RandomSource g = RandomSource.create(core + 5);
        Mesh m = new Mesh();
        m.bright = true;
        switch (StaffItem.Core.values()[core]) {
            case PLAIN -> {
                m.clear = true;
                m.prism(0, -0.06f, 0, 0.12f, 0.085f, 0.085f, 0.16f, 6, 0, 0, 0, GEM, 0xE8E0FF, g);
                m.prism(0, -0.06f, 0, -0.01f, 0.085f, 0.085f, -0.15f, 6, 0, 0, 0, GEM, 0xD0C8F0, g);
            }
            case AMBER -> {
                m.clear = true;
                m.rock(0, 0, 0, 0.11f, 0.135f, 0.11f, 0.05f, GEM, 0xFFB04A, g);
                m.prism(0, 0.1f, 0, 0.02f, 0.05f, 0.04f, 0.13f, 6, 0, 0, 0, GEM, 0xFFD080, g);
            }
            case MIST -> {
                m.clear = true;
                for (int i = 0; i < 5; i++) {
                    float a = i * 1.257f, q = i == 0 ? 0 : 0.045f, h = i == 0 ? 0.2f : 0.1f + 0.02f * i;
                    m.prism(Mth.cos(a) * q, -0.1f, Mth.sin(a) * q, h, 0.045f, 0.035f, h * 0.6f, 6, a, Mth.cos(a) * 0.5f * Math.min(1, i), Mth.sin(a) * 0.5f * Math.min(1, i), ICE, 0xD8F4FF, g);
                }
            }
            case FEATHER -> {
                m.clear = true;
                m.prism(0, -0.02f, 0, 0.05f, 0.07f, 0.07f, 0.24f, 4, 0, 0, 0, GEM, 0x9CF0D0, g);
                m.prism(0, -0.02f, 0, -0.01f, 0.07f, 0.07f, -0.18f, 4, 0, 0, 0, GEM, 0x70D0B8, g);
                for (int s = -1; s < 2; s += 2) {
                    int side = s;
                    blade(m, path(7, t -> v(side * (0.07f + 0.16f * t), 0.02f + 0.16f * Mth.sin(t * 1.9f), 0)), 0.04f, 0.008f, v(0, 0, 1), METAL, 0xE8FFF4);
                }
            }
            case STONE -> {
                m.rock(0, 0, 0, 0.12f, 0.12f, 0.12f, 0.22f, LAVA, 0xFFE0A0, g);
                for (int i = 0; i < 4; i++) {
                    float a = i * 1.57f + 0.4f;
                    m.rock(Mth.cos(a) * 0.1f, 0.05f * (i % 2 * 2 - 1), Mth.sin(a) * 0.1f, 0.045f, 0.045f, 0.045f, 0.3f, STONE, 0xE8D0A8, g);
                }
            }
            case THORN -> {
                m.clear = true;
                m.prism(0, -0.05f, 0, 0.1f, 0.075f, 0.065f, 0.15f, 5, 0, 0, 0, GEM, 0xB0F070, g);
                m.prism(0, -0.05f, 0, -0.01f, 0.075f, 0.075f, -0.13f, 5, 0, 0, 0, GEM, 0x88D050, g);
                m.tube(path(18, t -> v(0.105f * Mth.cos(t * 10), -0.15f + 0.32f * t, 0.105f * Mth.sin(t * 10))), 0.016f, 0.008f, 5, BARK, 0xE86A5A);
            }
        }
        return m;
    }

    // ---- vẽ

    /** Ô sáng quay mặt về phía người nhìn, đặt tại gốc của {@code pose}. */
    static void face(VertexConsumer out, PoseStack pose, Sprite sprite, float wide, float tall, float roll, int color, float alpha, float heat) {
        Matrix4f at = pose.last().pose();
        float scale = (float) Math.sqrt(at.m00() * at.m00() + at.m01() * at.m01() + at.m02() * at.m02()), flip = at.determinant3x3() < 0 ? -1 : 1;
        float x = at.m30(), y = at.m31(), z = at.m32(), c = Mth.cos(roll) * scale, s = Mth.sin(roll) * scale;
        corner(out, x - c * wide + s * tall, y - s * wide - c * tall, z, sprite.u0, sprite.v0 + 1f / Sprite.ROWS, color, alpha, heat);
        corner(out, x + c * wide + s * tall, y + s * wide - c * tall, z, sprite.u0 + 1f / Sprite.COLUMNS, sprite.v0 + 1f / Sprite.ROWS, color, alpha, heat);
        corner(out, x + c * wide - s * tall, y + s * wide + c * tall, z, sprite.u0 + 1f / Sprite.COLUMNS, sprite.v0, color, alpha, heat);
        corner(out, x - c * wide - s * tall, y - s * wide + c * tall, z, sprite.u0, sprite.v0, color, alpha, heat);
    }

    private static void corner(VertexConsumer out, float x, float y, float z, float u, float v, int color, float alpha, float heat) {
        out.addVertex(x, y, z).setUv(u, v).setColor(color >> 16 & 255, color >> 8 & 255, color & 255, (int) (Mth.clamp(alpha, 0, 1) * 255)).setUv2(0, 20 | (int) (heat * 127) << 8);
    }

    /** Ô sáng nằm trong mặt phẳng ngang của {@code pose}. */
    private static void disc(VertexConsumer out, PoseStack pose, Sprite sprite, float r, int color, float alpha, float heat) {
        Matrix4f at = pose.last().pose();
        float[][] c = {{-r, r, 0, 1}, {r, r, 1, 1}, {r, -r, 1, 0}, {-r, -r, 0, 0}};
        for (float[] k : c) {
            Vector3f p = at.transformPosition(k[0], 0, k[1], new Vector3f());
            corner(out, p.x, p.y, p.z, sprite.u0 + k[2] / Sprite.COLUMNS, sprite.v0 + k[3] / Sprite.ROWS, color, alpha, heat);
        }
    }

    private static int tier(ItemStack stack) {
        String name = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        return name.startsWith("whitestone") ? 2 : name.startsWith("solbrook") ? 1 : 0;
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (Motion.live != null && (context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND)) {
            return; // Arms vẽ thay
        }
        int tier = tier(stack), shaft = StaffItem.shaft(stack).ordinal(), head = StaffItem.head(stack).ordinal(), core = StaffItem.core(stack).ordinal();
        boolean small = context == ItemDisplayContext.GUI || context == ItemDisplayContext.FIXED, broken = StaffItem.broken(stack);
        Mesh body = BODIES.computeIfAbsent(tier * 100 + shaft * 10 + head + (small ? 1000 : 0), k -> body(tier, shaft, head, small));
        if (GEMS[core] == null) {
            GEMS[core] = gem(core);
        }
        Minecraft mc = Minecraft.getInstance();
        float partial = mc.getTimer().getGameTimeDeltaPartialTick(true), time = mc.level == null ? 0 : (mc.level.getGameTime() % 100000) + partial;
        boolean held = mc.player != null && mc.player.getMainHandItem() == stack && !small;
        float glow = held ? Hands.glow(partial) : 0;
        int hue = HUES[core], ring = hue;
        Spell spell = held ? Spell.ALL.get(ClientState.ready) : null;
        if (spell != null || held && !ClientState.glyphs.isEmpty()) {
            Element e = spell != null ? spell.element() : Element.of(ClientState.glyphs.get(0).id());
            ring = Palette.of(e).main;
            hue = Brush.mix(hue, ring, glow);
        }
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        body.put(pose, buffers, light);
        float lift = switch (StaffItem.Head.values()[head]) {
            case POINT -> 0.46f;
            case RING -> 0.43f;
            case LAMP -> 0.33f;
        };
        pose.pushPose();
        pose.translate(0, TOP + lift + (broken ? -0.2f : 0.018f * Mth.sin(time * 0.09f)), 0);
        if (broken) { // trượng gãy: tinh thể tắt, nghiêng xuống
            pose.mulPose(Axis.ZP.rotationDegrees(38));
            GEMS[core].put(pose, buffers, light);
            pose.popPose();
            pose.popPose();
            return;
        }
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(time * (1.6f + glow * 7)));
        float grow = (head == 0 ? 1.35f : head == 1 ? 1.25f : 1) * (1 + glow * 0.12f);
        pose.scale(grow, grow * (head == 0 ? 1.25f : 1), grow);
        GEMS[core].put(pose, buffers, light);
        pose.popPose();
        VertexConsumer out = buffers.getBuffer(Shine.TYPE);
        float beat = 0.85f + 0.15f * Mth.sin(time * 0.14f), base = small ? 0.5f : 0.42f;
        face(out, pose, Sprite.GLOW, 0.34f + 0.3f * glow, 0.34f + 0.3f * glow, 0, hue, (base + 0.5f * glow) * beat, 0);
        face(out, pose, Sprite.GLINT, 0.2f + 0.3f * glow, 0.2f + 0.3f * glow, 0.5f, 0xFFFFFF, (0.25f + 0.65f * glow) * beat, 1);
        // hai vành sáng mảnh xoay chéo nhau quanh tinh thể, sáng lên khi tụ phép
        for (int i = 0; i < 2; i++) {
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(time * (i == 0 ? 2.2f : -1.5f) * (1 + glow * 2.5f)));
            pose.mulPose(Axis.ZP.rotationDegrees(i == 0 ? 24 : -62));
            float r = (head == 2 ? 0.34f : 0.25f) + 0.07f * glow - i * 0.045f;
            disc(out, pose, i == 0 ? Sprite.RING : Sprite.SUN, r * 1.15f, ring, (i == 0 ? 0.4f : 0.12f) + (i == 0 ? 0.6f : 0.8f) * glow, 0.4f);
            pose.popPose();
        }
        if (head == 0) { // ba mảnh nhỏ bay quanh tinh thể dài
            for (int i = 0; i < 3; i++) {
                float a = time * 0.05f * (1 + glow * 2) + i * 2.094f;
                pose.pushPose();
                pose.translate(Mth.cos(a) * 0.21f, 0.05f * Mth.sin(time * 0.08f + i * 2), Mth.sin(a) * 0.21f);
                face(out, pose, Sprite.SHARD2, 0.035f, 0.085f, 0, hue, 0.95f, 0.6f);
                pose.popPose();
            }
        }
        pose.popPose();
        pose.popPose();
    }
}
