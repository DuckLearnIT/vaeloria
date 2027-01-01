package io.github.ducklearnit.vaeloria.core;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ArtTest {
    private static final List<String> STYLES = List.of("truong_kiem", "lieu_kiem", "kiem_rut_vo", "song_kiem", "dai_kiem");

    @Test
    void everyWeaponHasEightArtsAndOneUltimate() {
        for (String style : STYLES) {
            assertEquals(8, Art.of(style).size(), style);
            assertNotNull(Art.ultimate(style), style);
        }
        for (String style : new String[] {"khien_bua", "khien_giao", "gang_sat", "xich_chuy", "riu_chien"}) {
            assertEquals(8, Art.of(style).size(), style);
            assertNotNull(Art.ultimate(style), style);
        }
        assertEquals(135, Art.ALL.size());
    }

    /** Hai chiêu cùng loại kiếm không trùng chuỗi, và không chuỗi nào nằm ở đuôi chuỗi khác nên không cướp của nhau. */
    @Test
    void noSequenceStealsAnother() {
        for (String style : STYLES) {
            List<Art> arts = Art.of(style);
            Set<String> seen = new HashSet<>();
            for (Art art : arts) {
                assertTrue(seen.add(art.keys()), art.id());
                for (Art other : arts) {
                    assertFalse(other != art && other.keys().contains(art.keys()), art.id() + " nằm trong " + other.id());
                }
            }
        }
    }

    @Test
    void everySequenceCanBeTypedFromScratch() {
        for (String style : STYLES) {
            Set<String> known = new HashSet<>();
            Art.of(style).forEach(a -> known.add(a.id()));
            for (Art art : Art.of(style)) {
                String typed = "";
                for (int i = 0; i < art.keys().length(); i++) {
                    typed += art.keys().charAt(i);
                    Art found = Art.match(style, typed, known);
                    assertEquals(i == art.keys().length() - 1 ? art : null, found, art.id() + " lúc gõ " + typed);
                }
            }
        }
    }

    @Test
    void unknownArtsDoNotFire() {
        assertNull(Art.match("truong_kiem", "TPB", Set.of()));
        assertEquals("tam_lien_tram", Art.match("truong_kiem", "TPTPB", Set.of("tam_lien_tram")).id());
    }

    @Test
    void flickGivesTheDirectionTheMouseWent() {
        assertEquals(Cut.LEFT, Cut.read(-14, 3));
        assertEquals(Cut.RIGHT, Cut.read(9, -2));
        assertEquals(Cut.DOWN, Cut.read(2, 11));
        assertEquals(Cut.UP, Cut.read(-3, -12));
        assertEquals(Cut.THRUST, Cut.read(1.2, -0.8));
    }

    /** Tay rung nhẹ lúc ngắm không được thành nhát chém, còn vẩy vừa phải thì phải ra hướng. */
    @Test
    void smallTremorIsNotAFlick() {
        assertEquals(Cut.THRUST, Cut.read(2.4, 1.5));
        assertEquals(Cut.RIGHT, Cut.read(5, 0));
    }

    @Test
    void rhythm() {
        assertEquals(1, Beat.power(12, 12, 0), 1e-6);
        assertEquals(1, Beat.power(30, 12, 0), 1e-6);
        assertTrue(Beat.power(6, 12, 0) < 0.5);
        assertTrue(Beat.power(11, 12, 0) > 0.85);
        assertTrue(Beat.power(12, 12, 4) < 0.8, "bấm loạn nhiều lần thì yếu dần");
        assertTrue(Beat.power(12, 12, 99) >= 0.65, "nhưng không bao giờ vô dụng");
        assertTrue(Beat.perfect(12, 12, 0));
        assertTrue(Beat.perfect(15, 12, 0));
        assertFalse(Beat.perfect(8, 12, 0));
        assertFalse(Beat.perfect(22, 12, 0));
    }

    /** Bấm gấp đôi nhịp không được lợi hơn đánh đúng nhịp. */
    @Test
    void mashingIsNeverBetter() {
        double steady = 1 / 12.0;
        for (int gap = 5; gap < 12; gap++) {
            assertTrue(Beat.power(gap, 12, 3) / gap < steady, "cách " + gap);
        }
    }

    @Test
    void duellingNeverNeedsTheMouseToBeExact() {
        for (Cut cut : Cut.values()) {
            assertEquals(cut, Cut.of(cut.key));
        }
        assertNull(Cut.of('x'));
    }
}
