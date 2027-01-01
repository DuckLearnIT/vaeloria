package io.github.ducklearnit.vaeloria.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

class SpotsTest {
    private static final Vec3 FEET = new Vec3(10, 64, 10);

    /** Con quái đứng quay mặt về phía nam (+z), người bắn đứng phía nam. */
    private static Spots.Hit shoot(String body, double side, double up, float yaw) {
        return Spots.of(body, 1).hit(FEET, yaw, new Vec3(10 + side, 64 + up, 20), new Vec3(10 + side, 64 + up, 5), 0);
    }

    @Test
    void humanPartsAreWhereTheyLookLikeTheyAre() {
        assertEquals(Spots.Spot.HEAD, shoot("human", 0, 1.93, 0).spot());
        assertEquals(Spots.Spot.EYE, shoot("human", 0.1, 1.74, 0).spot());
        assertEquals(Spots.Spot.BODY, shoot("human", 0, 1.1, 0).spot());
        assertEquals(Spots.Spot.GAP, shoot("human", 0, 1.47, 0).spot());
        assertEquals(Spots.Spot.LEG, shoot("human", 0.1, 0.4, 0).spot());
        assertNull(shoot("human", 0.9, 1.1, 0));
    }

    @Test
    void weaponArmIsOnTheMobsOwnRight() {
        // quay mặt về nam thì tay phải của nó ở phía tây, tức x nhỏ hơn
        assertEquals(Spots.Spot.ARM, shoot("human", -0.37, 1.1, 0).spot());
        assertEquals(Spots.Spot.ARM, shoot("human", 0.37, 1.1, 180).spot());
        assertEquals(Spots.Spot.BODY, shoot("human", 0.37, 1.1, 0).spot());
    }

    @Test
    void backOfTheHeadHasNoEyes() {
        assertEquals(Spots.Spot.HEAD, shoot("human", 0.1, 1.74, 180).spot());
    }

    @Test
    void theSickStagCarriesItsCrystalAboveTheHead() {
        assertEquals(Spots.Spot.CORE, shoot("sick_stag", 0, 2.45, 0).spot());
        assertEquals(Spots.Spot.HEAD, shoot("sick_stag", 0, 1.85, 0).spot());
        assertNull(shoot("stag", 0, 2.45, 0));
    }

    @Test
    void beastsUseTheirOwnShape() {
        assertEquals(Spots.Spot.HEAD, shoot("stag", 0, 1.85, 0).spot());
        assertTrue(shoot("stag", 0.2, 0.5, 0).spot() == Spots.Spot.FORE);
        assertEquals(Spots.Spot.LEG, shoot("stag", 0.2, 0.5, 180).spot());
        assertEquals(Spots.Spot.WING, Spots.of("iron_hawk", 1).hit(FEET, 0, new Vec3(0, 65.4, 9.9), new Vec3(20, 65.4, 9.9), 0).spot());
    }
}
