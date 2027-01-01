package io.github.ducklearnit.vaeloria.combat;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TracksTest {
    /** Bước nào cũng gần đều nhau và bước cuối sát ổ, để mũi bàn chân luôn dẫn tới con vật. */
    private static void walk(float[] points, double x, double z) {
        assertTrue(points.length >= 20);
        for (int i = 2; i < points.length; i += 2) {
            double step = Math.hypot(points[i] - points[i - 2], points[i + 1] - points[i - 1]);
            assertTrue(step > 0.6 && step < 3.4, "bước " + i / 2 + " dài " + step);
        }
        assertTrue(Math.hypot(points[points.length - 2] - x, points[points.length - 1] - z) < 11);
        assertTrue(Math.hypot(points[0] - x, points[1] - z) > 40);
    }

    @Test
    void everyLairGetsAWalkableTrail() {
        for (int i = 0; i < 60; i++) {
            walk(Tracks.path("enc_maple_wolf_" + i, 100, -200, null), 100, -200);
        }
    }

    @Test
    void theTrialFollowsItsOwnPoints() {
        float[] via = {300, 612, 320, 642, 334, 686, 350, 700};
        float[] points = Tracks.path("enc_huou_benh", 358, 708, via);
        walk(points, 358, 708);
        assertTrue(Math.hypot(points[0] - 300, points[1] - 612) < 1);
        assertArrayEquals(points, Tracks.path("enc_huou_benh", 358, 708, via));
    }
}
