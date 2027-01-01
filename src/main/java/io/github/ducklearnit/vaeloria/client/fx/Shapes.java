package io.github.ducklearnit.vaeloria.client.fx;

import static io.github.ducklearnit.vaeloria.client.fx.Bursts.mid;
import static io.github.ducklearnit.vaeloria.client.fx.Bursts.rnd;
import static io.github.ducklearnit.vaeloria.client.fx.Effects.some;
import static io.github.ducklearnit.vaeloria.client.fx.Mesh.*;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.core.Element;
import io.github.ducklearnit.vaeloria.magic.PropEntity;
import io.github.ducklearnit.vaeloria.magic.Spell;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** Khối của phép: chông băng, tảng đá, cột đất, rễ cây. Dựng bằng hình nhiều mặt chứ không mượn khối của game. Mỗi loại có bốn dáng. */
public final class Shapes {
    public static final ResourceLocation ROCK = Vaeloria.id("textures/fx/mesh.png");
    private static final Map<String, Mesh> MADE = new HashMap<>();

    private Shapes() {}

    private static Vector3f[] bend(float x, float z, float a, float reach, float high, int n, float curl) {
        Vector3f[] p = new Vector3f[n];
        for (int i = 0; i < n; i++) {
            float t = i / (n - 1f), q = reach * Mth.sin(t * Mth.HALF_PI), w = a + curl * t * t;
            p[i] = new Vector3f(x + Mth.cos(w) * q, high * (1 - Mth.cos(t * Mth.PI * 0.75f)) * 0.6f, z + Mth.sin(w) * q);
        }
        return p;
    }

    private static Mesh make(String name, int variant) {
        RandomSource g = RandomSource.create(name.hashCode() * 31L + variant);
        Mesh m = new Mesh();
        switch (name) {
            case "da_chay" -> {
                m.centred = m.bright = true;
                m.rock(0, 0, 0, 0.5f, 0.5f, 0.5f, 0.2f, LAVA, 0xFFFFFF, g);
            }
            case "tan_lua" -> {
                m.bright = true;
                for (int i = 0; i < 4; i++) {
                    float a = i * 1.57f + g.nextFloat(), q = i == 0 ? 0 : 0.42f;
                    m.rock(Mth.cos(a) * q, 0.16f, Mth.sin(a) * q, i == 0 ? 0.42f : 0.2f, i == 0 ? 0.36f : 0.18f, i == 0 ? 0.42f : 0.2f, 0.25f, LAVA, 0xFFFFFF, g);
                }
            }
            case "nui_lua" -> {
                m.prism(0, 0, 0, 0.95f, 1.05f, 0.34f, -0.22f, 9, 0.2f, 0, 0, STONE, 0x6A5A56, g);
                for (int i = 0; i < 7; i++) {
                    float a = i * 0.9f + g.nextFloat() * 0.4f;
                    m.rock(Mth.cos(a) * 0.86f, 0.12f, Mth.sin(a) * 0.86f, 0.24f, 0.24f, 0.24f, 0.3f, i % 2 == 0 ? LAVA : STONE, i % 2 == 0 ? 0xFFFFFF : 0x6A5A56, g);
                }
            }
            case "nhu_bang" -> {
                m.clear = true;
                for (int i = 0; i < 6; i++) {
                    float a = i * 1.25f + g.nextFloat(), q = i == 0 ? 0 : 0.34f + g.nextFloat() * 0.2f, h = i == 0 ? 2.3f : 0.7f + g.nextFloat() * 0.9f, lean = i == 0 ? 0.06f : 0.34f;
                    m.prism(Mth.cos(a) * q, -0.1f, Mth.sin(a) * q, h * 0.55f, 0.28f * (i == 0 ? 1.25f : 0.8f), 0.24f * (i == 0 ? 1.1f : 0.7f), h * 0.6f, 6, a, Mth.cos(a) * lean, Mth.sin(a) * lean, ICE, i % 2 == 0 ? 0xFFFFFF : 0xC8ECFF, g);
                }
            }
            case "nhu_roi" -> {
                m.clear = true;
                m.prism(0, 0.55f, 0, 0.9f, 0.34f, 0.26f, 0.4f, 6, 0, 0, 0, ICE, 0xF0FAFF, g);
                m.prism(0, 0.55f, 0, -0.9f, 0.34f, 0.2f, -1, 6, 0, 0, 0, ICE, 0xFFFFFF, g);
                m.prism(0.22f, 0.5f, 0.1f, -0.5f, 0.16f, 0.1f, -0.4f, 5, 0, 0.1f, 0, ICE, 0xC8ECFF, g);
            }
            case "vach_bang" -> {
                m.clear = true;
                for (int i = 0; i < 4; i++) {
                    float x = -0.42f + i * 0.28f, h = 1.25f + 0.55f * g.nextFloat() + (i == 1 || i == 2 ? 0.35f : 0);
                    m.prism(x, -0.15f, (g.nextFloat() - 0.5f) * 0.3f, h, 0.27f, 0.23f, 0.34f, 6, g.nextFloat(), (g.nextFloat() - 0.5f) * 0.08f, (g.nextFloat() - 0.5f) * 0.1f, ICE, i % 2 == 0 ? 0xFFFFFF : 0xC4E8FF, g);
                }
                for (int i = 0; i < 3; i++) {
                    m.prism(-0.35f + i * 0.35f, -0.05f, (i % 2 * 2 - 1) * 0.4f, 0.28f, 0.14f, 0.1f, 0.24f, 5, g.nextFloat(), 0, (i % 2 * 2 - 1) * 0.4f, ICE, 0xE4F6FF, g);
                }
            }
            case "bang_noi" -> {
                m.clear = true;
                m.prism(0, 0.72f, 0, 0.27f, 0.56f, 0.66f, 0.01f, 8, g.nextFloat(), 0, 0, ICE, 0xFFFFFF, g);
                m.prism(0.1f, 0.74f, 0.05f, -0.4f, 0.4f, 0.16f, -0.15f, 7, 0, 0, 0, ICE, 0x9CD4FF, g);
            }
            case "chan_bang" -> {
                m.clear = true;
                for (int i = 0; i < 9; i++) {
                    float a = i * 0.698f + g.nextFloat() * 0.2f, h = 0.4f + g.nextFloat() * 0.55f;
                    m.prism(Mth.cos(a) * 0.48f, -0.08f, Mth.sin(a) * 0.48f, h * 0.5f, 0.17f, 0.13f, h * 0.6f, 6, a, -Mth.cos(a) * 0.3f, -Mth.sin(a) * 0.3f, ICE, i % 2 == 0 ? 0xFFFFFF : 0xBCE6FF, g);
                }
            }
            case "quan_tai" -> {
                m.clear = true;
                m.prism(0, -0.1f, 0, 1.55f, 0.62f, 0.52f, 0.62f, 6, 0.3f, 0, 0, ICE, 0xE4F4FF, g);
                for (int i = 0; i < 7; i++) {
                    float a = i * 0.9f, h = 0.5f + g.nextFloat() * 0.8f;
                    m.prism(Mth.cos(a) * 0.62f, -0.1f, Mth.sin(a) * 0.62f, h * 0.6f, 0.2f, 0.15f, h * 0.4f, 5, a, Mth.cos(a) * 0.18f, Mth.sin(a) * 0.18f, i % 2 == 0 ? ICE : STONE, i % 2 == 0 ? 0xB8E4FF : 0xB0A8A0, g);
                }
            }
            case "mat_bang" -> {
                m.clear = true;
                m.prism(0, 0, 0, 0.12f, 3.4f, 3.3f, 0.02f, 9, g.nextFloat(), 0, 0, ICE, 0xE8F8FF, g);
            }
            case "hon_da", "vien_da", "tang_nui" -> {
                m.centred = true;
                m.rock(0, 0, 0, 0.52f, 0.47f, 0.5f, 0.24f, STONE, name.equals("vien_da") ? 0xC2C0A8 : 0xD0C4B4, g);
                if (name.equals("tang_nui")) {
                    for (int i = 0; i < 6; i++) {
                        float a = i * 1.05f + g.nextFloat() * 0.5f, h = (g.nextFloat() - 0.4f) * 0.5f;
                        m.rock(Mth.cos(a) * 0.4f, h, Mth.sin(a) * 0.4f, 0.2f, 0.18f, 0.2f, 0.3f, i % 3 == 0 ? MOSS : STONE, i % 3 == 0 ? 0xFFFFFF : 0xB0A494, g);
                    }
                }
            }
            case "cot_da" -> { // mặt trên phẳng để đứng
                m.prism(0, -0.1f, 0, 3.05f, 0.56f, 0.46f, 0.03f, 7, g.nextFloat(), 0, 0, STONE, 0xD0C4B4, g);
                for (int i = 0; i < 6; i++) {
                    float a = i * 1.05f + g.nextFloat() * 0.4f, h = 0.7f + g.nextFloat() * 1.6f;
                    m.prism(Mth.cos(a) * 0.44f, -0.1f, Mth.sin(a) * 0.44f, h, 0.26f, 0.19f, 0.16f, 5, a, -Mth.cos(a) * 0.03f, -Mth.sin(a) * 0.03f, STONE, i % 2 == 0 ? 0xB4A896 : 0xC8BCA8, g);
                }
            }
            case "luy_dat" -> {
                for (int i = 0; i < 3; i++) {
                    m.prism(-0.33f + i * 0.33f, -0.1f, (g.nextFloat() - 0.5f) * 0.14f, 1.75f + g.nextFloat() * 0.35f, 0.34f, 0.27f, 0.08f, 6, g.nextFloat(), 0, 0, i == 1 ? STONE : SOIL, i == 1 ? 0xC4AC8C : 0xFFF0DC, g);
                }
                for (int i = 0; i < 4; i++) {
                    m.rock(-0.4f + i * 0.27f, 0.08f, (i % 2 * 2 - 1) * 0.42f, 0.19f, 0.17f, 0.17f, 0.3f, i % 2 == 0 ? STONE : SOIL, 0xE0CCAC, g);
                }
            }
            case "hom_dat" -> { // răng đá khép lại quanh chân
                for (int i = 0; i < 8; i++) {
                    float a = i * 0.785f + g.nextFloat() * 0.2f, h = 0.7f + g.nextFloat() * 0.5f;
                    m.prism(Mth.cos(a) * 0.85f, -0.1f, Mth.sin(a) * 0.85f, h * 0.6f, 0.24f, 0.16f, h * 0.45f, 5, a, -Mth.cos(a) * 0.42f, -Mth.sin(a) * 0.42f, i % 2 == 0 ? STONE : SOIL, 0xD8C4A4, g);
                }
            }
            case "gai" -> {
                for (int i = 0; i < 6; i++) {
                    float a = i * 1.05f + g.nextFloat() * 0.5f, h = 0.7f + g.nextFloat() * 0.6f;
                    Vector3f[] p = bend(0, 0, a, 0.35f + g.nextFloat() * 0.35f, h, 7, 0.9f);
                    m.tube(p, 0.075f, 0.012f, 5, BARK, 0xA8C070);
                    for (int j = 1; j < 6; j++) {
                        float w = a + j * 2.1f;
                        m.prism(p[j].x, p[j].y, p[j].z, 0.02f, 0.035f, 0.03f, 0.15f, 4, 0, Mth.cos(w) * 0.9f, Mth.sin(w) * 0.9f, STEM, 0xE8C890, g);
                    }
                    m.tuft(p[6].x * 0.8f, p[6].y * 0.8f, p[6].z * 0.8f, 0.14f, 0xFFFFFF, g);
                }
            }
            case "go_lon" -> {
                m.centred = true;
                m.tube(new Vector3f[] {new Vector3f(-0.62f, 0, 0), new Vector3f(-0.2f, 0.03f, 0), new Vector3f(0.2f, 0, 0.03f), new Vector3f(0.62f, 0, 0)}, 0.46f, 0.42f, 9, BARK, 0xFFFFFF);
                for (int s = -1; s < 2; s += 2) {
                    for (int i = 0; i < 9; i++) {
                        float a = i * Mth.TWO_PI / 9, b = a + Mth.TWO_PI / 9, r = 0.44f;
                        Vector3f c = new Vector3f(0.62f * s, 0, 0), p = new Vector3f(0.62f * s, Mth.cos(a) * r, Mth.sin(a) * r), q = new Vector3f(0.62f * s, Mth.cos(b) * r, Mth.sin(b) * r);
                        m.tri(s > 0 ? p : q, s > 0 ? q : p, c, RINGS, 0xFFFFFF);
                    }
                }
            }
            case "rao_song" -> {
                for (int i = 0; i < 4; i++) { // thân leo bện vào nhau
                    float x = -0.42f + i * 0.28f, k = g.nextFloat() * 6;
                    Vector3f[] p = new Vector3f[8];
                    for (int j = 0; j < 8; j++) {
                        p[j] = new Vector3f(x + 0.2f * Mth.sin(j * 0.9f + k), -0.1f + j * 0.29f, 0.17f * Mth.cos(j * 1.1f + k));
                    }
                    m.tube(p, 0.12f, 0.06f, 6, BARK, i % 2 == 0 ? 0xFFFFFF : 0xC8D0A0);
                }
                for (int i = 0; i < 9; i++) {
                    m.tuft((g.nextFloat() - 0.5f) * 0.9f, 0.35f + g.nextFloat() * 1.7f, (g.nextFloat() - 0.5f) * 0.45f, 0.24f + g.nextFloat() * 0.12f, 0xFFFFFF, g);
                }
            }
            case "hoa_thit" -> {
                for (int i = 0; i < 6; i++) { // cánh hoa dày, mép răng cưa
                    float a = i * 1.047f, c = Mth.cos(a), s = Mth.sin(a), w = 0.3f;
                    Vector3f root0 = new Vector3f(c * 0.16f - s * 0.1f, 0.1f, s * 0.16f + c * 0.1f), root1 = new Vector3f(c * 0.16f + s * 0.1f, 0.1f, s * 0.16f - c * 0.1f);
                    Vector3f mid0 = new Vector3f(c * 0.62f - s * w, 0.5f, s * 0.62f + c * w), mid1 = new Vector3f(c * 0.62f + s * w, 0.5f, s * 0.62f - c * w), tip = new Vector3f(c * 0.74f, 1.02f, s * 0.74f);
                    m.quad(root0, root1, mid1, mid0, MOSS, 0xC8F0A0);
                    m.tri(mid0, mid1, tip, CAP, 0xFFB8C8);
                    for (int j = -1; j < 2; j++) {
                        m.prism(tip.x * 0.94f - s * j * 0.16f, 0.82f - Math.abs(j) * 0.14f, tip.z * 0.94f + c * j * 0.16f, 0.02f, 0.03f, 0.02f, 0.24f, 4, 0, -c * 0.7f, -s * 0.7f, STEM, 0xFFFFFF, g);
                    }
                }
                m.rock(0, 0.16f, 0, 0.3f, 0.2f, 0.3f, 0.15f, CAP, 0xFF90A0, g);
            }
            case "re" -> {
                for (int i = 0; i < 6; i++) {
                    float a = i * 1.047f + g.nextFloat() * 0.3f;
                    Vector3f[] p = new Vector3f[9];
                    for (int j = 0; j < 9; j++) {
                        float t = j / 8f, w = a + t * 2.3f, q = 0.95f - 0.45f * t;
                        p[j] = new Vector3f(Mth.cos(w) * q, -0.15f + t * 1.5f, Mth.sin(w) * q);
                    }
                    m.tube(p, 0.12f, 0.03f, 6, BARK, i % 2 == 0 ? 0xFFFFFF : 0xD0C0A0);
                }
            }
            case "coc_set" -> {
                m.prism(0, -0.1f, 0, 0.35f, 0.34f, 0.24f, 0.05f, 8, 0, 0, 0, STONE, 0xA8A0B0, g);
                m.prism(0, 0.2f, 0, 2.9f, 0.09f, 0.06f, 0.5f, 6, 0, 0, 0, COPPER, 0xFFFFFF, g);
                Vector3f[] coil = new Vector3f[40];
                for (int i = 0; i < 40; i++) {
                    float a = i * 0.75f;
                    coil[i] = new Vector3f(Mth.cos(a) * 0.2f, 0.7f + i * 0.045f, Mth.sin(a) * 0.2f);
                }
                m.tube(coil, 0.035f, 0.03f, 5, COPPER, 0xFFE0B0);
            }
            case "lang_kinh" -> {
                m.clear = m.bright = true;
                m.prism(0, 1.3f, 0, 0.9f, 0.5f, 0.42f, 0.6f, 3, 0.3f, 0, 0, GEM, 0xE8F4FF, g);
                m.prism(0, 1.3f, 0, -0.5f, 0.5f, 0.3f, -0.5f, 3, 0.3f, 0, 0, GEM, 0xD0E4FF, g);
            }
            case "tinh_the" -> {
                m.clear = m.bright = true;
                for (int i = 0; i < 5; i++) {
                    float a = i * 1.35f + g.nextFloat() * 0.4f, q = i == 0 ? 0 : 0.22f, h = i == 0 ? 1.1f : 0.45f + g.nextFloat() * 0.35f, lean = i == 0 ? 0.05f : 0.4f;
                    m.prism(Mth.cos(a) * q, -0.06f, Mth.sin(a) * q, h * 0.65f, 0.15f, 0.12f, h * 0.4f, 6, a, Mth.cos(a) * lean, Mth.sin(a) * lean, GEM, i % 2 == 0 ? 0xFFFFFF : 0xFFE8A8, g);
                }
            }
            case "den_moi" -> {
                m.prism(0, 0, 0, 0.1f, 0.24f, 0.2f, 0.02f, 6, 0, 0, 0, COPPER, 0xD0B090, g);
                m.prism(0, 0.66f, 0, 0.07f, 0.28f, 0.2f, 0.18f, 6, 0, 0, 0, COPPER, 0xD0B090, g);
                for (int i = 0; i < 6; i++) {
                    float a = i * 1.047f;
                    m.prism(Mth.cos(a) * 0.19f, 0.08f, Mth.sin(a) * 0.19f, 0.6f, 0.02f, 0.02f, 0, 4, 0, 0, 0, COPPER, 0xB08A60, g);
                }
            }
            case "nam" -> {
                for (int i = 0; i < 3; i++) {
                    float a = i * 2.3f + g.nextFloat(), q = i == 0 ? 0 : 0.34f, k = i == 0 ? 1 : 0.5f + g.nextFloat() * 0.2f, x = Mth.cos(a) * q, z = Mth.sin(a) * q;
                    m.prism(x, -0.05f, z, 0.45f * k, 0.12f * k, 0.09f * k, 0, 7, 0, 0, 0, STEM, 0xFFFFFF, g);
                    m.prism(x, 0.36f * k, z, 0.17f * k, 0.38f * k, 0.28f * k, 0.15f * k, 10, 0, 0, 0, CAP, 0xFFFFFF, g);
                }
            }
            case "cay_den" -> {
                Vector3f[] p = new Vector3f[9];
                for (int j = 0; j < 9; j++) {
                    float t = j / 8f;
                    p[j] = new Vector3f(0.2f * Mth.sin(t * 4.2f), -0.1f + t * 2.9f, 0.16f * Mth.sin(t * 5 + 1));
                }
                m.tube(p, 0.26f, 0.1f, 8, BARK, 0xF0E4D0);
                for (int i = 0; i < 7; i++) {
                    float a = i * 0.9f;
                    Vector3f top = p[5 + i % 4];
                    Vector3f[] q = new Vector3f[6];
                    for (int j = 0; j < 6; j++) {
                        float t = j / 5f;
                        q[j] = new Vector3f(top.x + Mth.cos(a) * 1.05f * t, top.y + 0.45f * Mth.sin(t * 2.4f), top.z + Mth.sin(a) * 1.05f * t);
                    }
                    m.tube(q, 0.07f, 0.02f, 5, BARK, 0xF0E4D0);
                    m.tuft(q[4].x, q[4].y + 0.1f, q[4].z, 0.34f, 0xFFF4B0, g);
                    m.tuft(q[2].x, q[2].y + 0.15f, q[2].z, 0.3f, 0xF0FFB8, g);
                }
            }
            default -> { }
        }
        return m;
    }

    /** @param size bề ngang; {@code up} 0 là còn dưới đất, 1 là đã trồi lên hết */
    public static void draw(String name, int id, float size, float up, float time, PoseStack pose, MultiBufferSource buffers, int light) {
        Mesh m = MADE.computeIfAbsent(name + "#" + (id & 3), k -> make(name, id & 3));
        if (m.n == 0) {
            return;
        }
        Spell.Prop prop = Spell.PROPS.get(name);
        pose.pushPose();
        if (prop != null && prop.spin() != 0 && !m.centred) {
            pose.mulPose(Axis.YP.rotationDegrees(time * prop.spin()));
        }
        pose.scale(size * (0.55f + 0.45f * up), size * (m.centred ? 1 : Math.max(0.02f, up)), size * (0.55f + 0.45f * up));
        m.put(pose, buffers, light);
        pose.popPose();
    }

    private static Element hue(String name) {
        return switch (name) {
            case "da_chay", "tan_lua", "nui_lua" -> Element.FIRE;
            case "nhu_bang", "nhu_roi", "vach_bang", "bang_noi", "chan_bang", "quan_tai", "mat_bang" -> Element.ICE;
            case "bong_nuoc", "ho_dien" -> Element.WATER;
            case "gai", "go_lon", "rao_song", "hoa_thit", "re", "nam" -> Element.WOOD;
            case "cau_sam", "coc_set", "min" -> Element.THUNDER;
            case "tui_gio" -> Element.WIND;
            case "guong", "lang_kinh", "den_moi", "bong_sang", "cay_den", "tinh_the" -> Element.LIGHT;
            default -> Element.EARTH;
        };
    }

    /** Mảnh bay quanh khối, mỗi tick. */
    static void tick(PropEntity entity) {
        if (entity.prop() == null) {
            return;
        }
        String name = entity.name();
        Element e = hue(name);
        double x = entity.getX(), y = entity.getY(), z = entity.getZ();
        float size = entity.size(), tall = size * entity.prop().blocks().size();
        if (entity.getDeltaMovement().y < 0) { // đang rơi: kéo theo đuôi dài
            for (int i = some(2 + size * 2.5f); i > 0; i--) {
                Bursts.bit(e, x + mid(size * 0.4f), y + size * 0.5 + rnd() * size, z + mid(size * 0.4f), mid(0.03f), 0.06, mid(0.03f), 0.22f + size * 0.12f);
            }
            if (e == Element.FIRE) {
                Bursts.smoke(x + mid(size * 0.3f), y + size, z + mid(size * 0.3f), 0, 0.03, 0, size * 0.35f, 26, 0x2A211E, 0.5f);
            }
            return;
        }
        if (entity.tickCount == 1 && e != Element.LIGHT && e != Element.THUNDER) { // đất vỡ lúc trồi lên
            for (int i = some(3); i > 0; i--) {
                Bursts.chip(x + mid(size * 0.4f), y + 0.1, z + mid(size * 0.4f), mid(0.08f), 0.18 + rnd() * 0.12, mid(0.08f), 0.06f + rnd() * 0.06f, 20, y);
            }
        }
        if (entity.tickCount % 5 == (entity.getId() & 3)) {
            switch (e) {
                case FIRE -> Bursts.flame(x + mid(size * 0.3f), y + tall * 0.7, z + mid(size * 0.3f), 0, 0.05, 0, 0.18f + size * 0.08f, 12);
                case ICE -> Bursts.mist(x + mid(size * 0.4f), y + rnd() * tall * 0.5, z + mid(size * 0.4f), mid(0.02f), -0.01, mid(0.02f), 0.35f, 20, 0xD4F0FF, 0.22f);
                case WATER, EARTH -> { }
                case WOOD -> {
                    if (rnd() < 0.3f) {
                        Bursts.leaf(x + mid(size * 0.4f), y + rnd() * tall, z + mid(size * 0.4f), 0, 0, 0, 0.07f, 30);
                    }
                }
                case THUNDER -> Bursts.arc(x + mid(size * 0.4f), y + rnd() * tall, z + mid(size * 0.4f), 0.22f, 4);
                case WIND -> Bursts.gust(x + mid(size * 0.5f), y + rnd() * size, z + mid(size * 0.5f), 0, 0.02, 0, 0.25f, 9);
                case LIGHT -> Bursts.glint(x + mid(size * 0.5f), y + rnd() * tall, z + mid(size * 0.5f), 0, 0.02, 0, 0.13f, 18);
            }
        }
    }

    /** Ánh sáng riêng của từng khối, và những khối chỉ toàn ánh sáng. */
    public static void glow(PropEntity entity, float up, float time, float partial) {
        Brush b = Effects.brush();
        Vec3 at = entity.getPosition(partial);
        double x = at.x, y = at.y, z = at.z;
        float s = entity.size(), k = up;
        int beat = (int) (time / 2);
        switch (entity.name()) {
            case "da_chay" -> {
                b.glow(x, y, z, s * 1.2f, 0xFF7A22, 0.8f);
                b.glow(x, y, z, s * 0.7f, 0xFFD080, 0.5f);
            }
            case "nui_lua" -> {
                b.beam(Brush.FLAME, at.add(0, s * 0.8, 0), at.add(0, s * (1.7 + 0.15 * Mth.sin(time * 0.5f)) * k, 0), s * 0.32f, 0xFFA038, k, -time * 0.1f, 0.2f, 0.7f);
                b.glow(x, y + s * 0.95, z, s * 0.9f, 0xFF7A22, 0.7f * k);
            }
            case "tan_lua" -> b.glow(x, y + s * 0.3, z, s * 1.3f, 0xFF7A22, 0.5f * k);
            case "nhu_bang", "quan_tai" -> b.face(Sprite.GLINT, x, y + s * 2 * k, z, s * 0.5f, s * 0.5f, time * 0.05f, 0xFFFFFF, 0.5f * k * (0.5f + 0.5f * Mth.sin(time * 0.4f + entity.getId())), 0, 0, 1);
            case "bong_nuoc" -> {
                float r = s * 0.9f * (0.8f + 0.2f * k), wob = 0.04f * Mth.sin(time * 0.4f);
                b.face(Sprite.BUBBLE, x, y + s * 0.62, z, r * (1 + wob), r * (1 - wob), 0, 0x6CBCFF, 0.95f * k, 0, 0.2f, 0.4f);
                b.face(Sprite.FOAM, x, y + s * 0.62, z, r * 0.7f, r * 0.7f, time * 0.06f, 0xD8F2FF, 0.5f * k, 0, 0.1f, 0.3f);
                b.hoop(Brush.WATER, x, y + s * 0.62, z, r * 0.95, 0.25 * r, 0, 0, -0.2 * r, r * 0.95, 0.12f, 0xB4E0FF, 0.9f * k, time * 0.04f, 0.3f, time * 0.12f, 5.4f, 0, 0.5f);
            }
            case "cau_sam", "min" -> {
                double h = y + s * 0.5 + (s > 0.6f ? 0.5 : 0);
                b.glow(x, h, z, s * 1.9f, 0x8A5CFF, 0.7f * k);
                b.face(Sprite.CORE, x, h, z, s * 1.05f, s * 1.05f, 0, 0xE8D8FF, k, 0, 0, 1);
                b.face(Sprite.ARC2, x, h, z, s * 1.05f, s * 1.05f, beat * 1.3f, 0xB48CFF, k, 0, 0, 1);
                b.face(Sprite.ARC2, x, h, z, s * 0.85f, s * 0.85f, beat * 2.7f, 0x8CA8FF, 0.8f * k, 0, 0, 1);
                b.face(Sprite.RING, x, h, z, s * (0.75f + 0.05f * Mth.sin(time)), s * 0.75f, 0, 0xC8A4FF, 0.7f * k, 0, 0, 0.5f);
            }
            case "coc_set" -> {
                Vec3 tip = at.add(0, s * 3.4 * k, 0);
                b.glow(tip.x, tip.y, tip.z, 0.7f, 0xB488FF, 0.9f * k);
                b.lightning(tip, tip.add(mid(0.01f) + Math.cos(beat * 2.1) * 0.6, -0.5 - (beat % 3) * 0.3, Math.sin(beat * 2.1) * 0.6), 0.02f, 0.18f, beat * 31L + entity.getId(), 0xB488FF, k, 1);
            }
            case "tui_gio" -> {
                for (int i = 0; i < 4; i++) {
                    float a = time * 0.3f + i * 1.57f;
                    b.hoop(Brush.GUST, x, y + s * 0.7, z, Mth.cos(a) * s * 0.7, s * 0.35, Mth.sin(a) * s * 0.7, -Mth.sin(a) * s * 0.7, s * 0.2, Mth.cos(a) * s * 0.7, 0.16f, 0xDCFFEC, 0.9f * k, time * 0.06f, 0.3f, a, 5, 0, 0.4f);
                }
                b.glow(x, y + s * 0.7, z, s, 0x96F0C0, 0.5f * k);
            }
            case "guong" -> {
                float a = entity.getYRot() * Mth.DEG_TO_RAD, c = Mth.cos(a), n = Mth.sin(a), h = k;
                b.plane(Sprite.HEX, x, y + 1.05 * h, z, c * 0.68, 0, n * 0.68, 0, 0.78 * h, 0, 0xFFE9A8, 0.9f * k, 0, 0.25f, 0.5f);
                b.plane(Sprite.HEX, x, y + 1.05 * h, z, c * 0.44, 0, n * 0.44, 0, 0.5 * h, 0, 0xFFFFFF, (0.5f + 0.3f * Mth.sin(time * 0.15f + entity.getId())) * k, 0, 0, 0.7f);
                b.plane(Sprite.RAYS, x, y + 1.05 * h, z, c * 0.8, 0, n * 0.8, 0, 0.8 * h, 0, 0xFFF4D0, 0.35f * k, 0, 0, 0.5f);
            }
            case "lang_kinh" -> {
                double h = y + s * 1.55;
                b.glow(x, h, z, s * 1.2f, 0xBFD8FF, 0.5f * k);
                int[] rainbow = {0xFF6A6A, 0xFFB84A, 0xFFF07A, 0x86E87A, 0x6AC8FF, 0x7A86FF, 0xC47AFF};
                for (int i = 0; i < 7; i++) { // bảy tia màu hắt xuống đất
                    float a = time * 0.02f + i * 0.9f;
                    b.beam(Brush.SHINE, new Vec3(x, h, z), new Vec3(x + Mth.cos(a) * 1.5, y + 0.05, z + Mth.sin(a) * 1.5), 0.09f, rainbow[i], 0.55f * k, 0, 0.1f, 0.2f);
                }
            }
            case "den_moi" -> {
                float q = 0.85f + 0.15f * Mth.sin(time * 0.7f);
                b.glow(x, y + s * 0.38, z, s * 1.5f * q, 0xFFC860, 0.8f * k);
                b.face(Sprite.FLARE, x, y + s * 0.38, z, s * 0.6f * q, s * 0.6f * q, time * 0.03f, 0xFFF0C0, k, 0, 0, 1);
            }
            case "bong_sang" -> figure(b, x, y, z, k * (0.8f + 0.2f * Mth.sin(time * 0.35f)), time);
            case "tinh_the" -> b.glow(x, y + s * 0.5, z, s * 1.3f, 0xFFE08A, 0.6f * k);
            case "cay_den" -> {
                for (int i = 0; i < 11; i++) { // chùm đèn nhỏ rủ xuống
                    float a = i * 2.4f, q = s * (0.35f + 0.07f * i), h = s * (2.35f + 0.3f * Mth.sin(i * 1.9f)) * k, w = 0.75f + 0.25f * Mth.sin(time * 0.1f + i);
                    b.glow(x + Mth.cos(a) * q, y + h, z + Mth.sin(a) * q, 0.34f * w, 0xFFD070, 0.9f * k);
                    b.face(Sprite.CORE, x + Mth.cos(a) * q, y + h, z + Mth.sin(a) * q, 0.2f, 0.2f, 0, 0xFFF6D8, k, 0, 0, 1);
                }
                b.glow(x, y + s * 2.3, z, s * 2.4f, 0xFFE08A, 0.45f * k);
            }
            case "nam" -> b.glow(x, y + s * 0.4, z, s * 1.1f, 0xFF8A4A, (0.35f + 0.2f * Mth.sin(time * 0.3f)) * k);
            case "ho_dien" -> {
                b.flat(Sprite.CURL, x, y + 0.07, z, s * 6, time * 0.04f, 0x6CB8FF, 0.6f * k, 0, 0.2f, 0.3f);
                if (beat % 3 != 0) {
                    b.lightning(at.add(Math.cos(beat) * s * 3.4, 0.1, Math.sin(beat) * s * 3.4), at.add(Math.cos(beat * 1.7 + 2) * s * 3.4, 0.12, Math.sin(beat * 1.7 + 2) * s * 3.4), 0.025f, 0.1f, beat * 17L, 0xB488FF, k, 1);
                }
            }
            default -> { }
        }
    }

    /** Bóng người bằng ánh sáng: đầu, thân, tay, chân và chiếc áo choàng mờ. */
    private static void figure(Brush b, double x, double y, double z, float k, float time) {
        int main = 0xFFE28A, hot = 0xFFFBE4;
        double rx = b.right.x, rz = b.right.z;
        b.face(Sprite.DOT, x, y + 1.66, z, 0.3f, 0.3f, 0, hot, k, 0, 0.1f, 0.6f);
        b.beam(Brush.SHINE, new Vec3(x, y + 1.48, z), new Vec3(x, y + 0.72, z), 0.34f, main, k, -time * 0.05f, 0.2f, 0.7f);
        for (int i = -1; i < 2; i += 2) {
            b.beam(Brush.BEAM, new Vec3(x + rx * 0.1 * i, y + 0.8, z + rz * 0.1 * i), new Vec3(x + rx * 0.15 * i, y + 0.02, z + rz * 0.15 * i), 0.15f, main, k, 0, 0.2f, 0.7f);
            b.beam(Brush.BEAM, new Vec3(x + rx * 0.22 * i, y + 1.42, z + rz * 0.22 * i), new Vec3(x + rx * 0.36 * i, y + 0.78, z + rz * 0.36 * i), 0.12f, main, k, 0, 0.2f, 0.7f);
        }
        b.glow(x, y + 1, z, 1.3f, main, 0.45f * k);
    }
}
