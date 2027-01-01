package io.github.ducklearnit.vaeloria.client.fx;

import static io.github.ducklearnit.vaeloria.client.fx.Effects.RANDOM;
import static io.github.ducklearnit.vaeloria.client.fx.Effects.add;
import static io.github.ducklearnit.vaeloria.client.fx.Effects.some;

import io.github.ducklearnit.vaeloria.client.fx.Mote.Law;
import io.github.ducklearnit.vaeloria.core.Element;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Cách nổ của từng hệ. Lửa cuộn lên, băng bắn mảnh rồi khựng, gió xoáy, nước tóe cung, đất văng nặng, lá rụng, sét giật, ánh sáng tỏa thẳng. */
final class Bursts {
    private static final Sprite[] FLAMES = {Sprite.FLAME0, Sprite.FLAME1, Sprite.FLAME2, Sprite.FLAME3};
    private static final Sprite[] SMOKES = {Sprite.SMOKE0, Sprite.SMOKE1, Sprite.SMOKE2};
    private static final Sprite[] SHARDS = {Sprite.SHARD0, Sprite.SHARD1, Sprite.SHARD2};
    private static final Sprite[] CHIPS = {Sprite.CHIP0, Sprite.CHIP1, Sprite.CHIP2};
    private static final Sprite[] LEAVES = {Sprite.LEAF0, Sprite.LEAF1, Sprite.LEAF2};
    private static final Sprite[] ARCS = {Sprite.ARC0, Sprite.ARC1, Sprite.ARC2};
    private static final int[] GREENS = {0x8FD650, 0x5DB544, 0xB8E066, 0x3F9A48};
    private static final int[] STONES = {0xB59B7C, 0x94806A, 0xC8AE86, 0x7C6A58};

    private Bursts() {}

    static float rnd() {
        return RANDOM.nextFloat();
    }

    static float mid(float spread) {
        return (RANDOM.nextFloat() * 2 - 1) * spread;
    }

    private static Sprite pick(Sprite[] from) {
        return from[RANDOM.nextInt(from.length)];
    }

    // ---- từng mảnh riêng của mỗi hệ, dùng lại ở mọi nơi

    static void flame(double x, double y, double z, double vx, double vy, double vz, float size, int life) {
        add(new Mote(pick(FLAMES), Law.RISE, x, y, z, vx, vy, vz, life, size, 0xFFA83C, 0xB81E08).look(0.72f, 0.42f, 0.3f).shape(1.25f, 1.25f, false).turn(mid(0.5f), mid(0.06f)));
    }

    static void ember(double x, double y, double z, double vx, double vy, double vz, int life) {
        add(new Mote(Sprite.EMBER, Law.RISE, x, y, z, vx, vy, vz, life, 0.07f + rnd() * 0.06f, 0xFFD080, 0xFF4A10).look(1, 0, 0.9f).shape(0.4f, 1, false));
    }

    static void smoke(double x, double y, double z, double vx, double vy, double vz, float size, int life, int color, float alpha) {
        add(new Mote(pick(SMOKES), Law.DRIFT, x, y, z, vx, vy, vz, life, size, color, color).look(alpha, 0.85f, 0).shape(2, 1, false).turn(rnd() * 6, mid(0.04f)));
    }

    static void shard(double x, double y, double z, double vx, double vy, double vz, float size, int life) {
        add(new Mote(pick(SHARDS), Law.HANG, x, y, z, vx, vy, vz, life, size * 0.5f, 0xE8FAFF, 0x6AB4FF).look(0.95f, 0.35f, 0.5f).shape(0.75f, 2, true));
    }

    static void flake(double x, double y, double z, double vx, double vy, double vz, float size, int life) {
        add(new Mote(RANDOM.nextBoolean() ? Sprite.FLAKE0 : Sprite.FLAKE1, Law.FLUTTER, x, y, z, vx, vy, vz, life, size, 0xFFFFFF, 0x9CD8FF).look(0.9f, 0.1f, 0.6f).turn(rnd() * 6, mid(0.1f)));
    }

    static void mist(double x, double y, double z, double vx, double vy, double vz, float size, int life, int color, float alpha) {
        add(new Mote(Sprite.MIST, Law.DRIFT, x, y, z, vx, vy, vz, life, size, color, color).look(alpha, 0.3f, 0).shape(1.7f, 0.8f, false));
    }

    static void gust(double x, double y, double z, double vx, double vy, double vz, float size, int life) {
        add(new Mote(RANDOM.nextBoolean() ? Sprite.CRESCENT0 : Sprite.CRESCENT1, Law.HANG, x, y, z, vx, vy, vz, life, size, 0xF2FFF6, 0x6AE0B4).look(0.8f, 0.05f, 0.35f).shape(1.7f, 1, false).turn(rnd() * 6, 0.35f + rnd() * 0.3f));
    }

    static void drop(double x, double y, double z, double vx, double vy, double vz, float size, int life, double floor) {
        add(new Mote(Sprite.DROP, Law.HEAVY, x, y, z, vx, vy, vz, life, size, 0xD8F4FF, 0x3C90F0).look(0.9f, 0.4f, 0.35f).shape(0.7f, 1.3f, true).floor(floor));
    }

    static void chip(double x, double y, double z, double vx, double vy, double vz, float size, int life, double floor) {
        int color = STONES[RANDOM.nextInt(STONES.length)];
        add(new Mote(pick(CHIPS), Law.HEAVY, x, y, z, vx, vy, vz, life, size, color, color).look(1, 1, 0).turn(rnd() * 6, mid(0.5f)).floor(floor + size * 0.4));
    }

    static void leaf(double x, double y, double z, double vx, double vy, double vz, float size, int life) {
        int color = rnd() < 0.14f ? 0xF2C84A : GREENS[RANDOM.nextInt(GREENS.length)];
        add(new Mote(pick(LEAVES), Law.FLUTTER, x, y, z, vx, vy, vz, life, size, color, color).look(1, 0.95f, 0).turn(rnd() * 6, mid(0.3f)));
    }

    static void pollen(double x, double y, double z, double vx, double vy, double vz, int life) {
        add(new Mote(Sprite.POLLEN, Law.DRIFT, x, y, z, vx, vy, vz, life, 0.05f + rnd() * 0.06f, 0xFFF4A0, 0xA8E060).look(0.9f, 0, 0.5f));
    }

    static void spark(double x, double y, double z, double vx, double vy, double vz, int life) {
        add(new Mote(Sprite.NEEDLE, Law.HEAVY, x, y, z, vx, vy, vz, life, 0.1f, 0xFFFFFF, 0x9A70FF).look(1, 0, 1).shape(0.6f, 2.2f, true));
    }

    static void arc(double x, double y, double z, float size, int life) {
        add(new Mote(pick(ARCS), Law.JITTER, x, y, z, 0, 0, 0, life, size, 0xE4D4FF, 0x7A50FF).look(1, 0, 1).turn(rnd() * 6, 0));
    }

    static void glint(double x, double y, double z, double vx, double vy, double vz, float size, int life) {
        add(new Mote(Sprite.GLINT, Law.DRIFT, x, y, z, vx, vy, vz, life, size, 0xFFFBE8, 0xFFC860).look(1, 0, 0.9f).shape(0.3f, 1, false).turn(0, 0.03f));
    }

    static void feather(double x, double y, double z, double vx, double vy, double vz, int life) {
        add(new Mote(Sprite.FEATHER, Law.FLUTTER, x, y, z, vx, vy, vz, life, 0.17f + rnd() * 0.1f, 0xFFFFFF, 0xFFE29A).look(0.85f, 0.25f, 0.4f).turn(rnd() * 6, mid(0.1f)));
    }

    /** Một mảnh tiêu biểu của hệ bay theo hướng đã cho; {@code size} khoảng 0.15 tới 0.5. */
    static void bit(Element e, double x, double y, double z, double vx, double vy, double vz, float size) {
        switch (e) {
            case FIRE -> {
                if (rnd() < 0.6f) {
                    flame(x, y, z, vx, vy, vz, size, 9 + RANDOM.nextInt(7));
                } else {
                    ember(x, y, z, vx * 1.3, vy + 0.03, vz * 1.3, 16 + RANDOM.nextInt(14));
                }
            }
            case ICE -> {
                if (rnd() < 0.45f) {
                    flake(x, y, z, vx, vy, vz, size * 0.45f, 24 + RANDOM.nextInt(16));
                } else {
                    shard(x, y, z, vx, vy, vz, size * 0.6f, 12 + RANDOM.nextInt(8));
                }
            }
            case WIND -> gust(x, y, z, vx, vy, vz, size * 1.1f, 8 + RANDOM.nextInt(6));
            case WATER -> drop(x, y, z, vx, vy + 0.06, vz, size * 0.42f, 14 + RANDOM.nextInt(8), y - 2.5);
            case EARTH -> {
                if (rnd() < 0.55f) {
                    chip(x, y, z, vx, vy + 0.08, vz, size * 0.42f, 18 + RANDOM.nextInt(12), y - 1.5);
                } else {
                    smoke(x, y, z, vx * 0.4, 0.01, vz * 0.4, size, 16, 0xA8875E, 0.4f);
                }
            }
            case WOOD -> {
                if (rnd() < 0.6f) {
                    leaf(x, y, z, vx, vy, vz, size * 0.5f, 22 + RANDOM.nextInt(18));
                } else {
                    pollen(x, y, z, vx, vy, vz, 20 + RANDOM.nextInt(16));
                }
            }
            case THUNDER -> {
                if (rnd() < 0.5f) {
                    arc(x, y, z, size * 1.2f, 4 + RANDOM.nextInt(4));
                } else {
                    spark(x, y, z, vx * 1.6, vy * 1.6, vz * 1.6, 7 + RANDOM.nextInt(5));
                }
            }
            case LIGHT -> glint(x, y, z, vx * 0.5, vy * 0.5 + 0.02, vz * 0.5, size * 0.9f, 14 + RANDOM.nextInt(12));
        }
    }

    // ---- vết sáng chung

    /** Chớp ở tâm, quầng sáng trên đất và vòng xung lực. */
    private static void core(Element e, Vec3 at, float r, float power) {
        Palette p = Palette.of(e);
        add(new Live(12) {
            @Override
            void draw(Brush b, float time, float t) {
                float out = 1 - (1 - t) * (1 - t) * (1 - t), off = (1 - t) * (1 - t);
                b.flat(Sprite.GLOW, at.x, at.y + 0.06, at.z, r * 1.9f, 0, p.main, off * 0.8f * power, 0, 0, 0);
                if (time < 6) {
                    float q = 1 - time / 6;
                    b.face(Sprite.FLARE, at.x, at.y + 0.5, at.z, r * (0.9f + 0.9f * out), r * (0.9f + 0.9f * out), 0.3f, p.hot, q * power, 0, 0, 1);
                    b.glow(at.x, at.y + 0.5, at.z, r * 1.6f, p.main, q * 0.7f * power);
                }
            }
        });
    }

    private static void shock(Vec3 at, float r, int life, Sprite sprite, int from, int to, float alpha, float turn) {
        add(new Live(life) {
            @Override
            void draw(Brush b, float time, float t) {
                float out = 1 - (1 - t) * (1 - t) * (1 - t);
                b.flat(sprite, at.x, at.y + 0.09, at.z, r * (0.15f + 1.05f * out), turn * time, Brush.mix(from, to, t), alpha * (1 - t) * (1 - t * 0.3f), t * (sprite == Sprite.SHOCK ? 0.55f : 0.9f), 0.1f, 0.35f);
            }
        });
    }

    /** Dấu để lại trên đất: vết cháy, vết nứt. */
    private static void mark(Vec3 at, float r, int life, int dark, int glowing) {
        float turn = rnd() * 6;
        add(new Live(life) {
            @Override
            void draw(Brush b, float time, float t) {
                float out = Math.min(1, time / 3), off = t > 0.6f ? (1 - t) / 0.4f : 1;
                if (dark != 0) {
                    b.flat(Sprite.SCORCH, at.x, at.y + 0.03, at.z, r * 1.15f * (0.7f + 0.3f * out), turn, dark, 0.72f * off, 0, 1, 0);
                }
                if (glowing != 0) {
                    b.flat(Sprite.CRACK, at.x, at.y + 0.05, at.z, r * (0.5f + 0.5f * out), turn, glowing, off * (1 - t * 0.8f), 0.9f * (1 - out), 0, 0.6f * (1 - t));
                }
            }
        });
    }

    // ---- nổ

    static void burst(Element e, Vec3 at, float r, float k) {
        double low = Shows.ground(at.x, at.y, at.z);
        if (at.y - low < 2.4) { // trúng ngang người thì vẫn lan trên mặt đất
            at = new Vec3(at.x, low, at.z);
        }
        float n = k * Mth.clamp(r / 2.2f, 0.45f, 1.9f);
        boolean big = r >= 2.4f && k > 0.9f;
        Vec3 from = at;
        core(e, from, r, k);
        if (big) {
            Effects.shake(at, 0.35f + r * 0.16f + (e == Element.EARTH ? 0.35f : 0));
            Effects.flash(at, Palette.of(e).hot, e == Element.THUNDER || e == Element.LIGHT ? 0.55f : 0.32f);
        }
        switch (e) {
            case FIRE -> fire(at, r, n);
            case ICE -> ice(at, r, n);
            case WIND -> wind(at, r, n);
            case WATER -> water(at, r, n);
            case EARTH -> earth(at, r, n);
            case WOOD -> wood(at, r, n);
            case THUNDER -> thunder(at, r, n);
            case LIGHT -> light(at, r, n);
        }
    }

    private static void fire(Vec3 at, float r, float n) {
        shock(at, r * 1.15f, 11, Sprite.SHOCK, Palette.FIRE.hot, Palette.FIRE.deep, 1, 0.02f);
        mark(at, r * 0.9f, 60, 0x140A06, 0xFF6A1C);
        for (int i = some(20 * n); i > 0; i--) { // quầng lửa cuộn lên
            float a = rnd() * Mth.TWO_PI, q = Mth.sqrt(rnd()) * r * 0.55f, out = 0.05f + rnd() * 0.11f * r * 0.5f;
            flame(at.x + Mth.cos(a) * q, at.y + 0.25 + rnd() * 0.5, at.z + Mth.sin(a) * q, Mth.cos(a) * out, 0.05 + rnd() * 0.13, Mth.sin(a) * out, r * (0.22f + rnd() * 0.24f), 9 + RANDOM.nextInt(10));
        }
        for (int i = some(9 * n); i > 0; i--) {
            smoke(at.x + mid(r * 0.4f), at.y + 0.7 + rnd(), at.z + mid(r * 0.4f), mid(0.03f), 0.05 + rnd() * 0.04, mid(0.03f), r * (0.2f + rnd() * 0.14f), 24 + RANDOM.nextInt(14), 0x2A211E, 0.42f);
        }
        for (int i = some(26 * n); i > 0; i--) {
            float a = rnd() * Mth.TWO_PI, v = 0.08f + rnd() * 0.22f;
            ember(at.x, at.y + 0.5, at.z, Mth.cos(a) * v, 0.12 + rnd() * 0.25, Mth.sin(a) * v, 18 + RANDOM.nextInt(20));
        }
    }

    /** Chông băng dựng lên quanh tâm rồi vỡ, mảnh văng ra và treo lại một nhịp. */
    private static void ice(Vec3 at, float r, float n) {
        shock(at, r * 1.1f, 9, Sprite.HEX, 0xD0EEFF, Palette.ICE.main, 0.7f, 0);
        shock(at, r * 1.25f, 14, Sprite.RING, Palette.ICE.hot, Palette.ICE.deep, 0.8f, 0);
        mark(at, r, 46, 0, 0xA8E4FF);
        int spikes = Math.max(5, some(11 * n));
        float[] turn = new float[spikes], tall = new float[spikes];
        for (int i = 0; i < spikes; i++) {
            turn[i] = i * Mth.TWO_PI / spikes + mid(0.25f);
            tall[i] = r * (0.32f + rnd() * 0.3f);
        }
        add(new Live(17) {
            @Override
            void draw(Brush b, float time, float t) {
                float up = 1 - (float) Math.pow(1 - Math.min(1, time / 3.5f), 3), gone = t > 0.55f ? (t - 0.55f) * 2.6f : 0;
                for (int i = 0; i < turn.length; i++) {
                    float c = Mth.cos(turn[i]), s = Mth.sin(turn[i]), h = tall[i] * up, q = r * (i % 2 == 0 ? 0.42f : 0.68f);
                    double dx = c * 0.55, dz = s * 0.55;
                    b.along(i % 3 == 0 ? Sprite.SHARD1 : Sprite.SHARD0, at.x + c * q + dx * h * 0.7, at.y + h * 0.72, at.z + s * q + dz * h * 0.7, dx, 1, dz, h * 0.62f, h, i % 2 == 0 ? 0xDDF6FF : 0x9ADCFF, 0.9f, gone, 0.6f, 0.12f);
                }
            }
        });
        for (int i = some(20 * n); i > 0; i--) {
            float a = rnd() * Mth.TWO_PI, v = 0.22f + rnd() * 0.26f * Math.min(2, r * 0.6f);
            shard(at.x, at.y + 0.5, at.z, Mth.cos(a) * v, 0.06 + rnd() * 0.34, Mth.sin(a) * v, 0.2f + rnd() * 0.22f, 14 + RANDOM.nextInt(9));
        }
        for (int i = some(14 * n); i > 0; i--) {
            flake(at.x + mid(r * 0.8f), at.y + 0.6 + rnd() * 1.4, at.z + mid(r * 0.8f), mid(0.03f), 0.03, mid(0.03f), 0.07f + rnd() * 0.08f, 30 + RANDOM.nextInt(24));
        }
        for (int i = some(8 * n); i > 0; i--) {
            float a = rnd() * Mth.TWO_PI;
            mist(at.x, at.y + 0.25, at.z, Mth.cos(a) * 0.1, 0, Mth.sin(a) * 0.1, r * 0.42f, 20, 0xC8ECFF, 0.3f);
        }
    }

    private static void wind(Vec3 at, float r, float n) {
        for (int k = 0; k < 2; k++) {
            float side = k == 0 ? 1 : -1, lift = 0.15f + k * 0.55f;
            add(new Live(13 + k * 3) {
                @Override
                void draw(Brush b, float time, float t) {
                    float out = 1 - (1 - t) * (1 - t);
                    b.flat(Sprite.CURL, at.x, at.y + lift, at.z, r * (0.35f + 0.95f * out), side * time * 0.42f, k(t), 0.85f * (1 - t), t * 0.6f, 0.05f, 0.4f);
                }

                private int k(float t) {
                    return Brush.mix(0xF4FFF8, 0x5CD8AC, t);
                }
            });
        }
        add(new Live(15) { // dải gió xoáy bung ra
            @Override
            void draw(Brush b, float time, float t) {
                for (int i = 0; i < 3; i++) {
                    float q = r * (0.35f + 0.8f * t), a = time * 0.38f + i * 2.09f;
                    b.hoop(Brush.GUST, at.x, at.y + 0.4 + i * 0.35, at.z, q, 0.12 * i, 0, 0, 0.1, q, 0.32f, 0xC8FFE2, 1 - t, time * 0.05f, 0.14f, a, 3.6f, t * 0.5f, 0.4f);
                }
            }
        });
        for (int i = some(13 * n); i > 0; i--) {
            float a = rnd() * Mth.TWO_PI, v = 0.16f + rnd() * 0.2f;
            gust(at.x + Mth.cos(a) * 0.3, at.y + 0.3 + rnd() * 0.9, at.z + Mth.sin(a) * 0.3, Mth.cos(a + 0.9f) * v, 0.02 + rnd() * 0.08, Mth.sin(a + 0.9f) * v, r * (0.16f + rnd() * 0.14f), 9 + RANDOM.nextInt(7));
        }
        for (int i = some(7 * n); i > 0; i--) {
            float a = rnd() * Mth.TWO_PI;
            smoke(at.x, at.y + 0.2, at.z, Mth.cos(a) * 0.15, 0.02, Mth.sin(a) * 0.15, r * 0.2f, 14, 0xD8EEE2, 0.22f);
        }
    }

    /** Vương miện nước dựng lên rồi đổ xuống thành giọt. */
    private static void water(Vec3 at, float r, float n) {
        shock(at, r * 1.25f, 16, Sprite.RING, 0xE8FAFF, Palette.WATER.main, 0.9f, 0);
        shock(at, r * 0.8f, 20, Sprite.RING, 0xBEE8FF, Palette.WATER.main, 0.7f, 0);
        shock(at, r, 15, Sprite.FOAM, 0xFFFFFF, 0x9AD4FF, 0.9f, 0.02f);
        add(new Live(15) {
            @Override
            void draw(Brush b, float time, float t) {
                float h = r * 0.62f * Mth.sin(Math.min(1, t * 1.15f) * Mth.PI) + 0.05f, q = r * (0.35f + 0.5f * t);
                for (int i = 0; i < 9; i++) {
                    float a = i * Mth.TWO_PI / 9, c = Mth.cos(a), s = Mth.sin(a), w = q * 0.55f;
                    b.plane(Sprite.CROWN, at.x + c * q, at.y + h * 0.85, at.z + s * q, -s * w, 0, c * w, c * h * 0.35, h, s * h * 0.35, 0x5CB2FF, 0.9f, t > 0.6f ? (t - 0.6f) * 2 : 0, 0.45f, 0.3f);
                }
            }
        });
        for (int i = some(30 * n); i > 0; i--) {
            float a = rnd() * Mth.TWO_PI, v = 0.06f + rnd() * 0.16f;
            drop(at.x + Mth.cos(a) * r * 0.3, at.y + 0.3, at.z + Mth.sin(a) * r * 0.3, Mth.cos(a) * v, 0.22 + rnd() * 0.3, Mth.sin(a) * v, 0.07f + rnd() * 0.09f, 18 + RANDOM.nextInt(10), at.y + 0.05);
        }
        for (int i = some(6 * n); i > 0; i--) {
            mist(at.x + mid(r * 0.5f), at.y + 0.4 + rnd() * 0.5, at.z + mid(r * 0.5f), mid(0.04f), 0.02, mid(0.04f), r * 0.34f, 16, 0xBCE2FF, 0.35f);
        }
    }

    private static void earth(Vec3 at, float r, float n) {
        mark(at, r * 1.15f, 70, 0x2A1C10, 0xFFB050);
        shock(at, r * 1.2f, 12, Sprite.SHOCK, 0xFFE4B0, 0x8A6236, 0.75f, 0);
        for (int i = some(26 * n); i > 0; i--) {
            float a = rnd() * Mth.TWO_PI, v = 0.05f + rnd() * 0.17f, q = rnd() * r * 0.5f;
            chip(at.x + Mth.cos(a) * q, at.y + 0.2, at.z + Mth.sin(a) * q, Mth.cos(a) * v, 0.24 + rnd() * 0.34, Mth.sin(a) * v, 0.07f + rnd() * rnd() * 0.24f, 26 + RANDOM.nextInt(18), at.y);
        }
        int dust = some(17 * n);
        for (int i = 0; i < dust; i++) { // bụi lăn sát đất ra xung quanh
            float a = i * Mth.TWO_PI / dust + mid(0.2f);
            smoke(at.x + Mth.cos(a) * r * 0.3, at.y + 0.25, at.z + Mth.sin(a) * r * 0.3, Mth.cos(a) * 0.09 * r * 0.5, 0.012, Mth.sin(a) * 0.09 * r * 0.5, r * 0.19f, 22 + RANDOM.nextInt(10), i % 2 == 0 ? 0xB0926A : 0x8E7350, 0.5f);
        }
    }

    private static void wood(Vec3 at, float r, float n) {
        shock(at, r * 1.1f, 14, Sprite.RING, 0xF0FFB8, Palette.WOOD.main, 0.8f, 0);
        vines(at, r, 24, 6);
        for (int i = some(30 * n); i > 0; i--) {
            float a = rnd() * Mth.TWO_PI, v = 0.06f + rnd() * 0.19f;
            leaf(at.x, at.y + 0.4 + rnd() * 0.5, at.z, Mth.cos(a) * v, 0.08 + rnd() * 0.17, Mth.sin(a) * v, 0.1f + rnd() * 0.1f, 30 + RANDOM.nextInt(24));
        }
        for (int i = some(7 * n); i > 0; i--) {
            add(new Mote(Sprite.PETAL, Law.FLUTTER, at.x + mid(r * 0.4f), at.y + 0.8 + rnd(), at.z + mid(r * 0.4f), mid(0.06f), 0.08, mid(0.06f), 34 + RANDOM.nextInt(20), 0.08f + rnd() * 0.05f, 0xFFD0E4, 0xFFA0C4).look(1, 0.9f, 0).turn(rnd() * 6, 0.1f));
        }
        for (int i = some(14 * n); i > 0; i--) {
            pollen(at.x + mid(r * 0.6f), at.y + 0.3 + rnd(), at.z + mid(r * 0.6f), mid(0.04f), 0.02 + rnd() * 0.03, mid(0.04f), 24 + RANDOM.nextInt(20));
        }
    }

    /** Dây leo trườn ra từ tâm rồi cuộn lên. */
    static void vines(Vec3 at, float r, int life, int count) {
        float turn = rnd() * 6;
        add(new Live(life) {
            private final double[] p = new double[16 * 3];

            @Override
            void draw(Brush b, float time, float t) {
                float out = 1 - (float) Math.pow(1 - Math.min(1, t * 2.4f), 3), gone = t > 0.7f ? (t - 0.7f) * 4 : 0;
                for (int i = 0; i < count; i++) {
                    float a = turn + i * Mth.TWO_PI / count;
                    for (int j = 0; j < 16; j++) {
                        float q = j / 15f * out, w = a + Mth.sin(q * 5 + i) * 0.34f, d = r * 1.05f * q;
                        p[j * 3] = at.x + Mth.cos(w) * d;
                        p[j * 3 + 1] = at.y + 0.08 + Math.abs(Mth.sin(q * 6.5f + i)) * 0.3 * r * 0.4 + q * q * 0.5;
                        p[j * 3 + 2] = at.z + Mth.sin(w) * d;
                    }
                    b.ribbon(Brush.BARK, p, 16, q -> 0.085f * (1.15f - q), i % 2 == 0 ? 0x6FA83C : 0x8A7040, 0xA8E060, q -> 1, 0, 0.8f, gone, 1, 0);
                }
            }
        });
    }

    private static void thunder(Vec3 at, float r, float n) {
        mark(at, r * 0.8f, 40, 0x120E1E, 0xC8A4FF);
        shock(at, r * 1.25f, 7, Sprite.RING, 0xFFFFFF, Palette.THUNDER.main, 1, 0);
        long seed = RANDOM.nextLong();
        int arms = 4 + some(4 * Math.min(1.4f, n));
        add(new Live(11) { // điện bò trên đất, hai tick đổi hình một lần
            @Override
            void draw(Brush b, float time, float t) {
                int beat = (int) (time / 2);
                for (int i = 0; i < arms; i++) {
                    if ((i + beat) % 4 == 3) {
                        continue;
                    }
                    float a = i * Mth.TWO_PI / arms + beat * 0.5f, q = r * (0.8f + 0.35f * ((i * 7 + beat * 3) % 5) / 5f);
                    b.lightning(at.add(0, 0.25, 0), at.add(Mth.cos(a) * q, 0.1, Mth.sin(a) * q), 0.045f, 0.14f, seed + i * 31L + beat * 977L, Palette.THUNDER.main, 1 - t, 1);
                }
            }
        });
        for (int i = some(7 * n); i > 0; i--) {
            arc(at.x + mid(r * 0.7f), at.y + 0.3 + rnd() * 1.3, at.z + mid(r * 0.7f), 0.3f + rnd() * 0.35f, 5 + RANDOM.nextInt(7));
        }
        for (int i = some(22 * n); i > 0; i--) {
            float a = rnd() * Mth.TWO_PI, v = 0.14f + rnd() * 0.28f;
            spark(at.x, at.y + 0.35, at.z, Mth.cos(a) * v, 0.14 + rnd() * 0.32, Mth.sin(a) * v, 9 + RANDOM.nextInt(8));
        }
    }

    private static void light(Vec3 at, float r, float n) {
        shock(at, r * 1.3f, 13, Sprite.RING, 0xFFFFFF, Palette.LIGHT.main, 1, 0);
        shock(at, r * 1.05f, 20, Sprite.SUN, 0xFFFFFF, Palette.LIGHT.deep, 1, 0.03f);
        add(new Live(15) { // tia tỏa thẳng, đều nhau
            @Override
            void draw(Brush b, float time, float t) {
                float out = 1 - (1 - t) * (1 - t);
                b.face(Sprite.RAYS, at.x, at.y + 0.6, at.z, r * (0.7f + 0.7f * out), r * (0.7f + 0.7f * out), time * 0.02f, Palette.LIGHT.main, 1 - t, 0, 0, 0.8f);
                for (int i = 0; i < 12; i++) {
                    float a = i * Mth.TWO_PI / 12 + 0.2f, c = Mth.cos(a), s = Mth.sin(a), q = r * (0.25f + 0.75f * out);
                    b.along(Sprite.NEEDLE, at.x + c * q, at.y + 0.35 + 0.3 * out, at.z + s * q, c, 0.45, s, 0.24f, r * 0.36f, Palette.LIGHT.hot, 1 - t, 0, 0, 0.9f);
                }
            }
        });
        for (int i = some(18 * n); i > 0; i--) {
            float a = rnd() * Mth.TWO_PI, q = Mth.sqrt(rnd()) * r * 0.9f;
            glint(at.x + Mth.cos(a) * q, at.y + 0.1 + rnd() * 0.6, at.z + Mth.sin(a) * q, 0, 0.03 + rnd() * 0.05, 0, 0.14f + rnd() * 0.18f, 20 + RANDOM.nextInt(20));
        }
        for (int i = some(5 * n); i > 0; i--) {
            feather(at.x + mid(r * 0.6f), at.y + 1 + rnd(), at.z + mid(r * 0.6f), mid(0.04f), 0.05, mid(0.04f), 34 + RANDOM.nextInt(20));
        }
    }

    // ---- trúng nhẹ, làn nhỏ, phép hỏng

    static void hit(Element e, Vec3 at, float size) {
        Palette p = Palette.of(e);
        float roll = rnd() * 3;
        add(new Live(6) {
            @Override
            void draw(Brush b, float time, float t) {
                b.face(Sprite.FLARE, at.x, at.y, at.z, size * (0.55f + 0.4f * t), size * (0.55f + 0.4f * t), roll, p.hot, 1 - t, 0, 0, 1);
                b.face(Sprite.RING, at.x, at.y, at.z, size * (0.25f + 0.6f * t), size * (0.25f + 0.6f * t), 0, p.main, (1 - t) * 0.8f, 0, 0, 0.3f);
            }
        });
        for (int i = some(8 * size); i > 0; i--) {
            bit(e, at.x, at.y, at.z, mid(0.16f), mid(0.1f) + 0.06, mid(0.16f), 0.16f + rnd() * 0.18f);
        }
    }

    static void puff(Element e, Vec3 at, float size) {
        for (int i = some(7 * size); i > 0; i--) {
            bit(e, at.x + mid(0.2f * size), at.y + mid(0.15f * size), at.z + mid(0.2f * size), mid(0.03f), 0.02 + rnd() * 0.02, mid(0.03f), 0.18f * size);
        }
    }

    static void fizzle(Element e, Vec3 at) {
        Palette p = Palette.of(e);
        add(new Live(10) {
            @Override
            void draw(Brush b, float time, float t) {
                b.face(Sprite.SHOCK, at.x, at.y, at.z, 0.2f + 0.35f * t, 0.2f + 0.35f * t, 0, p.main, 0.7f * (1 - t), t, 0, 0);
            }
        });
        for (int i = some(7); i > 0; i--) {
            smoke(at.x, at.y, at.z, mid(0.03f), 0.02 + rnd() * 0.02, mid(0.03f), 0.1f, 16, 0x6A6670, 0.45f);
        }
    }
}
