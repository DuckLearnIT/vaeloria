package io.github.ducklearnit.vaeloria.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class BreathTest {
    private static final Breath LONG = Breath.of("truong_cung");

    @Test
    void ringIsWideBeforeTheStringIsFull() {
        assertTrue(LONG.ring(0, 0) > LONG.ring(LONG.draw(), 0));
        assertTrue(LONG.ring(LONG.draw(), 0) > 0.95f);
    }

    @Test
    void ringShrinksToNothingHalfABreathAfterFullDraw() {
        int best = LONG.draw() + LONG.breath() / 2;
        assertTrue(LONG.perfect(best, 0));
        assertFalse(LONG.perfect(LONG.draw(), 0));
        int window = 0;
        for (int i = LONG.draw(); i < LONG.draw() + LONG.breath(); i++) {
            window += LONG.perfect(i, 0) ? 1 : 0;
        }
        assertTrue(window >= 6 && window <= 12, "cửa sổ " + window);
    }

    @Test
    void armsGetTiredAfterTwoBreaths() {
        int first = LONG.draw() + LONG.breath() / 2, fourth = first + 3 * LONG.breath();
        assertTrue(LONG.ring(fourth, 0) > LONG.ring(first, 0) + 0.15f);
        assertFalse(LONG.perfect(fourth, 0));
    }

    @Test
    void secondSmallestIsCountedApart() {
        int first = LONG.draw() + LONG.breath() / 2;
        assertEquals(1, LONG.turn(first));
        assertEquals(2, LONG.turn(first + LONG.breath()));
        assertEquals(0, LONG.turn(LONG.draw() - 3));
    }

    @Test
    void practiceMakesTheWindowWider() {
        int edge = LONG.draw() + LONG.breath() / 2 - 5;
        assertFalse(LONG.perfect(edge, 0));
        assertTrue(LONG.perfect(edge, 4));
    }
}
