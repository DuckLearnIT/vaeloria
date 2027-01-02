package io.github.ducklearnit.vaeloria.magic;

import io.github.ducklearnit.vaeloria.combat.PlayerCombat;
import io.github.ducklearnit.vaeloria.combat.Skills;
import io.github.ducklearnit.vaeloria.combat.Strike;
import io.github.ducklearnit.vaeloria.core.Element;
import io.github.ducklearnit.vaeloria.mob.RpgMob;
import io.github.ducklearnit.vaeloria.mob.Woes;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Một lần phóng phép: phép nào, mạnh bao nhiêu, rộng bao nhiêu, lệch bao nhiêu. Mọi sát thương của phép đi qua đây. */
final class Weave {
    final ServerPlayer player;
    final String id;
    final Spell spell;
    final Element element;
    /** Nhân với sát thương. */
    final float force;
    /** Nhân với bán kính và chiều dài. */
    final float size;
    /** Độ lệch tính bằng độ. */
    final float shake;
    private final List<String[]> woes = new ArrayList<>();
    private boolean useful;
    private boolean conducted;
    private int strikes;

    Weave(ServerPlayer player, String id, float force, float size, float shake) {
        this.player = player;
        this.id = id;
        this.spell = Spell.ALL.get(id);
        this.element = spell.element();
        this.force = force;
        this.size = size;
        this.shake = shake;
        if (spell.woes() != null && !spell.woes().isBlank()) {
            for (String woe : spell.woes().split(" ")) {
                woes.add(woe.split(":"));
            }
        }
    }

    ServerLevel level() {
        return player.serverLevel();
    }

    float arg(String key, float fallback) {
        return spell.arg(key, fallback);
    }

    int ticks(String key, int fallback) {
        return Math.round(spell.arg(key, fallback));
    }

    double radius(String key, float fallback) {
        return spell.arg(key, fallback) * size;
    }

    /** Hệ của đòn: phép hòa hệ đổi qua lại giữa hai hệ theo từng đòn. */
    private Element now() {
        return spell.other() != null && strikes % 2 == 1 ? spell.other() : element;
    }

    /** Phép đã được việc, tính một lần cho thành thạo. */
    void help() {
        if (!useful) {
            useful = true;
            Magic.practise(player, id);
        }
    }

    boolean hit(LivingEntity target, float power, double push) {
        return hit(target, power, push, true);
    }

    /** @param full false là đòn nhịp của vùng phép: ít Vân, ít choáng */
    boolean hit(LivingEntity target, float power, double push, boolean full) {
        Strike strike = Strike.of(power * force).element(now()).poise(arg("poise", power >= 2 ? 22 : 11) * (full ? 1 : 0.35f)).van(full && !useful ? PlayerCombat.rangedVan(player, target, 8) : 0);
        strikes++;
        boolean struck = strike.hit(player, target, push);
        if (struck) {
            if (spell.other() != null && target instanceof RpgMob mob && full) {
                mob.woes().touch(player, now());
            }
            afflict(target);
            if (!useful && arg("leech", 0) > 0) {
                io.github.ducklearnit.vaeloria.combat.Care.heal(player, player, arg("leech", 0));
            }
            help();
            if (element == Element.THUNDER && !conducted) {
                conducted = true;
                Ops.conduct(this, target);
            }
        }
        return struck;
    }

    void afflict(LivingEntity target) {
        if (!(target instanceof RpgMob mob) || !mob.isAlive()) {
            return;
        }
        Woes on = mob.woes();
        for (String[] woe : woes) {
            float n = Float.parseFloat(woe[1]);
            int ticks = Math.round(n);
            switch (woe[0]) {
                case "root" -> on.root(ticks);
                case "freeze" -> on.freeze(ticks);
                case "stun" -> on.stun(ticks);
                case "slow" -> on.slow(ticks, 1);
                case "wet" -> on.wet(ticks);
                case "daze" -> on.daze(ticks);
                case "lose" -> on.lose(ticks);
                case "crack" -> on.crack(ticks);
                case "lift" -> on.lift(woe.length > 2 ? Integer.parseInt(woe[2]) : 30, n);
                case "bleed" -> on.dot(player, Element.WIND, 0.14f * force, ticks);
                case "seed" -> on.dot(player, Element.WOOD, 0.2f * force, ticks);
                case "burn" -> on.dot(player, Element.FIRE, 0.2f * force, ticks);
                case "shock" -> on.dot(player, Element.THUNDER, 0.18f * force, ticks);
                default -> throw new IllegalArgumentException(id + ": trạng thái lạ " + woe[0]);
            }
        }
    }

    /** Phép trúng càng đông thì mỗi con nhận càng ít: bốn con chịu tổng cộng chừng hai lần rưỡi một con. */
    static float shared(int targets) {
        return targets < 2 ? 1 : (float) Math.pow(targets, -0.35);
    }

    int area(Vec3 at, double radius, float power, double push) {
        return area(at, radius, power, push, true);
    }

    int area(Vec3 at, double radius, float power, double push, boolean full) {
        int struck = 0;
        List<LivingEntity> targets = Skills.targets(player, at, radius);
        for (LivingEntity target : targets) {
            struck += hit(target, power * shared(targets.size()), push, full) ? 1 : 0;
        }
        return struck;
    }

    /** Chỗ đang ngắm trên mặt đất, lệch theo độ chuẩn của nét. */
    Vec3 aim(double range) {
        Vec3 at = Skills.ground(player, range);
        double off = shake * 0.09;
        return at.add((player.getRandom().nextDouble() - 0.5) * 2 * off, 0, (player.getRandom().nextDouble() - 0.5) * 2 * off);
    }

    Vec3 look() {
        return player.getLookAngle();
    }

    Vec3 flat() {
        return PlayerCombat.flat(player);
    }

    void sound(Vec3 at, String sound, float volume, float pitch) {
        level().playSound(null, at.x, at.y, at.z, net.minecraft.sounds.SoundEvent.createVariableRangeEvent(net.minecraft.resources.ResourceLocation.parse(sound)), SoundSource.PLAYERS, volume, pitch);
    }
}
