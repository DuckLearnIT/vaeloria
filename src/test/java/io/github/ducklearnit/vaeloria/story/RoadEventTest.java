package io.github.ducklearnit.vaeloria.story;

import static org.junit.jupiter.api.Assertions.*;

import com.google.gson.Gson;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class RoadEventTest {
    private static final Set<String> AURELIA_REGIONS =
            Set.of("solbrook", "wheat", "willow", "maple", "windhill", "reedmarsh", "whitestone");
    private static final Set<String> VALID_KINDS = Set.of("actor", "anomaly", "ambient");
    private static final Set<String> VALID_POSES =
            Set.of("lantern", "read", "sit", "play_lute", "folded", "work", "sweep", "carry", "tend", "write", "grind", "guard");

    private static RoadEventRules.Book load() throws Exception {
        try (InputStream in = RoadEventTest.class.getResourceAsStream("/data/vaeloria/story/road_events.json")) {
            assertNotNull(in, "Thiếu road_events.json");
            return new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), RoadEventRules.Book.class);
        }
    }

    @Test
    void dataIsValidAndSkinsExist() throws Exception {
        var book = load();
        assertNotNull(book.events());
        assertTrue(book.events().size() >= 6);
        Set<String> ids = new HashSet<>();
        Path skinsDir = Path.of("src/main/resources/assets/vaeloria/textures/entity/npc");
        for (var e : book.events()) {
            assertTrue(ids.add(e.id()), "Trùng mã sự kiện: " + e.id());
            assertTrue(VALID_KINDS.contains(e.kind()), e.id() + " kind: " + e.kind());
            assertTrue(e.weight() > 0, e.id());
            assertFalse(e.regions().isEmpty(), e.id());
            for (String region : e.regions()) {
                assertTrue(AURELIA_REGIONS.contains(region), e.id() + " region lạ: " + region);
            }
            if ("actor".equals(e.kind())) {
                assertNotNull(e.actor(), e.id());
                assertTrue(VALID_POSES.contains(e.actor().pose()), e.id() + " pose lạ: " + e.actor().pose());
                assertTrue(Files.exists(skinsDir.resolve(e.actor().skin() + ".png")), e.id() + " thiếu skin: " + e.actor().skin());
            }
            assertNotNull(e.lines());
            assertFalse(e.lines().isEmpty(), e.id());
            for (var line : e.lines()) {
                assertFalse(line.text().isBlank(), e.id());
                assertTrue(line.text().length() <= 220, e.id() + " câu quá dài");
                assertFalse(line.text().contains("—"), e.id() + " tránh dùng gạch nối dài");
            }
        }
    }

    @Test
    void gatingRespectsTownCombatAndCooldown() throws Exception {
        var events = load().events();
        assertFalse(RoadEventRules.canTrigger(true, false, false, 10000, 0, "wheat", events));
        assertFalse(RoadEventRules.canTrigger(false, true, false, 10000, 0, "wheat", events));
        assertFalse(RoadEventRules.canTrigger(false, false, true, 10000, 0, "wheat", events));
        assertFalse(RoadEventRules.canTrigger(false, false, false, 500, 1000, "wheat", events));
        assertFalse(RoadEventRules.canTrigger(false, false, false, 10000, 0, "unknown_region", events));
        assertTrue(RoadEventRules.canTrigger(false, false, false, 10000, 0, "wheat", events));
    }

    @Test
    void picksEventsByTimeAndStoryFlags() throws Exception {
        var events = load().events();
        var night = RoadEventRules.pickEvent(events, "reedmarsh", Set.of("t:night", "morning")::contains, 0.01);
        assertNotNull(night);
        assertEquals("bong_ao_tro", night.id());

        var rain = RoadEventRules.pickEvent(events, "solbrook", Set.of("t:rain")::contains, 0.5);
        assertNotNull(rain);
        assertEquals("thuong_nhan_mac_mua", rain.id());

        var sealed = RoadEventRules.pickEvent(events, "whitestone", Set.of("seal_1")::contains, 0.5);
        assertNotNull(sealed);
        assertNotEquals("mach_ro_suong", sealed.id());
    }

    @Test
    void picksMostSpecificLineFirst() throws Exception {
        var events = load().events();
        var merchant = events.stream().filter(e -> e.id().equals("lu_khach_hoi_duong")).findFirst().orElseThrow();
        assertTrue(RoadEventRules.pickLine(merchant, Set.of("seal_1")::contains).contains("Bạch Thành"));
        assertTrue(RoadEventRules.pickLine(merchant, Set.of("dap_xong")::contains).contains("Bến Liễu"));
        assertTrue(RoadEventRules.pickLine(merchant, Set.of()::contains).contains("phía bắc"));
    }
}
