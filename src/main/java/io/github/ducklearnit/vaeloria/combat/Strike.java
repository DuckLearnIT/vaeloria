package io.github.ducklearnit.vaeloria.combat;

import io.github.ducklearnit.vaeloria.core.Element;
import io.github.ducklearnit.vaeloria.mob.RpgMob;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

/**
 * Một đòn đặc biệt của người chơi (chém lan, phép, tên), để {@link Damage} đọc.
 *
 * @param power   hệ số so với một đòn thường
 * @param van     Vân nhận được khi trúng quái
 * @param poise   điểm choáng gây ra, đòn thường là 10
 * @param element hệ của đòn, null là không có hệ
 * @param weak    trúng điểm yếu
 * @param pulse   vết cháy, chảy máu hay ánh đèn: không đẩy lùi, không chí mạng
 */
public record Strike(float power, int van, float poise, Element element, boolean weak, boolean pulse) {
    static Strike current;
    /** Nhãn riêng của con số sát thương, null là như thường. */
    static String note;
    /** Bật khi có đòn trúng; người ra chiêu tự xóa trước khi dùng. */
    public static boolean landed;

    public static Strike of(float power) {
        return new Strike(power, 0, power > 2 ? 25 : 10, null, false, false);
    }

    public static Strike dot(float power, Element element) {
        return new Strike(power, 0, 0, element, false, true);
    }

    public Strike van(int amount) {
        return new Strike(power, amount, poise, element, weak, pulse);
    }

    public Strike poise(float amount) {
        return new Strike(power, van, amount, element, weak, pulse);
    }

    public Strike element(Element value) {
        return new Strike(power, van, poise, value, weak, pulse);
    }

    public Strike weak(boolean value) {
        return new Strike(power, van, poise, element, value, pulse);
    }

    /** Ra đòn lên một mục tiêu. Đẩy lùi {@code push} tính từ chỗ người chơi. */
    public boolean hit(ServerPlayer player, LivingEntity target, double push) {
        if (!PlayerCombat.canHit(player, target)) {
            return false;
        }
        Strike before = current;
        current = this;
        try {
            target.invulnerableTime = 0;
            boolean struck = target.hurt(player.damageSources().playerAttack(player), 1);
            if (struck && element != null && !pulse && target instanceof RpgMob mob) {
                mob.woes().touch(player, element);
                io.github.ducklearnit.vaeloria.story.Quests.event(player, "element", element.id());
            }
            if (struck && push > 0) {
                target.knockback(push * 0.5, player.getX() - target.getX(), player.getZ() - target.getZ());
            }
            landed |= struck && !pulse;
            return struck;
        } finally {
            current = before;
        }
    }
}
