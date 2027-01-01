package io.github.ducklearnit.vaeloria.combat;

import io.github.ducklearnit.vaeloria.core.CombatData;
import io.github.ducklearnit.vaeloria.rpg.PlayerRpg;
import io.github.ducklearnit.vaeloria.rpg.RpgData;
import java.util.List;
import net.minecraft.world.entity.player.Player;

/** Người chơi đã học một nhánh tới đâu. Chạy được ở cả hai phía vì chỉ đọc {@link RpgData}. */
public final class Training {
    /** NONE: chỉ đánh thường và đòn nặng. SIDE: nghề phụ, hai chiêu đầu, yếu hơn, không tuyệt kỹ. MAIN: đủ cả. */
    public enum Rank { NONE, SIDE, MAIN }

    private static final int SIDE_SKILLS = 2;
    private static final float SIDE_POWER = 0.8f;

    private Training() {}

    public static Rank rank(RpgData data, CombatData.Style style) {
        return style == null || style.job() == null ? Rank.NONE : style.job().equals(data.job) ? Rank.MAIN : style.job().equals(data.side) ? Rank.SIDE : Rank.NONE;
    }

    /** Những chiêu riêng dùng được với nhánh này. */
    public static List<String> skills(RpgData data, CombatData.Style style) {
        Rank rank = rank(data, style);
        if (rank == Rank.NONE || style.skills() == null) {
            return List.of();
        }
        return rank == Rank.MAIN ? style.skills() : style.skills().subList(0, Math.min(SIDE_SKILLS, style.skills().size()));
    }

    /** Chiêu ở phím chiêu riêng: chiêu đã chọn nếu nhánh đang cầm có, không thì chiêu đầu, null là không có. */
    public static String slot(RpgData data, CombatData.Style style) {
        List<String> known = skills(data, style);
        return known.contains(data.skill) ? data.skill : known.isEmpty() ? null : known.get(0);
    }

    public static String ultimate(RpgData data, CombatData.Style style) {
        return rank(data, style) == Rank.MAIN && style.ultimate() != null ? style.ultimate() : CombatData.COMMON_ULTIMATE;
    }

    public static float power(Player player, CombatData.Style style) {
        return rank(PlayerRpg.get(player), style) == Rank.SIDE ? SIDE_POWER : 1;
    }

    /** Nội tại của nghề chính. */
    public static float trait(Player player, String key, float fallback) {
        CombatData.Job job = CombatData.JOBS.get(PlayerRpg.get(player).job);
        return job == null ? fallback : job.trait(key, fallback);
    }
}
