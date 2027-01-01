package io.github.ducklearnit.vaeloria.core;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * Nhận nét vẽ. Không xoay nét nên V khác V ngược; không tính to nhỏ, chỗ đặt bút và chiều vẽ.
 * Hai nét được so bằng khoảng cách giữa các điểm và độ lệch hướng đi của bút.
 */
public final class Strokes {
    private static final int DOTS = 48;
    /** Cạnh ngắn chỉ được kéo giãn tới chừng này lần, để nét thẳng không phồng thành lượn sóng. */
    private static final double FLAT = 0.5;
    /** Khoảng cách mà độ chuẩn về 0. */
    private static final double WORST = 0.42;
    private static final double TILT = 0.03;
    /** Dưới mức này coi như vẽ hỏng. */
    public static final float PASS = 0.2f;

    /** {@code score} từ 0 tới 1 là độ chuẩn của nét, {@code second} và {@code gap} là nét giống thứ nhì và khoảng cách tới nó. */
    public record Result(Glyph glyph, float score, Glyph second, float gap) {
        public boolean ok() {
            return score >= PASS;
        }
    }

    private record Form(double[] dots, double[] turns) {}

    private static final Map<Glyph, List<Form>> FORMS = new EnumMap<>(Glyph.class);

    static {
        for (Glyph glyph : Glyph.values()) {
            List<Form> forms = new ArrayList<>();
            for (double[] raw : glyph.forms) {
                forms.add(form(raw));
                double[] back = new double[raw.length];
                for (int i = 0; i < raw.length; i += 2) {
                    back[i] = raw[raw.length - 2 - i];
                    back[i + 1] = raw[raw.length - 1 - i];
                }
                forms.add(form(back));
            }
            FORMS.put(glyph, forms);
        }
    }

    private Strokes() {}

    /** @return null nếu nét quá ngắn để gọi là nét */
    public static Result read(double[] points, Predicate<Glyph> group) {
        if (points.length < 4 || length(points) < 1e-6) {
            return null;
        }
        // Người vẽ hay nghiêng tay: thử thêm bản xoay nhẹ hai bên, có trừ điểm.
        Form[] drawn = {form(points), form(tilt(points, 0.2)), form(tilt(points, -0.2))};
        Glyph best = null, second = null;
        double first = Double.MAX_VALUE, next = Double.MAX_VALUE;
        for (Glyph glyph : Glyph.values()) {
            if (!group.test(glyph)) {
                continue;
            }
            double d = 1e9;
            for (Form form : FORMS.get(glyph)) {
                for (int i = 0; i < drawn.length; i++) {
                    double extra = i == 0 ? 0 : TILT;
                    d = Math.min(d, distance(drawn[i], form, d - extra) + extra);
                }
            }
            if (d < first) {
                second = best;
                next = first;
                best = glyph;
                first = d;
            } else if (d < next) {
                second = glyph;
                next = d;
            }
        }
        return new Result(best, score(first), second, (float) (next - first));
    }

    /** Độ giống nhau của hai nét bất kỳ, 1 là trùng khít; dùng cho nét tắt người chơi tự đặt. */
    public static float likeness(double[] a, double[] b) {
        if (a.length < 4 || b.length < 4 || length(a) < 1e-6 || length(b) < 1e-6) {
            return 0;
        }
        return score(distance(form(a), form(b), 1e9 / DOTS));
    }

    /** Rút nét còn {@code dots} điểm cách đều để cất đi, giữ nguyên tỉ lệ. */
    public static int[] pack(double[] points, int dots) {
        double step = length(points) / (dots - 1), walked = 0;
        int[] out = new int[dots * 2];
        int k = 0;
        for (int i = 2; i < points.length && k < dots; i += 2) {
            double leg = Math.hypot(points[i] - points[i - 2], points[i + 1] - points[i - 1]);
            while (k < dots && walked + leg >= k * step - 1e-9) {
                double t = leg == 0 ? 0 : (k * step - walked) / leg;
                out[k * 2] = (int) Math.round(100 * (points[i - 2] + (points[i] - points[i - 2]) * t));
                out[k * 2 + 1] = (int) Math.round(100 * (points[i - 1] + (points[i + 1] - points[i - 1]) * t));
                k++;
            }
            walked += leg;
        }
        return out;
    }

    public static double[] unpack(int[] packed) {
        double[] out = new double[packed.length];
        for (int i = 0; i < packed.length; i++) {
            out[i] = packed[i] / 100.0;
        }
        return out;
    }

    private static double[] tilt(double[] p, double by) {
        double[] out = new double[p.length];
        for (int i = 0; i < p.length; i += 2) {
            out[i] = p[i] * Math.cos(by) - p[i + 1] * Math.sin(by);
            out[i + 1] = p[i] * Math.sin(by) + p[i + 1] * Math.cos(by);
        }
        return out;
    }

    private static float score(double distance) {
        return (float) Math.max(0, Math.min(1, 1.15 - distance / WORST));
    }

    private static double length(double[] p) {
        double sum = 0;
        for (int i = 2; i < p.length; i += 2) {
            sum += Math.hypot(p[i] - p[i - 2], p[i + 1] - p[i - 1]);
        }
        return sum;
    }

    /** Chia lại nét thành các điểm cách đều, đưa về giữa và về cùng cỡ. */
    private static Form form(double[] p) {
        double step = length(p) / (DOTS - 1), walked = 0;
        double[] out = new double[DOTS * 2];
        out[0] = p[0];
        out[1] = p[1];
        int k = 1;
        for (int i = 2; i < p.length && k < DOTS; i += 2) {
            double leg = Math.hypot(p[i] - p[i - 2], p[i + 1] - p[i - 1]);
            while (leg > 0 && k < DOTS && walked + leg >= k * step - 1e-9) {
                double t = (k * step - walked) / leg;
                out[k * 2] = p[i - 2] + (p[i] - p[i - 2]) * t;
                out[k * 2 + 1] = p[i - 1] + (p[i + 1] - p[i - 1]) * t;
                k++;
            }
            walked += leg;
        }
        for (; k < DOTS; k++) {
            out[k * 2] = p[p.length - 2];
            out[k * 2 + 1] = p[p.length - 1];
        }
        double minX = Double.MAX_VALUE, minY = Double.MAX_VALUE, maxX = -Double.MAX_VALUE, maxY = -Double.MAX_VALUE;
        for (int i = 0; i < out.length; i += 2) {
            minX = Math.min(minX, out[i]);
            maxX = Math.max(maxX, out[i]);
            minY = Math.min(minY, out[i + 1]);
            maxY = Math.max(maxY, out[i + 1]);
        }
        double wide = maxX - minX, tall = maxY - minY, big = Math.max(Math.max(wide, tall), 1e-9);
        double sx = Math.max(wide, FLAT * big), sy = Math.max(tall, FLAT * big);
        for (int i = 0; i < out.length; i += 2) {
            out[i] = (out[i] - (minX + maxX) / 2) / sx;
            out[i + 1] = (out[i + 1] - (minY + maxY) / 2) / sy;
        }
        // Hướng bút lấy trên một đoạn dài vài điểm để tay run không làm lệch.
        double[] turns = new double[DOTS];
        for (int i = 0; i < DOTS; i++) {
            int a = Math.max(0, i - 2), b = Math.min(DOTS - 1, i + 2);
            turns[i] = Math.atan2(out[b * 2 + 1] - out[a * 2 + 1], out[b * 2] - out[a * 2]);
        }
        return new Form(out, turns);
    }

    private static double distance(Form a, Form b, double limit) {
        double sum = 0;
        for (int i = 0; i < DOTS; i++) {
            double turn = Math.abs(a.turns[i] - b.turns[i]);
            turn = turn > Math.PI ? Math.PI * 2 - turn : turn;
            sum += Math.hypot(a.dots[i * 2] - b.dots[i * 2], a.dots[i * 2 + 1] - b.dots[i * 2 + 1]) + turn * 0.22;
            if (sum > limit * DOTS) {
                return 1e9;
            }
        }
        return sum / DOTS;
    }
}
