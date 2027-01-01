package io.github.ducklearnit.vaeloria.client.fx;

import static io.github.ducklearnit.vaeloria.client.fx.Bursts.mid;
import static io.github.ducklearnit.vaeloria.client.fx.Bursts.rnd;
import static io.github.ducklearnit.vaeloria.client.fx.Effects.RANDOM;
import static io.github.ducklearnit.vaeloria.client.fx.Effects.add;
import static io.github.ducklearnit.vaeloria.client.fx.Effects.some;

import io.github.ducklearnit.vaeloria.core.Element;
import io.github.ducklearnit.vaeloria.magic.PropEntity;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** Hiệu ứng kéo dài, sống cùng vòng phép do máy chủ giữ: vùng xoáy, mưa, áo phép, tường, bẫy, trói, và vòng báo trước cú giáng. */
public final class Auras {
    private static final double[] S = new double[32 * 3];

    private Auras() {}

    /** Chạy mỗi tick ở phía người chơi cho từng vòng phép đang có. */
    private static long now;
    private static int seen;
    private static int crowd;

    /** Nhiều vùng phép chồng nhau thì mỗi vùng nhạt bớt để còn nhìn thấy quái. */
    static float share() {
        return crowd < 2 ? 1 : 1 / (1 + 0.45f * (crowd - 1));
    }

    private static void count(PropEntity rune, String style) {
        long tick = rune.level().getGameTime();
        if (tick != now) {
            crowd = tick - now == 1 ? seen : 0;
            now = tick;
            seen = 0;
        }
        if (style.equals("zone") || style.equals("swirl") || style.equals("patch") || style.equals("rain") || style.equals("sky")) {
            seen++;
        }
    }

    public static void tick(PropEntity rune) {
        if (rune.rune() != null) {
            count(rune, rune.rune().style());
        }
        PropEntity.Rune r = rune.rune();
        if (r == null) {
            Shapes.tick(rune);
            return;
        }
        if (rune.tickCount > rune.life() - 4) {
            return;
        }
        double x = rune.getX(), y = rune.getY(), z = rune.getZ();
        float size = rune.size();
        Element e = Shows.either(r.one(), r.two());
        switch (r.style()) {
            case "zone", "swirl", "patch" -> zone(r, e, x, y, z, size, r.style().equals("swirl"), rune.tickCount);
            case "rain" -> {
                for (int i = some(size * 2.2f); i > 0; i--) {
                    float a = rnd() * Mth.TWO_PI, q = Mth.sqrt(rnd()) * size;
                    add(new Mote(Sprite.DRIP, Mote.Law.HEAVY, x + Mth.cos(a) * q, y + 6 + rnd(), z + Mth.sin(a) * q, 0.02, -0.45, 0, 11, 0.035f, 0xC8E8FF, 0x7EBEFF).look(0.75f, 0.1f, 0.2f).shape(1, 9, true));
                }
                if (rune.tickCount % 2 == 0) {
                    float a = rnd() * Mth.TWO_PI, q = Mth.sqrt(rnd()) * size;
                    ripple(x + Mth.cos(a) * q, y + 0.06, z + Mth.sin(a) * q, 0.45f);
                }
            }
            case "heal" -> {
                for (int i = some(1.2f); i > 0; i--) {
                    float a = rnd() * Mth.TWO_PI, q = Mth.sqrt(rnd()) * size;
                    if (i % 2 == 0) {
                        Bursts.pollen(x + Mth.cos(a) * q, y + 0.1, z + Mth.sin(a) * q, 0, 0.035, 0, 34);
                    } else {
                        add(new Mote(Sprite.PETAL, Mote.Law.ORBIT, x + Mth.cos(a) * q, y + 0.2, z + Mth.sin(a) * q, 0.03, 0.03, -0.004, 46, 0.07f, 0xFFD8E8, 0xFFB0CC).look(0.95f, 0.85f, 0).turn(rnd() * 6, 0.1f).around(x, y, z));
                    }
                }
            }
            case "sky" -> { // ánh sáng chụm dần về chỗ sắp giáng
                float a = rnd() * Mth.TWO_PI;
                for (int i = some(1.3f); i > 0; i--) {
                    add(new Mote(Sprite.EMBER, Mote.Law.GATHER, x + Mth.cos(a + i) * size * 1.3, y + 0.2 + rnd() * 2.5, z + Mth.sin(a + i) * size * 1.3, 0, 0.05, 0, 14, 0.12f, Palette.of(e).main, Palette.of(e).hot).look(0.9f, 0, 0.8f).around(x, y + 0.2, z));
                }
            }
            case "ground" -> {
                for (int i = some(1.5f); i > 0; i--) {
                    float a = rnd() * Mth.TWO_PI, q = rnd() * size * 0.8f;
                    Bursts.bit(e, x + Mth.cos(a) * q, y + 0.1, z + Mth.sin(a) * q, 0, 0.09, 0, 0.15f);
                }
            }
            case "armor" -> {
                if (rune.tickCount % 2 == 0) {
                    for (int i = some(0.8f); i > 0; i--) {
                        float a = rnd() * Mth.TWO_PI;
                        Bursts.bit(e, x + Mth.cos(a) * 0.75, y + 0.2 + rnd() * 1.5, z + Mth.sin(a) * 0.75, -Mth.sin(a) * 0.05, 0.02, Mth.cos(a) * 0.05, 0.14f);
                    }
                }
            }
            case "wall" -> {
                float c = Mth.cos(rune.getYRot() * Mth.DEG_TO_RAD), s = Mth.sin(rune.getYRot() * Mth.DEG_TO_RAD);
                for (int i = some(size * (r.bare() ? 1.1f : 0.35f)); i > 0; i--) {
                    float q = mid(size), h = rnd() * r.tall();
                    if (e == Element.WATER) {
                        Bursts.drop(x + c * q, y + 0.2, z + s * q, mid(0.06f), 0.1, mid(0.06f), 0.06f, 12, y);
                    } else {
                        Bursts.bit(e, x + c * q + mid(0.1f), y + h * (e == Element.FIRE ? 0.4f : 1), z + s * q + mid(0.1f), c * mid(0.05f), 0.04, s * mid(0.05f), 0.24f);
                    }
                }
            }
            case "bind" -> {
                if (rune.tickCount % 3 == 0) {
                    for (int i = some(1); i > 0; i--) {
                        float a = rnd() * Mth.TWO_PI;
                        Bursts.bit(e, x + Mth.cos(a) * size, y + rnd() * r.tall(), z + Mth.sin(a) * size, 0, 0.03, 0, 0.15f);
                    }
                }
            }
            case "trap" -> {
                if (rune.tickCount % 7 == 0) {
                    for (int i = some(1); i > 0; i--) {
                        Bursts.bit(e, x + mid(size * 0.5f), y + 0.15, z + mid(size * 0.5f), 0, 0.03, 0, 0.11f);
                    }
                }
            }
            default -> { }
        }
    }

    private static void ripple(double x, double y, double z, float r) {
        add(new Live(9) {
            @Override
            void draw(Brush b, float time, float t) {
                b.flat(Sprite.RING, x, y, z, r * (0.2f + 0.8f * t), 0, 0xC8E8FF, 0.7f * (1 - t), 0, 0.1f, 0.3f);
            }
        });
    }

    private static void zone(PropEntity.Rune r, Element e, double x, double y, double z, float size, boolean swirl, int tick) {
        float n = Math.min(2.6f, 0.7f + size * 0.32f) * (swirl ? 1.5f : 1) * (r.bare() ? 0.8f : 1);
        for (int i = some(n); i > 0; i--) {
            float a = rnd() * Mth.TWO_PI, q = (0.25f + 0.75f * Mth.sqrt(rnd())) * size;
            double px = x + Mth.cos(a) * q, pz = z + Mth.sin(a) * q;
            switch (e) {
                case FIRE -> {
                    if (swirl) {
                        add(new Mote(RANDOM.nextBoolean() ? Sprite.FLAME0 : Sprite.FLAME2, Mote.Law.ORBIT, x + Mth.cos(a) * q * 0.7, y + rnd() * 0.5, z + Mth.sin(a) * q * 0.7, 0.24, 0.14 + rnd() * 0.06, 0.012, 15, 0.34f + rnd() * 0.2f, 0xFFA83C, 0xB81E08).look(0.75f, 0.35f, 0.3f).turn(mid(0.6f), 0.05f).around(x, y, z));
                    } else {
                        Bursts.flame(px, y + 0.1, pz, 0, 0.02 + rnd() * 0.03, 0, 0.2f + rnd() * 0.2f, 12 + RANDOM.nextInt(8));
                    }
                    if (rnd() < 0.5f) {
                        Bursts.ember(px, y + 0.3, pz, mid(0.05f), 0.08, mid(0.05f), 24);
                    }
                }
                case ICE -> {
                    add(new Mote(RANDOM.nextBoolean() ? Sprite.FLAKE0 : Sprite.FLAKE1, Mote.Law.ORBIT, px, y + 0.3 + rnd() * 2.4, pz, 0.09 + rnd() * 0.05, -0.02, 0, 26, 0.07f + rnd() * 0.07f, 0xFFFFFF, 0xA8DCFF).look(0.95f, 0.1f, 0.5f).turn(rnd() * 6, 0.1f).around(x, y, z));
                    if (rnd() < 0.5f) {
                        Bursts.mist(px, y + 0.3 + rnd() * 0.9, pz, -Mth.sin(a) * 0.07, 0, Mth.cos(a) * 0.07, 0.7f + size * 0.1f, 22, 0xD4F0FF, 0.24f);
                    }
                }
                case WIND -> {
                    if (rnd() < 0.5f) {
                        Bursts.gust(px, y + 0.3 + rnd() * 2, pz, -Mth.sin(a) * 0.2, 0.05, Mth.cos(a) * 0.2, 0.35f, 9);
                    } else {
                        add(new Mote(Sprite.SMOKE1, Mote.Law.ORBIT, px, y + 0.15, pz, 0.2, 0.05, -0.02, 16, 0.3f, 0xCDE4D6, 0xCDE4D6).look(0.25f, 0.8f, 0).shape(1.7f, 1, false).turn(rnd() * 6, 0.05f).around(x, y, z));
                    }
                }
                case WATER -> {
                    add(new Mote(Sprite.DROP, Mote.Law.ORBIT, px, y + 0.15, pz, 0.16, 0.015, -0.035, 18, 0.07f, 0xE0F6FF, 0x4CA0FF).look(0.9f, 0.35f, 0.4f).around(x, y, z));
                    if (rnd() < 0.3f) {
                        add(new Mote(Sprite.BUBBLE, Mote.Law.DRIFT, px, y + 0.1, pz, 0, 0.04, 0, 18, 0.06f + rnd() * 0.07f, 0xDCF4FF, 0x8CCBFF).look(0.8f, 0.05f, 0.4f));
                    }
                }
                case EARTH -> {
                    if (rnd() < 0.5f) {
                        add(new Mote(Sprite.SMOKE0, Mote.Law.ORBIT, px, y + 0.15, pz, 0.07, 0.012, -0.03, 22, 0.35f, 0xB99A6C, 0xB99A6C).look(0.4f, 0.9f, 0).shape(1.6f, 1, false).turn(rnd() * 6, 0.03f).around(x, y, z));
                    } else {
                        Bursts.chip(px, y + 0.1, pz, 0, 0.14, 0, 0.05f + rnd() * 0.06f, 14, y);
                    }
                }
                case WOOD -> {
                    int color = RANDOM.nextBoolean() ? 0x8FD650 : 0x5DB544;
                    add(new Mote(RANDOM.nextBoolean() ? Sprite.LEAF0 : Sprite.LEAF2, Mote.Law.ORBIT, px, y + 0.2 + rnd() * 2.2, pz, 0.2 + rnd() * 0.08, 0.02 * mid(1), 0, 18, 0.13f, color, color).look(1, 0.95f, 0).turn(rnd() * 6, 0.5f).around(x, y, z));
                }
                case THUNDER -> {
                    if (rnd() < 0.5f) {
                        Bursts.arc(px, y + 0.4 + rnd(), pz, 0.35f, 5);
                    } else {
                        Bursts.spark(px, y + 0.4, pz, mid(0.1f), 0.14, mid(0.1f), 8);
                    }
                }
                case LIGHT -> Bursts.glint(px, y + 0.1, pz, 0, 0.05 + rnd() * 0.04, 0, 0.16f + rnd() * 0.12f, 24);
            }
        }
    }

    // ---- vẽ

    /** Gọi từ bộ vẽ thực thể, mỗi khung hình một lần cho mỗi vòng phép. */
    public static void draw(PropEntity rune, float partial) {
        PropEntity.Rune r = rune.rune();
        if (r == null) {
            return;
        }
        Brush b = Effects.brush();
        Vec3 at = rune.getPosition(partial);
        float time = rune.tickCount + partial, left = rune.life() - time, size = rune.size(), out = Mth.clamp(left / 8, 0, 1), open = Mth.clamp(time / 9, 0, 1), k = Math.min(out, Math.min(1, time / 4));
        switch (r.style()) {
            case "zone", "swirl", "patch", "rain", "sky" -> k *= share();
            default -> { }
        }
        Element one = r.one(), two = r.two();
        Palette p = Palette.of(one), q = Palette.of(two == null ? one : two);
        double x = at.x, y = at.y + 0.05 + (rune.getId() & 7) * 0.003, z = at.z;
        float beat = 0.9f + 0.1f * Mth.sin(time * 0.25f);
        switch (r.style()) {
            case "threat" -> { // đòn của quái: luôn là vành đỏ đặc, vẽ rõ giữa mọi phép khác
                float done = Mth.clamp(time / Math.max(1, rune.life() - 8), 0, 1);
                b.flat(Sprite.SOFT, x, y + 0.03, z, size * 1.15f, 0, 0x3A0806, k * 0.55f, 0, 1, 0);
                b.flat(Sprite.SOFT, x, y + 0.05, z, size * 1.2f * done, 0, 0xE03018, k * 0.75f, 0, 0.8f, 0);
                b.solid = 0.75f;
                b.hoop(Brush.BEAM, x, y + 0.08, z, size, 0, 0, 0, 0, size, 0.16f, 0xFF4A28, k, time * 0.02f, 0.2f, 0, Mth.TWO_PI, 0, 0.35f);
                b.solid = 0;
                b.ground(x, y + 0.06, z, size * 0.9f, one, null, k * 0.7f, 1, time * (1 + done * 3));
            }
            case "sky" -> sky(b, one, two, x, y, z, size, time, rune.life(), open, k >= out ? 1 : share());
            case "ground" -> {
                float done = Mth.clamp(time / Math.max(1, rune.life() - 8), 0, 1);
                b.ground(x, y, z, size, one, two, k, Mth.clamp(time / 5, 0, 1), time * (1 + done * 3));
                b.flat(Sprite.GLOW, x, y, z, size * 1.4f, 0, p.main, k * (0.25f + 0.5f * done), 0, 0, 0);
                stir(b, one, x, y, z, size, time, done, k);
                if (two != null) {
                    stir(b, two, x, y, z, size * 0.75f, time, done, k * 0.8f);
                }
            }
            case "armor" -> armor(b, r, x, at.y, z, time, k);
            case "wall" -> wall(b, r, rune.getYRot() * Mth.DEG_TO_RAD, x, at.y, z, size, time, k);
            case "bind" -> bind(b, r, x, at.y, z, size, time, k);
            case "trap" -> {
                b.ground(x, y, z, size, one, two, k * (0.5f + 0.18f * Mth.sin(time * 0.12f)), open, time * 0.5f);
                b.flat(Sprite.GLOW, x, y, z, size, 0, p.main, k * 0.22f * beat, 0, 0, 0);
            }
            case "rain" -> {
                b.ground(x, y, z, size, one, two, k * 0.6f, open, time);
                for (int i = 0; i < 9; i++) { // mây thấp phía trên vùng mưa
                    float a = i * 2.4f + time * 0.008f, d = size * 0.28f * Mth.sqrt(i);
                    b.face(i % 2 == 0 ? Sprite.SMOKE0 : Sprite.SMOKE2, x + Mth.cos(a) * d, y + 6.7 + (i % 3) * 0.25, z + Mth.sin(a) * d, size * 0.5f, size * 0.26f, 0, 0x8FA6BE, k * 0.55f, 0, 0.9f, 0);
                }
            }
            default -> {
                if (!r.style().equals("patch")) {
                    b.ground(x, y, z, size, one, two, k * 0.92f * beat, open, time);
                    b.curtain(x, y, z, size * 0.97f, 0.55f, p.main, k * 0.32f, time * 0.02f);
                }
                b.flat(Sprite.GLOW, x, y, z, size * 1.35f, 0, p.main, k * 0.3f * beat, 0, 0, 0);
                if (r.style().equals("swirl")) {
                    tornado(b, r, x, y, z, size, time, k);
                } else if (r.style().equals("zone")) {
                    field(b, r, x, y, z, size, time, k, p, q);
                }
            }
        }
    }

    /** Báo trước chỗ sắp giáng. Vòng phép dưới đất là chung, còn điềm báo thì mỗi hệ một kiểu. */
    private static void sky(Brush b, Element one, Element two, double x, double y, double z, float size, float time, int life, float open, float share) {
        float done = Mth.clamp(time / Math.max(1, life - 8), 0, 1), out = Mth.clamp((life - time) / 8, 0, 1) * share;
        b.ground(x, y, z, size, one, two, out * 0.9f, Mth.clamp(time / 6, 0, 1), time * (1 + done * 2));
        omen(b, one, x, y, z, size, time, done, out);
        if (two != null) {
            omen(b, two, x, y, z, size * 0.8f, time, done, out * 0.85f);
        }
    }

    private static void omen(Brush b, Element e, double x, double y, double z, float size, float time, float done, float out) {
        Palette p = Palette.of(e);
        int beat = (int) (time / 2);
        switch (e) {
            case FIRE -> { // vành lửa cháy dần quanh vòng, cửa lửa mở trên trời
                float span = 6.28f * done;
                b.hoop(Brush.FLAME, x, y + 0.3, z, size, 0, 0, 0, 0, size, 0.42f, 0xFF9A30, out, time * 0.04f, 0.2f, -1.57f, Math.max(0.3f, span), 0, 0.3f);
                b.flat(Sprite.CRACK, x, y + 0.02, z, size * 0.9f, 0.7f, 0xFF7A28, out * done, 1.1f * (1 - done), 0, 0.5f);
                b.flat(Sprite.CURL, x, y + 8.5, z, size * (0.4f + 0.9f * done), time * 0.2f, 0xFF8A2C, out * 0.9f, 0, 0.1f, 0.3f);
                b.glow(x, y + 8.5, z, size * (0.5f + done), 0xFF6A1C, out * done);
            }
            case ICE -> { // nhũ băng kết dần trên cao, mũi chúc xuống
                b.flat(Sprite.FLAKE1, x, y + 0.03, z, size * (0.3f + 0.75f * done), 0.3f, 0xBCE8FF, out * 0.8f, 0, 0.1f, 0.5f);
                int n = 7;
                for (int i = 0; i < n; i++) {
                    float a = i * 2.4f, q = size * 0.3f * Mth.sqrt(i), grow = Mth.clamp(done * 1.6f - i * 0.08f, 0, 1), h = (0.5f + 0.15f * (i % 3)) * grow;
                    b.along(i % 2 == 0 ? Sprite.SHARD0 : Sprite.SHARD2, x + Mth.cos(a) * q, y + 5.4 + (i % 3) * 0.5 - h, z + Mth.sin(a) * q, 0, -1, 0, h * 0.42f, h, 0xCCEEFF, out, 0, 0.5f, 0.4f);
                    b.face(Sprite.MIST, x + Mth.cos(a) * q, y + 5.6 + (i % 3) * 0.5, z + Mth.sin(a) * q, 0.6f, 0.3f, 0, 0xD4F0FF, out * 0.35f, 0, 0.3f, 0);
                }
            }
            case WIND -> { // các vành khí nén xuống, càng gần càng chặt
                for (int i = 0; i < 6; i++) {
                    float t = (time * 0.055f + i / 6f) % 1, q = size * (1.5f - 0.75f * t);
                    b.hoop(Brush.GUST, x, y + 6 * (1 - t) + 0.1, z, q, 0, 0, 0, 0, q, 0.4f, i % 2 == 0 ? 0xF0FFF6 : 0x8CF0C4, out * Mth.sin(t * Mth.PI) * (0.5f + 0.5f * done), time * 0.05f, 0.1f, time * 0.3f + i, 5.4f, 0, 0.3f);
                }
            }
            case EARTH -> { // bóng đen lớn dần, đất nứt từ tâm, đá vụn bị nhấc lên
                b.flat(Sprite.SOFT, x, y + 0.02, z, size * (0.5f + 0.75f * done), 0, 0x0C0806, out * 0.75f * done, 0, 1, 0);
                b.flat(Sprite.CRACK, x, y + 0.04, z, size * 1.05f, 0.4f, 0xFFB050, out, 1.1f * (1 - done), 0, 0.3f);
                for (int i = 0; i < 12; i++) {
                    float a = i * 2.4f + time * 0.03f, q = size * (0.25f + 0.07f * i), h = done * (0.5f + 0.16f * (i * 5 % 7)) + 0.06f * Mth.sin(time * 0.6f + i), r = 0.08f + 0.035f * (i % 4);
                    b.face(i % 2 == 0 ? Sprite.CHIP0 : Sprite.CHIP2, x + Mth.cos(a) * q, y + h, z + Mth.sin(a) * q, r, r, i + time * 0.1f, i % 3 == 0 ? 0xC8AE86 : 0x94806A, out, 0, 1, 0);
                }
            }
            case THUNDER -> { // mây dông tụ lại, tia dẫn thò xuống dò đất
                float cloud = Mth.clamp(time / 7, 0, 1);
                for (int i = 0; i < 9; i++) {
                    float a = i * 2.4f + time * 0.03f, q = size * 0.34f * Mth.sqrt(i);
                    b.face(i % 2 == 0 ? Sprite.SMOKE0 : Sprite.SMOKE2, x + Mth.cos(a) * q, y + 7.6 + (i % 3) * 0.3, z + Mth.sin(a) * q, size * 0.5f * cloud, size * 0.3f * cloud, i, (beat + i) % 5 == 0 ? 0x9A8AC8 : 0x4A4660, out * 0.85f, 0, 0.95f, 0);
                }
                for (int i = 0; i < 3; i++) {
                    float a = beat * 1.9f + i * 2.1f, q = size * 0.5f, reach = 1.5f + 5.5f * done * ((beat + i) % 3 == 0 ? 1 : 0.55f);
                    Vec3 top = new Vec3(x + Mth.cos(a) * q, y + 7.4, z + Mth.sin(a) * q);
                    b.lightning(top, top.add(Mth.cos(a * 2) * 0.6, -reach, Mth.sin(a * 2) * 0.6), 0.025f + 0.02f * done, 0.12f, beat * 61L + i, p.main, out * 0.9f, 1);
                }
                arcs(b, x, y - 0.5, z, size * 0.9f, time, out * done, 4);
            }
            case LIGHT -> { // mặt trời nhỏ trên cao, ánh sáng chụm thành hình nón
                double top = y + 7.5;
                b.flat(Sprite.SUN, x, top, z, size * (0.5f + 0.5f * done), time * 0.04f, 0xFFE28A, out, 0, 0.1f, 0.6f);
                b.face(Sprite.RAYS, x, top, z, size * (0.5f + 0.5f * done), size * (0.5f + 0.5f * done), -time * 0.02f, 0xFFD060, out * 0.9f, 0, 0, 0.5f);
                b.glow(x, top, z, size * 0.9f, 0xFFE8A0, out * (0.4f + 0.6f * done));
                for (int i = 0; i < 8; i++) {
                    float a = i * 0.785f + time * 0.015f, q = size * (1.1f - 0.7f * done);
                    b.beam(Brush.SHINE, new Vec3(x, top, z), new Vec3(x + Mth.cos(a) * q, y, z + Mth.sin(a) * q), 0.16f + 0.12f * done, p.main, out * (0.15f + 0.55f * done), -time * 0.05f, 0.08f, 0.4f);
                }
            }
            default -> {
                b.beam(Shows.strip(e), new Vec3(x, y + 7, z), new Vec3(x, y, z), size * (0.2f + 0.3f * done), p.main, out * done * 0.6f, -time * 0.1f, 0.1f, 0.3f);
                b.flat(Sprite.GLOW, x, y, z, size * 1.2f, 0, p.main, out * 0.4f, 0, 0, 0);
            }
        }
    }

    /** Dấu hiệu dưới chân trước khi phun lên, mỗi hệ một kiểu. */
    private static void stir(Brush b, Element e, double x, double y, double z, float size, float time, float done, float k) {
        switch (e) {
            case FIRE -> b.flat(Sprite.CRACK, x, y + 0.02, z, size * 0.95f, 1.1f, 0xFF6A1C, k, 1 - done, 0, 0.6f);
            case ICE -> {
                for (int i = 0; i < 6; i++) { // mầm băng nhú lên
                    float a = i * 1.047f, h = 0.12f + 0.3f * done;
                    b.along(Sprite.SHARD0, x + Mth.cos(a) * size * 0.55, y + h * 0.6, z + Mth.sin(a) * size * 0.55, Mth.cos(a) * 0.3, 1, Mth.sin(a) * 0.3, h * 0.45f, h, 0xC4ECFF, k, 0, 0.45f, 0.4f);
                }
            }
            case WIND -> b.flat(Sprite.CURL, x, y + 0.1 + 0.5 * done, z, size * (1.1f - 0.4f * done), time * 0.5f, 0xC8FFE4, k, 0, 0.05f, 0.4f);
            case WATER -> {
                for (int i = 0; i < 3; i++) {
                    float t = (time * 0.09f + i / 3f) % 1;
                    b.flat(Sprite.RING, x, y + 0.04, z, size * (1 - t), 0, 0xA8DCFF, k * t, 0, 0.1f, 0.3f);
                }
                b.flat(Sprite.SOFT, x, y + 0.02, z, size * 0.9f, 0, 0x2A78E0, k * 0.5f, 0, 0.6f, 0);
            }
            case EARTH -> b.flat(Sprite.CRACK, x, y + 0.02, z, size, 0.3f, 0xFFB458, k, 1.05f * (1 - done), 0, 0.2f);
            case LIGHT -> b.face(Sprite.RAYS, x, y + 0.2, z, size * done, size * done, time * 0.03f, 0xFFD870, k * 0.8f, 0, 0, 0.5f);
            case THUNDER -> arcs(b, x, y - 0.6, z, size, time, k, 5);
            case WOOD -> b.flat(Sprite.SUN, x, y + 0.02, z, size * 0.7f * done, -time * 0.05f, 0xA8E868, k * 0.7f, 0, 0.1f, 0.3f);
        }
    }

    private static void spiral(Brush b, int strip, double x, double y, double z, float r0, float r1, float h, float turn, float twist, float width, int from, int to, float alpha, float scroll, float solid, float heat) {
        int n = 22;
        for (int i = 0; i < n; i++) {
            float t = i / (n - 1f), a = turn + t * twist, r = Mth.lerp(t * t * 0.4f + t * 0.6f, r0, r1);
            S[i * 3] = x + Mth.cos(a) * r;
            S[i * 3 + 1] = y + h * t;
            S[i * 3 + 2] = z + Mth.sin(a) * r;
        }
        b.ribbon(strip, S, n, t -> width * (0.5f + 0.8f * t), from, to, t -> alpha * Math.min(1, t * 6) * Math.min(1, (1 - t) * 2.5f), scroll, 0.14f, 0, solid, heat);
    }

    /** Ba dải lá lớn lượn nối đuôi nhau quanh vùng, mỗi dải một độ cao và một chiều nghiêng. */
    private static void leaves(Brush b, double x, double y, double z, float size, float time, float k) {
        int[] hues = {0x9CDC54, 0x5DB544, 0xC8E86A, 0x3F9A48, 0xF0C850};
        for (int band = 0; band < 3; band++) {
            int n = 24;
            float r = size * (0.5f + 0.24f * band), h = 0.55f + band * 0.75f, tilt = 0.3f * (band % 2 * 2 - 1);
            for (int i = 0; i < n; i++) {
                float head = i / (float) n, a = time * (0.2f - 0.03f * band) - head * 5.2f + band * 2.1f, flap = Mth.sin(time * 0.5f + i * 1.7f);
                float c = Mth.cos(a), s = Mth.sin(a), q = r + 0.26f * Mth.sin(i * 2.9f), px = c * q, pz = s * q, py = h + tilt * s + 0.32f * Mth.sin(i * 1.3f) * (0.3f + head);
                float big = (0.52f - 0.24f * head) * (0.8f + 0.25f * (i % 3)), nx = -s, nz = c;
                // mặt lá xoay theo đường bay, lật qua lật lại
                b.plane(i % 3 == 0 ? Sprite.LEAF1 : i % 3 == 1 ? Sprite.LEAF0 : Sprite.LEAF2, x + px, y + py, z + pz, c * big * 0.8f * flap, big * 0.8f * (1 - Math.abs(flap) * 0.6f), s * big * 0.8f * flap, nx * big, 0.18 * big, nz * big,
                        hues[(i + band) % 5], k * Math.min(1, (1 - head) * 4), 0, 0.96f, 0);
            }
            b.hoop(Brush.GUST, x, y + h, z, r, tilt * 0, 0, 0, tilt, r, 0.22f, 0xD8F4B0, k * 0.35f, time * 0.04f, 0.12f, time * (0.2f - 0.03f * band) - 5.2f + band * 2.1f, 5.2f, 0, 0.1f);
        }
    }

    private static void tornado(Brush b, PropEntity.Rune r, double x, double y, double z, float size, float time, float k) {
        if (r.one() == Element.WOOD) {
            leaves(b, x, y, z, size, time, k);
            return;
        }
        Element two = r.two() == null ? r.one() : r.two();
        float h = 2.6f + size * 0.75f, rise = Mth.clamp(time / 12, 0, 1);
        for (int i = 0; i < 6; i++) {
            Element e = i % 2 == 0 ? r.one() : two;
            Palette p = Palette.of(e);
            int strip = e == Element.WOOD ? Brush.GUST : Shows.strip(e);
            spiral(b, strip, x, y, z, size * 0.16f, size * (0.75f + 0.1f * (i % 3)), h * rise, time * 0.34f + i * 1.05f, 5.4f, e == Element.FIRE ? 0.62f : 0.5f, e == Element.FIRE ? 0xFF9A30 : p.hot, e == Element.FIRE ? 0xE0480E : p.main, k * (e == Element.FIRE ? 0.7f : 0.85f), -time * 0.05f, e == Element.FIRE ? 0.3f : 0.04f, e == Element.FIRE ? 0.08f : 0.5f);
        }
        for (int i = 0; i < 4; i++) { // các vành xoáy nằm ngang, càng cao càng rộng
            float t = (i + 0.5f) / 4, q = size * (0.3f + 0.75f * t);
            b.flat(Sprite.CURL, x, y + h * t * rise, z, q, time * (0.4f - 0.05f * i), Palette.of(i % 2 == 0 ? r.one() : two).main, k * 0.5f, 0, 0.03f, 0.3f);
        }
    }

    private static void field(Brush b, PropEntity.Rune r, double x, double y, double z, float size, float time, float k, Palette p, Palette q) {
        switch (r.one()) {
            case WATER, EARTH -> { // dòng chảy xoáy vào giữa
                boolean wet = r.one() == Element.WATER;
                for (int i = 0; i < 5; i++) {
                    float turn = -time * (wet ? 0.13f : 0.05f) + i * 1.257f;
                    for (int j = 0; j < 20; j++) {
                        float t = j / 19f, a = turn + t * 3.6f, d = size * (1 - t * 0.94f);
                        S[j * 3] = x + Mth.cos(a) * d;
                        S[j * 3 + 1] = y + 0.1 + (wet ? 0.3f * (1 - t) : 0.05f);
                        S[j * 3 + 2] = z + Mth.sin(a) * d;
                    }
                    flatRibbon(b, wet ? Brush.WATER : Brush.SOFT, 20, size * 0.16f, wet ? 0x8CCBFF : p.hot, p.main, k * (wet ? 0.85f : 0.5f), time * 0.05f, wet ? 0.6f : 0.25f, x, z);
                }
                b.flat(Sprite.CURL, x, y + 0.08, z, size * 0.7f, -time * 0.12f, p.hot, k * 0.6f, 0, 0.1f, 0.4f);
                if (r.two() == Element.THUNDER) {
                    arcs(b, x, y, z, size, time, k, 4);
                }
            }
            case THUNDER -> arcs(b, x, y, z, size, time, k, 6);
            case ICE -> {
                for (int i = 0; i < 6; i++) {
                    float d = size * (0.45f + 0.1f * i), a = time * (0.10f + 0.012f * i) + i * 1.7f;
                    b.hoop(Brush.GUST, x, y + 0.5 + i * 0.42, z, d, 0.1, 0, 0, 0.1, d, 0.3f + size * 0.03f, i % 2 == 0 ? 0xFFFFFF : q.main, k * 0.75f, time * 0.03f, 0.1f, a, 4.2f, 0, 0.4f);
                }
            }
            case WIND -> tornado(b, r, x, y, z, size, time, k);
            case LIGHT -> {
                for (int i = 0; i < 9; i++) {
                    float a = i * 2.4f + time * 0.01f, d = size * 0.3f * Mth.sqrt(i), pulse = 0.5f + 0.5f * Mth.sin(time * 0.12f + i * 2);
                    b.beam(Brush.SHINE, new Vec3(x + Mth.cos(a) * d, y + 2.6, z + Mth.sin(a) * d), new Vec3(x + Mth.cos(a) * d, y, z + Mth.sin(a) * d), 0.22f, p.main, k * 0.7f * pulse, -time * 0.06f, 0.1f, 0.5f);
                }
            }
            default -> { }
        }
    }

    /** Dải nằm sát đất: bề rộng tính ngang theo mặt đất chứ không quay theo người nhìn. */
    private static void flatRibbon(Brush b, int strip, int n, float width, int from, int to, float alpha, float scroll, float solid, double x, double z) {
        b.ribbon(strip, S, n, t -> width * (1.1f - t * 0.8f), from, to, t -> alpha * Math.min(1, t * 5) * Math.min(1, (1 - t) * 4), scroll, 0.2f, 0, solid, strip == Brush.WATER ? 0.1f : 0.45f);
    }

    private static void arcs(Brush b, double x, double y, double z, float size, float time, float k, int n) {
        int beat = (int) (time / 2);
        Vec3 c = new Vec3(x, y + 0.8, z);
        for (int i = 0; i < n; i++) {
            if ((beat * 5 + i * 3) % 7 < 3) {
                continue;
            }
            float a = i * Mth.TWO_PI / n + beat * 0.7f, d = size * (0.6f + 0.08f * ((beat + i * 3) % 5));
            b.lightning(c, new Vec3(x + Mth.cos(a) * d, y + 0.1, z + Mth.sin(a) * d), 0.04f, 0.13f, beat * 131L + i * 17L, Palette.THUNDER.main, k, 1);
        }
    }

    private static void armor(Brush b, PropEntity.Rune r, double x, double y, double z, float time, float k) {
        b.ground(x, y + 0.06, z, 0.95f, r.one(), r.two(), k * 0.8f, Mth.clamp(time / 8, 0, 1), time);
        boolean near = b.distance(x, y + 1.6, z) < 1; // mình tự nhìn từ trong ra thì làm nhạt đi
        if (near) { // mình tự nhìn từ trong ra: chỉ một vành thấp ngang hông cho khỏi che mắt
            b.hoop(Shows.strip(r.one()) == Brush.BARK ? Brush.SHINE : Shows.strip(r.one()), x, y + 0.55, z, 0.9, 0, 0, 0, 0, 0.9, 0.1f, Palette.of(r.one()).main, k * 0.6f, time * 0.04f, 0.3f, time * 0.15f, 5, 0, 0.3f);
            return;
        }
        float a = k;
        for (int half = 0; half < (r.two() == null ? 1 : 2); half++) {
            Element e = half == 0 ? r.one() : r.two();
            Palette p = Palette.of(e);
            float s = (half == 0 ? 1 : -1) * time;
            switch (e) {
                case FIRE -> {
                    for (int i = 0; i < 2; i++) {
                        b.hoop(Brush.FLAME, x, y + 0.7 + i * 0.6, z, 0.85, 0.22 * (i * 2 - 1), 0, 0, 0.18, 0.85, 0.24f, 0xFFB050, a * 0.9f, time * 0.03f, 0.3f, s * 0.14f + i * 2, 5, 0, 0.5f);
                    }
                }
                case ICE -> {
                    for (int i = 0; i < 6; i++) { // sáu phiến băng lục giác quay quanh
                        float t = s * 0.05f + i * Mth.TWO_PI / 6, c = Mth.cos(t), n = Mth.sin(t), h = 0.34f;
                        b.plane(Sprite.HEX, x + c * 0.95, y + 1 + 0.3 * (i % 2 * 2 - 1), z + n * 0.95, -n * h, 0, c * h, 0, h, 0, 0xA8E0FF, a * 0.9f, 0, 0.15f, 0.4f);
                    }
                }
                case WIND -> {
                    for (int i = 0; i < 3; i++) {
                        b.hoop(Brush.GUST, x, y + 0.45 + i * 0.5, z, 0.9, 0.16, 0, 0, -0.16, 0.9, 0.2f, 0xD4FFE8, a * 0.95f, time * 0.05f, 0.2f, s * 0.3f + i * 2.1f, 4.6f, 0, 0.4f);
                    }
                }
                case WATER -> {
                    b.face(Sprite.BUBBLE, x, y + 1, z, 1.18f, 1.25f, 0, 0x7CC4FF, a * 0.55f, 0, 0.08f, 0.3f);
                    for (int i = 0; i < 2; i++) {
                        b.hoop(Brush.WATER, x, y + 0.9, z, 0.95, 0.45 * (i * 2 - 1), 0, 0, 0.1, 0.95, 0.16f, 0x9AD6FF, a * 0.9f, time * 0.03f, 0.3f, s * 0.1f + i * 3, 5.4f, 0, 0.5f);
                    }
                }
                case EARTH -> {
                    for (int i = 0; i < 8; i++) { // đá mảnh bám quanh thân
                        float t = s * 0.035f + i * Mth.TWO_PI / 8, c = Mth.cos(t), n = Mth.sin(t), h = 0.2f + 0.05f * (i % 3);
                        b.plane(i % 2 == 0 ? Sprite.CHIP0 : Sprite.CHIP1, x + c * 0.88, y + 0.5 + 0.42 * (i % 3), z + n * 0.88, -n * h, 0, c * h, 0, h, 0, i % 2 == 0 ? 0xB79C78 : 0x94806A, a, 0, 1, 0);
                    }
                    b.hoop(Brush.SOFT, x, y + 0.95, z, 0.9, 0, 0, 0, 0, 0.9, 0.16f, 0xFFB45A, a * 0.5f, 0, 0.2f, 0, 6.3f, 0, 0);
                }
                case WOOD -> {
                    spiral(b, Brush.BARK, x, y, z, 0.8f, 0.72f, 1.75f, s * 0.03f, 9, 0.05f, 0x6FA83C, 0xA8E060, a, 0, 1, 0);
                    spiral(b, Brush.BARK, x, y, z, 0.8f, 0.72f, 1.75f, s * 0.03f + 3.14f, 9, 0.05f, 0x8A7040, 0x8FD650, a, 0, 1, 0);
                    for (int i = 0; i < 9; i++) {
                        float t = s * 0.03f + i, c = Mth.cos(t) * 0.84f, n = Mth.sin(t) * 0.84f;
                        b.face(Sprite.LEAF0, x + c, y + 0.2 + i * 0.18, z + n, 0.11f, 0.11f, i * 1.3f, 0x8FD650, a, 0, 0.95f, 0);
                    }
                }
                case THUNDER -> {
                    int beat = (int) (time / 2);
                    for (int i = 0; i < 3; i++) {
                        float t = beat * 1.9f + i * 2.1f, u = t + 1.3f;
                        b.lightning(new Vec3(x + Mth.cos(t) * 0.75, y + 0.2 + (beat * 3 + i) % 4 * 0.4, z + Mth.sin(t) * 0.75), new Vec3(x + Mth.cos(u) * 0.75, y + 0.4 + (beat + i * 2) % 4 * 0.4, z + Mth.sin(u) * 0.75), 0.022f, 0.16f, beat * 53L + i, p.main, a, 0);
                    }
                }
                case LIGHT -> {
                    b.flat(Sprite.SUN, x, y + 2.25, z, 0.5f, s * 0.03f, 0xFFF0B8, a, 0, 0.1f, 0.8f);
                    for (int i = 0; i < 8; i++) {
                        float t = s * 0.02f + i * Mth.TWO_PI / 8;
                        b.along(Sprite.NEEDLE, x + Mth.cos(t) * 0.9, y + 0.8, z + Mth.sin(t) * 0.9, 0, 1, 0, 0.16f, 0.75f, p.main, a * (0.5f + 0.4f * Mth.sin(time * 0.15f + i)), 0, 0, 0.8f);
                    }
                }
            }
        }
    }

    private static void wall(Brush b, PropEntity.Rune r, float yaw, double x, double y, double z, float half, float time, float k) {
        float c = Mth.cos(yaw), s = Mth.sin(yaw), tall = r.tall(), up = Mth.clamp(time / 7, 0, 1);
        Palette p = Palette.of(r.one());
        // dải phép mảnh dưới chân tường
        b.beam(Brush.BEAM, new Vec3(x - c * half, y + 0.07, z - s * half), new Vec3(x + c * half, y + 0.07, z + s * half), 0.07f, p.main, k, 0, 0.1f, 0.8f);
        b.beam(Brush.SOFT, new Vec3(x - c * half, y + 0.1, z - s * half), new Vec3(x + c * half, y + 0.1, z + s * half), 0.5f, p.main, k * 0.4f, 0, 0.1f, 0);
        if (!r.bare()) {
            return;
        }
        int n = Math.max(4, Math.round(half * 2.2f));
        switch (r.one()) {
            case FIRE -> {
                for (int row = 0; row < 2; row++) { // dải lửa dựng đứng, lớp sau thấp và sẫm hơn
                    for (int i = 0; i <= n; i++) {
                        float q = (i / (float) n * 2 - 1) * half, h = tall * up * (0.75f + 0.28f * Mth.sin(time * 0.23f + i * 1.9f + row * 2)) * (row == 0 ? 1 : 0.7f);
                        b.beam(Brush.FLAME, new Vec3(x + c * q, y - 0.05, z + s * q), new Vec3(x + c * (q + 0.2 * Mth.sin(time * 0.17f + i)), y + h, z + s * q), 0.5f, row == 0 ? 0xFFA038 : 0xE8400E, k * 0.85f, -time * 0.07f + i * 0.37f, 0.16f, row == 0 ? 0.65f : 0.2f);
                    }
                }
            }
            case WATER -> {
                for (int i = 0; i <= n; i++) { // màn nước đổ xuống, chân màn sủi bọt
                    float q = (i / (float) n * 2 - 1) * half, h = tall * up * (0.94f + 0.06f * Mth.sin(time * 0.2f + i * 1.7f));
                    b.solid = 0.55f;
                    b.beam(Brush.WATER, new Vec3(x + c * q, y + h, z + s * q), new Vec3(x + c * q, y, z + s * q), 0.44f, i % 2 == 0 ? 0x4C9CF0 : 0x3C86E4, k * 0.72f, -time * 0.06f + i * 0.41f, 0.13f, 0.1f);
                    b.solid = 0;
                    b.face(Sprite.SMOKE0, x + c * q, y + h, z + s * q, 0.4f, 0.16f, i - time * 0.03f, 0xE8F8FF, k * 0.6f, 0, 0.45f, 0);
                    b.face(Sprite.SMOKE1, x + c * q, y + 0.16, z + s * q, 0.42f, 0.24f, i + time * 0.02f, 0xE4F6FF, k * 0.55f, 0, 0.4f, 0);
                }
            }
            case THUNDER -> {
                int beat = (int) (time / 2);
                for (int i = 0; i < 4; i++) {
                    float h = tall * (0.2f + 0.23f * i);
                    b.lightning(new Vec3(x - c * half, y + h, z - s * half), new Vec3(x + c * half, y + h + 0.1 * ((beat + i) % 3 - 1), z + s * half), 0.045f, 0.035f, beat * 71L + i * 7L, p.main, k * ((beat + i) % 4 == 0 ? 0.35f : 1), 1);
                }
            }
            case LIGHT -> {
                Vec3 a = new Vec3(x - c * half, y + tall * 0.5, z - s * half), e = new Vec3(x + c * half, y + tall * 0.5, z + s * half);
                float w = half, h = tall * 0.5f * up;
                b.plane(Sprite.HEX, x, y + tall * 0.52, z, c * w, 0, s * w, 0, h * 1.15, 0, p.main, k * 0.5f, 0, 0.12f, 0.3f);
                for (int i = 0; i < 5; i++) {
                    float q = (i / 4f * 2 - 1) * half * 0.8f, g = 0.5f + 0.5f * Mth.sin(time * 0.1f + i * 1.3f);
                    b.plane(Sprite.HEX, x + c * q, y + tall * (0.35 + 0.3 * (i % 2)), z + s * q, c * 0.62, 0, s * 0.62, 0, 0.62, 0, p.hot, k * (0.45f + 0.45f * g), 0, 0.1f, 0.5f);
                }
            }
            default -> { // gió
                for (int i = 0; i < 6; i++) {
                    float h = tall * (i + 0.5f) / 6 * up, sway = 0.2f * Mth.sin(time * 0.1f + i);
                    b.beam(Brush.GUST, new Vec3(x - c * half, y + h + sway, z - s * half), new Vec3(x + c * half, y + h - sway, z + s * half), 0.45f, i % 2 == 0 ? 0xE8FFF2 : 0x96F0C0, k * 0.9f, (i % 2 == 0 ? 1 : -1) * time * 0.06f, 0.11f, 0.35f);
                }
            }
        }
    }

    private static void bind(Brush b, PropEntity.Rune r, double x, double y, double z, float size, float time, float k) {
        Element e = r.one();
        Palette p = Palette.of(e);
        float tall = r.tall(), in = 1 + 1.4f * (1 - Mth.clamp(time / 6, 0, 1));
        b.ground(x, y + 0.06, z, size * 1.25f, e, r.two(), k * 0.85f, Mth.clamp(time / 7, 0, 1), time * 1.5f);
        switch (e) {
            case THUNDER -> {
                int beat = (int) (time / 2);
                for (int i = 0; i < 4; i++) {
                    float a = i * 1.57f + beat * 0.9f, c = a + 1.9f;
                    b.lightning(new Vec3(x + Mth.cos(a) * size, y + 0.1, z + Mth.sin(a) * size), new Vec3(x + Mth.cos(c) * size * 0.8, y + tall, z + Mth.sin(c) * size * 0.8), 0.03f, 0.13f, beat * 41L + i, p.main, k, 1);
                }
            }
            case LIGHT -> { // ba vòng xích sáng nghiêng chéo nhau
                for (int i = 0; i < 3; i++) {
                    float d = size * 1.1f * in, a = time * 0.04f + i * 2.09f, tilt = 0.55f;
                    b.hoop(Brush.WEAVE, x, y + tall * 0.5, z, Mth.cos(a) * d, tilt * d, Mth.sin(a) * d, -Mth.sin(a) * d, 0, Mth.cos(a) * d, 0.13f, 0xFFE9A0, k, time * 0.02f, 0.4f, 0, 6.3f, 0, 0.9f);
                }
            }
            case WOOD, EARTH, ICE -> {
                if (e == Element.WOOD) {
                    for (int i = 0; i < 4; i++) {
                        spiral(b, Brush.BARK, x, y - 0.1, z, size * 1.3f * in, size * 0.75f, tall * 0.85f * Mth.clamp(time / 8, 0, 1), i * 1.57f, 4.2f, 0.10f, 0x7A6038, 0x8FC250, k, 0, 1, 0);
                    }
                }
            }
            default -> {
                int strip = Shows.strip(e);
                for (int i = 0; i < 3; i++) {
                    float d = size * in * (1.05f - 0.06f * i), sway = 0.16f * (i % 2 * 2 - 1);
                    b.hoop(strip, x, y + tall * (0.22 + 0.28 * i), z, d, sway, 0, 0, -sway, d, e == Element.WIND ? 0.3f : 0.2f, e == Element.WIND ? 0xD8FFEA : p.main, k * 0.95f, time * 0.05f, 0.25f, (i % 2 == 0 ? 1 : -1) * time * 0.28f + i * 2, 5.3f, 0, 0.5f);
                }
            }
        }
    }
}
