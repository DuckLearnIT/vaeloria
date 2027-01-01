package io.github.ducklearnit.vaeloria.magic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.ducklearnit.vaeloria.core.Glyph;
import io.github.ducklearnit.vaeloria.core.Strokes;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class SpellTest {
    @Test
    void everyElementHasEveryShape() {
        assertEquals(100, Spell.ALL.size());
        for (Glyph element : Glyph.values()) {
            for (Glyph shape : Glyph.values()) {
                if (element.element && !shape.element) {
                    assertNotNull(Spell.find(List.of(element), shape), element + " " + shape);
                }
            }
        }
        assertEquals(20, Spell.ALL.values().stream().filter(Spell::fused).count());
    }

    /** Vẽ đúng nét mẫu theo thứ tự trong Sổ phép thì phải ra đúng phép đó, kể cả phép hòa hệ. */
    @Test
    void drawingTheBookStrokesGivesTheSpell() {
        Spell.ALL.forEach((id, spell) -> {
            List<Glyph> strokes = new ArrayList<>(spell.elements().stream().map(e -> Glyph.valueOf(e.toUpperCase())).sorted(java.util.Comparator.comparing(k -> k != Glyph.WIND)).toList());
            strokes.add(spell.glyph());
            List<Glyph> read = new ArrayList<>();
            for (Glyph glyph : strokes) {
                int count = read.size();
                read.add(Strokes.read(glyph.shape(), g -> Magic.allowed(read, g, count == 1)).glyph());
            }
            assertEquals(strokes, read, id);
            assertEquals(id, Spell.find(read.subList(0, read.size() - 1), read.get(read.size() - 1)));
        });
    }

    @Test
    void personalSignsSurviveSavingAndStayDistinct() {
        double[] sign = {0, 0, 10, -14, 20, 0, 30, -14, 40, 0, 40, 20};
        double[] same = Arrays.stream(sign).map(v -> v * 1.3 + 4).toArray();
        double[] packed = Strokes.unpack(Strokes.pack(sign, 32));
        assertTrue(Strokes.likeness(same, packed) > 0.9, "giống " + Strokes.likeness(same, packed));
        assertTrue(Strokes.likeness(Glyph.LIGHT.shape(), packed) < 0.5);
    }

    @Test
    void masteryNeverMakesDamageMuchHigher() {
        assertTrue(Magic.neatness(1) <= 1.25f && Magic.neatness(0) >= 0.75f);
        assertTrue(Weave.shared(4) * 4 < 2.6f);
    }
}
