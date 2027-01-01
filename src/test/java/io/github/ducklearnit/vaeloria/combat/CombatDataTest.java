package io.github.ducklearnit.vaeloria.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.ducklearnit.vaeloria.combat.Training.Rank;
import io.github.ducklearnit.vaeloria.core.CombatData;
import io.github.ducklearnit.vaeloria.core.Element;
import io.github.ducklearnit.vaeloria.rpg.RpgData;
import java.util.List;
import org.junit.jupiter.api.Test;

class CombatDataTest {
    private static final CombatData.Style STAFF = new CombatData.Style("Trượng", "phap_su", "shot", 3, 1, 10, 0, null, 6, 12, "x", null, "element", null,
            List.of("a", "b", "c"), "u", null);

    @Test
    void everyReferenceInTheDataExists() {
        assertEquals(List.of(), CombatData.problems(Skills.runs()));
    }

    @Test
    void mainJobGetsEverythingAndSideJobOnlyTheBasics() {
        RpgData data = new RpgData();
        assertEquals(Rank.NONE, Training.rank(data, STAFF));
        assertNull(Training.slot(data, STAFF));
        assertEquals(CombatData.COMMON_ULTIMATE, Training.ultimate(data, STAFF));
        data.job = "kiem_si";
        data.side = "phap_su";
        assertEquals(List.of("a", "b"), Training.skills(data, STAFF));
        assertEquals(CombatData.COMMON_ULTIMATE, Training.ultimate(data, STAFF));
        data.skill = "c";
        assertEquals("a", Training.slot(data, STAFF));
        data.job = "phap_su";
        assertEquals("c", Training.slot(data, STAFF));
        assertEquals("u", Training.ultimate(data, STAFF));
    }

    @Test
    void progressSurvivesSavingAndOldSavesStillLoad() {
        RpgData data = new RpgData();
        data.job = "kiem_si";
        data.side = "tri_lieu";
        data.skill = "tra_don";
        data.mastery.put("lieu_kiem", 37);
        RpgData copy = new RpgData();
        copy.load(data.save());
        assertEquals("kiem_si", copy.job);
        assertEquals("tri_lieu", copy.side);
        assertEquals("tra_don", copy.skill);
        assertEquals(37, copy.mastery.get("lieu_kiem"));
        var old = data.save();
        List.of("job", "side", "skill", "mastery").forEach(old::remove);
        copy.load(old);
        assertEquals("", copy.job);
        assertTrue(copy.mastery.isEmpty());
    }

    @Test
    void elementsBeatEachOtherInACircle() {
        for (Element element : java.util.List.of(Element.FIRE, Element.ICE, Element.WIND)) {
            assertEquals(1, element.against(Element.THUNDER));
            assertEquals(1, Element.WATER.against(element));
            assertEquals(1.25, element.against(element.next()));
            assertEquals(0.8, element.next().against(element));
            assertEquals(1, element.against(null));
        }
    }
}
