package io.github.ducklearnit.vaeloria.combat;

import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.core.Element;
import io.github.ducklearnit.vaeloria.mob.RpgMob;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.IntConsumer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Những chiêu kéo dài qua nhiều tick: vòng đèn, mưa tên, bão phép, cú lao. Tắt khi người thi triển chết hoặc rời đi. */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID)
final class Zones {
    private static final class Zone {
        final ServerPlayer player;
        final ServerLevel level;
        final int length;
        final IntConsumer step;
        int tick;

        Zone(ServerPlayer player, int length, IntConsumer step) {
            this.player = player;
            this.level = player.serverLevel();
            this.length = length;
            this.step = step;
        }
    }

    private static final List<Zone> ALL = new ArrayList<>();

    private Zones() {}

    /** Làm một việc sau {@code delay} tick, bỏ nếu người đó chết hay rời đi. */
    static void later(ServerPlayer player, int delay, Runnable work) {
        if (delay <= 0) {
            work.run();
            return;
        }
        start(player, delay, tick -> {
            if (tick == delay - 1) {
                work.run();
            }
        });
    }

    static void start(ServerPlayer player, int length, IntConsumer step) {
        ALL.add(new Zone(player, length, step));
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || ALL.isEmpty()) {
            return;
        }
        for (Zone zone : List.copyOf(ALL)) {
            if (zone.tick >= zone.length || !zone.player.isAlive() || zone.player.hasDisconnected() || zone.player.serverLevel() != zone.level) {
                ALL.remove(zone);
            } else {
                zone.step.accept(zone.tick++);
            }
        }
    }

    @SubscribeEvent
    public static void onStop(ServerStoppedEvent event) {
        ALL.clear();
    }

    /** Vòng sáng: đứng trong thì hồi mend mỗi giây, quái bị đốt power mỗi giây. Có shot thì treo hình đó ở giữa. */
    static void aura(Skills.Cast c) {
        ServerPlayer player = c.player();
        ServerLevel level = c.level();
        Vec3 at = player.position();
        double radius = c.arg("radius", 4);
        int time = c.ticks("time", 160);
        if (c.skill().shot() != null) {
            Shots.hang(player, c.skill().shot(), at.add(0, 2.1, 0), Vec3.ZERO, time);
        }
        start(player, time, tick -> {
            if (tick % 6 == 0) {
                io.github.ducklearnit.vaeloria.magic.Fx.at(level, io.github.ducklearnit.vaeloria.magic.Fx.Kind.PUFF, io.github.ducklearnit.vaeloria.core.Element.LIGHT, null, at.add(0, 0.5, 0), radius * 0.7);
            }
            if (tick % 20 == 0) {
                Care.party(level, at, radius + 0.3).forEach(friend -> Care.heal(player, friend, c.arg("mend", 0.035f) * c.boost()));
                if (c.arg("power", 0) > 0) {
                    Skills.around(player, at, radius, Strike.dot(c.arg("power", 0) * c.boost(), c.element()), 0);
                }
            }
        });
    }

    /** Lao thẳng, mỗi mục tiêu dính một lần. */
    static void dash(Skills.Cast c) {
        ServerPlayer player = c.player();
        Vec3 dir = PlayerCombat.flat(player);
        Set<Integer> struck = new HashSet<>();
        int time = c.ticks("time", 6);
        double speed = c.arg("speed", 1.15f);
        c.state().safeUntil = player.tickCount + c.ticks("safe", time + 3);
        start(player, time, tick -> {
            player.setDeltaMovement(dir.x * speed, Math.min(0.08, player.getDeltaMovement().y), dir.z * speed);
            player.hurtMarked = true;
            io.github.ducklearnit.vaeloria.magic.Fx.at(c.level(), io.github.ducklearnit.vaeloria.magic.Fx.Kind.PUFF, io.github.ducklearnit.vaeloria.core.Element.WIND, null, player.position().add(dir.x, 1, dir.z), 0.7);
            for (LivingEntity target : Skills.targets(player, player.position().add(dir.scale(0.6)), 1.8)) {
                if (struck.add(target.getId())) {
                    c.strike(1.7f).van(5).hit(player, target, 0);
                }
            }
            if (tick == time - 1) {
                player.setDeltaMovement(dir.x * 0.25, 0, dir.z * 0.25);
                player.hurtMarked = true;
            }
        });
    }

    /** Nhiều nhát quanh người, cách nhau every tick; nhát cuối nhân last. */
    static void whirl(Skills.Cast c) {
        ServerPlayer player = c.player();
        int hits = c.ticks("count", 4), every = c.ticks("every", 5);
        double reach = c.arg("reach", 4.6f);
        c.state().safeUntil = player.tickCount + c.ticks("safe", 0);
        start(player, (hits - 1) * every + 1, tick -> {
            if (tick % every != 0) {
                return;
            }
            boolean last = tick == (hits - 1) * every;
            io.github.ducklearnit.vaeloria.magic.Fx.at(c.level(), io.github.ducklearnit.vaeloria.magic.Fx.Kind.BURST, io.github.ducklearnit.vaeloria.core.Element.WIND, null, player.position().add(0, 0.8, 0), reach * (last ? 0.95 : 0.7));
            player.swing(net.minecraft.world.InteractionHand.MAIN_HAND, true);
            PlayerCombat.sound(player, SoundEvents.PLAYER_ATTACK_SWEEP, 0.9f, 1 + tick * 0.05f);
            Strike strike = c.strike(0.9f);
            Skills.around(player, player.position(), reach, last ? Strike.of(strike.power() * c.arg("last", 2)).poise(30).element(c.element()) : strike, last ? 1.5 : 0);
        });
    }

    /** Vùng phép ở chỗ đang nhìn: nổ rải rác nếu có scatter, hút quái nếu có pull, khóa chân nếu có freeze. */
    static void storm(Skills.Cast c) {
        ServerPlayer player = c.player();
        ServerLevel level = c.level();
        var random = player.getRandom();
        Element element = c.element();
        Vec3 at = Skills.ground(player, c.arg("range", 22));
        double radius = c.arg("radius", 4.5f), pull = c.arg("pull", 0), scatter = c.arg("scatter", 0);
        int every = c.ticks("every", 8), freeze = c.ticks("freeze", 0);
        io.github.ducklearnit.vaeloria.magic.PropEntity.rune(level, element == null ? Element.WIND : element, null, pull > 0 ? "swirl" : "zone", at, radius, 2, false, c.ticks("time", 60), 0);
        start(player, c.ticks("time", 60), tick -> {
            for (LivingEntity target : Skills.targets(player, at, radius + (pull > 0 ? 2 : 0))) {
                if (target instanceof RpgMob mob) {
                    Vec3 to = at.subtract(mob.position()).multiply(1, 0, 1);
                    if (pull > 0 && !mob.boss() && to.length() > 0.8) {
                        mob.setDeltaMovement(mob.getDeltaMovement().multiply(0.5, 1, 0.5).add(to.normalize().scale(pull)));
                    }
                    if (freeze > 0 && tick == 0) {
                        mob.woes().freeze(freeze);
                    }
                }
            }
            if (tick % every != 0) {
                return;
            }
            if (scatter > 0) {
                double a = random.nextDouble() * Math.PI * 2, r = tick == 0 ? 0 : Math.sqrt(random.nextDouble()) * radius;
                Skills.burst(player, at.add(Math.cos(a) * r, 0, Math.sin(a) * r), element, scatter, c.strike(0.85f), 0.3);
            } else {
                Skills.around(player, at, radius, c.strike(0.6f), 0);
            }
        });
    }

    /** Tên rơi xuống chỗ đang nhìn. Mũi tên chỉ để nhìn, sát thương tính theo nhịp. */
    static void rain(Skills.Cast c) {
        ServerPlayer player = c.player();
        ServerLevel level = c.level();
        var random = player.getRandom();
        Vec3 at = Skills.ground(player, c.arg("range", 30));
        double radius = c.arg("radius", 4.3f);
        start(player, c.ticks("time", 60), tick -> {
            for (int i = 0; i < 2; i++) {
                double a = random.nextDouble() * Math.PI * 2, r = Math.sqrt(random.nextDouble()) * radius;
                Vec3 from = at.add(Math.cos(a) * r, 9 + random.nextDouble() * 3, Math.sin(a) * r);
                if (level.getBlockState(net.minecraft.core.BlockPos.containing(from)).isAir()) {
                    PlayerArrow.fall(player, from);
                }
            }
            if (tick % 8 == 0) {
                io.github.ducklearnit.vaeloria.magic.Fx.at(level, io.github.ducklearnit.vaeloria.magic.Fx.Kind.PUFF, io.github.ducklearnit.vaeloria.core.Element.WIND, null, at.add(0, 0.3, 0), radius * 0.6);
                level.playSound(null, at.x, at.y, at.z, SoundEvents.ARROW_HIT, net.minecraft.sounds.SoundSource.PLAYERS, 1, 0.9f + random.nextFloat() * 0.3f);
                if (tick > 0) {
                    Skills.around(player, at, radius, c.strike(0.55f), 0);
                }
            }
        });
    }

    /** Thả nhiều hình của shot bay lên quanh người, chỉ để nhìn. */
    static void floats(Skills.Cast c) {
        var random = c.player().getRandom();
        int count = c.ticks("count", 14);
        for (int i = 0; i < count; i++) {
            double a = i * Math.PI * 2 / count, r = 1.6 + random.nextDouble() * 3.4;
            Shots.hang(c.player(), c.skill().shot(), c.player().position().add(Math.cos(a) * r, 0.4 + random.nextDouble(), Math.sin(a) * r),
                    new Vec3(0, 0.05 + random.nextDouble() * 0.05, 0), 90 + random.nextInt(50));
        }
    }
}
