package io.github.ducklearnit.vaeloria.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class BalanceTest {
    private static int hits(double health, double damage) {
        return (int) Math.ceil(health / damage - 1e-9);
    }

    @Test
    void hitsToKillAndDieMatchTheDesignAtEveryLevel() {
        for (int level = 1; level <= Balance.MAX_LEVEL; level++) {
            int tier = Balance.tierFor(level);
            double hit = Balance.damage(Balance.attack(level, tier, 0), Balance.mobDefense(level));
            double def = Balance.defense(level, tier, 0);
            int kill = hits(Balance.mobHealth(level, Balance.Rank.NORMAL), hit);
            int normal = hits(Balance.health(level), Balance.damage(Balance.mobAttack(level, Balance.Rank.NORMAL), def));
            int elite = hits(Balance.health(level), Balance.damage(Balance.mobAttack(level, Balance.Rank.ELITE), def));
            int boss = hits(Balance.health(level), Balance.damage(Balance.mobAttack(level, Balance.Rank.BOSS), def));
            assertTrue(kill >= 4 && kill <= 5, "hạ quái thường ở cấp " + level + ": " + kill);
            assertTrue(normal >= 5 && normal <= 7, "quái thường hạ bạn ở cấp " + level + ": " + normal);
            assertTrue(elite >= 4 && elite <= 5, "tinh anh hạ bạn ở cấp " + level + ": " + elite);
            assertTrue(boss >= 3 && boss <= 4, "boss hạ bạn ở cấp " + level + ": " + boss);
        }
    }

    @Test
    void fullUpgradeIsFifteenPercent() {
        assertEquals(1.15, Balance.attack(10, 1, 5) / Balance.attack(10, 1, 0), 1e-9);
    }

    @Test
    void betterGearNeverHurts() {
        for (int tier = 1; tier <= 4; tier++) {
            assertTrue(Balance.damage(100, Balance.defense(20, tier, 0)) < Balance.damage(100, Balance.defense(20, tier - 1, 0)));
        }
    }
}
