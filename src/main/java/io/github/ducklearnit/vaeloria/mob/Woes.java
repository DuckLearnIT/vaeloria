package io.github.ducklearnit.vaeloria.mob;

import io.github.ducklearnit.vaeloria.combat.Strike;
import io.github.ducklearnit.vaeloria.combat.Training;
import io.github.ducklearnit.vaeloria.core.Balance;
import io.github.ducklearnit.vaeloria.core.Element;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Trạng thái xấu trên một con quái. Giữ chân, đóng băng, choáng và nhấc bổng đều đi qua {@link #control}:
 * boss không bao giờ bị khóa mà chỉ chậm đi, tinh anh bị ngắn hơn, và dùng liên tiếp thì mỗi lần một ngắn.
 */
public final class Woes {
    private static final int FATIGUE = 240;
    private static final double WEARY = 0.55;

    private static final class Dot {
        float power;
        int left;
        ServerPlayer by;
    }

    private final RpgMob mob;
    private final Map<Element, Dot> dots = new EnumMap<>(Element.class);
    private int wetUntil;
    private int dazeUntil;
    private int lostUntil;
    private int crackUntil;
    private int rootUntil;
    private int frozenUntil;
    private int markUntil;
    private int liftUntil;
    private int oilUntil;
    private Vec3 leash;
    private double leashLong;
    private int leashUntil;
    private int tired;
    private int tiredUntil;
    /** Đang bị đóng băng mà dính đòn nặng thì vỡ: đau thêm một lần rồi hết băng. */
    private boolean brittle;

    Woes(RpgMob mob) {
        this.mob = mob;
    }

    private int now() {
        return mob.tickCount;
    }

    public boolean wet() {
        return now() < wetUntil;
    }

    public boolean dazed() {
        return now() < dazeUntil;
    }

    /** Không thấy ai ở xa hơn ba khối. */
    public boolean lost() {
        return now() < lostUntil;
    }

    public boolean cracked() {
        return now() < crackUntil;
    }

    public boolean marked() {
        return now() < markUntil;
    }

    public boolean frozen() {
        return now() < frozenUntil;
    }

    public boolean rooted() {
        return now() < rootUntil || frozen();
    }

    /** @return số tick khống chế thật sự được tính, 0 là không ăn thua */
    public int control(int ticks) {
        if (mob.boss()) {
            slow(Math.min(80, ticks), 0);
            return 0;
        }
        tired = now() < tiredUntil ? tired + 1 : 0;
        tiredUntil = now() + FATIGUE;
        int real = (int) (ticks * (mob.kind().rank == Balance.Rank.ELITE ? 0.55 : 1) * Math.pow(WEARY, tired));
        return real < 6 ? 0 : real;
    }

    public void slow(int ticks, int level) {
        mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, level, false, false));
    }

    public void freeze(int ticks) {
        int real = control(wet() ? ticks * 5 / 4 : ticks);
        if (real > 0) {
            frozenUntil = now() + real;
            brittle = true;
            mob.cancelMove();
        }
    }

    public void root(int ticks) {
        int real = control(ticks);
        rootUntil = real > 0 ? now() + real : rootUntil;
    }

    public void stun(int ticks) {
        int real = control(ticks);
        if (real > 0) {
            mob.stun(real);
        }
    }

    /** Nhấc bổng: quái nhẹ bay lên, tinh anh chỉ hẫng chân. */
    public void lift(int ticks, double up) {
        int real = control(ticks);
        if (real > 0) {
            boolean heavy = mob.kind().rank == Balance.Rank.ELITE || mob.getBbWidth() > 1.4f;
            mob.setDeltaMovement(mob.getDeltaMovement().x, heavy ? up * 0.45 : up, mob.getDeltaMovement().z);
            mob.hurtMarked = true;
            mob.cancelMove();
            liftUntil = now() + (heavy ? real / 2 : real);
        }
    }

    public void daze(int ticks) {
        dazeUntil = Math.max(dazeUntil, now() + (mob.boss() ? ticks / 3 : ticks));
    }

    public void lose(int ticks) {
        if (!mob.boss()) {
            lostUntil = Math.max(lostUntil, now() + ticks);
        }
    }

    public void wet(int ticks) {
        wetUntil = Math.max(wetUntil, now() + ticks);
        dots.remove(Element.FIRE);
    }

    /** Dính dầu: gặp lửa thì bùng lên. */
    public void oil(int ticks) {
        oilUntil = now() + ticks;
    }

    public boolean oiled() {
        return now() < oilUntil;
    }

    /** Buộc vào một chỗ bằng dây. Boss kéo đứt dây nên chỉ chậm đi. */
    public void leash(Vec3 at, double length, int ticks) {
        int real = control(ticks);
        if (real > 0) {
            leash = at;
            leashLong = length;
            leashUntil = now() + real;
        }
    }

    public void crack(int ticks) {
        crackUntil = Math.max(crackUntil, now() + ticks);
    }

    public void mark(int ticks) {
        markUntil = now() + ticks;
        mob.setGlowingTag(true);
    }

    /** Vết thương theo giây. Cùng hệ thì lấy vết nặng hơn chứ không cộng dồn. */
    public void dot(ServerPlayer by, Element element, float power, int seconds) {
        if (element == Element.FIRE && wet()) {
            wetUntil = 0;
            return;
        }
        Dot dot = dots.computeIfAbsent(element, e -> new Dot());
        dot.power = dot.left > 0 ? Math.max(dot.power, power) : power;
        dot.left = Math.max(dot.left, seconds);
        dot.by = by;
    }

    /** Dính một đòn mang hệ. */
    public void touch(ServerPlayer by, Element element) {
        float longer = Training.trait(by, "status", 1);
        switch (element) {
            case FIRE -> {
                boolean oily = oiled();
                oilUntil = 0;
                dot(by, element, oily ? 0.3f : 0.15f, Math.round((oily ? 5 : 3) * longer));
                if (oily) {
                    io.github.ducklearnit.vaeloria.magic.Fx.at((ServerLevel) mob.level(), io.github.ducklearnit.vaeloria.magic.Fx.Kind.PUFF, Element.FIRE, null, mob.position().add(0, mob.getBbHeight() * 0.5, 0), 2);
                }
            }
            case WIND -> dot(by, element, 0.11f, Math.round(4 * longer));
            case ICE -> slow(Math.round(60 * longer), mob.boss() ? 0 : 1);
            case WATER -> wet(160);
            default -> { }
        }
    }

    /** Hệ số sát thương theo trạng thái đang mang. Ướt mà gặp sét thì cháy hết nước, nên không cộng dồn được. */
    public double factor(Element element, float poise) {
        double factor = (marked() ? 1.2 : 1) * (cracked() ? 1.18 : 1);
        if (element == Element.THUNDER && wet()) {
            wetUntil = 0;
            factor *= 1.3;
        } else if (element == Element.FIRE && wet()) {
            factor *= 0.85;
        } else if (element == Element.LIGHT && mob.kind().undead()) {
            factor *= 1.25;
        } else if (element == Element.THUNDER && mob.kind().iron()) {
            factor *= 1.15;
        }
        if (brittle && frozen() && poise >= 18) {
            brittle = false;
            frozenUntil = 0;
            factor *= 1.35;
            io.github.ducklearnit.vaeloria.magic.Fx.at((ServerLevel) mob.level(), io.github.ducklearnit.vaeloria.magic.Fx.Kind.BURST, Element.ICE, null, mob.position().add(0, 0.2, 0), 1.6);
        }
        return factor;
    }

    void tick() {
        ServerLevel level = (ServerLevel) mob.level();
        if (markUntil > 0 && !marked()) {
            markUntil = 0;
            mob.setGlowingTag(false);
        }
        if (rooted()) {
            mob.getNavigation().stop();
            Vec3 v = mob.getDeltaMovement();
            mob.setDeltaMovement(v.x * 0.2, Math.min(v.y, 0), v.z * 0.2);
        }
        if (now() < leashUntil) {
            Vec3 off = mob.position().subtract(leash).multiply(1, 0, 1);
            if (off.length() > leashLong) { // dây căng thì bị giật lại
                Vec3 back = off.normalize().scale(-0.16 * Math.min(3, off.length() - leashLong + 0.6));
                mob.setDeltaMovement(mob.getDeltaMovement().multiply(0.2, 1, 0.2).add(back.x, 0, back.z));
                mob.hurtMarked = true;
            }
        }
        boolean up = now() < liftUntil;
        if (mob.isNoGravity() != up && !mob.isNoAi()) {
            mob.setNoGravity(up);
        }
        if (up) {
            mob.setDeltaMovement(mob.getDeltaMovement().multiply(0.8, 0.86, 0.8));
            mob.fallDistance = 0;
        }
        if (now() % 6 == 0) {
            if (frozen() || mob.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)) {
                show(level, Element.ICE, frozen() ? 1.4 : 0.7);
            }
            if (wet()) {
                show(level, Element.WATER, 0.6);
            }
            if (dazed() || lost()) {
                show(level, Element.LIGHT, 0.5);
            }
            dots.forEach((element, dot) -> {
                if (dot.left > 0) {
                    show(level, element, 0.7);
                }
            });
        }
        if (now() % 20 == 0) {
            dots.forEach((element, dot) -> {
                if (dot.left > 0 && mob.isAlive() && dot.by != null && !dot.by.hasDisconnected() && dot.by.level() == level) {
                    dot.left--;
                    Strike.dot(dot.power, element).hit(dot.by, mob, 0);
                }
            });
        }
    }

    private void show(ServerLevel level, Element element, double size) {
        io.github.ducklearnit.vaeloria.magic.Fx.at(level, io.github.ducklearnit.vaeloria.magic.Fx.Kind.PUFF, element, null, mob.position().add(0, mob.getBbHeight() * 0.6, 0), size * (0.6 + mob.getBbWidth() * 0.5));
    }
}
