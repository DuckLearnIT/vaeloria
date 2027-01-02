package io.github.ducklearnit.vaeloria.client.fx;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Vệt sáng dẫn đường chạy sát mặt đất và ánh sáng nhẹ ở vật cần nhặt. Chỉ vẽ đoạn trước mặt nên rất nhẹ. */
public final class Trail extends Live {
    /** {@code wanted}: vật của nhiệm vụ đang làm, sáng hơn vật chỉ để đọc thêm. */
    public record Spot(Vec3 at, boolean wanted) {}

    private static final double GAP = 0.55;
    private static final int SHOWN = 52;
    private static Trail live;
    private static double[] line = new double[0];
    private static double[] source;
    private static int color = 0xFFC860;
    private static float shown;
    private static float shownOld;
    private static boolean on;
    private static List<Spot> spots = List.of();

    private Trail() {
        super(Integer.MAX_VALUE);
    }

    private static void wake() {
        if (live == null) {
            live = new Trail();
            Effects.add(live);
        }
    }

    /** Đường mới, x y z nối tiếp, hoặc null để tắt dần. */
    public static void path(double[] points, int rgb) {
        on = points != null && points.length >= 6;
        if (on) {
            color = rgb;
            if (points != source) {
                source = points;
                line = even(points);
            }
        }
        check();
    }

    /** Vệt đang hiện trên đất. */
    public static boolean showing() {
        return on;
    }

    public static void spots(List<Spot> now) {
        spots = now;
        check();
    }

    private static Object world;

    private static void check() {
        Object level = Minecraft.getInstance().level;
        if (world != level) { // sang thế giới khác thì danh sách hiệu ứng bị dọn, phải xin lại chỗ
            world = level;
            live = null;
            shown = shownOld = 0;
        }
        if (on || shown > 0 || !spots.isEmpty()) {
            wake();
        }
    }

    /** Chia lại đường thành các điểm cách đều. */
    private static double[] even(double[] p) {
        double[] out = new double[300 * 3];
        int n = 0;
        double carry = 0;
        for (int i = 3; i < p.length && n < 300; i += 3) {
            double dx = p[i] - p[i - 3], dy = p[i + 1] - p[i - 2], dz = p[i + 2] - p[i - 1], length = Math.sqrt(dx * dx + dy * dy + dz * dz);
            for (double d = GAP - carry; d <= length && n < 300; d += GAP) {
                double t = d / length;
                out[n * 3] = p[i - 3] + dx * t;
                out[n * 3 + 1] = Math.abs(dy) > 0.6 ? (t < 0.5 ? p[i - 2] : p[i + 1]) : p[i - 2] + dy * t; // bậc thì nhảy hẳn lên, không lơ lửng giữa chừng
                out[n * 3 + 2] = p[i - 1] + dz * t;
                n++;
                carry = length - d;
            }
            if (length < GAP - carry) {
                carry += length;
            }
        }
        return java.util.Arrays.copyOf(out, n * 3);
    }

    @Override
    void tick() {
        shownOld = shown;
        shown = Mth.clamp(shown + (on ? 0.07f : -0.05f), 0, 1);
        if (!on && shown == 0 && spots.isEmpty()) {
            life = 0;
            live = null;
        }
    }

    @Override
    void draw(Brush b, float time, float t) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        float partial = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true), clock = (player.tickCount + partial);
        for (Spot spot : spots) {
            spot(b, spot, clock);
        }
        float alpha = Mth.lerp(partial, shownOld, shown);
        int n = line.length / 3;
        if (alpha < 0.01f || n < 3) {
            return;
        }
        Vec3 me = player.getPosition(partial);
        int near = 0;
        double least = 1e9;
        for (int i = 0; i < n; i++) {
            double d = me.distanceToSqr(line[i * 3], line[i * 3 + 1], line[i * 3 + 2]);
            if (d < least) {
                least = d;
                near = i;
            }
        }
        int end = Math.min(n, near + SHOWN);
        for (int i = near + 2; i < end; i++) {
            double x = line[i * 3], y = line[i * 3 + 1], z = line[i * 3 + 2];
            int a = Math.max(0, i - 1) * 3, c = Math.min(n - 1, i + 1) * 3;
            double dx = line[c] - line[a], dz = line[c + 2] - line[a + 2], flat = Math.hypot(dx, dz);
            float fade = alpha * Mth.clamp((i - near - 1) / 4f, 0, 1) * Mth.clamp((end == n ? 99 : end - i) / 14f, 0, 1);
            // Sóng sáng chạy từ chân người chơi về phía đích, nhìn là biết hướng.
            float wave = Mth.sin((i * 0.42f - clock * 0.24f)), lit = wave > 0 ? wave * wave * wave : 0;
            b.flat(Sprite.SOFT, x, y + 0.06, z, 0.42f + 0.12f * lit, 0, color, fade * (0.34f + 0.34f * lit), 0, 0.3f, 0);
            if (flat > 1e-4 && i % 2 == 0) {
                chevron(b, x, y + 0.08, z, dx / flat, dz / flat, fade * (0.62f + 0.38f * lit), 0.27f + 0.06f * lit);
            }
            if (lit > 0.55f) {
                double up = 0.3 + 0.12 * Math.sin(i * 1.7 + clock * 0.1);
                b.face(Sprite.GLINT, x, y + up, z, 0.11f * lit, 0.11f * lit, 0, color, fade * lit, 0, 0.1f, 0.7f);
            }
        }
    }

    /** Mũi tên chữ V nằm trên đất, hướng theo đường đi. */
    private static void chevron(Brush b, double x, double y, double z, double dx, double dz, float alpha, float size) {
        for (int side = -1; side <= 1; side += 2) {
            double ax = -dx * 0.75 + -dz * side, az = -dz * 0.75 + dx * side, l = Math.hypot(ax, az);
            ax = ax / l * size;
            az = az / l * size;
            double wx = -az / size * 0.1, wz = ax / size * 0.1;
            b.plane(Sprite.DOT, x + dx * size * 0.6 + ax * 0.8, y, z + dz * size * 0.6 + az * 0.8, wx, 0, wz, ax * 1.75, 0, az * 1.75, color, alpha, 0, 0.5f, 0.5f);
        }
    }

    private static void spot(Brush b, Spot spot, float clock) {
        double x = spot.at.x, y = spot.at.y, z = spot.at.z;
        float far = (float) b.distance(x, y, z), beat = 0.5f + 0.5f * Mth.sin(clock * 0.09f + (float) x), fade = Mth.clamp((spot.wanted ? 40 - far : 20 - far) / 6, 0, 1) * Mth.clamp(far / 2.2f, 0.35f, 1);
        int rgb = spot.wanted ? 0xFFC860 : 0xFFF0D0;
        float k = (spot.wanted ? 1 : 0.5f) * fade;
        b.glow(x, y + 0.55, z, 0.5f + 0.1f * beat, rgb, 0.3f * k);
        b.flat(Sprite.SOFT, x, y + 0.05, z, 0.75f, 0, rgb, 0.28f * k, 0, 0, 0);
        if (spot.wanted) { // cột sáng mảnh và vòng lan trên đất để nhìn thấy từ xa
            b.along(Sprite.NEEDLE, x, y + 1.5, z, 0, 1, 0, 0.12f, 1.5f, rgb, (0.3f + 0.15f * beat) * fade, 0, 0, 0.3f);
            float ring = clock * 0.022f % 1;
            b.flat(Sprite.RING, x, y + 0.07, z, 0.3f + 0.6f * ring, 0, rgb, (1 - ring) * 0.45f * fade, 0, 0.1f, 0.2f);
        }
        for (int i = 0; i < (spot.wanted ? 3 : 2); i++) { // đốm nhỏ bay lên
            float t = (clock * 0.014f + i * 0.37f) % 1, a = i * 2.4f + clock * 0.02f;
            b.face(Sprite.GLINT, x + Math.cos(a) * 0.35, y + 0.15 + t * 1.1, z + Math.sin(a) * 0.35, 0.07f, 0.07f, 0, rgb, Mth.sin(t * Mth.PI) * 0.8f * k, 0, 0, 0.6f);
        }
    }
}
