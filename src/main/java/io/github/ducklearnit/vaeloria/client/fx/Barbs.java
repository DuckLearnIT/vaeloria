package io.github.ducklearnit.vaeloria.client.fx;

import static io.github.ducklearnit.vaeloria.client.fx.Bursts.mid;
import static io.github.ducklearnit.vaeloria.client.fx.Bursts.rnd;
import static io.github.ducklearnit.vaeloria.client.fx.Effects.RANDOM;
import static io.github.ducklearnit.vaeloria.client.fx.Effects.add;
import static io.github.ducklearnit.vaeloria.client.fx.Effects.some;

import io.github.ducklearnit.vaeloria.core.Element;
import io.github.ducklearnit.vaeloria.core.Spots.Spot;
import io.github.ducklearnit.vaeloria.core.Tip;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Hiệu ứng của Cung Thủ: mũi tên ăn vào, dây căng, khói, vũng dầu, chuông, hổ phách nổ, đàn én và lưới dây. */
final class Barbs {
    private Barbs() {}

    /** Mũi tên trúng: vệt xuyên ngắn, chỗ yếu thì có vòng vàng. */
    static void hit(Vec3 at, Vec3 way, float size, int spot, int tip) {
        Spot where = Spot.values()[Math.min(spot, Spot.values().length - 1)];
        boolean weak = where == Spot.HEAD || where == Spot.EYE || where == Spot.CORE, steel = where == Spot.GAP;
        int hue = weak ? 0xFFD860 : steel ? 0xFFB060 : tip == 0 ? 0xF0E8DC : Tip.at(tip).color;
        Vec3 d = way.lengthSqr() < 1e-4 ? new Vec3(0, 0, 1) : way.normalize();
        add(new Live(weak ? 10 : 7) {
            @Override
            void draw(Brush b, float time, float t) {
                float off = (1 - t) * (1 - t), len = size * (0.5f + 0.5f * Math.min(1, time / 2));
                b.solid = 0.15f;
                b.along(Sprite.NEEDLE, at.x + d.x * len * 0.3, at.y + d.y * len * 0.3, at.z + d.z * len * 0.3, d.x, d.y, d.z, 0.1f * size * (1 - t), len, hue, off, 0, 0.1f, 1);
                b.solid = 0;
                b.face(weak ? Sprite.FLARE : Sprite.GLINT, at.x, at.y, at.z, size * (weak ? 0.7f : 0.34f), size * (weak ? 0.7f : 0.34f), 0.6f, hue, off, 0, 0, 1);
                if (weak || steel) {
                    float r = size * (0.16f + 0.75f * (1 - (1 - t) * (1 - t)));
                    b.face(Sprite.RING, at.x, at.y, at.z, r, r, 0, hue, off * 0.9f, t * 0.5f, 0, 0.3f);
                }
            }
        });
        for (int i = some((weak ? 10 : 5) * Math.min(1.4f, size)); i > 0; i--) {
            add(new Mote(Sprite.NEEDLE, Mote.Law.HEAVY, at.x, at.y, at.z, -d.x * (0.05 + 0.12 * rnd()) + mid(0.1f), 0.06 + rnd() * 0.12, -d.z * (0.05 + 0.12 * rnd()) + mid(0.1f), 8 + RANDOM.nextInt(7), 0.05f, 0xFFFFFF, hue).look(1, 0, 1).shape(0.4f, 2.2f, true));
        }
        if (weak) {
            Effects.shake(at, 0.1f);
        }
    }

    /** Sợi dây căng giữa hai điểm, hơi võng rồi giật thẳng. */
    static void tether(Vec3 from, Vec3 to, Entity tied, boolean wire, float size, int ticks) {
        Vec3 off = tied == null ? Vec3.ZERO : to.subtract(tied.position());
        add(new Live(Math.max(3, ticks)) {
            final double[] p = new double[13 * 3];

            @Override
            void draw(Brush b, float time, float t) {
                Vec3 end = tied == null || tied.isRemoved() ? to : tied.getPosition(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true)).add(off);
                float taut = Math.min(1, time / 3), sag = (wire ? 0.01f : 0.25f) * (1 - taut) + (wire ? 0 : 0.03f) * Mth.sin(time * 1.9f) * (1 - t), fade = Math.min(1, (1 - t) * 5);
                for (int i = 0; i < 13; i++) {
                    double k = i / 12.0;
                    p[i * 3] = Mth.lerp(k, from.x, end.x);
                    p[i * 3 + 1] = Mth.lerp(k, from.y, end.y) - Math.sin(k * Math.PI) * sag * from.distanceTo(end) * 0.3;
                    p[i * 3 + 2] = Mth.lerp(k, from.z, end.z);
                }
                if (wire) {
                    b.ribbon(Brush.BEAM, p, 13, k -> 0.016f, 0xC8E4F0, 0xFFFFFF, k -> 0.55f * fade, 0, 0.1f, 0, 0, 0.8f);
                    float run = (time * 0.11f) % 1;
                    b.face(Sprite.GLINT, Mth.lerp(run, from.x, end.x), Mth.lerp(run, from.y, end.y), Mth.lerp(run, from.z, end.z), 0.14f, 0.14f, time * 0.2f, 0xFFFFFF, 0.9f * fade, 0, 0, 1);
                } else {
                    b.ribbon(Brush.BARK, p, 13, k -> 0.035f * size, 0xD8BC88, 0xD8BC88, k -> fade, 0, 2.2f, 0, 1, 0);
                }
            }
        });
    }

    /** Đám khói đặc đứng lại một chỗ, mép cuộn chậm. */
    static void smoke(Vec3 at, float r, int ticks) {
        double low = Shows.ground(at.x, at.y, at.z);
        for (int i = some(14); i > 0; i--) {
            float a = rnd() * Mth.TWO_PI, v = 0.1f + 0.14f * rnd();
            Bursts.smoke(at.x, low + 0.4, at.z, Mth.cos(a) * v, 0.03 + 0.05 * rnd(), Mth.sin(a) * v, 0.8f, 26, 0xC4CAD0, 0.6f);
        }
        add(new Live(ticks) {
            @Override
            void tick() {
                if (life - age < 20) {
                    return;
                }
                for (int i = some(3.2f); i > 0; i--) {
                    float a = rnd() * Mth.TWO_PI, q = r * Mth.sqrt(rnd());
                    Bursts.smoke(at.x + Mth.cos(a) * q, low + 0.25 + rnd() * 1.9, at.z + Mth.sin(a) * q, mid(0.02f), 0.006, mid(0.02f), 0.85f + 0.5f * rnd(), 34, rnd() < 0.5f ? 0xB8C0C8 : 0xDCE0E4, 0.5f);
                }
            }
        });
    }

    /** Vũng trên đất: dầu sẫm bóng, nhựa vàng dính, hay cái bóng bị ghim. */
    static void splat(Element e, Vec3 at, float r, int ticks) {
        double y = Shows.ground(at.x, at.y, at.z) + 0.02;
        float turn = rnd() * 6;
        boolean oil = e == Element.EARTH, sap = e == Element.WOOD;
        int dark = oil ? 0x1C140C : sap ? 0xB87420 : 0x140C20, shine = oil ? 0xC8A878 : sap ? 0xFFE0A0 : 0xB090E0;
        add(new Live(ticks) {
            @Override
            void draw(Brush b, float time, float t) {
                float open = 1 - (1 - Math.min(1, time / 6)) * (1 - Math.min(1, time / 6)), fade = Math.min(1, (life - time) / 12);
                b.flat(Sprite.SOFT, at.x, y, at.z, r * 1.15f * open, turn, dark, (oil ? 0.95f : 0.85f) * fade, 0, 1, 0);
                b.flat(Sprite.SCORCH, at.x, y + 0.008, at.z, r * 1.2f * open, turn, dark, 0.9f * fade, 0.1f, 1, 0);
                if (oil || sap) {
                    b.flat(Sprite.CURL, at.x + 0.2, y + 0.016, at.z, r * 0.6f * open, turn + time * 0.01f, shine, 0.45f * fade, 0, 0, 0.3f);
                } else {
                    for (int i = 0; i < 4; i++) {
                        float a = turn + i * 1.57f;
                        b.along(Sprite.NEEDLE, at.x + Mth.cos(a) * r * 0.5, y + 0.12, at.z + Mth.sin(a) * r * 0.5, 0, 1, 0, 0.06f, 0.2f, shine, fade * 0.8f, 0, 0, 0.8f);
                    }
                }
            }
        });
        for (int i = some(oil || sap ? 12 : 3); i > 0; i--) {
            float a = rnd() * Mth.TWO_PI, v = 0.06f + 0.1f * rnd();
            add(new Mote(Sprite.DROP, Mote.Law.HEAVY, at.x, y + 0.3, at.z, Mth.cos(a) * v, 0.1 + 0.14 * rnd(), Mth.sin(a) * v, 14 + RANDOM.nextInt(8), 0.1f, sap ? 0xFFC860 : 0x6A4A28, dark).look(1, 0.9f, 0).floor(y + 0.03));
        }
    }

    /** Tiếng chuông: ba vòng mảnh lan trên mặt đất. */
    static void chime(Vec3 at, float r) {
        double y = Shows.ground(at.x, at.y, at.z) + 0.08;
        add(new Live(16) {
            @Override
            void draw(Brush b, float time, float t) {
                for (int i = 0; i < 2; i++) {
                    float k = Mth.clamp(t * 1.3f - i * 0.25f, 0, 1);
                    if (k > 0 && k < 1) {
                        b.flat(Sprite.RING, at.x, y, at.z, r * k, 0, 0xFFDC80, (1 - k) * 0.9f, 0, 0, 0.5f);
                    }
                }
                b.face(Sprite.FLARE, at.x, at.y + 0.1, at.z, 0.4f * (1 - t), 0.4f * (1 - t), 0.3f, 0xFFF0B8, 1 - t, 0, 0, 1);
            }
        });
        for (int i = some(4); i > 0; i--) {
            Bursts.glint(at.x + mid(0.3f), at.y + 0.2, at.z + mid(0.3f), mid(0.03f), 0.04, mid(0.03f), 0.12f, 18);
        }
    }

    /** Hổ phách nổ: lõi trắng, cánh lửa vàng, mảnh pha lê cam văng ra. */
    static void blast(Vec3 at, float r) {
        Bursts.burst(Element.FIRE, at, r, 0.9f);
        add(new Live(12) {
            @Override
            void draw(Brush b, float time, float t) {
                float out = 1 - (1 - t) * (1 - t), off = (1 - t) * (1 - t);
                b.face(Sprite.SUN, at.x, at.y, at.z, r * (0.5f + 0.5f * out), r * (0.5f + 0.5f * out), time * 0.08f, 0xFFC060, off, t * 0.4f, 0, 0.8f);
                b.face(Sprite.SHOCK, at.x, at.y, at.z, r * 1.15f * out, r * 1.15f * out, 0, 0xFFE8B8, off * 0.8f, t * 0.5f, 0, 0.3f);
            }
        });
        for (int i = some(12 + r * 4); i > 0; i--) {
            float a = rnd() * Mth.TWO_PI, v = 0.12f + 0.22f * rnd();
            add(new Mote(i % 2 == 0 ? Sprite.SHARD0 : Sprite.SHARD2, Mote.Law.HEAVY, at.x, at.y, at.z, Mth.cos(a) * v, 0.1 + 0.26 * rnd(), Mth.sin(a) * v, 20 + RANDOM.nextInt(14), 0.11f + 0.1f * rnd(), 0xFFD890, 0xC86018).look(1, 0.5f, 0.7f).turn(rnd() * 6, mid(0.6f)));
        }
        Effects.shake(at, 0.3f + r * 0.12f);
        Effects.flash(at, 0xFFE0A0, Math.min(0.7f, r * 0.13f));
    }

    /** Sáu lưỡi dao lượn quanh người như đàn én. */
    static void swallows(Entity who, float r, int ticks) {
        if (who == null) {
            return;
        }
        add(new Live(ticks) {
            final double[] p = new double[14 * 3];

            @Override
            void draw(Brush b, float time, float t) {
                Vec3 c = who.getPosition(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true));
                float in = Math.min(1, time / 6);
                for (int i = 0; i < 6; i++) {
                    float lead = time * 0.5f + i * Mth.TWO_PI / 6;
                    for (int j = 0; j < 14; j++) {
                        place(c, lead - (13 - j) * 0.075f, i, in, j);
                    }
                    b.ribbon(Brush.SHINE, p, 14, k -> 0.15f * Mth.sin(Math.min(1, k * 1.1f) * 2.7f), 0x6CC8E4, 0xFFFFFF, k -> k * 0.95f, 0, 0.2f, 0, 0.05f, 0.6f);
                    double x = p[39], y = p[40], z = p[41], dx = x - p[36], dy = y - p[37], dz = z - p[38];
                    b.along(Sprite.CRESCENT0, x, y, z, dx, dy, dz, 0.4f, 0.34f, 0xB8F0FF, 1, 0, 0.1f, 0.6f);
                    b.along(Sprite.NEEDLE, x + dx, y + dy, z + dz, dx, dy, dz, 0.16f, 0.42f, 0xFFFFFF, 1, 0, 0.4f, 1);
                }
            }

            private void place(Vec3 c, float a, int i, float in, int j) {
                float far = r * in * (0.85f + 0.15f * Mth.sin(a * 2 + i));
                p[j * 3] = c.x + Mth.cos(a) * far;
                p[j * 3 + 1] = c.y + 1 + 0.55 * Mth.sin(a * 1.5f + i * 1.3f);
                p[j * 3 + 2] = c.z + Mth.sin(a) * far;
            }
        });
    }

    /** Bãi săn: dây giăng chéo khắp vùng, lấp lánh, cọc nhỏ ở mép. */
    static void net(Vec3 at, float r, int ticks) {
        int n = 11;
        double[][] ends = new double[n * 2][3];
        for (int i = 0; i < n; i++) {
            float a = i * Mth.TWO_PI / n, c = a + 2.2f + 0.5f * rnd();
            for (int k = 0; k < 2; k++) {
                float w = k == 0 ? a : c;
                double x = at.x + Mth.cos(w) * r, z = at.z + Mth.sin(w) * r;
                ends[i * 2 + k] = new double[] {x, Shows.ground(x, at.y + 1, z) + 0.28, z};
            }
        }
        add(new Live(ticks) {
            @Override
            void draw(Brush b, float time, float t) {
                float in = Math.min(1, time / 8), fade = Math.min(1, (life - time) / 10), snap = time % 26 > 24 ? 1 : 0;
                for (int i = 0; i < n; i++) {
                    double[] u = ends[i * 2], v = ends[i * 2 + 1];
                    Vec3 from = new Vec3(u[0], u[1], u[2]), to = from.lerp(new Vec3(v[0], v[1], v[2]), in);
                    b.beam(Brush.BEAM, from, to, 0.02f + 0.03f * snap, snap > 0 ? 0xFFE8A0 : 0xC8D8D0, (0.5f + 0.5f * snap) * fade, 0, 0.1f, 0.6f);
                    float run = (time * 0.045f + i * 0.37f) % 1;
                    Vec3 g = from.lerp(to, run);
                    b.face(Sprite.GLINT, g.x, g.y, g.z, 0.17f, 0.17f, time * 0.15f + i, 0xFFFFFF, 0.9f * fade * Mth.sin(run * Mth.PI), 0, 0, 1);
                    b.along(Sprite.NEEDLE, u[0], u[1] - 0.06, u[2], 0, 1, 0, 0.1f, 0.34f, 0xA87C50, fade, 0, 1, 0);
                }
                b.flat(Sprite.RING, at.x, at.y + 0.06, at.z, r * 1.04f * in, 0, 0xE8C888, 0.45f * fade, 0, 0, 0.2f);
            }
        });
    }
}
