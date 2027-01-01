package io.github.ducklearnit.vaeloria.client.fx;

import net.minecraft.util.Mth;

/** Một mảnh nhỏ bay trong không khí: tàn lửa, mảnh băng, lá, giọt nước. Mỗi loại có cách chuyển động riêng. */
final class Mote {
    /** Cách bay. */
    enum Law {
        /** Bốc lên, chao theo luồng nóng. */
        RISE,
        /** Lao ra rồi khựng lại giữa không trung. */
        HANG,
        /** Rơi chậm, vừa rơi vừa đảo. */
        FLUTTER,
        /** Rơi theo cung, chạm đất thì nảy một lần. */
        HEAVY,
        /** Quay quanh tâm và dâng lên. */
        ORBIT,
        /** Giật chỗ liên tục, lúc sáng lúc tắt. */
        JITTER,
        /** Trôi đều, lên nhẹ. */
        DRIFT,
        /** Bị hút về tâm. */
        GATHER
    }

    Sprite sprite;
    Law law;
    double x;
    double y;
    double z;
    double ox;
    double oy;
    double oz;
    double vx;
    double vy;
    double vz;
    int age;
    int life;
    float size;
    /** Cỡ lúc tan so với lúc sinh. */
    float grow = 1;
    float tall = 1;
    float roll;
    float spin;
    int from;
    int to;
    float alpha = 1;
    float solid;
    float heat;
    /** Dài theo hướng bay chứ không quay mặt tròn. */
    boolean streak;
    double floor = -1e9;
    double tx;
    double ty;
    double tz;
    float seed;

    Mote(Sprite sprite, Law law, double x, double y, double z, double vx, double vy, double vz, int life, float size, int from, int to) {
        this.sprite = sprite;
        this.law = law;
        this.x = ox = tx = x;
        this.y = oy = ty = y;
        this.z = oz = tz = z;
        this.vx = vx;
        this.vy = vy;
        this.vz = vz;
        this.life = Math.max(2, life);
        this.size = size;
        this.from = from;
        this.to = to;
        seed = (float) ((x * 7.13 + y * 3.77 + z * 5.31 + vx * 91 + vz * 57) % 6.28);
    }

    Mote look(float alpha, float solid, float heat) {
        this.alpha = alpha;
        this.solid = solid;
        this.heat = heat;
        return this;
    }

    Mote shape(float grow, float tall, boolean streak) {
        this.grow = grow;
        this.tall = tall;
        this.streak = streak;
        return this;
    }

    Mote turn(float roll, float spin) {
        this.roll = roll;
        this.spin = spin;
        return this;
    }

    Mote floor(double floor) {
        this.floor = floor;
        return this;
    }

    Mote around(double tx, double ty, double tz) {
        this.tx = tx;
        this.ty = ty;
        this.tz = tz;
        return this;
    }

    /** @return false khi đã tan hết */
    boolean tick() {
        ox = x;
        oy = y;
        oz = z;
        if (++age >= life) {
            return false;
        }
        roll += spin;
        switch (law) {
            case RISE -> {
                vx = vx * 0.9 + Math.sin(age * 0.45 + seed * 3) * 0.006;
                vz = vz * 0.9 + Math.cos(age * 0.38 + seed * 5) * 0.006;
                vy = vy * 0.94 + 0.008;
            }
            case HANG -> {
                vx *= 0.78;
                vz *= 0.78;
                vy = vy * 0.78 - 0.002;
                spin *= 0.85f;
            }
            case FLUTTER -> {
                vx = vx * 0.92 + Math.sin(age * 0.32 + seed) * 0.009;
                vz = vz * 0.92 + Math.cos(age * 0.27 + seed * 2) * 0.009;
                vy = vy * 0.9 - 0.0045;
                spin = Mth.sin(age * 0.3f + seed) * 0.22f;
            }
            case HEAVY -> {
                vx *= 0.985;
                vz *= 0.985;
                vy -= 0.045;
                if (y + vy < floor && vy < 0) {
                    vy *= -0.3;
                    vx *= 0.55;
                    vz *= 0.55;
                    spin *= 0.4f;
                    if (Math.abs(vy) < 0.04) {
                        vy = 0;
                        y = floor;
                    }
                }
            }
            case ORBIT -> {
                double dx = x - tx, dz = z - tz, a = vx;
                double c = Math.cos(a), s = Math.sin(a), k = 1 + vz;
                x = tx + (dx * c - dz * s) * k;
                z = tz + (dx * s + dz * c) * k;
                y += vy;
                return true;
            }
            case JITTER -> {
                if (age % 2 == 0) {
                    double q = 0.16;
                    x = tx += vx;
                    y = ty += vy;
                    z = tz += vz;
                    x += Math.sin(age * 12.9898 + seed * 78) * q;
                    y += Math.sin(age * 39.346 + seed * 11) * q;
                    z += Math.sin(age * 73.156 + seed * 52) * q;
                    ox = x;
                    oy = y;
                    oz = z;
                    roll += 1.9f;
                }
                return true;
            }
            case DRIFT -> {
                vx *= 0.97;
                vz *= 0.97;
                vy = vy * 0.97 + 0.0006;
            }
            case GATHER -> {
                double k = 0.05 + 0.5 * age / life;
                x += (tx - x) * k + vx;
                y += (ty - y) * k + vy;
                z += (tz - z) * k + vz;
                vx *= 0.8;
                vy *= 0.8;
                vz *= 0.8;
                return true;
            }
        }
        x += vx;
        y += vy;
        z += vz;
        return true;
    }

    void draw(Brush b, float partial) {
        float t = (age + partial) / life, in = Math.min(1, (age + partial) * 0.5f), s = size * Mth.lerp(t, 1, grow) * (0.4f + 0.6f * in);
        float a = alpha * (law == Law.JITTER ? (age / 2 + (int) (seed * 9)) % 3 == 0 ? 0.15f : 1 : 1) * (t > 0.72f ? (1 - t) / 0.28f : 1), erode = t < 0.35f ? 0 : (t - 0.35f) * 1.35f;
        double px = ox + (x - ox) * partial, py = oy + (y - oy) * partial, pz = oz + (z - oz) * partial;
        int color = Brush.mix(from, to, Math.min(1, t * 1.3f));
        if (law != Law.GATHER) { // sát mắt thì mờ đi cho khỏi che
            a *= (float) Mth.clamp((b.distance(px, py, pz) - 0.7) / 1.5, 0, 1);
        }
        if (streak) {
            double dx = x - ox, dy = y - oy, dz = z - oz, v = Math.sqrt(dx * dx + dy * dy + dz * dz);
            b.along(sprite, px, py, pz, v < 1e-4 ? vx : dx, v < 1e-4 ? vy : dy, v < 1e-4 ? vz : dz, s, s * tall * (1 + (float) Math.min(1.5, v * 2)), color, a, erode, solid, heat);
        } else {
            b.face(sprite, px, py, pz, s, s * tall, roll + spin * partial, color, a, erode, solid, heat);
        }
    }
}
