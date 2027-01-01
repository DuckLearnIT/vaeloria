package io.github.ducklearnit.vaeloria.client.fx;

import static io.github.ducklearnit.vaeloria.client.fx.Bursts.mid;
import static io.github.ducklearnit.vaeloria.client.fx.Bursts.rnd;
import static io.github.ducklearnit.vaeloria.client.fx.Effects.RANDOM;
import static io.github.ducklearnit.vaeloria.client.fx.Effects.add;
import static io.github.ducklearnit.vaeloria.client.fx.Effects.some;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.combat.Bulwark;
import io.github.ducklearnit.vaeloria.combat.Bulwark.Show;
import io.github.ducklearnit.vaeloria.core.Cut;
import io.github.ducklearnit.vaeloria.core.Element;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Hiệu ứng của Tiên Phong: sắt chạm khiên, vật cùn nện trúng, vòng lửa lò rèn, tường khiên, giáo rìu bay và bão cát. */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID, value = Dist.CLIENT)
final class Irons {
    /** Màu vệt của từng loại vũ khí: mép ngoài, thân, đáy. */
    private static final int[][] HUES = {{0xFFF8E8, 0xE8C088, 0x9A6844}, {0xFFFFFF, 0xD0E4F4, 0x7890B0}, {0xFFF0D8, 0xF0B060, 0xA05828}, {0xFFF4DC, 0xE0C088, 0x8C7450}, {0xFFE8E0, 0xF08060, 0xA02C20}};
    private static final int[] HOT = {0xFFF6D0, 0xFF9838, 0xC83C14};
    private static final int[] GLOW = {0xD8E4F4, 0xFFE8B8, 0xFFD080, 0xFFB050, 0xFF9038, 0xFF7828};

    private Irons() {}

    private static void later(int delay, Runnable work) {
        add(new Live(delay + 2) {
            @Override
            void tick() {
                if (age == delay) {
                    work.run();
                }
            }
        });
    }

    /** Vệt của một nhát đánh, chọn theo loại vũ khí và việc đang làm. */
    static void blow(Entity who, int style, Show what, int value, float load) {
        int[] hue = load >= 3 && style != Stands.AXE ? HOT : HUES[style];
        switch (what) {
            case SWING, HEAVY -> {
                boolean heavy = what == Show.HEAVY;
                if (style == Stands.FIST) {
                    later(1, () -> fist(who, heavy || value % 4 == 0 ? 1.3f : 0.9f, hue));
                    return;
                }
                Cut cut = style == Stands.TOWER ? Cut.THRUST : style == Stands.FLAIL ? heavy || value % 2 == 1 ? Cut.LEFT : Cut.RIGHT : heavy || value % 3 == 0 ? Cut.DOWN : value % 3 == 1 ? Cut.LEFT : Cut.RIGHT;
                float reach = style == Stands.TOWER ? 3.4f : style == Stands.FLAIL ? heavy ? 4.2f : 3.1f : style == Stands.AXE ? 3.2f : 2.5f;
                later(1, () -> arc(who, style, cut, heavy ? 12 : 4, reach, hue));
            }
            case SWEEP -> later(1, () -> arc(who, style, Cut.LEFT, style == Stands.TOWER ? 24 : 12, style == Stands.FIST ? 2.4f : 3.6f, hue));
            case BASH -> {
                if (style == Stands.TOWER && value == 0) {
                    later(1, () -> arc(who, style, Cut.THRUST, 12, 4.2f, hue));
                } else {
                    later(1, () -> fist(who, 1.9f, hue));
                }
            }
            case ROAR -> {
                if (value > 0) {
                    mantle(who, value == 1, 100);
                }
            }
            case TOSS -> later(1, () -> fist(who, 1.6f, hue));
            default -> { }
        }
    }

    private static void arc(Entity who, int style, Cut cut, int flags, float reach, int[] hue) {
        int look = style == Stands.TOWER ? Swings.TRUONG : Swings.DAI;
        Steel.swing(who, new VaeloriaNetwork.Swing(who.getId(), (byte) look, (byte) cut.ordinal(), (byte) 0, (byte) flags, reach, 9, "", ""), hue);
    }

    /** Khí bật ra trước nắm đấm hay mặt khiên. */
    private static void fist(Entity who, float size, int[] hue) {
        Vec3 look = who.getViewVector(1), side = look.cross(new Vec3(0, 1, 0)).normalize(), up = side.cross(look);
        Vec3 at = who.getEyePosition().add(0, -0.3, 0).add(look.scale(1.1));
        add(new Live(8) {
            @Override
            void draw(Brush b, float time, float t) {
                float out = 1 - (1 - t) * (1 - t), off = (1 - t) * (1 - t);
                for (int i = 0; i < 2; i++) {
                    float r = size * (0.2f + 0.45f * out) * (1 - i * 0.35f);
                    Vec3 q = at.add(look.scale(out * (0.5 + i * 0.5) * size));
                    b.plane(Sprite.SHOCK, q.x, q.y, q.z, side.x * r, side.y * r, side.z * r, up.x * r, up.y * r, up.z * r, hue[1], off * (0.75f - i * 0.25f), t * 0.6f, 0.05f, 0.2f);
                }
                Vec3 tip = at.add(look.scale(0.4 * size * out));
                b.face(Sprite.FLARE, tip.x, tip.y, tip.z, size * 0.34f * (1 - t), size * 0.34f * (1 - t), 0.5f, hue[0], off, 0, 0, 1);
            }
        });
        for (int i = some(4 * size); i > 0; i--) {
            Vec3 q = at.add(side.scale(mid(0.3f) * size)).add(up.scale(mid(0.3f) * size));
            add(new Mote(Sprite.NEEDLE, Mote.Law.DRIFT, q.x, q.y, q.z, look.x * 0.22, look.y * 0.22, look.z * 0.22, 6 + RANDOM.nextInt(4), 0.06f, hue[0], hue[1]).look(0.7f, 0, 0.8f).shape(0.4f, 2.8f, true));
        }
    }

    /** Sắt chạm khiên: vòng lực mở ra trên mặt khiên, đỏ dần theo lực đã dồn. */
    static void clang(Element one, boolean own, Vec3 at, Vec3 to, float size, int level) {
        int k = Mth.clamp(level, 0, 5), hue = own && one == Element.LIGHT ? 0xFFF0B0 : GLOW[k];
        Vec3 look = to.subtract(at).lengthSqr() < 1e-4 ? new Vec3(0, 1, 0) : to.subtract(at).normalize();
        Vec3 side = Math.abs(look.y) > 0.9 ? new Vec3(1, 0, 0) : look.cross(new Vec3(0, 1, 0)).normalize(), up = side.cross(look).normalize();
        boolean roar = level >= 8;
        add(new Live(roar ? 16 : 10) {
            @Override
            void draw(Brush b, float time, float t) {
                float out = 1 - (1 - t) * (1 - t) * (1 - t), off = (1 - t) * (1 - t);
                b.solid = 0.15f;
                for (int i = 0; i < (k >= 3 || roar ? 3 : 2); i++) {
                    float r = size * (0.16f + out * (1 - 0.27f * i));
                    Vec3 q = at.add(look.scale(0.06 * i));
                    b.plane(i == 1 || roar ? Sprite.RING : Sprite.SHOCK, q.x, q.y, q.z, side.x * r, side.y * r, side.z * r, up.x * r, up.y * r, up.z * r, i == 0 ? hue : Brush.mix(hue, 0xFFFFFF, 0.5f), off * (roar ? 0.55f : 0.95f - i * 0.25f), t * 0.5f, 0, 0.4f);
                }
                b.solid = 0;
                if (!roar) {
                    b.face(Sprite.RAYS, at.x, at.y, at.z, size * 0.55f, size * 0.55f, k * 0.7f, hue, off * 0.8f, 0, 0, 0.7f);
                    b.face(Sprite.FLARE, at.x, at.y, at.z, size * 0.5f * (1 - t * 0.5f), size * 0.5f * (1 - t * 0.5f), 0.25f, 0xFFFFFF, off, 0, 0, 1);
                }
            }
        });
        for (int i = some(roar ? 0 : 6 + 3 * k); i > 0; i--) {
            float a = rnd() * Mth.TWO_PI, v = 0.08f + 0.16f * rnd();
            Vec3 way = side.scale(Mth.cos(a) * v).add(up.scale(Mth.sin(a) * v)).add(look.scale(0.05 + 0.08 * rnd()));
            add(new Mote(Sprite.NEEDLE, Mote.Law.HEAVY, at.x, at.y, at.z, way.x, way.y + 0.05, way.z, 9 + RANDOM.nextInt(9), 0.06f, 0xFFFFFF, hue).look(1, 0, 1).shape(0.4f, 2.6f, true));
        }
        Effects.shake(at, roar ? 0.5f : 0.1f + 0.1f * size);
    }

    /** Vật cùn nện trúng: không có vệt cắt, chỉ một cú dội tròn và bụi vỡ. */
    static void thud(Vec3 at, Vec3 to, float size) {
        add(new Live(8) {
            @Override
            void draw(Brush b, float time, float t) {
                float out = 1 - (1 - t) * (1 - t), off = (1 - t) * (1 - t), r = size * (0.2f + 0.55f * out);
                b.solid = 0.3f;
                b.face(Sprite.SHOCK, at.x, at.y, at.z, r, r, size * 3, 0xFFE0B0, off * 0.9f, t * 0.6f, 0.1f, 0.2f);
                b.solid = 0;
                b.face(Sprite.CORE, at.x, at.y, at.z, size * 0.4f * (1 - t), size * 0.4f * (1 - t), 0, 0xFFF6E0, off, 0, 0, 1);
            }
        });
        Vec3 way = to.subtract(at).lengthSqr() < 1e-4 ? Vec3.ZERO : to.subtract(at).normalize().scale(0.09);
        for (int i = some(5 * size); i > 0; i--) {
            add(new Mote(i % 2 == 0 ? Sprite.CHIP0 : Sprite.CHIP2, Mote.Law.HEAVY, at.x, at.y, at.z, way.x + mid(0.12f), 0.07 + 0.1 * rnd(), way.z + mid(0.12f), 10 + RANDOM.nextInt(8), 0.04f + 0.04f * rnd(), 0xC8B8A0, 0x80705C).look(1, 0.8f, 0).turn(rnd() * 6, mid(0.6f)));
        }
        Bursts.smoke(at.x, at.y, at.z, way.x * 0.5, 0.01, way.z * 0.5, 0.25f * size, 12, 0xD8CCB8, 0.35f);
        Effects.shake(at, 0.1f * size);
    }

    /** Vòng lửa lò rèn: búa nện xuống, mặt đất đỏ lên rồi một vành lửa chạy ra. */
    static void forge(Vec3 at, float radius) {
        double y = Shows.ground(at.x, at.y, at.z) + 0.05;
        add(new Live(30) {
            @Override
            void tick() {
                float r = radius * Math.min(1, age / 9f);
                if (age < 10) {
                    for (int i = some(14); i > 0; i--) {
                        float a = rnd() * Mth.TWO_PI, c = Mth.cos(a), s = Mth.sin(a);
                        Bursts.flame(at.x + c * r, y + 0.1, at.z + s * r, c * 0.06, 0.06 + 0.06 * rnd(), s * 0.06, 0.45f + 0.3f * rnd(), 12);
                    }
                }
                for (int i = some(age < 12 ? 7 : 2); i > 0; i--) {
                    float a = rnd() * Mth.TWO_PI, q = r * Mth.sqrt(rnd());
                    Bursts.ember(at.x + Mth.cos(a) * q, y + 0.1, at.z + Mth.sin(a) * q, mid(0.03f), 0.08 + 0.1 * rnd(), mid(0.03f), 24);
                }
            }

            @Override
            void draw(Brush b, float time, float t) {
                float w = Mth.clamp(time / 9, 0, 1), r = radius * (1 - (1 - w) * (1 - w)), off = 1 - t;
                b.flat(Sprite.CRACK, at.x, y, at.z, radius * 0.95f * w, 0.4f, 0xFF7020, off * 0.9f, t * 0.8f, 0.1f, 0.9f);
                b.flat(Sprite.SCORCH, at.x, y - 0.01, at.z, radius * 0.8f * w, 1, 0x201008, off * 0.6f, t * 0.5f, 1, 0);
                if (w < 1 || t < 0.5f) {
                    float ring = (1 - Mth.clamp((time - 6) / 9, 0, 1));
                    b.hoop(Brush.FLAME, at.x, y + 0.5, at.z, r, 0, 0, 0, 0, r, 0.9f, 0xFF8A28, ring, time * 0.06f, 0.4f, 0, Mth.TWO_PI, 0.1f, 0.7f);
                    b.flat(Sprite.SHOCK, at.x, y + 0.04, at.z, r * 1.1f, time * 0.04f, 0xFFD080, ring, 0, 0.05f, 0.6f);
                }
                b.glow(at.x, y + 0.6, at.z, radius * 0.7f * off, 0xFF9030, 0.6f * off);
            }
        });
        Effects.shake(at, 1);
        Effects.flash(at, 0xFFB060, 0.6f);
    }

    /** Tường khiên: một hàng khiên trắng mờ dựng từ mặt đất, hết giờ thì mờ đi. */
    static void wall(Vec3 at, Vec3 out, float half, int time) {
        Vec3 side = new Vec3(-out.z, 0, out.x).normalize(), face = new Vec3(out.x, 0, out.z).normalize();
        int n = Math.max(1, Math.round(half * 2 / 1.05f));
        boolean real = half < 1.5f;
        float[] edge = {0, 0.02f, 0.28f, 0.3f, 0.46f, 0.85f, 0.5f, 1.75f, 0.4f, 2.02f, 0, 2.2f};
        for (int i = 0; i < n; i++) {
            double off = (i - (n - 1) / 2.0) * 2 * half / n;
            Vec3 foot = at.add(side.scale(off));
            double y = Shows.ground(foot.x, foot.y, foot.z);
            int born = (int) Math.round(Math.abs(off) * 1.2);
            float tall = real ? 0.9f : 1;
            add(new Live(time + 8) {
                final double[] p = new double[(edge.length - 1) * 3];

                @Override
                void draw(Brush b, float clock, float t) {
                    float in = Mth.clamp((clock - born) / 4, 0, 1), gone = Mth.clamp((clock - time) / 8, 0, 1), on = in * (1 - gone), rise = (1 - in) * -1.4f;
                    if (on <= 0.01f) {
                        return;
                    }
                    int m = edge.length / 2, last = m * 2 - 1;
                    for (int j = 0; j < last; j++) {
                        int q = j < m ? j : last - 1 - j;
                        double x = (j < m ? 1 : -1) * edge[q * 2], h = edge[q * 2 + 1] * tall + rise;
                        p[j * 3] = foot.x + side.x * x;
                        p[j * 3 + 1] = y + h;
                        p[j * 3 + 2] = foot.z + side.z * x;
                    }
                    double cy = y + 1.15 * tall + rise;
                    b.solid = 0.35f;
                    b.plane(Sprite.SOFT, foot.x, cy, foot.z, side.x * 0.56, 0, side.z * 0.56, 0, 1.25 * tall, 0, 0xEEF4FF, 0.5f * on, gone * 0.8f, 0.3f, 0);
                    b.solid = 0;
                    b.ribbon(Brush.SOFT, p, last, q -> 0.13f, 0x9CC0F0, 0x9CC0F0, q -> 0.55f * on, 0, 0.1f, gone * 0.6f, 0, 0.2f);
                    b.ribbon(Brush.BEAM, p, last, q -> 0.045f, 0xFFE8A8, 0xFFE8A8, q -> on, clock * 0.02f, 0.3f, gone * 0.6f, 0.2f, 0.8f);
                    float beat = 0.9f + 0.1f * Mth.sin(clock * 0.2f + i0());
                    b.plane(Sprite.SUN, foot.x + face.x * 0.05, cy + 0.15, foot.z + face.z * 0.05, side.x * 0.34 * beat, 0, side.z * 0.34 * beat, 0, 0.34 * beat, 0, 0xFFE08C, 0.85f * on, gone, 0, 0.5f);
                }

                private float i0() {
                    return born;
                }
            });
            for (int j = some(5); j > 0; j--) {
                Bursts.glint(foot.x + side.x * mid(0.5f), y + rnd() * 2, foot.z + side.z * mid(0.5f), 0, 0.03, 0, 0.12f, 18);
            }
        }
    }

    /** Bão cát cuốn vào giữa. */
    static void sandeye(Entity who, Vec3 home, float radius, int time) {
        add(new Live(time + 8) {
            @Override
            void tick() {
                Vec3 c = who == null ? home : who.position();
                float r = radius * (1 - 0.55f * Math.min(1, age / (float) time));
                for (int i = some(age < time ? 16 : 0); i > 0; i--) {
                    float a = rnd() * Mth.TWO_PI, q = r * (0.5f + 0.5f * rnd()), x = Mth.cos(a), z = Mth.sin(a);
                    add(new Mote(i % 4 == 0 ? Sprite.CHIP1 : Sprite.BITS, Mote.Law.DRIFT, c.x + x * q, c.y + 0.1 + rnd() * 2.2, c.z + z * q, -x * 0.12 - z * 0.34, 0.02 + 0.03 * rnd(), -z * 0.12 + x * 0.34, 14, i % 4 == 0 ? 0.06f : 0.3f, 0xF0D090, 0xB08850).look(0.75f, 0.4f, 0).turn(rnd() * 6, 0.2f));
                }
            }

            @Override
            void draw(Brush b, float clock, float t) {
                Vec3 c = who == null ? home : who.getPosition(clock - age);
                float in = Mth.clamp(clock / 5, 0, 1), off = in * (1 - Mth.clamp((clock - time) / 8, 0, 1)), r0 = radius * (1 - 0.55f * Math.min(1, clock / time));
                b.solid = 0.3f;
                for (int i = 0; i < 5; i++) {
                    float r = r0 * (0.55f + 0.11f * i), w = clock * (0.34f - 0.02f * i) + i * 1.3f, c0 = Mth.cos(w) * r, s0 = Mth.sin(w) * r;
                    b.hoop(i % 2 == 0 ? Brush.GUST : Brush.WEAVE, c.x, c.y + 0.25 + 0.42 * i, c.z, c0, 0.1 * r * Mth.sin(i), s0, -s0, 0.1 * r * Mth.cos(i), c0, 0.55f, i % 2 == 0 ? 0xF0D098 : 0xC89858, 0.8f * off, clock * 0.05f, 0.2f, 0, 5, 0, 0.1f);
                }
                b.solid = 0;
                b.flat(Sprite.CURL, c.x, c.y + 0.08, c.z, r0, -clock * 0.3f, 0xE0B870, 0.6f * off, 0, 0.2f, 0);
            }
        });
        Effects.shake(home, 0.6f);
    }

    /** Một lớp sóng ngắn: bọt trắng ở đỉnh, thân xanh dày, kéo về phía trước. */
    static void swell(Vec3 at, Vec3 flow, float half, float high) {
        Vec3 way = new Vec3(flow.x, 0, flow.z).normalize(), side = new Vec3(-way.z, 0, way.x);
        add(new Live(7) {
            final double[][] rows = new double[4][9 * 3];

            @Override
            void draw(Brush b, float clock, float t) {
                float up = high * Mth.sin(Mth.PI * Mth.clamp(0.25f + t * 0.75f, 0, 1)), off = 1 - t * t;
                for (int r = 0; r < 4; r++) {
                    double lift = new double[] {0, 0.55, 1, 0.9}[r] * up, lean = new double[] {-0.9, -0.35, 0.1, 0.45}[r] + clock * 0.24;
                    for (int i = 0; i < 9; i++) {
                        double s = (i / 4.0 - 1) * half, bow = 1 - 0.35 * (i / 4.0 - 1) * (i / 4.0 - 1);
                        rows[r][i * 3] = at.x + side.x * s + way.x * lean * bow;
                        rows[r][i * 3 + 1] = at.y + lift * bow;
                        rows[r][i * 3 + 2] = at.z + side.z * s + way.z * lean * bow;
                    }
                }
                b.sheet(Brush.WATER, rows, 9, new int[] {0x2C6C94, 0x3C90B8, 0x9CDCEC, 0xFFFFFF}, new float[] {0.25f * off, 0.75f * off, 0.9f * off, 0.1f * off}, clock * 0.05f, 0.25f, 0.6f, 0.1f);
            }
        });
        for (int i = some(2 + half * 1.4f); i > 0; i--) {
            double s = mid(1) * half;
            Bursts.drop(at.x + side.x * s, at.y + high * 0.9, at.z + side.z * s, way.x * 0.16 + mid(0.05f), 0.08 + 0.1 * rnd(), way.z * 0.16 + mid(0.05f), 0.08f + 0.06f * rnd(), 14, at.y);
        }
    }

    /** Tuyệt kỹ kéo dài: đá xoay chậm quanh chân (Núi Ngồi), hoặc hơi đỏ bốc lên người (Máu Nóng). */
    private static void mantle(Entity who, boolean stone, int time) {
        boolean first = Hands.firstPerson(who);
        add(new Live(time) {
            @Override
            void tick() {
                if (who.isRemoved()) {
                    life = age;
                    return;
                }
                float a = rnd() * Mth.TWO_PI, c = Mth.cos(a), s = Mth.sin(a);
                if (stone) {
                    for (int i = some(2); i > 0; i--) {
                        add(new Mote(i % 2 == 0 ? Sprite.CHIP0 : Sprite.CHIP1, Mote.Law.DRIFT, who.getX() + c * 1.1, who.getY() + 0.1, who.getZ() + s * 1.1, -s * 0.07, 0.03, c * 0.07, 16, 0.1f + 0.08f * rnd(), 0xC8B89C, 0x7A6C58).look(1, 0.9f, 0).turn(rnd() * 6, 0.1f));
                    }
                } else {
                    for (int i = some(first ? 1.2f : 3); i > 0; i--) {
                        add(new Mote(Sprite.SMOKE1, Mote.Law.DRIFT, who.getX() + c * 0.35, who.getY() + 0.3 + rnd() * 1.3, who.getZ() + s * 0.35, c * 0.01, 0.05, s * 0.01, 14, 0.3f, 0xFF6040, 0x8C1810).look(0.5f, 0.3f, 0.2f).turn(rnd() * 6, 0.03f));
                    }
                }
            }

            @Override
            void draw(Brush b, float clock, float t) {
                Vec3 at = who.getPosition(clock - age);
                float on = Math.min(1, clock / 6) * Math.min(1, (1 - t) * 8), beat = 0.8f + 0.2f * Mth.sin(clock * (stone ? 0.15f : 0.5f));
                b.flat(stone ? Sprite.CRACK : Sprite.SHOCK, at.x, at.y + 0.04, at.z, stone ? 1.5f : 1.1f * beat, 0.3f, stone ? 0xE8B868 : 0xFF4828, 0.7f * on, 0, stone ? 0.3f : 0, 0.5f);
                b.flat(Sprite.RING, at.x, at.y + 0.05, at.z, (stone ? 1.5f : 1.2f) * beat, clock * 0.02f, stone ? 0xFFDC98 : 0xFF7850, 0.6f * on, 0, 0, 0.5f);
            }
        });
    }

    /** Vòng xích đang quay quanh người: vệt tròn nối đuôi theo chùy. {@code time} 0 là tới khi dừng. */
    static void whirl(Entity who, int time) {
        boolean first = Hands.firstPerson(who);
        add(new Live(100000) {
            @Override
            void tick() {
                if ((Stands.spinning(who, 0) < 0 || who.isRemoved() || time > 0 && age > time) && life > age + 6) {
                    life = age + 6;
                }
            }

            @Override
            void draw(Brush b, float clock, float t) {
                Stands.Keeper k = Stands.of(who);
                float off = life > 1000 ? Mth.clamp(clock / 10, 0, 1) : Mth.clamp((life - clock) / 6, 0, 1), held = Math.max(0, clock);
                float r = Bulwark.wide((int) held) * 0.9f, w = k.way.x == 0 && k.way.z == 0 ? 0 : held * (0.55f + 0.3f * Math.min(1, held / 20)) * k.turn;
                Vec3 c = who.getPosition(clock - age).add(0, first ? 0.95 : 1.15, 0);
                int[] hue = k.fire ? HOT : HUES[Stands.FLAIL];
                double x = Mth.cos(w) * r, z = Mth.sin(w) * r;
                b.solid = 0.3f;
                b.hoop(k.fire ? Brush.FLAME : Brush.GUST, c.x, c.y, c.z, x, 0, z, z * k.turn, 0, -x * k.turn, k.fire ? 0.42f : 0.3f, hue[1], 0.85f * off, clock * 0.04f, 0.3f, 0, 4.4f, 0, k.fire ? 0.7f : 0.1f);
                b.hoop(Brush.SHINE, c.x, c.y, c.z, x, 0, z, z * k.turn, 0, -x * k.turn, 0.09f, hue[0], off, 0, 0.3f, 0, 2.2f, 0, 0.8f);
                b.solid = 0;
                if (k.fire && rnd() < 0.5f) {
                    Bursts.ember(c.x + x, c.y, c.z + z, mid(0.05f), 0.04, mid(0.05f), 16);
                }
            }
        });
    }

    // ---- vũ khí đang bay, vẽ bằng khối thật

    private static final class Fly {
        Vec3 from;
        Vec3 to;
        int born;
        int time;
        /** 0 giáo đi, 1 rìu đi, 2 giáo về, 3 rìu về, 4 xích móc vào {@code who}, 5 xích móc từ {@code who}. */
        int kind;
        Entity who;
        Vec3 off;
        ItemStack stack;
    }

    private static final List<Fly> FLYING = new ArrayList<>();

    static void fly(Vec3 from, Vec3 to, int kind, int time, Entity who) {
        Fly f = new Fly();
        f.from = from;
        f.to = to;
        f.kind = kind;
        f.time = Math.max(2, time);
        f.born = Swings.ticks;
        f.who = who;
        f.off = who == null || kind != 4 ? Vec3.ZERO : to.subtract(who.position());
        f.stack = who instanceof LivingEntity living ? living.getMainHandItem().copy() : ItemStack.EMPTY;
        if (kind == 2 || kind == 3) {
            FLYING.removeIf(o -> o.who == who && o.kind < 2);
        }
        FLYING.add(f);
        if (kind < 4) {
            Vec3 way = to.subtract(from);
            add(new Live(f.time + 7) {
                @Override
                void draw(Brush b, float clock, float t) {
                    float go = Math.min(1, clock / f.time), off = Mth.clamp((f.time + 7 - clock) / 7, 0, 1);
                    Vec3 head = from.add(way.scale(go)), tail = from.add(way.scale(Math.max(0, go - 0.35)));
                    b.solid = 0.1f;
                    b.beam(Brush.GUST, tail, head, kind % 2 == 1 ? 0.5f : 0.22f, kind % 2 == 1 ? 0xF0A080 : 0xC8DCF0, 0.7f * off, 0, 0.3f, 0.2f);
                    b.beam(Brush.BEAM, tail, head, 0.05f, 0xFFFFFF, 0.8f * off, 0, 0.3f, 1);
                    b.solid = 0;
                }
            });
        }
    }

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || FLYING.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        float partial = event.getPartialTick(), now = Swings.ticks + partial;
        FLYING.removeIf(f -> f.who != null && f.who.isRemoved() || (f.kind < 2 ? now - f.born > 3 && f.who != null && !Stands.empty(f.who) || now - f.born > 260 : now - f.born > f.time));
        if (mc.level == null) {
            FLYING.clear();
            return;
        }
        Vec3 camera = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        for (Fly f : FLYING) {
            float age = now - f.born, go = Math.min(1, age / f.time);
            Vec3 to = f.kind == 4 && f.who != null ? f.who.getPosition(partial).add(f.off) : (f.kind == 2 || f.kind == 3) && f.who != null ? f.who.getEyePosition(partial).add(0, -0.4, 0) : f.to;
            Vec3 from = f.kind == 5 && f.who != null ? f.who.getPosition(partial).add(0, 1.1, 0) : f.from;
            if (f.kind >= 4) { // phóng ra nhanh, giữ căng, cuối cùng mới rút về
                go = Mth.clamp(age / 3, 0, 1) * (f.kind == 5 ? 1 : Mth.clamp((f.time - age) / 3, 0, 1));
            }
            Vec3 at = f.kind >= 4 ? from : from.lerp(to, go), way = to.subtract(from);
            int light = LevelRenderer.getLightColor(mc.level, BlockPos.containing(f.kind >= 4 ? to : at));
            pose.pushPose();
            pose.translate(at.x - camera.x, at.y - camera.y, at.z - camera.z);
            if (f.kind >= 4) {
                if (go > 0.03f) {
                    Bulks.chain(way.scale(go).toVector3f(), pose, buffers, light);
                }
            } else {
                Vector3f dir = way.normalize().toVector3f();
                if (f.kind == 2) { // giáo lùi về, mũi vẫn chĩa ra
                    dir.mul(-1);
                }
                if (f.kind % 2 == 0) {
                    pose.mulPose(new Quaternionf().rotationTo(new Vector3f(0, 1, 0), dir));
                    pose.translate(0, f.kind == 0 ? -1.0 : 0, 0);
                    if (f.kind == 0 && go >= 1) { // cắm rồi còn rung
                        pose.mulPose(Axis.XP.rotationDegrees(4 * Mth.sin(age * 2) * Math.max(0, 1 - (age - f.time) / 12)));
                    }
                    Bulks.spear(f.stack, 0, pose, buffers, light);
                } else {
                    pose.mulPose(Axis.YP.rotation((float) Math.atan2(dir.x, dir.z) - Mth.HALF_PI));
                    pose.mulPose(Axis.XP.rotationDegrees(70));
                    pose.mulPose(Axis.ZP.rotation(-age * 0.95f));
                    pose.translate(0, -0.3, 0);
                    Bulks.axe(f.stack, 0, pose, buffers, light);
                }
            }
            pose.popPose();
        }
        buffers.endBatch();
    }
}
