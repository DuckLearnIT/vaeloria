package io.github.ducklearnit.vaeloria.core;

/** Công thức cân bằng, thuần Java. Số đòn mục tiêu lấy theo bảng 2.3 của bản thiết kế. */
public final class Balance {
    public static final int MAX_LEVEL = 45;
    private static final int[] WEAPON = {10, 28, 55, 85};
    private static final int[] ARMOR = {10, 30, 54, 85};

    /** Độ khó của quái: số đòn thường người chơi đúng cấp cần để hạ nó, và số đòn nó cần để hạ người chơi. */
    public enum Rank {
        NORMAL(5, 5.6), ELITE(16, 4.4), BOSS(60, 3.6);

        final double toKill;
        final double toDie;

        Rank(double toKill, double toDie) {
            this.toKill = toKill;
            this.toDie = toDie;
        }
    }

    private Balance() {}

    public static int health(int level) {
        return 100 + 8 * (level - 1);
    }

    public static int tierFor(int level) {
        return level < 13 ? 1 : level < 23 ? 2 : level < 35 ? 3 : 4;
    }

    /** @param tier 0 là tay không; plus là nấc rèn từ 0 đến 5. */
    public static double attack(int level, int tier, int plus) {
        return (12 + 1.2 * (level - 1) + (tier == 0 ? 0 : WEAPON[tier - 1])) * (1 + 0.03 * plus);
    }

    public static double defense(int level, int tier, int plus) {
        return (10 + level - 1 + (tier == 0 ? 0 : ARMOR[tier - 1])) * (1 + 0.03 * plus);
    }

    public static double damage(double attack, double defense) {
        return attack <= 0 ? 0 : attack * attack / (attack + defense);
    }

    public static double mobDefense(int level) {
        return defense(level, tierFor(level), 0) * 0.5;
    }

    public static double mobHealth(int level, Rank rank) {
        return damage(attack(level, tierFor(level), 0), mobDefense(level)) * (rank.toKill - 0.5);
    }

    /** Công của quái sao cho người chơi đúng cấp, đúng bậc giáp gục sau đúng số đòn mục tiêu. */
    public static double mobAttack(int level, Rank rank) {
        double wanted = health(level) / (rank.toDie - 0.4), def = defense(level, tierFor(level), 0);
        return (wanted + Math.sqrt(wanted * wanted + 4 * wanted * def)) / 2;
    }

    /** Kinh nghiệm cần để từ cấp này lên cấp kế. */
    public static int xpToNext(int level) {
        return (int) Math.round(60 * Math.pow(level, 1.35) + 40);
    }

    public static int mobXp(int level, Rank rank) {
        return (int) Math.round((6 + level * 1.6) * switch (rank) {
            case NORMAL -> 1;
            case ELITE -> 6;
            case BOSS -> 20;
        });
    }
}
