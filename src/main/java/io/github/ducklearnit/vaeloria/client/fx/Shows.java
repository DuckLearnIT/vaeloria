package io.github.ducklearnit.vaeloria.client.fx;

import static io.github.ducklearnit.vaeloria.client.fx.Bursts.mid;
import static io.github.ducklearnit.vaeloria.client.fx.Bursts.rnd;
import static io.github.ducklearnit.vaeloria.client.fx.Effects.RANDOM;
import static io.github.ducklearnit.vaeloria.client.fx.Effects.add;
import static io.github.ducklearnit.vaeloria.client.fx.Effects.some;

import io.github.ducklearnit.vaeloria.core.Element;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** Các màn lớn hơn một cú nổ: tia, mặt sóng, trời giáng, vòng phép ở tay, vệt lướt. */
final class Shows {
    private Shows() {}

    static Element either(Element one, Element two) {
        return two != null && RANDOM.nextFloat() < 0.45f ? two : one;
    }

    /** Dải ảnh hợp với dòng chảy của mỗi hệ. */
    static int strip(Element e) {
        return switch (e) {
            case FIRE -> Brush.FLAME;
            case WATER -> Brush.WATER;
            case WIND, ICE -> Brush.GUST;
            case WOOD -> Brush.BARK;
            case EARTH -> Brush.SOFT;
            case THUNDER -> Brush.WEAVE;
            case LIGHT -> Brush.SHINE;
        };
    }

    /** Mặt đất gần nhất ở phía người chơi, để hiệu ứng chạy theo địa hình. */
    static double ground(double x, double y, double z) {
        var level = Minecraft.getInstance().level;
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos(Mth.floor(x), Mth.floor(y + 1.6), Mth.floor(z));
        for (int i = 0; i < 6 && level != null; i++) {
            BlockState state = level.getBlockState(at);
            var shape = state.getCollisionShape(level, at);
            if (!shape.isEmpty()) {
                return at.getY() + shape.max(net.minecraft.core.Direction.Axis.Y);
            }
            at.move(0, -1, 0);
        }
        return y;
    }

    // ---- tia

    static void line(Element one, Element two, Vec3 from, Vec3 to, float size) {
        Palette p = Palette.of(one), q = Palette.of(two == null ? one : two);
        double length = from.distanceTo(to);
        long seed = RANDOM.nextLong();
        Vec3 dir = to.subtract(from).scale(1 / Math.max(0.01, length));
        boolean bolt = one == Element.THUNDER;
        Vector3f[] plane = facing(dir);
        add(new Live(bolt ? 7 : 9) {
            @Override
            void draw(Brush b, float time, float t) {
                float off = (1 - t) * (1 - t * 0.4f);
                switch (one) {
                    case THUNDER -> {
                        int beat = (int) (time / 2);
                        b.lightning(from, to, 0.055f * size, 0.055f, seed + beat * 71L, p.main, off, 4);
                        b.lightning(from, to, 0.03f * size, 0.09f, seed + 13 + beat * 37L, q.main, off * 0.8f, 2);
                    }
                    case WOOD, EARTH -> {
                        curve(b, from, to, Math.min(1, time / 2.5f), 0.07f * size, Brush.BARK, one == Element.WOOD ? 0x6FA83C : 0xA88860, one == Element.WOOD ? 0xB0E468 : 0xD8B888, 1, t > 0.6f ? (t - 0.6f) * 3 : 0, 1, 0, seed);
                    }
                    case FIRE, WATER, WIND, ICE -> {
                        int strip = strip(one);
                        curve(b, from, to, Math.min(1, time / 2), 0.20f * size, strip, p.hot, p.main, off, t * 0.8f, one == Element.WATER ? 0.3f : 0.05f, time * 0.2f, seed);
                        curve(b, from, to, Math.min(1, time / 2), 0.38f * size, Brush.SOFT, p.main, q.deep, off * 0.5f, 0, 0, 0, seed);
                    }
                    case LIGHT -> {
                        b.beam(Brush.SHINE, from, to, 0.34f * size, p.main, off * 0.8f, -time * 0.14f, 0.09f, 0.4f);
                        b.beam(Brush.WEAVE, from, to, 0.17f * size, p.hot, off, -time * 0.2f, 0.16f, 1);
                    }
                }
                if (bolt || one == Element.LIGHT) { // vòng sáng dọc thân tia
                    for (int i = 1; i < Math.min(7, length / 2.2); i++) {
                        Vec3 at = from.add(dir.scale(i * 2.2));
                        float r = (0.16f + 0.28f * t) * size * (1.1f - i * 0.05f);
                        b.plane(Sprite.RING, at.x, at.y, at.z, plane[0].x * r, plane[0].y * r, plane[0].z * r, plane[1].x * r, plane[1].y * r, plane[1].z * r, p.main, off * 0.7f, 0, 0, 0.3f);
                    }
                }
                b.face(Sprite.FLARE, to.x, to.y, to.z, (0.55f + 0.3f * t) * size, (0.55f + 0.3f * t) * size, 0.4f, p.hot, off, 0, 0, 1);
            }
        });
        for (int i = some((float) Math.min(22, length * 1.1) * Math.min(1.4f, size)); i > 0; i--) {
            Vec3 at = from.lerp(to, rnd());
            Bursts.bit(either(one, two), at.x + mid(0.15f), at.y + mid(0.15f), at.z + mid(0.15f), mid(0.03f), mid(0.03f) + 0.01, mid(0.03f), 0.14f + rnd() * 0.1f);
        }
    }

    private static void curve(Brush b, Vec3 from, Vec3 to, float reach, float width, int strip, int near, int far, float alpha, float erode, float solid, float scroll, long seed) {
        double[] p = new double[20 * 3];
        double sway = ((seed & 15) - 7.5) / 7.5 * from.distanceTo(to) * 0.09, phase = (seed >> 4 & 7);
        Vec3 d = to.subtract(from);
        Vec3 side = new Vec3(-d.z, 0, d.x).normalize();
        for (int i = 0; i < 20; i++) {
            double t = i / 19.0 * reach, bow = Math.sin(t * Math.PI), wave = bow * (sway + 0.12 * Math.sin(t * 11 + phase));
            p[i * 3] = from.x + d.x * t + side.x * wave;
            p[i * 3 + 1] = from.y + d.y * t + bow * Math.abs(sway) * 0.6;
            p[i * 3 + 2] = from.z + d.z * t + side.z * wave;
        }
        b.ribbon(strip, p, 20, t -> width * (1.1f - 0.5f * t), near, far, t -> alpha, -scroll, 0.35f, erode, solid, solid > 0.5f ? 0 : 0.7f);
    }

    /** Hai trục của mặt phẳng vuông góc với hướng {@code dir}. */
    static Vector3f[] facing(Vec3 dir) {
        Vector3f n = dir.normalize().toVector3f(), side = new Vector3f(n).cross(0, 1, 0);
        if (side.lengthSquared() < 1e-4) {
            side.set(1, 0, 0);
        }
        side.normalize();
        return new Vector3f[] {side, new Vector3f(side).cross(n).normalize()};
    }

    // ---- phép rời tay

    static void cast(Element one, Element two, Entity who, Vec3 look, float size) {
        if (who == null) {
            return;
        }
        Swings.cast(who, size > 1.15f ? 1 : one == Element.LIGHT ? 3 : who.tickCount % 3 == 0 ? 2 : 0);
        Vec3 dir = look.normalize();
        Vec3 from = Hands.tip(who, 1).add(dir.scale(0.35));
        Vector3f[] plane = facing(dir);
        Palette p = Palette.of(one);
        boolean mine = Hands.firstPerson(who);
        add(new Live(11) {
            @Override
            void draw(Brush b, float time, float t) {
                float out = 1 - (1 - t) * (1 - t), r = (mine ? 0.33f : 0.62f) * size * (0.75f + 0.45f * out);
                Vec3 at = from.add(dir.scale(out * 0.25));
                b.circle(at.x, at.y, at.z, plane[0], plane[1], r, one, two, t > 0.5f ? (1 - t) * 2 : 1, Math.min(1, 0.55f + t * 2), time * 5);
                b.face(Sprite.FLARE, at.x, at.y, at.z, r * 1.1f, r * 1.1f, 0.5f, p.hot, (1 - t) * (1 - t) * 0.9f, 0, 0, 1);
                float q = r * (0.6f + 1.3f * out);
                b.plane(Sprite.SHOCK, at.x, at.y, at.z, plane[0].x * q, plane[0].y * q, plane[0].z * q, plane[1].x * q, plane[1].y * q, plane[1].z * q, p.main, (1 - t) * 0.7f, t, 0, 0.3f);
            }
        });
        for (int i = some(9); i > 0; i--) {
            double a = rnd() * Math.PI * 2, c = Math.cos(a) * 0.09, s = Math.sin(a) * 0.09;
            Bursts.bit(either(one, two), from.x, from.y, from.z, dir.x * 0.2 + plane[0].x * c + plane[1].x * s, dir.y * 0.2 + plane[0].y * c + plane[1].y * s, dir.z * 0.2 + plane[0].z * c + plane[1].z * s, 0.15f);
        }
    }

    // ---- mặt sóng hình quạt

    /** Sóng lan ra theo hình quạt; mỗi hệ dựng một kiểu đầu sóng. */
    static void front(Element one, Element two, Vec3 from, Vec3 look, float reach, int half) {
        double yaw = Math.atan2(look.z, look.x), wide = Math.toRadians(Mth.clamp(half, 12, 75));
        int ticks = Math.max(7, Math.round(reach * 1.5f));
        Palette p = Palette.of(one);
        add(new Live(ticks + 5) {
            private float far(float time) {
                float t = Math.min(1, time / ticks);
                return 0.8f + (reach - 0.8f) * (1 - (1 - t) * (1 - t));
            }

            @Override
            void tick() {
                if (age > ticks) {
                    return;
                }
                float d = far(age);
                for (int i = some(3 + d * 1.1f); i > 0; i--) {
                    double a = yaw + mid(1) * wide, c = Math.cos(a), s = Math.sin(a), x = from.x + c * d, z = from.z + s * d, y = ground(x, from.y, z);
                    Element e = either(one, two);
                    float h = e == Element.EARTH || e == Element.WATER ? 0.15f : 0.2f + rnd() * 1.1f;
                    Bursts.bit(e, x, y + h, z, c * 0.16, 0.02 + rnd() * 0.05, s * 0.16, 0.26f + d * 0.03f);
                    if (e == Element.ICE || e == Element.WIND && rnd() < 0.5f) {
                        Bursts.mist(x, y + 0.35, z, c * 0.1, 0.01, s * 0.1, 0.5f + d * 0.06f, 16, e == Element.ICE ? 0xC8ECFF : 0xDCF4E8, 0.28f);
                    } else if (e == Element.WOOD) {
                        Bursts.pollen(x, y + 0.5 + rnd(), z, c * 0.06, 0.01, s * 0.06, 30);
                    }
                }
            }

            @Override
            void draw(Brush b, float time, float t) {
                float d = far(time), off = time > ticks ? 1 - (time - ticks) / 5 : 1;
                int n = Math.max(4, (int) (wide * d * (one == Element.WATER ? 1.1 : 1.5)));
                switch (one) {
                    case WATER -> {
                        wave(b, from, yaw, wide, d, Math.min(1.5f, 0.55f + reach * 0.1f) * Math.min(1, 0.4f + d * 0.16f) * off, off, time);
                    }
                    case EARTH -> {
                        for (int row = 0; row < 3; row++) { // răng đá trồi lên theo sóng rồi lún xuống
                            for (int i = 0; i < n; i++) {
                                double a = yaw + ((i + 0.5) / n * 2 - 1) * wide + row * 0.1, q = d - row * 0.8 - (i * 7 % 3) * 0.2;
                                if (q < 0.6) {
                                    continue;
                                }
                                double c = Math.cos(a), s = Math.sin(a), x = from.x + c * q, z = from.z + s * q, h = (row == 0 ? 0.5 : row == 1 ? 0.36 : 0.16) * (0.7 + (i * 5 % 4) * 0.16) * off;
                                b.along(Sprite.SHARD1, x, ground(x, from.y, z) + h * 0.7, z, c * 0.5, 1, s * 0.5, (float) h * 0.72f, (float) h, i % 2 == 0 ? 0xA88E6E : 0x86705A, 1, 0, 1, 0);
                            }
                        }
                        arc(b, Brush.SOFT, d, 0.6f, 0xFFB45A, off * 0.7f, time, 0);
                    }
                    case WIND -> {
                        for (int i = 0; i < 4; i++) {
                            arc(b, Brush.GUST, d - i * 0.5f, 0.45f, i % 2 == 0 ? 0xE8FFF2 : 0x8CF0C4, off * (1 - i * 0.18f), time, 0.25f + i * 0.35f);
                        }
                    }
                    case FIRE -> {
                        arc(b, Brush.FLAME, d, 0.75f, 0xFFB04A, off, time, 0.45f);
                        arc(b, Brush.FLAME, d - 0.5f, 0.6f, 0xFF6A20, off * 0.8f, time, 0.3f);
                    }
                    case ICE -> {
                        arc(b, Brush.GUST, d, 0.5f, 0xA8DCFF, off * 0.8f, time, 0.2f);
                        for (int i = 0; i < n; i++) {
                            double a = yaw + ((i + 0.5) / n * 2 - 1) * wide, q = d - 0.3 - (i * 7 % 3) * 0.3, c = Math.cos(a), s = Math.sin(a), x = from.x + c * q, z = from.z + s * q, h = (0.3 + (i * 5 % 4) * 0.09) * off;
                            b.along(Sprite.SHARD0, x, ground(x, from.y, z) + h * 0.7, z, c * 0.9, 1, s * 0.9, (float) h * 0.5f, (float) h, 0xA8E0FF, 0.9f, 0, 0.6f, 0.15f);
                        }
                    }
                    case THUNDER -> {
                        int beat = (int) (time / 2);
                        for (int i = 0; i < 5; i++) {
                            double a = yaw + (i / 4.0 * 2 - 1) * wide;
                            b.lightning(from.add(0, 1, 0), new Vec3(from.x + Math.cos(a) * d, from.y + 0.4, from.z + Math.sin(a) * d), 0.04f, 0.1f, i * 91L + beat * 313L, p.main, off, 1);
                        }
                    }
                    case LIGHT -> {
                        float k = 1 - t;
                        for (int i = 0; i < 9; i++) {
                            double a = yaw + (i / 8.0 * 2 - 1) * wide;
                            Vec3 to = new Vec3(from.x + Math.cos(a) * d, from.y + 0.7 + (i % 3) * 0.35, from.z + Math.sin(a) * d);
                            b.beam(Brush.SHINE, from.add(0, 1.1, 0), to, 0.1f + d * 0.035f, i % 2 == 0 ? p.main : p.hot, k * 0.8f, -time * 0.1f, 0.1f, 0.7f);
                        }
                        arc(b, Brush.BEAM, d, 0.35f, p.hot, k, time, 0.8f);
                    }
                    case WOOD -> arc(b, Brush.SHINE, d, 0.8f, 0xC8F07A, off * 0.75f, time, 0.6f);
                }
            }

            private void arc(Brush b, int strip, float d, float width, int color, float alpha, float time, float lift) {
                if (d > 0.5f) {
                    b.hoop(strip, from.x, from.y + lift, from.z, Math.cos(yaw) * d, 0, Math.sin(yaw) * d, -Math.sin(yaw) * d, 0, Math.cos(yaw) * d, width, color, alpha, time * 0.05f, 0.16f, (float) -wide, (float) wide * 2, 0, 0.5f);
                }
            }
        });
    }

    /** Lát cắt của ngọn sóng: lưng thoải, đỉnh vươn tới trước rồi cuộn xuống. Từng cặp là (tới trước, lên cao). */
    private static final double[][] CURL = {{-1.5, 0}, {-0.8, 0.34}, {-0.25, 0.78}, {0.12, 1}, {0.5, 0.98}, {0.7, 0.78}, {0.62, 0.6}, {0.34, 0.52}, {0.16, 0.3}, {0.22, 0}};
    private static final int[] DEPTH = {0x1E5CC8, 0x2A78E0, 0x4AA4F8, 0xC4EEFF, 0xFFFFFF, 0xE8FAFF, 0x9CD8FF, 0x3A8CEC, 0x2468D0, 0x1E5CC8};
    private static final float[] THICK = {0, 0.6f, 0.85f, 1, 1, 1, 0.9f, 0.85f, 0.8f, 0.55f};

    private static void wave(Brush b, Vec3 from, double yaw, double wide, float d, float high, float off, float time) {
        int n = Math.max(8, Math.min(30, (int) (wide * d * 2.4) + 6));
        double[][] rows = new double[CURL.length][n * 3];
        double[] land = new double[n];
        for (int i = 0; i < n; i++) {
            double a = yaw + (i / (n - 1.0) * 2 - 1) * wide;
            land[i] = ground(from.x + Math.cos(a) * d, from.y, from.z + Math.sin(a) * d);
        }
        for (int pass = 0; pass < 4; pass++) { // đất bậc thang thì mặt sóng vẫn phải liền
            for (int i = 1; i + 1 < n; i++) {
                land[i] = (land[i - 1] + land[i] * 2 + land[i + 1]) / 4;
            }
        }
        for (int i = 0; i < n; i++) {
            double k = i / (n - 1.0) * 2 - 1, a = yaw + k * wide, c = Math.cos(a), s = Math.sin(a), side = 1 - 0.55 * k * k * k * k;
            double h = high * side * (0.86 + 0.14 * Math.sin(i * 0.9 + time * 0.35)), x0 = from.x + c * d, z0 = from.z + s * d, y = land[i] - 0.05, roll = 0.92 + 0.12 * Math.sin(i * 1.3 - time * 0.5);
            for (int r = 0; r < CURL.length; r++) {
                double f = CURL[r][0] * high * (r > 3 ? roll : 1);
                rows[r][i * 3] = x0 + c * f;
                rows[r][i * 3 + 1] = y + CURL[r][1] * h;
                rows[r][i * 3 + 2] = z0 + s * f;
            }
            if (i % 2 == 0) { // bọt trên mép cuộn và dưới chân
                b.face(Sprite.FOAM, rows[5][i * 3], rows[5][i * 3 + 1], rows[5][i * 3 + 2], 0.3f * high, 0.24f * high, i + time * 0.1f, 0xFFFFFF, 0.9f * off, 0, 0.5f, 0.4f);
                b.face(Sprite.SMOKE1, rows[9][i * 3] + c * 0.15, rows[9][i * 3 + 1] + 0.12, rows[9][i * 3 + 2] + s * 0.15, 0.34f * high, 0.2f * high, i, 0xE4F6FF, 0.5f * off, 0, 0.4f, 0);
            }
        }
        float[] alpha = new float[THICK.length];
        for (int r = 0; r < alpha.length; r++) {
            alpha[r] = THICK[r] * off * 0.92f;
        }
        b.sheet(Brush.WATER, rows, n, DEPTH, alpha, time * 0.02f, 0.11f, 0.62f, 0.25f);
    }

    // ---- trời giáng và đất phun

    static void strike(Element one, Element two, Vec3 at, float size) {
        Palette p = Palette.of(one);
        long seed = RANDOM.nextLong();
        boolean bolt = one == Element.THUNDER || two == Element.THUNDER;
        Vec3 sky = at.add(mid(2), 15, mid(2));
        if (bolt) {
            Effects.flash(at, 0xE8DCFF, 0.8f);
            Effects.shake(at, 0.9f);
        }
        add(new Live(bolt ? 12 : 14) {
            @Override
            void draw(Brush b, float time, float t) {
                float off = 1 - t;
                if (bolt) { // ba nhịp chớp, mỗi nhịp một hình
                    int beat = time < 3 ? 0 : time < 6 ? 1 : 2;
                    float k = beat == 1 && time < 4 ? 0.25f : off;
                    b.lightning(sky, at, 0.15f * size, 0.05f, seed + beat * 7L, 0xC8A6FF, k, 7);
                    b.lightning(sky.add(0.4, 0, 0.3), at, 0.07f * size, 0.08f, seed + 99 + beat * 5L, 0x8AA8FF, k * 0.8f, 4);
                    b.beam(Brush.SOFT, sky, at, 1.5f * size, 0x8A64FF, k * 0.55f, 0, 0.05f, 0);
                    return;
                }
                Vec3 top = at.add(0, 13, 0), foot = at.add(0, -0.2, 0);
                switch (one) {
                    case LIGHT -> {
                        b.beam(Brush.SHINE, top, foot, size * (0.75f - 0.3f * t), 0xFFD070, off, -time * 0.1f, 0.05f, 0.3f);
                        b.beam(Brush.WEAVE, top, foot, size * 0.42f * (1.1f - t), 0xFFF6D8, off, -time * 0.16f, 0.08f, 1);
                        for (int i = 0; i < 4; i++) {
                            float q = size * (0.35f + 0.25f * i) * (0.6f + 0.6f * t);
                            b.flat(Sprite.SUN, at.x, at.y + 1.1 + i * 1.7, at.z, q, time * (i % 2 == 0 ? 0.05f : -0.05f), 0xFFE08A, off * 0.9f, 0, 0, 0.6f);
                        }
                    }
                    case WIND -> {
                        for (int i = 0; i < 7; i++) {
                            float h = 7 * (1 - Math.min(1, time / 5 + i * 0.1f)) + i * 0.8f, q = size * (0.5f + 0.12f * i);
                            b.hoop(Brush.GUST, at.x, at.y + h, at.z, q, 0, 0, 0, 0, q, 0.5f, 0xDCFFEC, off, time * 0.1f, 0.12f, time * 0.5f + i, 5, 0, 0.3f);
                        }
                        b.beam(Brush.GUST, top, foot, size * 0.8f, 0xA8F4D0, off, -time * 0.2f, 0.1f, 0.3f);
                    }
                    default -> {
                        b.beam(strip(one), top, foot, size * 0.5f, p.main, off * 0.8f, -time * 0.18f, 0.1f, 0.5f);
                        b.beam(Brush.SOFT, top, foot, size * 0.8f, p.deep, off * 0.5f, 0, 0.05f, 0);
                    }
                }
            }
        });
    }

    static void erupt(Element one, Element two, Vec3 at, float size) {
        Palette p = Palette.of(one);
        Element e2 = two == null ? one : two;
        add(new Live(16) {
            private final double[] s = new double[14 * 3];

            @Override
            void tick() {
                if (age < 7) {
                    for (int i = some(4); i > 0; i--) {
                        Bursts.bit(either(one, two), at.x + mid(size * 0.25f), at.y + 0.2 + rnd() * 0.6, at.z + mid(size * 0.25f), mid(0.07f), 0.3 + rnd() * 0.25, mid(0.07f), 0.26f);
                    }
                }
            }

            @Override
            void draw(Brush b, float time, float t) {
                if (one == Element.ICE || one == Element.EARTH && two == null || one == Element.WOOD) {
                    return; // ba hệ này đã có khối trồi lên
                }
                float up = 1 - (float) Math.pow(1 - Math.min(1, time / 6), 2), off = t > 0.5f ? (1 - t) * 2 : 1, h = (1.8f + size * 0.9f) * up;
                for (int k = 0; k < 4; k++) { // bốn dải xoắn bốc lên thành cột
                    for (int i = 0; i < 14; i++) {
                        float q = i / 13f, a = k * 1.57f + q * 4.4f + time * 0.45f, r = size * (0.34f - 0.1f * q + 0.28f * q * q * t);
                        s[i * 3] = at.x + Mth.cos(a) * r;
                        s[i * 3 + 1] = at.y + h * q;
                        s[i * 3 + 2] = at.z + Mth.sin(a) * r;
                    }
                    Element e = k % 2 == 0 ? one : e2;
                    b.ribbon(strip(e), s, 14, q -> size * (0.20f + 0.12f * q), Palette.of(e).hot, Palette.of(e).main, q -> off * (1 - q * q * 0.8f), -time * 0.09f, 0.22f, t * 0.9f, e == Element.WATER ? 0.35f : 0.05f, 0.65f);
                }
                b.beam(Brush.SOFT, at, at.add(0, h * 1.1, 0), size * 0.6f, p.main, off * 0.6f, 0, 0.1f, 0);
            }
        });
    }

    // ---- vệt lướt

    static void trail(Element one, Element two, Entity who, int time) {
        if (who == null) {
            return;
        }
        Palette p = Palette.of(one), q = Palette.of(two == null ? one : two);
        add(new Live(time + 9) {
            private final double[] s = new double[24 * 3];
            private int n;

            @Override
            void tick() {
                if (age > time) {
                    return;
                }
                if (n == 24) {
                    System.arraycopy(s, 3, s, 0, 23 * 3);
                    n--;
                }
                s[n * 3] = who.getX();
                s[n * 3 + 1] = who.getY() + 0.9;
                s[n * 3 + 2] = who.getZ();
                n++;
                Vec3 v = who.getDeltaMovement();
                for (int i = some(4); i > 0; i--) {
                    Bursts.bit(either(one, two), who.getX() + mid(0.35f), who.getY() + 0.2 + rnd() * 1.3, who.getZ() + mid(0.35f), -v.x * 0.1, 0.02, -v.z * 0.1, 0.24f);
                }
            }

            @Override
            void draw(Brush b, float now, float t) {
                float off = now > time ? 1 - (now - time) / 9 : 1;
                double[] r = new double[n * 3];
                for (int k = 0; k < 3; k++) {
                    for (int i = 0; i < n; i++) {
                        r[i * 3] = s[i * 3];
                        r[i * 3 + 1] = s[i * 3 + 1] + (k - 1) * 0.55 + 0.08 * Math.sin(i * 0.9 + k * 2);
                        r[i * 3 + 2] = s[i * 3 + 2];
                    }
                    b.ribbon(strip(one), r, n, x -> 0.1f + 0.28f * x, k == 1 ? p.hot : q.main, p.main, x -> x * off * 0.9f, now * 0.06f, 0.2f, 1 - off, 0.05f, 0.5f);
                }
            }
        });
    }

    /** Hai phép chạm nhau vỡ tan: nửa vòng này, nửa vòng kia. */
    static void clash(Element one, Element two, Vec3 at, float size) {
        Vector3f[] plane = facing(at.subtract(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition()));
        add(new Live(16) {
            @Override
            void draw(Brush b, float time, float t) {
                float out = 1 - (1 - t) * (1 - t), r = size * (0.5f + 0.9f * out);
                b.circle(at.x, at.y, at.z, plane[0], plane[1], r, one, two, 1 - t, 1, time * 6);
                b.face(Sprite.FLARE, at.x, at.y, at.z, size * (1.3f + out), size * (1.3f + out), time * 0.05f, Palette.of(one).hot, (1 - t) * (1 - t), 0, 0, 1);
                b.face(Sprite.CRACK, at.x, at.y, at.z, r * 0.9f, r * 0.9f, 0.3f, 0xFFFFFF, 1 - t, t * 0.6f, 0, 1);
            }
        });
        for (int i = some(22); i > 0; i--) {
            Bursts.bit(i % 2 == 0 ? one : two, at.x, at.y, at.z, mid(0.28f), mid(0.24f), mid(0.28f), 0.22f);
        }
    }
}
