package io.github.ducklearnit.vaeloria.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
import java.util.function.Predicate;
import org.junit.jupiter.api.Test;

class StrokesTest {
    private static final int EACH = 400;

    /**
     * Giả một người vẽ tay: chọn một cách vẽ, bo góc, kéo lệch, nghiêng, tay run, vẽ hụt hoặc quá đầu nét, bút đi nhanh chậm,
     * to nhỏ tùy ý và có khi vẽ ngược chiều.
     */
    static double[] sketch(Glyph glyph, Random r, double mess) {
        double[] raw = glyph.forms.get(r.nextInt(glyph.forms.size()));
        List<double[]> p = new ArrayList<>();
        for (int i = 0; i + 3 < raw.length; i += 2) {
            double leg = Math.hypot(raw[i + 2] - raw[i], raw[i + 3] - raw[i + 1]);
            int n = Math.max(1, (int) Math.ceil(leg / 0.05));
            for (int k = 0; k < n; k++) {
                p.add(new double[] {raw[i] + (raw[i + 2] - raw[i]) * k / n, raw[i + 1] + (raw[i + 3] - raw[i + 1]) * k / n});
            }
        }
        p.add(new double[] {raw[raw.length - 2], raw[raw.length - 1]});
        for (int pass = 0; pass < 1 + r.nextInt(5); pass++) { // bo góc
            List<double[]> q = new ArrayList<>(p);
            for (int i = 1; i < p.size() - 1; i++) {
                q.set(i, new double[] {(p.get(i - 1)[0] + p.get(i)[0] + p.get(i + 1)[0]) / 3, (p.get(i - 1)[1] + p.get(i)[1] + p.get(i + 1)[1]) / 3});
            }
            p = q;
        }
        int cut = (int) (p.size() * 0.05 * mess * r.nextDouble());
        p = new ArrayList<>(p.subList(r.nextBoolean() ? cut : 0, p.size() - (r.nextBoolean() ? cut : 0)));
        double tilt = Math.toRadians((r.nextDouble() * 2 - 1) * 9 * mess), sx = 1 + (r.nextDouble() * 2 - 1) * 0.22 * mess, sy = 1 + (r.nextDouble() * 2 - 1) * 0.22 * mess;
        double skew = (r.nextDouble() * 2 - 1) * 0.12 * mess, size = Math.exp(r.nextDouble() * 4 - 2), ox = r.nextDouble() * 50, oy = r.nextDouble() * 50;
        double[] bend = {r.nextGaussian(), r.nextGaussian(), r.nextDouble() * 6, r.nextDouble() * 6};
        List<double[]> out = new ArrayList<>();
        for (int i = 0; i < p.size(); i++) {
            if (r.nextDouble() < 0.35) {
                continue;
            }
            double t = i / (double) p.size();
            double x = p.get(i)[0] * sx + p.get(i)[1] * skew + 0.05 * mess * bend[0] * Math.sin(t * 5 + bend[2]) + r.nextGaussian() * 0.012 * mess;
            double y = p.get(i)[1] * sy + 0.05 * mess * bend[1] * Math.sin(t * 5 + bend[3]) + r.nextGaussian() * 0.012 * mess;
            out.add(new double[] {(x * Math.cos(tilt) - y * Math.sin(tilt)) * size + ox, (x * Math.sin(tilt) + y * Math.cos(tilt)) * size + oy});
        }
        if (r.nextBoolean()) {
            java.util.Collections.reverse(out);
        }
        double[] flat = new double[out.size() * 2];
        for (int i = 0; i < out.size(); i++) {
            flat[i * 2] = out.get(i)[0];
            flat[i * 2 + 1] = out.get(i)[1];
        }
        return flat;
    }

    private static double right(Predicate<Glyph> group, double mess, String name) {
        Random r = new Random(7);
        int good = 0, all = 0;
        float scores = 0;
        Map<String, Integer> wrong = new TreeMap<>();
        for (Glyph glyph : Glyph.values()) {
            for (int i = 0; i < EACH && group.test(glyph); i++) {
                Strokes.Result result = Strokes.read(sketch(glyph, r, mess), group);
                all++;
                if (result.glyph() == glyph && result.ok()) {
                    good++;
                    scores += result.score();
                } else {
                    wrong.merge(glyph.title + " -> " + (result.ok() ? result.glyph().title : "hỏng"), 1, Integer::sum);
                }
            }
        }
        System.out.printf("%s, méo %.1f: đúng %.2f%%, độ chuẩn trung bình %.2f, nhầm %s%n", name, mess, 100.0 * good / all, scores / good, wrong);
        return good / (double) all;
    }

    @Test
    void messyStrokesAreStillReadInsideTheirGroup() {
        Predicate<Glyph> shape = g -> !g.element;
        assertTrue(right(g -> g.element, 1, "Nét hệ") > 0.99);
        assertTrue(right(shape, 1, "Nét hình") > 0.99);
        assertTrue(right(g -> g.element, 2, "Nét hệ") > 0.93);
        assertTrue(right(shape, 2, "Nét hình") > 0.93);
        right(g -> g != Glyph.SPREAD, 1, "Gộp cả hai nhóm, bỏ nét Lan");
    }

    @Test
    void directionMattersButDrawingBackwardsDoesNot() {
        double[] v = {0, 0, 10, 24, 20, 0}, back = {20, 0, 10, 24, 0, 0}, roof = {0, 24, 10, 0, 20, 24};
        assertEquals(Glyph.FALL, Strokes.read(v, g -> !g.element).glyph());
        assertEquals(Glyph.FALL, Strokes.read(back, g -> !g.element).glyph());
        assertEquals(Glyph.RISE, Strokes.read(roof, g -> !g.element).glyph());
        assertNotEquals(Glyph.WALL, Strokes.read(new double[] {0, 0, 0, 10, 0, 20}, g -> !g.element).glyph());
    }

    @Test
    void cleanStrokesScoreHigherThanMessyOnes() {
        Random r = new Random(3);
        for (Glyph glyph : Glyph.values()) {
            float clean = Strokes.read(glyph.shape(), g -> g.element == glyph.element).score(), messy = 0;
            for (int i = 0; i < 50; i++) {
                messy += Strokes.read(sketch(glyph, r, 1.5), g -> g.element == glyph.element).score() / 50;
            }
            assertTrue(clean > 0.97, glyph + " vẽ chuẩn chỉ được " + clean);
            assertTrue(messy < clean - 0.05, glyph + " vẽ méo vẫn được " + messy);
        }
    }

    @Test
    void scribblesAreRejected() {
        Random r = new Random(11);
        int passed = 0;
        for (int i = 0; i < 300; i++) {
            double[] mess = new double[60];
            double x = 0, y = 0;
            for (int k = 0; k < 30; k++) {
                mess[k * 2] = x += r.nextGaussian() * 10;
                mess[k * 2 + 1] = y += r.nextGaussian() * 10;
            }
            passed += Strokes.read(mess, g -> g.element).ok() ? 1 : 0;
        }
        System.out.println("Nguệch ngoạc mà vẫn được nhận: " + passed + "/300");
        assertTrue(passed < 30);
        assertEquals(null, Strokes.read(new double[] {1, 1, 1, 1}, g -> true));
    }
}
