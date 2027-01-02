package io.github.ducklearnit.vaeloria.client.fx;

import static io.github.ducklearnit.vaeloria.client.fx.Bursts.mid;
import static io.github.ducklearnit.vaeloria.client.fx.Bursts.rnd;
import static io.github.ducklearnit.vaeloria.client.fx.Effects.RANDOM;
import static io.github.ducklearnit.vaeloria.client.fx.Effects.add;
import static io.github.ducklearnit.vaeloria.client.fx.Effects.some;

import io.github.ducklearnit.vaeloria.core.Cut;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** Hiệu ứng của thép: vệt kiếm, tia lửa, lưỡi chạm lưỡi, đất nứt. Mỗi loại kiếm một kiểu vệt. */
public final class Steel {
    /** Màu vệt theo loại kiếm: mép ngoài, thân, đáy. */
    private static final int[][] HUES = {{0xFFFFFF, 0xFFF0D0, 0xE4C48C}, {0xF4FFF4, 0xA8F0C8, 0x4CA888}, {0xFFFFFF, 0xBCD8FF, 0x4C78D8}, {0xFFF6D8, 0xFFC468, 0xB8703C}, {0xF0F6FF, 0xB4C4DC, 0x5C6C90}};

    private Steel() {}

    /** Một vệt chém: cung tròn trong mặt phẳng do hướng nhìn {@code ahead} và hướng lưỡi đi {@code side} tạo ra. */
    private static final class Arc extends Live {
        private static final int N = 22;
        final Entity who;
        final Vec3 home;
        final Vec3 ahead;
        final Vec3 side;
        final Vec3 normal;
        final int style;
        final float outer;
        final float inner;
        final float half;
        final float sweep;
        final float bright;
        final boolean whole;
        final int[] hue;
        private final double[] in = new double[N * 3];
        private final double[] out = new double[N * 3];
        private final double[] rim = new double[N * 3];

        Arc(Entity who, Vec3 home, Vec3 ahead, Vec3 side, int style, float outer, float inner, float half, float sweep, int life, float bright, boolean whole, int[] hue) {
            super(life);
            this.who = who;
            this.home = home;
            this.ahead = ahead;
            this.side = side;
            this.normal = ahead.cross(side).normalize();
            this.style = style;
            this.outer = outer;
            this.inner = inner;
            this.half = half;
            this.sweep = sweep;
            this.bright = bright;
            this.whole = whole;
            this.hue = hue;
        }

        private void point(double[] into, int i, Vec3 c, double angle, double r, double lift) {
            double cos = Math.cos(angle) * r, sin = Math.sin(angle) * r;
            into[i * 3] = c.x + ahead.x * cos + side.x * sin + normal.x * lift;
            into[i * 3 + 1] = c.y + ahead.y * cos + side.y * sin + normal.y * lift;
            into[i * 3 + 2] = c.z + ahead.z * cos + side.z * sin + normal.z * lift;
        }

        @Override
        void draw(Brush b, float time, float t) {
            Vec3 c = who != null && who.isAlive() ? home.add(who.getPosition(time - age)) : home;
            float head = Mth.clamp(time / sweep, 0, 1);
            head = 1 - (1 - head) * (1 - head);
            float gone = Mth.clamp((time - sweep) / (life - sweep), 0, 1), fade = (1 - gone) * (1 - gone * 0.5f) * bright;
            float from = -half, to = -half + 2 * half * head, tail = from + (to - from) * Math.max(0, gone * 1.15f - 0.15f);
            float grow = 1 + 0.06f * gone;
            for (int i = 0; i < N; i++) {
                float u = i / (N - 1f), a = Mth.lerp(u, tail, to);
                float w = Mth.sin(Mth.PI * Mth.clamp(0.06f + 0.9f * (a + half) / (2 * half), 0, 1)); // dày ở giữa, nhọn hai đầu
                float deep = Mth.lerp(w * (1 - gone * 0.6f), outer * 0.985f, inner);
                point(in, i, c, a, deep * grow, 0);
                point(out, i, c, a, outer * grow, 0);
                point(rim, i, c, a, outer * grow * 0.985f, 0);
            }
            float f = fade;
            Brush.Along soft = u -> f * Mth.clamp(u * 1.6f, 0, 1);
            b.solid = 0.85f; // viền sẫm sau lưng vệt, để trời sáng vẫn thấy rõ đường lưỡi
            b.ribbon(Brush.SOFT, rim, N, u -> (style == Swings.DAI ? 0.24f : style == Swings.TRUONG ? 0.17f : 0.1f) * (0.4f + 0.6f * u), Mesh.shade(hue[2], 0.45f), Mesh.shade(hue[2], 0.45f), u -> f * 0.5f * Mth.clamp(u * 1.5f, 0, 1), 0, 0.1f, 0, 0.9f, 0);
            b.solid = 0.4f;
            switch (style) {
                case Swings.LIEU -> { // sợi mảnh cong
                    b.ribbon(Brush.SHINE, rim, N, u -> 0.055f * (0.3f + u), hue[1], hue[0], soft, -time * 0.1f, 0.3f, 0, 0.1f, 0.9f);
                    b.fan(Brush.SOFT, in, out, N, hue[2], hue[1], u -> f * 0.34f * u, 0, 0.05f, gone * 0.5f, 0, 0);
                }
                case Swings.RUT -> { // đường rất mỏng
                    b.ribbon(Brush.BEAM, rim, N, u -> 0.032f * (1 - gone * 0.6f), hue[0], hue[0], u -> Math.min(1, f * 1.4f), 0, 0.2f, 0, 0.3f, 1);
                    b.ribbon(Brush.SOFT, rim, N, u -> 0.16f, hue[2], hue[1], u -> f * 0.5f, 0, 0.1f, 0, 0, 0.1f);
                }
                case Swings.SONG -> { // dải cát
                    b.fan(Brush.GUST, in, out, N, hue[2], hue[1], u -> f * 0.8f * Mth.clamp(u * 1.5f, 0, 1), -time * 0.05f, 0.06f, gone * 1.1f, 0.25f, 0.1f);
                    b.ribbon(Brush.SHINE, rim, N, u -> 0.04f + 0.05f * u, hue[1], hue[0], soft, -time * 0.12f, 0.35f, gone * 0.7f, 0.1f, 0.5f);
                }
                case Swings.DAI -> {
                    b.fan(Brush.GUST, in, out, N, hue[2], hue[1], u -> f * 0.75f * Mth.clamp(u * 1.4f, 0, 1), -time * 0.03f, 0.05f, gone * 0.9f, 0.3f, 0.05f);
                    b.fan(Brush.SHINE, in, out, N, hue[1], hue[0], u -> f * 0.7f * u * u, 0, 0.07f, gone * 0.6f, 0, 0.5f);
                    b.ribbon(Brush.BEAM, rim, N, u -> 0.05f + 0.07f * u, hue[1], hue[0], soft, 0, 0.2f, 0, 0.2f, 1);
                }
                default -> {
                    b.fan(Brush.SHINE, in, out, N, hue[2], hue[1], u -> f * 0.9f * Mth.clamp(u * 1.5f, 0, 1), -time * 0.04f, 0.05f, gone * 0.8f, 0.08f, 0.3f);
                    b.fan(Brush.SOFT, in, out, N, hue[1], hue[0], u -> f * 0.85f * Mth.clamp(u * 1.4f, 0, 1), 0, 0.05f, 0, 0, 0.5f);
                    b.ribbon(Brush.BEAM, rim, N, u -> 0.025f + 0.045f * u, hue[1], hue[0], soft, 0, 0.2f, 0, 0.2f, 1);
                }
            }
            b.solid = 0;
            if (gone < 0.25f && !whole) {
                int i = (N - 1) * 3;
                b.face(Sprite.GLINT, out[i], out[i + 1], out[i + 2], 0.16f * bright, 0.16f * bright, 0.6f, hue[0], (1 - gone * 4) * bright, 0, 0, 1);
            }
        }
    }

    private static Vec3 vec(Vector3f v) {
        return new Vec3(v.x, v.y, v.z);
    }

    /** Diễn một nhát của người chơi. */
    static void swing(Entity who, VaeloriaNetwork.Swing m) {
        swing(who, m, HUES[Mth.clamp(m.style(), 0, 4)]);
    }

    static void swing(Entity who, VaeloriaNetwork.Swing m, int[] hue) {
        Cut cut = Cut.values()[m.cut()];
        int style = Mth.clamp(m.style(), 0, 4);
        boolean first = Hands.firstPerson(who), around = (m.flags() & 2) != 0, art = (m.flags() & 4) != 0, heavy = (m.flags() & 8) != 0, low = (m.flags() & 16) != 0;
        if (m.art().equals("lang_suong") || m.reach() <= 0) {
            return;
        }
        float reach = m.reach(), bright = ((m.flags() & 1) != 0 ? 1 : 0.72f) + (art ? 0.35f : 0) + (heavy ? 0.1f : 0);
        float yaw = who instanceof LivingEntity living ? living.getViewYRot(1) : who.getYRot(), pitch = first ? who.getViewXRot(1) : who.getViewXRot(1) * 0.35f;
        Vec3 look = Vec3.directionFromRotation(pitch, yaw), right = Vec3.directionFromRotation(0, yaw + 90), up = right.cross(look).normalize();
        Vec3 home = new Vec3(0, who.getEyeHeight() - (first ? 0.34 : 0.45), 0).add(look.scale(first ? 0.12 : 0));
        int life = Math.max(7, Math.min(13, m.time())), hand = m.hand() & 1;
        float sweep = style == Swings.DAI ? 5 : style == Swings.SONG ? 2.6f : 3.4f;
        if (cut == Cut.THRUST && !around) {
            thrust(who, home, look, right, up, style, reach, bright, life, hue);
            return;
        }
        double tilt = switch (cut) {
            case LEFT, RIGHT -> (hand == 1 ? -0.3 : 0.24) * cut.x;
            default -> 0.3 * (hand == 1 ? 1 : -1);
        };
        Vec3 side = cut.x != 0 ? right.scale(cut.x) : up.scale(-cut.y), other = cut.x != 0 ? up : right, ahead = look;
        side = side.scale(Math.cos(tilt)).add(other.scale(Math.sin(tilt))).normalize();
        if (around) {
            ahead = new Vec3(look.x, 0, look.z).normalize();
            home = home.add(0, low ? -0.9 : first ? -0.5 : -0.15, 0);
        } else if (cut.x != 0) { // mặt cung dốc lên phía trước để mắt thấy cả vầng chứ không chỉ cạnh của nó
            double lean = first ? 0.3 : 0.16;
            ahead = look.scale(Math.cos(lean)).add(up.scale(Math.sin(lean)));
            home = home.add(up.scale(first ? -0.72 : -0.1)).add(0, low ? -0.3 : 0, 0);
        } else {
            double lean = first ? 0.3 : 0.14, s = hand == 1 ? -1 : 1;
            ahead = look.scale(Math.cos(lean)).subtract(right.scale(Math.sin(lean) * s));
            home = home.add(right.scale(first ? 1.05 * s : 0.15 * s)).add(0, first ? 0.2 : -0.05, 0);
        }
        float inner = reach * (style == Swings.DAI ? 0.42f : style == Swings.LIEU ? 0.8f : 0.56f), half = around ? 3.05f : cut.x != 0 ? 1.35f : 1.2f;
        add(new Arc(who, home, ahead, side, style, reach * 0.95f, inner, half, around ? sweep * 1.8f : sweep, around ? life + 3 : life, Math.min(1.25f, bright), around, hue));
        if (heavy && style != Swings.RUT) { // lớp thứ hai lệch nhẹ cho nhát nặng dày hơn
            add(new Arc(who, home.add(other.scale(0.14)), ahead, side, style, reach * 0.86f, inner * 0.92f, half * 0.95f, sweep * 1.15f, life, 0.55f * bright, around, hue));
        }
        Vec3 c = who.position().add(home);
        for (int i = some(style == Swings.DAI ? 9 : art ? 7 : 3); i > 0; i--) { // mảnh văng ra theo hướng lưỡi đi
            double a = (rnd() * 2 - 1) * half, r = reach * (0.75 + 0.25 * rnd());
            Vec3 at = c.add(look.scale(Math.cos(a) * r)).add(side.scale(Math.sin(a) * r)), way = side.scale(Math.cos(a)).subtract(look.scale(Math.sin(a))).scale(0.1 + 0.1 * rnd());
            if (style == Swings.DAI) {
                Bursts.chip(at.x, at.y, at.z, way.x, way.y + 0.05, way.z, 0.05f + rnd() * 0.06f, 14 + RANDOM.nextInt(8), who.getY());
            } else if (style == Swings.SONG) {
                add(new Mote(Sprite.BITS, Mote.Law.DRIFT, at.x, at.y, at.z, way.x, way.y, way.z, 12, 0.12f, hue[1], hue[2]).look(0.7f, 0.5f, 0).turn(rnd() * 6, 0.05f));
            } else {
                add(new Mote(Sprite.NEEDLE, Mote.Law.DRIFT, at.x, at.y, at.z, way.x, way.y, way.z, 7 + RANDOM.nextInt(5), 0.07f, hue[0], hue[1]).look(0.8f, 0, 0.9f).shape(0.4f, 2.4f, true));
            }
        }
        if (style == Swings.DAI && !first) {
            Effects.shake(who.position(), 0.15f);
        }
    }

    /** Nhát đâm: một mũi sáng lao ra, không khí co lại quanh mũi. */
    private static void thrust(Entity who, Vec3 home, Vec3 look, Vec3 right, Vec3 up, int style, float reach, float bright, int life, int[] hue) {
        Vec3 start = home.add(right.scale(0.18)).add(0, -0.05, 0);
        float wide = style == Swings.DAI ? 0.3f : style == Swings.LIEU ? 0.11f : style == Swings.RUT ? 0.07f : 0.14f;
        add(new Live(life) {
            @Override
            void draw(Brush b, float time, float t) {
                Vec3 c = who.getPosition(time - age).add(start);
                float out = Mth.clamp(time / 2.6f, 0, 1), off = (1 - t) * (1 - t) * bright;
                out = 1 - (1 - out) * (1 - out);
                Vec3 from = c.add(look.scale(reach * (0.18 + 0.5 * t))), to = c.add(look.scale(reach * (0.3 + 0.75 * out)));
                double[] p = new double[8 * 3];
                for (int i = 0; i < 8; i++) {
                    Vec3 q = from.lerp(to, i / 7.0);
                    p[i * 3] = q.x;
                    p[i * 3 + 1] = q.y;
                    p[i * 3 + 2] = q.z;
                }
                b.solid = 0.12f;
                b.ribbon(Brush.SHINE, p, 8, u -> wide * 1.9f * u * (1.05f - u * 0.75f) * 2, hue[2], hue[1], u -> off * 0.7f * u, -time * 0.1f, 0.3f, t * 0.6f, 0.05f, 0.3f);
                b.ribbon(Brush.BEAM, p, 8, u -> wide * 0.55f * (1.02f - u), hue[1], hue[0], u -> off * u, 0, 0.2f, 0, 0.2f, 1);
                b.solid = 0;
                for (int i = 0; i < 2; i++) { // vòng khí vỡ quanh đường đâm
                    float r = (0.1f + 0.26f * t) * (1.2f - 0.4f * i) * (wide * 7);
                    Vec3 q = c.add(look.scale(reach * (0.55 + 0.28 * i)));
                    b.plane(Sprite.RING, q.x, q.y, q.z, right.x * r, right.y * r, right.z * r, up.x * r, up.y * r, up.z * r, hue[1], off * 0.35f, t * 0.6f, 0, 0.2f);
                }
                b.face(Sprite.GLINT, to.x, to.y, to.z, wide * 2.2f, wide * 2.2f, 0.4f, hue[0], off, 0, 0, 1);
            }
        });
    }

    /** Lưỡi trúng thịt hay giáp: vạch chém ngắn, tia lửa văng theo hướng lưỡi. {@code kind} cộng 8 là trúng chỗ hở. */
    static void spark(Vec3 at, Vec3 way, float size, int kind) {
        boolean open = (kind & 8) != 0;
        int[] hue = HUES[kind & 7];
        Vec3 dir = way.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : way.normalize();
        float roll = RANDOM.nextFloat() * 0.5f - 0.25f;
        add(new Live(open ? 9 : 6) {
            @Override
            void draw(Brush b, float time, float t) {
                float off = (1 - t) * (1 - t), len = size * (0.55f + 0.5f * Math.min(1, time / 2));
                Vec3 d = dir.add(0, roll, 0).normalize().scale(len);
                b.solid = 0.15f;
                b.along(Sprite.NEEDLE, at.x, at.y, at.z, d.x, d.y, d.z, 0.14f * size * (1 - t * 0.6f), len, hue[0], off, 0, 0.1f, 1);
                b.solid = 0;
                b.face(open ? Sprite.FLARE : Sprite.GLINT, at.x, at.y, at.z, size * (open ? 0.6f : 0.36f), size * (open ? 0.6f : 0.36f), 0.5f, open ? 0xFFE27A : hue[1], off, 0, 0, 1);
                if (open) {
                    float r = size * (0.2f + 0.7f * t);
                    b.face(Sprite.RING, at.x, at.y, at.z, r, r, 0, 0xFFD060, off * 0.8f, t * 0.5f, 0, 0.3f);
                }
            }
        });
        for (int i = some((open ? 9 : 5) * Math.min(1.5f, size)); i > 0; i--) {
            add(new Mote(Sprite.NEEDLE, Mote.Law.HEAVY, at.x, at.y, at.z, dir.x * (0.08 + 0.16 * rnd()) + mid(0.07f), dir.y * 0.14 + 0.05 + rnd() * 0.1, dir.z * (0.08 + 0.16 * rnd()) + mid(0.07f), 7 + RANDOM.nextInt(7), 0.05f + 0.03f * rnd(), 0xFFFFFF, open ? 0xFFB020 : hue[2])
                    .look(1, 0, 1).shape(0.4f, 2.6f, true));
        }
        if (open) {
            Effects.shake(at, 0.12f);
        }
    }

    /** Hai lưỡi chạm nhau. */
    static void guard(Vec3 at, float size, boolean perfect) {
        int main = perfect ? 0xFFF0B0 : 0xB8C4D8;
        add(new Live(perfect ? 10 : 6) {
            @Override
            void draw(Brush b, float time, float t) {
                float off = (1 - t) * (1 - t), r = size * (perfect ? 0.25f + 1.1f * (1 - (1 - t) * (1 - t)) : 0.2f + 0.35f * t);
                b.solid = 0.15f;
                b.face(Sprite.SHOCK, at.x, at.y, at.z, r, r, 0, main, off * (perfect ? 0.9f : 0.5f), t * 0.5f, 0, 0.3f);
                b.solid = 0;
                b.face(Sprite.RAYS, at.x, at.y, at.z, size * 0.7f, size * 0.7f, time * 0.1f, main, off * (perfect ? 0.8f : 0.3f), 0, 0, 0.6f);
                b.face(Sprite.FLARE, at.x, at.y, at.z, size * (perfect ? 0.75f : 0.4f), size * (perfect ? 0.75f : 0.4f), 0.3f, 0xFFFFFF, off, 0, 0, 1);
            }
        });
        for (int i = some(perfect ? 16 : 6); i > 0; i--) {
            float a = rnd() * Mth.TWO_PI, v = 0.1f + 0.2f * rnd();
            add(new Mote(Sprite.NEEDLE, Mote.Law.HEAVY, at.x, at.y, at.z, Mth.cos(a) * v, 0.04 + Mth.abs(Mth.sin(a)) * v, Mth.sin(a * 1.7f) * v, 9 + RANDOM.nextInt(8), 0.06f, 0xFFFFFF, perfect ? 0xFFA830 : 0x90A0C0).look(1, 0, 1).shape(0.4f, 2.6f, true));
        }
        Effects.shake(at, perfect ? 0.35f : 0.15f);
        if (perfect) {
            Effects.flash(at, 0xFFF0C8, 0.35f);
        }
    }

    /** Bụi dưới gót lúc né: hai làn mỏng rẽ ra và vài mảnh đất. */
    static void step(Vec3 at, Vec3 way) {
        Vec3 dir = way.multiply(1, 0, 1).lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : way.multiply(1, 0, 1).normalize(), side = new Vec3(-dir.z, 0, dir.x);
        double y = Shows.ground(at.x, at.y, at.z) + 0.05;
        add(new Live(8) {
            @Override
            void draw(Brush b, float time, float t) {
                float off = (1 - t) * 0.5f;
                for (int s = -1; s < 2; s += 2) {
                    Vec3 p = new Vec3(at.x, y + 0.06, at.z).add(side.scale(s * (0.18 + 0.3 * t))), d = dir.scale(-0.4 - 0.9 * t).add(side.scale(s * 0.25));
                    b.solid = 0.25f;
                    b.beam(Brush.GUST, p, p.add(d), 0.13f + 0.1f * t, 0xE8E0D0, off, -time * 0.1f, 0.4f, 0);
                    b.solid = 0;
                }
            }
        });
        for (int i = some(4); i > 0; i--) {
            Bursts.smoke(at.x + mid(0.25f), y + 0.05, at.z + mid(0.25f), -dir.x * 0.05 + mid(0.03f), 0.012, -dir.z * 0.05 + mid(0.03f), 0.13f, 12, 0xC8BCA4, 0.3f);
        }
    }

    /** Đất dưới chỗ nện: màu theo khối đất thật ở đó. */
    private static int soil(double x, double y, double z) {
        var level = Minecraft.getInstance().level;
        if (level == null) {
            return 0x8A7458;
        }
        BlockPos pos = BlockPos.containing(x, y - 0.4, z);
        int color = level.getBlockState(pos).getMapColor(level, pos).col;
        return color == 0 ? 0x8A7458 : Mesh.shade(color, 0.8f);
    }

    /** Nện xuống đất: vết nứt tỏa ra, vòng bụi, mảnh đất bay. */
    static void quake(Vec3 at, float radius) {
        double y = Shows.ground(at.x, at.y, at.z) + 0.03;
        int dirt = soil(at.x, y, at.z);
        float turn = rnd() * 6;
        add(new Live(26) {
            @Override
            void draw(Brush b, float time, float t) {
                float out = Mth.clamp(time / 4, 0, 1), open = 1 - (1 - out) * (1 - out);
                b.flat(Sprite.CRACK, at.x, y, at.z, radius * 1.15f * open, turn, 0x181410, 0.85f * (1 - t), Math.max(0, t - 0.5f) * 1.6f, 1, 0);
                float w = Mth.clamp(time / 7, 0, 1), r = radius * (0.3f + 0.85f * (1 - (1 - w) * (1 - w)));
                if (w < 1) {
                    b.flat(Sprite.SHOCK, at.x, y + 0.05, at.z, r, turn, 0xFFF0D0, (1 - w) * 0.8f, 0, 0.1f, 0.3f);
                }
            }
        });
        for (int i = some(10 + radius * 6); i > 0; i--) {
            float a = rnd() * Mth.TWO_PI, r = radius * Mth.sqrt(rnd()), c = Mth.cos(a), s = Mth.sin(a);
            float size = 0.06f + 0.12f * rnd();
            add(new Mote(i % 3 == 0 ? Sprite.CHIP0 : i % 3 == 1 ? Sprite.CHIP1 : Sprite.CHIP2, Mote.Law.HEAVY, at.x + c * r, y + 0.1, at.z + s * r, c * 0.07, 0.14 + 0.2 * rnd(), s * 0.07, 16 + RANDOM.nextInt(14), size, dirt, Mesh.shade(dirt, 0.7f))
                    .look(1, 1, 0).turn(rnd() * 6, mid(0.5f)).floor(y + size * 0.3));
        }
        for (int i = some(5 + radius * 2); i > 0; i--) {
            float a = rnd() * Mth.TWO_PI, c = Mth.cos(a), s = Mth.sin(a);
            Bursts.smoke(at.x + c * radius * 0.5, y + 0.15, at.z + s * radius * 0.5, c * 0.07, 0.015, s * 0.07, 0.28f, 18, Mesh.shade(dirt, 1.35f), 0.35f);
        }
        Effects.shake(at, 0.3f + radius * 0.1f);
    }

    /** Nhát chém rời lưỡi bay đi: một vầng khuyết dựng đứng, đầu mảnh như mép giấy. */
    static void crescent(Vec3 from, Vec3 to, int ticks) {
        Vec3 dir = to.subtract(from).normalize(), up = new Vec3(0, 1, 0);
        add(new Live(ticks + 4) {
            @Override
            void draw(Brush b, float time, float t) {
                float go = Math.min(1, time / ticks), off = time > ticks ? 1 - (time - ticks) / 4 : Math.min(1, time / 1.5f);
                Vec3 c = from.lerp(to, go).add(0, 1.05, 0);
                int n = 14;
                double[] in = new double[n * 3], out = new double[n * 3];
                for (int i = 0; i < n; i++) {
                    double a = (i / (n - 1.0) * 2 - 1) * 1.15, w = Math.cos(a / 1.15 * Math.PI / 2);
                    Vec3 rim = c.add(dir.scale(Math.cos(a) * 1.15 - 0.9)).add(up.scale(Math.sin(a) * 1.3)), root = rim.subtract(dir.scale(0.12 + 0.75 * w));
                    in[i * 3] = root.x;
                    in[i * 3 + 1] = root.y;
                    in[i * 3 + 2] = root.z;
                    out[i * 3] = rim.x;
                    out[i * 3 + 1] = rim.y;
                    out[i * 3 + 2] = rim.z;
                }
                b.solid = 0.12f;
                b.fan(Brush.SHINE, in, out, n, 0x3C68D0, 0xBCD8FF, u -> off * 0.75f, -time * 0.1f, 0.08f, 0, 0.05f, 0.3f);
                b.ribbon(Brush.BEAM, out, n, u -> 0.05f * Mth.sin(u * Mth.PI) + 0.008f, 0xFFFFFF, 0xFFFFFF, u -> off, 0, 0.2f, 0, 0.2f, 1);
                b.solid = 0;
            }

            @Override
            void tick() {
                Vec3 c = from.lerp(to, Math.min(1, age / (double) ticks));
                for (int i = some(1.6f); i > 0; i--) {
                    add(new Mote(Sprite.NEEDLE, Mote.Law.DRIFT, c.x, c.y + 0.2 + rnd() * 1.7, c.z, dir.x * 0.08, mid(0.03f), dir.z * 0.08, 8, 0.06f, 0xFFFFFF, 0x6C98F0).look(0.9f, 0, 0.8f).shape(0.3f, 2.4f, true));
                }
            }
        });
    }

    /** Vết nứt chạy trên đất, đá trồi lên hai bên. */
    static void rift(Vec3 from, Vec3 to, int ticks) {
        Vec3 dir = to.subtract(from).normalize(), side = new Vec3(-dir.z, 0, dir.x);
        double far = from.distanceTo(to);
        int dirt = soil(from.x, from.y, from.z);
        add(new Live(ticks + 22) {
            private int laid;

            @Override
            void tick() {
                int want = (int) (far * Math.min(1, age / (double) ticks) / 0.9);
                for (; laid < want; laid++) {
                    Vec3 p = from.add(dir.scale(laid * 0.9 + 0.4)).add(side.scale(mid(0.3f)));
                    double y = Shows.ground(p.x, p.y, p.z);
                    for (int i = some(5); i > 0; i--) {
                        float s = 0.08f + 0.13f * rnd();
                        add(new Mote(rnd() < 0.5f ? Sprite.CHIP0 : Sprite.CHIP2, Mote.Law.HEAVY, p.x + mid(0.35f), y + 0.1, p.z + mid(0.35f), side.x * mid(0.12f) + dir.x * 0.05, 0.16 + 0.2 * rnd(), side.z * mid(0.12f) + dir.z * 0.05, 18 + RANDOM.nextInt(10), s, dirt, Mesh.shade(dirt, 0.7f)).look(1, 1, 0).turn(rnd() * 6, mid(0.5f)).floor(y + s * 0.3));
                    }
                    Bursts.shard(p.x, y + 0.2, p.z, side.x * mid(0.08f), 0.14, side.z * mid(0.08f), 0.3f, 14);
                    Bursts.smoke(p.x, y + 0.2, p.z, 0, 0.03, 0, 0.3f, 16, Mesh.shade(dirt, 1.35f), 0.35f);
                    Effects.shake(p, 0.25f);
                }
            }

            @Override
            void draw(Brush b, float time, float t) {
                int n = 16;
                double[] p = new double[n * 3];
                double reach = far * Math.min(1, time / ticks);
                for (int i = 0; i < n; i++) {
                    double d = reach * i / (n - 1.0), w = Math.sin(d * 2.3) * 0.16 + Math.sin(d * 5.1) * 0.07;
                    Vec3 q = from.add(dir.scale(d)).add(side.scale(w));
                    p[i * 3] = q.x;
                    p[i * 3 + 1] = Shows.ground(q.x, q.y, q.z) + 0.05;
                    p[i * 3 + 2] = q.z;
                }
                float off = 1 - Mth.clamp((time - ticks - 8) / 14, 0, 1);
                b.ribbon(Brush.BARK, p, n, u -> 0.26f * (1.1f - u * 0.5f), 0x14120F, 0x14120F, u -> off * 0.9f, 0, 0.4f, (1 - off) * 0.8f, 1, 0);
                b.ribbon(Brush.BEAM, p, n, u -> 0.09f, 0x8CC8FF, 0xE8F8FF, u -> off * Mth.clamp(1.4f - time / (ticks + 6f), 0, 1), 0, 0.3f, 0, 0, 0.8f);
            }
        });
    }

    /**
     * Những đường chém mảnh hiện ra quanh một điểm.
     *
     * @param kind 0 một nhát chéo, 1 tơ liễu xoay quanh người, 2 nhiều đường chồng nhau, 3 một mũi từ {@code from}
     */
    static void lines(Vec3 at, float size, int kind, Vec3 from) {
        int count = kind == 2 ? 9 : kind == 1 ? 7 : 1;
        float[] tilt = new float[count], turn = new float[count];
        for (int i = 0; i < count; i++) {
            tilt[i] = kind == 2 ? mid(1.4f) : 0.5f + mid(0.3f);
            turn[i] = rnd() * Mth.TWO_PI;
        }
        boolean silk = kind == 1 || kind == 3;
        int main = silk ? 0xB0F4D0 : 0xC4DCFF, deep = silk ? 0x4CA888 : 0x4C78D8;
        add(new Live(kind == 2 ? 18 : 11) {
            @Override
            void draw(Brush b, float time, float t) {
                for (int i = 0; i < count; i++) {
                    float mine = time - i * (kind == 2 ? 0.7f : 0.3f);
                    if (mine < 0) {
                        continue;
                    }
                    float in = Math.min(1, mine / 1.6f), off = Mth.clamp(1 - (mine - 3) / (life - 4f - i * 0.5f), 0, 1);
                    Vec3 a, z;
                    if (kind == 3) {
                        a = from;
                        z = at.add(at.subtract(from).normalize().scale(0.5));
                    } else {
                        Vec3 d = new Vec3(b.right.x, b.right.y, b.right.z).scale(Math.cos(tilt[i])).add(new Vec3(b.up.x, b.up.y, b.up.z).scale(Math.sin(tilt[i]))).scale(size * (i % 2 == 0 ? 1 : -1));
                        Vec3 c = kind == 0 ? at : at.add(Mth.cos(turn[i]) * size * 0.3, Mth.sin(turn[i] * 2) * size * 0.25, Mth.sin(turn[i]) * size * 0.3);
                        a = c.subtract(d);
                        z = c.add(d);
                    }
                    Vec3 tip = a.lerp(z, in);
                    double[] p = new double[10 * 3];
                    for (int j = 0; j < 10; j++) {
                        Vec3 q = a.lerp(tip, j / 9.0);
                        p[j * 3] = q.x;
                        p[j * 3 + 1] = q.y + (silk ? Math.sin(j / 9.0 * Math.PI) * 0.14 : 0);
                        p[j * 3 + 2] = q.z;
                    }
                    b.solid = 0.2f;
                    b.ribbon(Brush.BEAM, p, 10, u -> (silk ? 0.022f : 0.034f) * size * Mth.sin(0.1f + u * 2.95f), 0xFFFFFF, 0xFFFFFF, u -> off, 0, 0.2f, 0, 0.3f, 1);
                    b.solid = 0;
                    b.ribbon(Brush.SOFT, p, 10, u -> 0.13f * size * Mth.sin(0.1f + u * 2.95f), deep, main, u -> off * 0.6f, 0, 0.1f, 0, 0, 0.2f);
                }
            }
        });
        if (kind != 1) {
            for (int i = some(kind == 2 ? 12 : 4); i > 0; i--) {
                add(new Mote(Sprite.NEEDLE, Mote.Law.HANG, at.x, at.y, at.z, mid(0.16f), mid(0.12f), mid(0.16f), 10, 0.05f, 0xFFFFFF, main).look(1, 0, 1).shape(0.3f, 2.6f, true));
            }
        }
        if (kind == 2) {
            Effects.shake(at, 0.5f);
            Effects.flash(at, 0xDCE8FF, 0.4f);
        }
    }

    /** Bóng nắng: dáng người bằng ánh sáng đứng lại chỗ cũ, gợn như hơi nóng trên cát. */
    static void ghost(Entity who, Vec3 at, Vec3 look, int ticks) {
        add(new Live(ticks) {
            @Override
            void draw(Brush b, float time, float t) {
                float in = Math.min(1, time / 5), off = in * (1 - Mth.clamp((t - 0.75f) * 4, 0, 1)) * 0.75f, sway = Mth.sin(time * 0.3f) * 0.03f;
                b.solid = 0.25f;
                float[][] parts = {{0, 1.62f, 0.2f, 0.22f}, {0, 1.12f, 0.27f, 0.42f}, {-0.3f, 1.12f, 0.1f, 0.38f}, {0.3f, 1.12f, 0.1f, 0.38f}, {-0.12f, 0.42f, 0.12f, 0.44f}, {0.12f, 0.42f, 0.12f, 0.44f}};
                for (float[] p : parts) {
                    double x = at.x + b.right.x * (p[0] + sway * p[1]), z = at.z + b.right.z * (p[0] + sway * p[1]);
                    b.face(Sprite.SOFT, x, at.y + p[1], z, p[2] * 1.5f, p[3] * 1.35f, 0, 0xFFC468, off, 0, 0.15f, 0.1f);
                    b.face(Sprite.MIST, x, at.y + p[1], z, p[2] * 1.3f, p[3] * 1.2f, time * 0.02f, 0xFFF0C0, off * 0.7f, 0.25f, 0, 0.3f);
                }
                b.solid = 0;
            }

            @Override
            void tick() {
                for (int i = some(0.8f); i > 0; i--) {
                    add(new Mote(Sprite.BITS, Mote.Law.RISE, at.x + mid(0.3f), at.y + rnd() * 1.6, at.z + mid(0.3f), 0, 0.02, 0, 14, 0.1f, 0xFFD890, 0xB8703C).look(0.7f, 0.3f, 0.1f));
                }
            }
        });
    }

    /** Nhát của quái: cùng kiểu vệt nhưng xỉn và ngắn, {@code way} là hướng nhìn từ phía người đối diện; cộng 8 là đòn đỏ. */
    static void claw(Entity who, int way, float reach) {
        if (who == null) {
            return;
        }
        Cut cut = Cut.values()[(way & 7) % 5];
        boolean red = (way & 8) != 0;
        Vec3 look = Vec3.directionFromRotation(0, who.getYRot()), right = Vec3.directionFromRotation(0, who.getYRot() + 90), up = new Vec3(0, 1, 0);
        // bên giơ vũ khí nhìn từ phía đối diện: LEFT là tay phải của nó, lưỡi quét sang tay trái nó
        Vec3 side = switch (cut) {
            case LEFT -> right.scale(-1).add(0, -0.25, 0).normalize();
            case RIGHT -> right.add(0, -0.25, 0).normalize();
            case DOWN -> up;
            default -> up.scale(-1).add(right.scale(0.15)).normalize();
        };
        int[] hue = red ? new int[] {0xFFE0C8, 0xFF7048, 0x982018} : new int[] {0xF4F0E8, 0xC8C0B4, 0x706860};
        add(new Arc(who, new Vec3(0, who.getBbHeight() * 0.58, 0), look, side, Swings.TRUONG, reach * 0.95f, reach * 0.6f, 1.25f, 3.2f, 9, red ? 0.95f : 0.7f, false, hue));
    }
}
