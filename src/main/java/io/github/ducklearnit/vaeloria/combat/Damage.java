package io.github.ducklearnit.vaeloria.combat;

import io.github.ducklearnit.vaeloria.core.Balance;
import io.github.ducklearnit.vaeloria.core.CombatData;
import io.github.ducklearnit.vaeloria.item.GearItem;
import io.github.ducklearnit.vaeloria.mob.MobKind;
import io.github.ducklearnit.vaeloria.mob.RpgMob;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import io.github.ducklearnit.vaeloria.platform.AttackEntityEvent;
import io.github.ducklearnit.vaeloria.platform.CriticalHitEvent;
import io.github.ducklearnit.vaeloria.platform.Event;
import io.github.ducklearnit.vaeloria.platform.EventPriority;
import io.github.ducklearnit.vaeloria.platform.LivingAttackEvent;
import io.github.ducklearnit.vaeloria.platform.LivingDamageEvent;
import io.github.ducklearnit.vaeloria.platform.LivingHurtEvent;
import io.github.ducklearnit.vaeloria.platform.LivingKnockBackEvent;
import io.github.ducklearnit.vaeloria.platform.SubscribeEvent;
import io.github.ducklearnit.vaeloria.rpg.PlayerRpg;
import io.github.ducklearnit.vaeloria.story.Quests;
import io.github.ducklearnit.vaeloria.world.Continent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Thay hoàn toàn công thức sát thương gốc bằng công thức ở {@link Balance}. */
public final class Damage {
    private static final double CRIT = 0.05;
    /** Đòn thường vừa đánh có đủ lực không: 1 là đủ hồi. */
    private static float charge = 1;

    private Damage() {}

    public static double playerAttack(Player player) {
        ItemStack held = player.getMainHandItem();
        int level = PlayerRpg.get(player).level;
        return held.getItem() instanceof GearItem gear && gear.weapon()
                ? Balance.attack(level, gear.gearTier(), gear.grade(held)) : Balance.attack(level, held.isEmpty() && Strike.current != null ? 1 : 0, 0);
    }

    public static double playerDefense(Player player) {
        ItemStack worn = player.getItemBySlot(EquipmentSlot.CHEST);
        int level = PlayerRpg.get(player).level;
        return worn.getItem() instanceof GearItem gear && !gear.weapon()
                ? Balance.defense(level, gear.gearTier(), gear.grade(worn)) : Balance.defense(level, 0, 0);
    }

    @SubscribeEvent
    public static void onAttack(AttackEntityEvent event) {
        CombatData.Style style = PlayerCombat.style(event.getEntity());
        if (style != null && !style.melee() || Blade.held(event.getEntity()) != null) { // kiếm đi qua Blade
            event.setCanceled(true); // đòn thường của vũ khí bắn xa đi qua PlayerCombat
            return;
        }
        charge = event.getEntity().getAttackStrengthScale(0.5f);
    }

    /** Bỏ đòn chí mạng khi nhảy của game gốc. */
    @SubscribeEvent
    public static void onVanillaCrit(CriticalHitEvent event) {
        if (!plain(event.getEntity())) {
            event.setResult(Event.Result.DENY);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onIncoming(LivingAttackEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return;
        }
        RpgMob.MobHit hit = RpgMob.MobHit.current;
        if (hit == null) {
            return;
        }
        PlayerCombat.state(player).fightUntil = player.tickCount + 160;
        int held = PlayerCombat.dodging(player) ? 0 : Bulwark.block(player, hit);
        if (held > 0) {
            event.setCanceled(held == 1);
            return;
        }
        int guard = PlayerCombat.dodging(player) ? 0 : Blade.parry(player, hit);
        if (guard > 0) {
            event.setCanceled(true);
            if (guard == 2) {
                PlayerCombat.perfect(player, PlayerCombat.state(player), hit.mob());
                hit.mob().parriedBy(player);
            }
            return;
        }
        if (Hunt.sliding(player) && (hit.move().shape() == MobKind.Shape.SHOT || hit.move().parry())) {
            event.setCanceled(true);
            return;
        }
        if (PlayerCombat.dodging(player)) {
            event.setCanceled(true);
            VaeloriaNetwork.send(player, new VaeloriaNetwork.Effect("dodge", player.getId(), 0));
            PlayerCombat.dodged(player);
            Blade.slipped(player, hit.mob());
        } else if (hit.move().parry() && PlayerCombat.parried(player, hit.mob()) || PlayerCombat.guarded(player, hit)) {
            event.setCanceled(true);
            hit.mob().parriedBy(player);
        } else if (io.github.ducklearnit.vaeloria.magic.Magic.struck(player, hit.mob())) {
            event.setCanceled(true);
        } else {
            Blade.struck(player);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onHurt(LivingHurtEvent event) {
        LivingEntity target = event.getEntity();
        if (event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return;
        }
        if (target instanceof Player player) {
            RpgMob.MobHit hit = RpgMob.MobHit.current;
            if (hit != null) {
                event.setAmount((float) Balance.damage(hit.mob().attackValue() * hit.move().power(), playerDefense(player)) * PlayerCombat.shelter(player) * Blade.stance(player) * Bulwark.sheltered(player, hit.mob()));
            } else if (Continent.is(player.level())) {
                // Ngã, lửa, chết đuối: giữ đúng tỉ lệ so với 20 máu của game gốc.
                event.setAmount(event.getAmount() * player.getMaxHealth() / 20);
            }
            return;
        }
        if (event.getSource().getEntity() instanceof ServerPlayer player && event.getSource().getDirectEntity() == player && (target instanceof RpgMob || !plain(player))) {
            fromPlayer(event, player, target);
        }
    }

    /** Ở thế giới thường, đồ của game gốc (kiếm gỗ, rìu kim cương) giữ nguyên sát thương của nó. */
    private static boolean plain(Player player) {
        return Strike.current == null && PlayerCombat.style(player) == null && !Continent.is(player.level());
    }

    /** Thế giới thường: người có nhiều máu hơn 20 nên đòn phải nhân lên, nhân sau giáp để giáp của game gốc vẫn chặn đúng phần của nó. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onPlainDamage(LivingDamageEvent event) {
        if (event.getEntity() instanceof Player player && RpgMob.MobHit.current == null && !Continent.is(player.level()) && !event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            event.setAmount(event.getAmount() * player.getMaxHealth() / 20);
        }
    }

    private static void fromPlayer(LivingHurtEvent event, ServerPlayer player, LivingEntity target) {
        PlayerCombat.State state = PlayerCombat.state(player);
        CombatData.Style style = PlayerCombat.style(player);
        boolean bare = style == null;
        Strike strike = Strike.current;
        boolean basic = strike == null;
        float answer = Training.trait(player, "riposte", 1);
        boolean riposte = basic && answer > 1 && state.riposteUntil > player.tickCount;
        if (basic) {
            float power = PlayerCombat.combo(player, state, style) * (0.25f + 0.75f * charge * charge) * (bare ? 1 : style.power()) * (riposte ? answer : 1);
            strike = Strike.of(power).poise(bare ? 10 : style.poise()).van(charge > 0.6f ? 8 : 0);
        }
        if (riposte) {
            state.riposteUntil = 0;
            io.github.ducklearnit.vaeloria.magic.Fx.at(player.serverLevel(), io.github.ducklearnit.vaeloria.magic.Fx.Kind.HIT, io.github.ducklearnit.vaeloria.core.Element.LIGHT, null, target.position().add(0, target.getBbHeight() * 0.6, 0), 1);
            Quests.event(player, "riposte", "any");
        }
        boolean crit = riposte || !strike.pulse() && player.getRandom().nextDouble() < CRIT;
        double defense = target instanceof RpgMob mob ? Balance.mobDefense(mob.level_()) : 0;
        // Chiêu và phép nhân thẳng hệ số, để nhiều đòn nhỏ cộng lại bằng đúng một đòn lớn cùng hệ số.
        double amount = (basic ? Balance.damage(playerAttack(player) * strike.power(), defense) : Balance.damage(playerAttack(player), defense) * strike.power()) * (crit ? 1.5 : 1);
        if (strike.weak()) {
            amount *= Training.trait(player, "weak", 1.5f);
            Quests.event(player, "headshot", "any");
        }
        if (target instanceof RpgMob mob) {
            boolean open = mob.kind() == MobKind.GUARDIAN && mob.phase() == 3;
            amount *= mob.stunned() ? open ? 2.5 : 1.5 : open ? 1.15 : 1;
            amount *= mob.woes().factor(strike.element(), strike.poise());
            double matchup = strike.element() == null ? 1 : strike.element().against(mob.kind().element());
            amount *= matchup;
            if (strike.poise() > 0) {
                mob.addPoise(strike.poise() * Training.trait(player, "poise", 1));
            }
            PlayerCombat.gainVan(player, strike.van());
            if (!bare && !strike.pulse()) { // dùng nhiều thì thuần tay
                PlayerRpg.get(player).mastery.merge(((GearItem) player.getMainHandItem().getItem()).styleId(), 1, Integer::sum);
            }
            String label = Strike.note != null ? Strike.note : crit ? "crit" : strike.weak() ? "weak" : strike.element() != null ? "e" + strike.element().ordinal() + (matchup > 1 ? "+" : "") : "hit";
            VaeloriaNetwork.send(player, new VaeloriaNetwork.Effect(label, target.getId(), (float) amount));
            amount /= mob.toughness();
        } else {
            amount = Math.min(amount, target.getMaxHealth());
        }
        event.setAmount((float) amount);
        if (!strike.pulse() && target instanceof RpgMob) {
            io.github.ducklearnit.vaeloria.magic.Ops.share(player, target, strike.power());
        }
        if (basic && !bare && style.splash() > 0 && charge > 0.6f) { // vũ khí nặng: kẻ đứng sát mục tiêu cũng dính một phần
            Strike splash = Strike.of(strike.power() * style.splash()).poise(8);
            Skills.targets(player, target.position(), 1.9).stream().filter(other -> other != target).forEach(other -> splash.hit(player, other, 0.3));
        }
    }

    /** Vết cháy, chảy máu và ánh đèn không xô quái đi. */
    @SubscribeEvent
    public static void onKnockback(LivingKnockBackEvent event) {
        if (Strike.current != null && Strike.current.pulse() || event.getEntity() instanceof Player player && (Blade.braced(player) || Bulwark.rooted(player))) {
            event.setCanceled(true);
        } else if (Strike.current != null && Strike.current.poise() < 10) { // nhát nhẹ không xô quái ra khỏi tầm kiếm
            event.setStrength(event.getStrength() * 0.3f);
        }
    }
}
