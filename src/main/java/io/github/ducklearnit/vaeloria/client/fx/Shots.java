package io.github.ducklearnit.vaeloria.client.fx;

import static io.github.ducklearnit.vaeloria.client.fx.Bursts.mid;
import static io.github.ducklearnit.vaeloria.client.fx.Bursts.rnd;
import static io.github.ducklearnit.vaeloria.client.fx.Effects.add;
import static io.github.ducklearnit.vaeloria.client.fx.Effects.some;

import io.github.ducklearnit.vaeloria.core.Element;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Phép đang bay: lõi riêng của từng hệ và đuôi dài kéo theo sau. */
public final class Shots {
    private static final int LONG = 9;

    /** Những chỗ viên phép vừa đi qua, mới nhất nằm cuối. */
    private static final class Tail {
        final double[] s = new double[(LONG + 1) * 3];
        int n;
    }

    private static final Map<Entity, Tail> TAILS = new WeakHashMap<>();

    private Shots() {}

    /** Mỗi tick ở phía người chơi. */
    public static void tick(Entity shot, Element e, float size) {
        Tail tail = TAILS.computeIfAbsent(shot, k -> new Tail());
        if (tail.n == LONG) {
            System.arraycopy(tail.s, 3, tail.s, 0, (LONG - 1) * 3);
            tail.n--;
        }
        tail.s[tail.n * 3] = shot.getX();
        tail.s[tail.n * 3 + 1] = shot.getY() + 0.2;
        tail.s[tail.n * 3 + 2] = shot.getZ();
        tail.n++;
        if (shot.tickCount < 2) {
            return;
        }
        Vec3 v = shot.getDeltaMovement();
        for (int i = some(1.1f + size * 1.2f); i > 0; i--) {
            double t = rnd();
            Bursts.bit(e == null ? Element.LIGHT : e, shot.getX() - v.x * t + mid(size * 0.25f), shot.getY() + 0.2 - v.y * t + mid(size * 0.25f), shot.getZ() - v.z * t + mid(size * 0.25f), v.x * 0.08 + mid(0.02f), v.y * 0.08 + 0.01, v.z * 0.08 + mid(0.02f), 0.12f + size * 0.16f);
        }
    }

    /** Xác tan thành làn sương xám và vài đốm sáng bay lên. */
    public static void fade(Entity body) {
        double wide = body.getBbWidth() * 0.6;
        for (int i = some(9 * (float) (0.6 + wide)); i > 0; i--) {
            Bursts.smoke(body.getX() + mid((float) wide), body.getY() + 0.15 + rnd() * 0.3, body.getZ() + mid((float) wide), mid(0.02f), 0.02 + rnd() * 0.02, mid(0.02f), 0.28f, 26, 0xA8A4B4, 0.32f);
            Bursts.glint(body.getX() + mid((float) wide), body.getY() + 0.2, body.getZ() + mid((float) wide), 0, 0.05 + rnd() * 0.04, 0, 0.13f, 30);
        }
    }

    /** Mũi tên của quái: thân mảnh và vệt gió mờ. */
    public static void arrow(Entity shot, float partial) {
        Brush b = Effects.brush();
        Vec3 at = shot.getPosition(partial).add(0, 0.1, 0), v = shot.getDeltaMovement();
        b.along(Sprite.NEEDLE, at.x, at.y, at.z, v.x, v.y, v.z, 0.16f, 0.5f, 0xE8D8B8, 1, 0, 0.9f, 0);
        b.along(Sprite.NEEDLE, at.x - v.x * 0.9, at.y - v.y * 0.9, at.z - v.z * 0.9, v.x, v.y, v.z, 0.2f, 1.1f, 0xF0F4FF, 0.45f, 0, 0, 0);
    }

    public static void draw(Entity shot, Element element, float size, float partial, boolean body) {
        Brush b = Effects.brush();
        Element e = element == null ? Element.LIGHT : element;
        Palette p = Palette.of(e);
        float time = shot.tickCount + partial, in = Mth.clamp(time / 3, 0, 1), s = size * (0.5f + 0.5f * in);
        Vec3 at = shot.getPosition(partial).add(0, 0.2, 0), v = shot.getDeltaMovement();
        if (b.distance(at.x, at.y, at.z) < 2.2) {
            s *= 0.45f; // vừa rời tay thì nhỏ lại cho khỏi che mắt
        }
        double speed = v.length();
        Vec3 dir = speed < 1e-3 ? new Vec3(0, 1, 0) : v.scale(1 / speed);
        Tail tail = TAILS.get(shot);
        if (tail != null && tail.n > 1 && speed > 0.05) {
            double[] q = tail.s;
            int n = tail.n + 1;
            q[tail.n * 3] = at.x;
            q[tail.n * 3 + 1] = at.y;
            q[tail.n * 3 + 2] = at.z;
            float w = s * 0.42f;
            b.ribbon(Shows.strip(e) == Brush.BARK ? Brush.SOFT : Shows.strip(e), q, n, t -> w * (0.15f + 0.85f * t), p.deep, p.hot, t -> t * t * 0.95f, -time * 0.1f, 0.2f, 0, 0.05f, 0.6f);
            b.ribbon(Brush.SOFT, q, n, t -> w * 1.9f * t, p.deep, p.main, t -> t * 0.45f, 0, 0.1f, 0, 0, 0);
        }
        b.glow(at.x, at.y, at.z, s * 1.35f, p.main, 0.6f);
        if (!body) {
            return;
        }
        switch (e) {
            case FIRE -> {
                b.face(Sprite.CORE, at.x, at.y, at.z, s * 0.95f, s * 0.95f, 0, 0xFFD890, 1, 0, 0, 1);
                for (int i = 0; i < 5; i++) { // lưỡi lửa vuốt ngược về sau
                    float a = i * 1.257f + time * 0.5f, c = Mth.cos(a) * s * 0.2f, n = Mth.sin(a) * s * 0.2f;
                    b.along(i % 2 == 0 ? Sprite.FLAME0 : Sprite.FLAME3, at.x - dir.x * s * 0.32 + b.right.x * c, at.y - dir.y * s * 0.32 + n, at.z - dir.z * s * 0.32 + b.right.z * c, -dir.x, -dir.y, -dir.z, s * 0.42f, s * (0.72f + 0.1f * Mth.sin(time * 1.3f + i)), i % 2 == 0 ? 0xFFA238 : 0xFF5A14, 0.95f, 0.1f, 0.2f, 0.7f);
                }
            }
            case ICE -> {
                b.along(Sprite.SHARD0, at.x, at.y, at.z, dir.x, dir.y, dir.z, s * 0.42f, s * 1.05f, 0xD2F2FF, 1, 0, 0.5f, 0.5f);
                b.along(Sprite.SHARD2, at.x - dir.x * s * 0.3, at.y - dir.y * s * 0.3 + s * 0.16, at.z - dir.z * s * 0.3, dir.x, dir.y, dir.z, s * 0.24f, s * 0.6f, 0x8CD2FF, 1, 0, 0.4f, 0.4f);
                b.face(Sprite.GLINT, at.x + dir.x * s * 0.7, at.y + dir.y * s * 0.7, at.z + dir.z * s * 0.7, s * 0.5f, s * 0.5f, time * 0.2f, 0xFFFFFF, 0.8f, 0, 0, 1);
            }
            case WIND -> {
                for (int i = 0; i < 3; i++) { // ba lưỡi gió cong xoay như chong chóng dẹt
                    float a = -time * 0.85f + i * 2.094f;
                    b.flat(Sprite.CRESCENT0, at.x, at.y + 0.05 * i, at.z, s * (1 - 0.12f * i), a, i == 0 ? 0xF4FFF8 : 0x8CF0C4, 0.95f, 0, 0.08f, 0.5f);
                }
                b.face(Sprite.CRESCENT1, at.x, at.y, at.z, s * 0.8f, s * 0.8f, time * 0.9f, 0xC8FFE4, 0.6f, 0, 0, 0.4f);
            }
            case WATER -> {
                float wob = 0.06f * Mth.sin(time * 0.9f);
                b.face(Sprite.DOT, at.x, at.y, at.z, s * 0.78f, s * 0.78f, 0, 0x2C78E8, 0.75f, 0, 0.55f, 0);
                b.face(Sprite.BUBBLE, at.x, at.y, at.z, s * (0.56f + wob), s * (0.56f - wob), time * 0.1f, 0x9AD8FF, 1, 0, 0.25f, 0.6f);
                b.face(Sprite.FOAM, at.x - dir.x * s * 0.2, at.y - dir.y * s * 0.2, at.z - dir.z * s * 0.2, s * 0.55f, s * 0.55f, -time * 0.2f, 0xE8FAFF, 0.7f, 0, 0.2f, 0.5f);
                b.hoop(Brush.WATER, at.x, at.y, at.z, b.right.x * s * 0.62, 0.1 * s, b.right.z * s * 0.62, dir.x * s * 0.62, dir.y * s * 0.62, dir.z * s * 0.62, s * 0.1f, 0xC4EAFF, 0.9f, time * 0.05f, 0.4f, time * 0.4f, 5, 0, 0.5f);
            }
            case EARTH -> b.face(Sprite.CHIP1, at.x, at.y, at.z, s * 0.5f, s * 0.5f, time * 0.4f, 0xA88C68, 1, 0, 1, 0);
            case WOOD -> {
                for (int i = 0; i < 4; i++) { // lá xoắn quanh hạt như mũi khoan
                    float a = time * 0.7f + i * 1.57f, c = Mth.cos(a) * s * 0.34f, n = Mth.sin(a) * s * 0.34f;
                    b.along(i % 2 == 0 ? Sprite.LEAF0 : Sprite.LEAF2, at.x - dir.x * s * 0.15 * i + b.right.x * c, at.y - dir.y * s * 0.15 * i + n, at.z - dir.z * s * 0.15 * i + b.right.z * c, dir.x + b.right.x * c, dir.y + n, dir.z + b.right.z * c, s * 0.3f, s * 0.42f, i % 2 == 0 ? 0xA4E85C : 0x5DB544, 1, 0, 0.95f, 0);
                }
                b.face(Sprite.CORE, at.x, at.y, at.z, s * 0.6f, s * 0.6f, 0, 0xD8FF90, 1, 0, 0, 0.8f);
            }
            case THUNDER -> {
                int beat = (int) (time / 1.5f);
                b.face(Sprite.CORE, at.x, at.y, at.z, s * 1.1f, s * 1.1f, 0, 0xE4D0FF, 1, 0, 0, 1);
                b.face(Sprite.ARC2, at.x, at.y, at.z, s * 0.95f, s * 0.95f, beat * 1.7f, 0xB48CFF, 1, 0, 0, 1);
                b.face(Sprite.ARC2, at.x, at.y, at.z, s * 0.7f, s * 0.7f, beat * 2.9f + 1, 0x8AA0FF, 0.8f, 0, 0, 1);
            }
            case LIGHT -> {
                b.flat(Sprite.SUN, at.x, at.y, at.z, s * 0.9f, time * 0.35f, 0xFFE08A, 1, 0, 0.1f, 0.7f);
                b.face(Sprite.RING, at.x, at.y, at.z, s * 0.5f, s * 0.5f, 0, 0xFFFBE8, 0.9f, 0, 0, 0.8f);
                b.face(Sprite.FLARE, at.x, at.y, at.z, s * 0.9f, s * 0.9f, time * 0.1f, 0xFFF4C8, 1, 0, 0, 1);
            }
        }
    }
}
