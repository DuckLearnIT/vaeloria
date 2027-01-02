package io.github.ducklearnit.vaeloria.combat;

import io.github.ducklearnit.vaeloria.combat.Blade.State;
import io.github.ducklearnit.vaeloria.core.Art;
import io.github.ducklearnit.vaeloria.core.Cut;
import io.github.ducklearnit.vaeloria.core.Element;
import io.github.ducklearnit.vaeloria.magic.Fx;
import io.github.ducklearnit.vaeloria.mob.RpgMob;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;

/** Bốn mươi chiêu và năm tuyệt kỹ của Kiếm Sĩ. Số liệu ở arts.json, ở đây là cách ra đòn. */
final class Forms {
    /** Một lần ra chiêu. {@code k} gộp nhịp, độ sắc, nghề phụ và lực rút hay lực tích. */
    record Form(ServerPlayer player, State s, Art art, Cut cut, float k) {
        ServerLevel level() {
            return player.serverLevel();
        }

        float power() {
            return art.arg("power", 1) * k * (1 + 0.02f * Blade.rank(player, art));
        }

        float poise() {
            return art.arg("poise", 10);
        }

        Vec3 look() {
            return PlayerCombat.flat(player);
        }

        boolean hit(LivingEntity target, float power, double push) {
            return hit(target, power, poise(), push);
        }

        boolean hit(LivingEntity target, float power, float poise, double push) {
            return target.isAlive() && Blade.hit(player, s, art.style(), target, cut, power, poise, push, 0);
        }

        /** Diễn nhát của chiêu. */
        void show(Cut way, int hand, int flags, float reach, int time) {
            Blade.show(player, art.style(), way, hand, 4 | flags | (art.name().equals(Art.ALL.get(art.id()).name()) ? 0 : 64), reach, time, art.id());
        }

        List<LivingEntity> ahead(double reach, double cone) {
            return Blade.path(player, reach, cone);
        }
    }

    interface Run {
        /** @return số quái trúng ngay lúc ra chiêu */
        int go(Form f);
    }

    private static final Map<String, Run> RUNS = new HashMap<>();

    private Forms() {}

    static Set<String> names() {
        return RUNS.keySet();
    }

    static int perform(ServerPlayer player, State s, Art art, Cut cut, float k) {
        Form f = new Form(player, s, art, cut, k);
        int struck = RUNS.get(art.id()).go(f);
        if (struck > 0) {
            PlayerCombat.gainVan(player, art.ultimate() ? 0 : Blade.van(art.style()) + 2);
            Blade.practise(player, art);
        }
        if (!art.ultimate()) {
            io.github.ducklearnit.vaeloria.story.Quests.event(player, "skill", art.id());
        }
        return struck;
    }

    private static void sound(Form f, net.minecraft.sounds.SoundEvent sound, float volume, float pitch) {
        PlayerCombat.sound(f.player, sound, volume, pitch);
    }

    private static void swoosh(Form f, float pitch) {
        sound(f, SoundEvents.PLAYER_ATTACK_SWEEP, 0.8f, pitch);
        sound(f, SoundEvents.PLAYER_ATTACK_STRONG, 0.5f, pitch * 1.1f);
    }

    /** Con chính diện chịu {@code main}, các con khác trong đường lưỡi chịu {@code rest}; trả về những con trúng. */
    private static List<LivingEntity> strike(Form f, double reach, double cone, float main, float rest, double push, int delay, java.util.function.Consumer<LivingEntity> after) {
        List<LivingEntity> path = f.ahead(reach, cone);
        List<LivingEntity> struck = path.isEmpty() ? List.of() : rest <= 0 ? List.of(path.get(0)) : List.copyOf(path.subList(0, Math.min(7, path.size())));
        Zones.later(f.player, delay, () -> {
            for (int i = 0; i < struck.size(); i++) {
                if (f.hit(struck.get(i), i == 0 ? main : rest, i == 0 ? f.poise() : f.poise() * 0.6f, push) && after != null) {
                    after.accept(struck.get(i));
                }
            }
        });
        Blade.wound(f.player, f.s, struck, main);
        return struck;
    }

    private static void mob(LivingEntity target, java.util.function.Consumer<RpgMob> work) {
        if (target instanceof RpgMob mob && mob.isAlive()) {
            work.accept(mob);
        }
    }

    private static void push(ServerPlayer player, Vec3 way) {
        player.setDeltaMovement(way);
        player.hurtMarked = true;
    }

    /** Chờ tới lúc chạm đất rồi mới nện. */
    private static void slam(Form f, double up, double ahead, Runnable land) {
        Vec3 look = f.look();
        push(f.player, new Vec3(look.x * ahead, up, look.z * ahead));
        f.s.busyUntil = f.player.tickCount + 14;
        int[] done = {0};
        Zones.start(f.player, 24, tick -> {
            f.player.fallDistance = 0;
            if (tick == 7) {
                f.player.setDeltaMovement(f.player.getDeltaMovement().multiply(1, 0, 1).add(0, -0.9, 0));
                f.player.hurtMarked = true;
            }
            if (done[0] == 0 && tick > 5 && (f.player.onGround() || tick == 23)) {
                done[0] = 1;
                f.s.busyUntil = f.player.tickCount + 3;
                land.run();
            }
        });
    }

    private static void quake(Form f, Vec3 at, double radius) {
        Fx.send(f.level(), Fx.Kind.QUAKE, null, null, at, at, radius, 0, f.player);
        sound(f, SoundEvents.GENERIC_EXPLODE.value(), 0.4f, 1.3f);
        sound(f, SoundEvents.ANVIL_LAND, 0.25f, 0.6f);
    }

    private static List<LivingEntity> around(Form f, Vec3 at, double radius) {
        return Skills.targets(f.player, at, radius);
    }

    private static final Cut[] ORDER = {Cut.LEFT, Cut.RIGHT, Cut.DOWN, Cut.UP, Cut.THRUST};

    static {
        // ---- trường kiếm
        RUNS.put("tam_lien_tram", f -> {
            f.show(Cut.DOWN, 0, 8, 3.8f, 14);
            swoosh(f, 0.9f);
            return strike(f, 3.8, 0.7, f.power(), f.power() * 0.4f, 0.5, 2, null).size();
        });
        RUNS.put("pha_thu", f -> {
            f.show(Cut.THRUST, 0, 8, 4.4f, 13);
            swoosh(f, 1.3f);
            List<LivingEntity> path = f.ahead(4.3, 0.8);
            if (path.isEmpty()) {
                return 0;
            }
            LivingEntity one = path.get(0);
            float more = one instanceof RpgMob mob && Edge.armored(mob.kind()) ? f.art.arg("armor", 1) : 1;
            Zones.later(f.player, 2, () -> {
                f.hit(one, f.power() * more, 0.4);
                mob(one, m -> {
                    m.foil();
                    m.breakOpen(14);
                });
            });
            Blade.wound(f.player, f.s, List.of(one), f.power());
            return 1;
        });
        RUNS.put("hoi_phong", f -> {
            f.show(Cut.LEFT, 0, 2, f.art.arg("reach", 3.9f), 13);
            swoosh(f, 1.05f);
            return strike(f, f.art.arg("reach", 3.9f), -1, f.power(), f.power(), 0.6, 2, null).size();
        });
        RUNS.put("nang_nguyet", f -> {
            f.show(Cut.UP, 0, 8, 3.7f, 14);
            swoosh(f, 1.2f);
            return strike(f, 3.6, 0.7, f.power(), f.power() * 0.5f, 0, 2, t -> mob(t, m -> m.woes().lift(f.art.ticks("lift", 14), 0.55))).size();
        });
        RUNS.put("xuyen_tam", f -> {
            double reach = f.art.arg("reach", 5.2f);
            f.show(Cut.THRUST, 0, 8, (float) reach, 13);
            swoosh(f, 1.4f);
            Vec3 look = f.look();
            f.player.push(look.x * 0.3, 0, look.z * 0.3);
            f.player.hurtMarked = true;
            return strike(f, reach, 0.93, f.power(), f.power() * 0.85f, 0.3, 2, null).size();
        });
        RUNS.put("ha_son", f -> {
            f.show(Cut.DOWN, 0, 24, 4, 22);
            slam(f, 0.5, 0.28, () -> {
                Vec3 at = f.player.position().add(f.look().scale(1.4));
                quake(f, at, f.art.arg("radius", 2.4f));
                List<LivingEntity> near = f.ahead(3.8, 0.4);
                Set<LivingEntity> struck = new HashSet<>();
                if (!near.isEmpty() && f.hit(near.get(0), f.power(), 0.5)) {
                    struck.add(near.get(0));
                }
                around(f, at, f.art.arg("radius", 2.4f)).stream().filter(struck::add).forEach(t -> f.hit(t, f.power() * 0.45f, 0.5));
            });
            return f.ahead(5.5, 0.5).size();
        });
        RUNS.put("cat_gan", f -> {
            f.show(Cut.LEFT, 0, 16, 3.6f, 13);
            swoosh(f, 1.5f);
            return strike(f, 3.6, 0.3, f.power(), f.power() * 0.45f, 0, 2, t -> mob(t, m -> {
                m.woes().slow(m.boss() ? 40 : f.art.ticks("slow", 80), m.boss() ? 0 : 2);
                Fx.at(f.level(), Fx.Kind.HIT, null, null, m.position().add(0, 0.25, 0), 0.6);
            })).size();
        });
        RUNS.put("thu_kiem", f -> {
            f.show(Cut.UP, 0, 0, 3.6f, 14);
            swoosh(f, 1.3f);
            int n = strike(f, 3.6, 0.7, f.power(), f.power() * 0.3f, 0.3, 1, null).size();
            Vec3 back = f.look().scale(-f.art.arg("back", 0.75f));
            Zones.later(f.player, 3, () -> {
                push(f.player, new Vec3(back.x, 0.16, back.z));
                Fx.send(f.level(), Fx.Kind.STEP, null, null, f.player.position(), f.player.position().add(back), 1, 0, f.player);
            });
            PlayerCombat.State body = PlayerCombat.state(f.player);
            body.stamina = Math.min(PlayerCombat.MAX_STAMINA, body.stamina + f.art.arg("rest", 30));
            body.safeUntil = Math.max(body.safeUntil, f.player.tickCount + 6);
            return n;
        });
        RUNS.put("bach_quang", f -> {
            f.s.busyUntil = f.player.tickCount + 24;
            PlayerCombat.state(f.player).safeUntil = f.player.tickCount + 24;
            sound(f, SoundEvents.TRIDENT_RIPTIDE_1.value(), 0.7f, 1.5f);
            Zones.start(f.player, 21, tick -> {
                if (tick % 4 != 0 || tick / 4 >= 5) {
                    return;
                }
                int i = tick / 4;
                boolean last = i == 4;
                Form now = new Form(f.player, f.s, f.art, ORDER[i], f.k);
                now.show(ORDER[i], 0, last ? 8 : 0, last ? 6 : f.art.arg("reach", 4.2f), last ? 14 : 5);
                swoosh(f, 1.1f + i * 0.12f);
                strike(now, last ? 6 : f.art.arg("reach", 4.2f), last ? 0.85 : 0.1, now.power() * (last ? f.art.arg("last", 1.6f) : 1), now.power() * (last ? 1 : 0.7f), last ? 1.1 : 0, 1, null);
            });
            return f.ahead(4.5, 0).size();
        });

        // ---- liễu kiếm
        RUNS.put("lieu_ru", f -> {
            List<LivingEntity> path = f.ahead(5, 0.3);
            f.show(Cut.THRUST, 0, 0, 4.2f, 10);
            swoosh(f, 1.7f);
            if (path.isEmpty()) {
                return 0;
            }
            LivingEntity one = path.get(0);
            Vec3 behind = one.position().subtract(one instanceof RpgMob m ? m.facing().scale(1.6 + m.getBbWidth() / 2) : f.look().scale(-1.8));
            boolean slipped = one.getBbWidth() < 2.5 && f.player.level().noCollision(f.player, f.player.getDimensions(f.player.getPose()).makeBoundingBox(behind));
            if (slipped) {
                Fx.send(f.level(), Fx.Kind.TRAIL, Element.WIND, null, f.player.position(), f.player.position(), 1, 8, f.player);
                Vec3 to = one.position().subtract(behind);
                f.player.teleportTo(f.level(), behind.x, behind.y, behind.z, (float) Math.toDegrees(Math.atan2(to.z, to.x)) - 90, f.player.getXRot());
                PlayerCombat.state(f.player).safeUntil = Math.max(PlayerCombat.state(f.player).safeUntil, f.player.tickCount + 5);
            }
            Zones.later(f.player, 2, () -> f.hit(one, f.power() * (slipped ? 1 : 0.85f), 0));
            return 1;
        });
        RUNS.put("to_lieu", f -> {
            f.show(Cut.THRUST, 0, 0, 4.4f, 11);
            swoosh(f, 1.8f);
            List<LivingEntity> path = f.ahead(4.4, 0.75);
            if (path.isEmpty()) {
                return 0;
            }
            LivingEntity one = path.get(0);
            float more = one instanceof RpgMob m && Edge.armored(m.kind()) ? f.art.arg("armor", 1.3f) : 1;
            Zones.later(f.player, 2, () -> f.hit(one, f.power() * more, 0));
            return 1;
        });
        RUNS.put("mua_bui", f -> {
            int count = f.art.ticks("count", 6);
            f.s.busyUntil = f.player.tickCount + count * 2;
            Zones.start(f.player, count * 2, tick -> {
                if (tick % 2 == 0) {
                    f.show(Cut.THRUST, tick / 2 % 2, 1, 4.2f, 4);
                    sound(f, SoundEvents.PLAYER_ATTACK_SWEEP, 0.4f, 1.7f + tick * 0.03f);
                    List<LivingEntity> path = f.ahead(4.2, 0.75);
                    if (!path.isEmpty()) {
                        f.hit(path.get(0), f.power(), 0);
                    }
                }
            });
            return f.ahead(4.4, 0.7).size();
        });
        RUNS.put("lui_bong", f -> {
            f.show(Cut.THRUST, 0, 8, 5, 12);
            swoosh(f, 1.5f);
            List<LivingEntity> path = f.ahead(5.2, 0.75);
            if (path.isEmpty()) {
                return 0;
            }
            LivingEntity one = path.get(0);
            boolean rushing = one instanceof RpgMob m && m.winding() && m.move().shape() == io.github.ducklearnit.vaeloria.mob.MobKind.Shape.CHARGE;
            Zones.later(f.player, 1, () -> {
                f.hit(one, f.power() * (rushing ? f.art.arg("charge", 1.5f) : 1), 0.8);
                if (rushing) {
                    mob(one, RpgMob::foil);
                }
            });
            if (rushing) {
                f.s.counterUntil = f.player.tickCount + 6;
            }
            return 1;
        });
        RUNS.put("canh_cong", f -> disarm(f, Cut.UP));
        RUNS.put("gio_luon", f -> {
            Vec3 look = f.look();
            f.show(Cut.LEFT, 0, 0, f.art.arg("reach", 4.6f), 11);
            swoosh(f, 1.6f);
            List<LivingEntity> path = f.ahead(f.art.arg("reach", 4.6f), 0.4);
            List<LivingEntity> two = List.copyOf(path.subList(0, Math.min(2, path.size())));
            push(f.player, new Vec3(look.x * 0.95, 0.12, look.z * 0.95));
            PlayerCombat.state(f.player).safeUntil = Math.max(PlayerCombat.state(f.player).safeUntil, f.player.tickCount + 6);
            Fx.send(f.level(), Fx.Kind.TRAIL, Element.WIND, null, f.player.position(), f.player.position(), 1, 8, f.player);
            Zones.later(f.player, 3, () -> two.forEach(t -> f.hit(t, f.power(), 0)));
            return two.size();
        });
        RUNS.put("ran_nuoc", f -> disarm(f, Cut.RIGHT));
        RUNS.put("diem_mach", f -> {
            f.show(Cut.THRUST, 0, 8, 4.2f, 12);
            swoosh(f, 1.9f);
            return strike(f, 4.2, 0.78, f.power(), 0, 0, 2, t -> mob(t, m -> {
                m.foil();
                m.woes().stun(f.art.ticks("stun", 30));
            })).size();
        });
        RUNS.put("ngan_to", f -> {
            f.s.silkUntil = f.player.tickCount + f.art.ticks("time", 80);
            Fx.send(f.level(), Fx.Kind.LINES, null, null, f.player.position().add(0, 1, 0), f.player.position(), 2.4, 1, f.player);
            sound(f, SoundEvents.AMETHYST_BLOCK_CHIME, 1, 1.6f);
            return silk(f.player, f.s);
        });

        // ---- kiếm rút vỏ: k là lực rút
        RUNS.put("nhat_tram", f -> {
            f.show(Cut.LEFT, 0, 8, f.art.arg("reach", 5), 14);
            sound(f, SoundEvents.TRIDENT_THROW.value(), 0.9f, 1.7f);
            return strike(f, f.art.arg("reach", 5), f.art.arg("cone", 0.5f), f.power(), f.power() * 0.32f, 0.3, 3, null).size();
        });
        RUNS.put("la_roi", f -> {
            f.show(Cut.RIGHT, 0, 2, f.art.arg("reach", 4), 14);
            sound(f, SoundEvents.TRIDENT_THROW.value(), 0.9f, 1.5f);
            return strike(f, f.art.arg("reach", 4), -1, f.power(), f.power() * 0.75f, 0.3, 3, null).size();
        });
        RUNS.put("doan_mua", f -> {
            f.show(Cut.DOWN, 0, 0, 3.6f, 14);
            sound(f, SoundEvents.TRIDENT_THROW.value(), 0.9f, 1.3f);
            double far = f.art.arg("far", 13);
            Vec3 from = f.player.position().add(0, 0.1, 0), look = f.look();
            fly(f, Fx.Kind.CRESCENT, from, look, far, 11, 1.1);
            return f.ahead(far, 0.95).size();
        });
        RUNS.put("nguoc_trang", f -> {
            f.show(Cut.UP, 0, 8, 4, 14);
            sound(f, SoundEvents.TRIDENT_THROW.value(), 0.9f, 1.8f);
            int guard = f.art.ticks("guard", 9);
            f.s.cutArrows = f.player.tickCount + guard;
            Zones.start(f.player, guard, tick -> sever(f));
            return strike(f, 4, 0.6, f.power(), f.power() * 0.3f, 0.3, 3, null).size() + sever(f);
        });
        RUNS.put("xuyen_suong", f -> {
            Vec3 from = f.player.position(), to = Skills.landing(f.player, f.art.arg("dash", 6.5f));
            f.show(Cut.THRUST, 0, 8, (float) from.distanceTo(to), 14);
            sound(f, SoundEvents.TRIDENT_RIPTIDE_1.value(), 0.5f, 1.8f);
            Vec3 way = to.subtract(from).multiply(1, 0, 1);
            double length = Math.max(0.1, way.length());
            List<LivingEntity> crossed = new ArrayList<>();
            for (LivingEntity t : around(f, from.add(way.scale(0.5)), length / 2 + 1.5)) {
                double along = t.position().subtract(from).dot(way.scale(1 / length));
                double off = t.position().subtract(from).multiply(1, 0, 1).subtract(way.scale(along / length)).length();
                if (along > -0.5 && along < length + 0.8 && off < 1.1 + t.getBbWidth() / 2) {
                    crossed.add(t);
                }
            }
            f.player.teleportTo(to.x, to.y, to.z);
            f.player.fallDistance = 0;
            PlayerCombat.state(f.player).safeUntil = f.player.tickCount + 7;
            crossed.sort(java.util.Comparator.comparingDouble(t -> t.distanceToSqr(from)));
            Zones.later(f.player, 7, () -> {
                for (int i = 0; i < crossed.size(); i++) {
                    LivingEntity t = crossed.get(i);
                    Fx.send(f.level(), Fx.Kind.LINES, null, null, t.position().add(0, t.getBbHeight() * 0.55, 0), t.position(), 0.8 + t.getBbWidth() * 0.5, 0, t);
                    f.hit(t, f.power() * (i == 0 ? 1 : 0.6f), 0);
                }
            });
            Blade.wound(f.player, f.s, crossed, f.power());
            return crossed.size();
        });
        RUNS.put("don_nhip", f -> {
            RpgMob foe = Blade.threat(f.player);
            f.show(f.cut, 0, 8, 4.4f, 14);
            sound(f, SoundEvents.TRIDENT_THROW.value(), 1, 1.6f);
            if (foe == null) {
                return 0;
            }
            f.s.counterUntil = f.player.tickCount + 9;
            Vec3 at = f.player.getEyePosition().add(f.look().scale(1.1)).add(0, -0.3, 0);
            Fx.send(f.level(), Fx.Kind.GUARD, null, null, at, at, 1.2, 1, f.player);
            sound(f, SoundEvents.SHIELD_BLOCK, 1, 1.5f);
            Zones.later(f.player, 2, () -> {
                foe.breakOpen(10);
                foe.foil();
                f.hit(foe, f.power(), 0.4);
            });
            Blade.wound(f.player, f.s, List.of(foe), f.power());
            return 1;
        });
        RUNS.put("go_chuoi", f -> {
            f.show(Cut.THRUST, 0, 0, 2.6f, 8);
            f.s.tapReady = f.player.tickCount + f.art.ticks("rest", 50);
            return strike(f, 2.9, 0.6, f.power(), 0, 0.5, 1, t -> mob(t, m -> {
                m.foil();
                m.woes().stun(f.art.ticks("stun", 16));
                sound(f, SoundEvents.ANVIL_LAND, 0.25f, 1.9f);
            })).size();
        });
        RUNS.put("tra_kiem", f -> {
            List<LivingEntity> wounds = f.s.wounds;
            f.s.wounds = List.of();
            sound(f, SoundEvents.IRON_TRAPDOOR_CLOSE, 0.6f, 1.8f);
            Zones.later(f.player, 3, () -> {
                for (LivingEntity t : wounds) {
                    if (t.isAlive()) {
                        Fx.send(f.level(), Fx.Kind.LINES, null, null, t.position().add(0, t.getBbHeight() * 0.55, 0), t.position(), 0.7 + t.getBbWidth() * 0.5, 0, t);
                        f.hit(t, f.art.arg("power", 0.4f) * f.s.woundPower, 4, 0);
                    }
                }
            });
            return wounds.size();
        });
        RUNS.put("lang_suong", f -> {
            int delay = f.art.ticks("delay", 16);
            double radius = f.art.arg("radius", 7);
            f.s.busyUntil = f.player.tickCount + delay + 4;
            PlayerCombat.state(f.player).safeUntil = f.player.tickCount + delay + 6;
            f.show(Cut.LEFT, 0, 10, (float) radius, delay + 12);
            io.github.ducklearnit.vaeloria.network.VaeloriaNetwork.send(f.player, new io.github.ducklearnit.vaeloria.network.VaeloriaNetwork.Cue("dark", "", "", delay + 2));
            sound(f, SoundEvents.ARMOR_EQUIP_IRON.value(), 1, 0.6f);
            Vec3 at = f.player.position().add(f.look().scale(2));
            List<LivingEntity> all = around(f, at, radius);
            Zones.later(f.player, delay, () -> {
                sound(f, SoundEvents.TRIDENT_THUNDER.value(), 0.35f, 2);
                sound(f, SoundEvents.GLASS_BREAK, 0.8f, 0.7f);
                for (int i = 0; i < all.size(); i++) {
                    LivingEntity t = all.get(i);
                    Fx.send(f.level(), Fx.Kind.LINES, null, null, t.position().add(0, t.getBbHeight() * 0.55, 0), t.position(), 1.5 + t.getBbWidth(), 2, t);
                    f.hit(t, f.power() * (i < 3 ? 1 : 0.7f), 40, 0.4);
                }
            });
            return all.size();
        });

        // ---- song kiếm
        RUNS.put("bao_cat", f -> {
            int count = f.art.ticks("count", 3);
            f.s.busyUntil = f.player.tickCount + count * 4;
            Set<Integer> done = new HashSet<>();
            Zones.start(f.player, count * 4, tick -> {
                if (tick % 4 != 0) {
                    return;
                }
                List<LivingEntity> near = new ArrayList<>(f.ahead(f.art.arg("reach", 5), -1));
                if (near.isEmpty()) {
                    return;
                }
                LivingEntity next = near.stream().filter(t -> !done.contains(t.getId())).findFirst().orElse(near.get(0));
                float weaker = done.add(next.getId()) ? 1 : 0.55f;
                Vec3 to = next.position().subtract(f.player.position()).multiply(1, 0, 1);
                double gap = to.length() - 1.7 - next.getBbWidth() / 2;
                if (gap > 0.1) { // dừng cách một tầm tay, không chui vào người nó
                    Vec3 step = to.normalize().scale(Math.min(1.1, gap * 0.42));
                    push(f.player, new Vec3(step.x, 0.08, step.z));
                }
                f.show(tick / 4 % 2 == 0 ? Cut.LEFT : Cut.RIGHT, tick / 4 % 2, 0, 3.4f, 7);
                swoosh(f, 1.5f + tick * 0.03f);
                f.hit(next, f.power() * weaker, 0);
            });
            return f.ahead(f.art.arg("reach", 5), 0).size();
        });
        RUNS.put("keo_cat", f -> {
            f.show(Cut.LEFT, 0, 8, 3.4f, 9);
            f.show(Cut.RIGHT, 1, 8, 3.4f, 9);
            swoosh(f, 1.4f);
            return strike(f, 3.3, 0.5, f.power(), f.power() * 0.4f, 0, 1, t -> mob(t, m -> m.woes().dot(f.player, Element.WIND, f.art.arg("bleed", 0.14f), f.art.ticks("time", 4)))).size();
        });
        RUNS.put("canh_o", f -> {
            f.show(Cut.DOWN, 0, 24, 3.6f, 18);
            f.show(Cut.DOWN, 1, 16, 3.6f, 18);
            slam(f, 0.48, 0.34, () -> {
                Vec3 at = f.player.position().add(f.look());
                quake(f, at, f.art.arg("radius", 2.4f) * 0.8);
                List<LivingEntity> near = f.ahead(3.6, 0.2);
                for (int i = 0; i < near.size(); i++) {
                    f.hit(near.get(i), f.power() * (i == 0 ? 1 : 0.5f), 0.4);
                }
            });
            return f.ahead(5, 0.3).size();
        });
        RUNS.put("vong_cat", f -> {
            f.show(Cut.LEFT, 0, 2, f.art.arg("reach", 3.6f), 12);
            f.show(Cut.RIGHT, 1, 2, f.art.arg("reach", 3.6f), 12);
            swoosh(f, 1.3f);
            f.s.counterUntil = f.player.tickCount + f.art.ticks("ward", 20) / 2;
            PlayerCombat.ward(f.player, 0.5f, f.art.ticks("ward", 20));
            return strike(f, f.art.arg("reach", 3.6f), -1, f.power(), f.power() * 0.8f, 0.4, 2, null).size();
        });
        RUNS.put("mua_dao", f -> flurry(f, new int[] {5, 4, 4, 3, 3, 2, 2, 2, 2, 2, 2}, 3.3));
        RUNS.put("moi_nhu", f -> {
            f.show(Cut.THRUST, 1, 8, 3.8f, 9);
            swoosh(f, 1.7f);
            return strike(f, 3.7, 0.7, f.power(), 0, 0, 2, null).size();
        });
        RUNS.put("moc_chan", f -> {
            f.show(Cut.LEFT, 0, 16, 3.3f, 10);
            swoosh(f, 1.2f);
            return strike(f, 3.3, 0.4, f.power(), 0, 0, 1, t -> mob(t, m -> {
                m.foil();
                m.woes().stun(f.art.ticks("stun", 36));
            })).size();
        });
        RUNS.put("bong_nang", f -> {
            f.show(Cut.RIGHT, 1, 0, 3.4f, 9);
            swoosh(f, 1.5f);
            int n = strike(f, 3.3, 0.4, f.power(), f.power() * 0.4f, 0, 1, null).size();
            int time = f.art.ticks("time", 60);
            Vec3 stand = f.player.position(), back = f.look().scale(-f.art.arg("back", 0.9f));
            Fx.send(f.level(), Fx.Kind.GHOST, null, null, stand, stand.add(f.look()), 1, time, f.player);
            push(f.player, new Vec3(back.x, 0.16, back.z));
            PlayerCombat.state(f.player).safeUntil = Math.max(PlayerCombat.state(f.player).safeUntil, f.player.tickCount + 8);
            for (RpgMob m : f.level().getEntitiesOfClass(RpgMob.class, f.player.getBoundingBox().inflate(7, 3, 7))) {
                m.woes().daze(m.boss() ? 20 : time); // tưởng người vẫn đứng đó nên đánh vào bóng
            }
            return n;
        });
        RUNS.put("mat_bao_cat", f -> {
            // mỗi con hai nhát; ít con thì dồn đủ sáu nhát
            int most = Math.max(f.art.ticks("hits", 6), Math.min(12, 2 * around(f, f.player.position(), f.art.arg("radius", 9)).size()));
            f.s.busyUntil = f.player.tickCount + most * 4 + 2;
            PlayerCombat.state(f.player).safeUntil = f.player.tickCount + most * 4 + 6;
            sound(f, SoundEvents.TRIDENT_RIPTIDE_2.value(), 0.6f, 1.4f);
            Vec3 home = f.player.position();
            Zones.start(f.player, most * 4, tick -> {
                if (tick % 4 != 0) {
                    return;
                }
                List<LivingEntity> all = new ArrayList<>(around(f, home, f.art.arg("radius", 9)));
                if (all.isEmpty()) {
                    return;
                }
                LivingEntity t = all.get(tick / 4 % all.size());
                Vec3 from = f.player.position(), way = t.position().subtract(from).multiply(1, 0, 1);
                if (way.length() > 1.8 + t.getBbWidth() / 2) {
                    Vec3 stand = t.position().subtract(way.normalize().scale(1.3 + t.getBbWidth() / 2));
                    if (f.player.level().noCollision(f.player, f.player.getDimensions(f.player.getPose()).makeBoundingBox(stand))) {
                        Fx.send(f.level(), Fx.Kind.TRAIL, Element.EARTH, null, from, from, 1, 6, f.player);
                        f.player.teleportTo(f.level(), stand.x, stand.y, stand.z, (float) Math.toDegrees(Math.atan2(way.z, way.x)) - 90, f.player.getXRot());
                    }
                }
                f.show(Cut.LEFT, 0, 8, 3.6f, 6);
                f.show(Cut.RIGHT, 1, 8, 3.6f, 6);
                swoosh(f, 1.2f + tick * 0.02f);
                // tổng lực chia đều cho số lượt, mỗi lượt hai nhát
                f.hit(t, f.power() * 0.5f, 0);
                Zones.later(f.player, 2, () -> f.hit(t, f.power() * 0.5f, 0));
            });
            return around(f, home, f.art.arg("radius", 9)).size();
        });

        // ---- đại kiếm: k là lực đã tích
        RUNS.put("bo_nui", f -> {
            f.show(Cut.DOWN, 0, 8, 4.6f, 24);
            f.s.busyUntil = f.player.tickCount + 9;
            sound(f, SoundEvents.PLAYER_ATTACK_STRONG, 1, 0.5f);
            List<LivingEntity> path = f.ahead(4.6, 0.7);
            Zones.later(f.player, 4, () -> {
                Vec3 at = f.player.position().add(f.look().scale(2.4));
                quake(f, at, f.art.arg("radius", 2.6f));
                if (!path.isEmpty()) {
                    f.hit(path.get(0), f.power(), 0.5);
                }
                around(f, at, f.art.arg("radius", 2.6f)).stream().filter(t -> path.isEmpty() || t != path.get(0)).forEach(t -> f.hit(t, f.power() * f.art.arg("splash", 0.6f), 24, 0.5));
            });
            return path.size();
        });
        RUNS.put("quet_rung", f -> {
            f.s.busyUntil = f.player.tickCount + 16;
            int count = f.art.ticks("count", 2);
            Zones.start(f.player, count * 8, tick -> {
                if (tick % 8 == 0) {
                    f.show(tick == 0 ? Cut.RIGHT : Cut.LEFT, 0, 8, f.art.arg("reach", 4.8f), 14);
                    sound(f, SoundEvents.PLAYER_ATTACK_SWEEP, 1, 0.55f);
                } else if (tick % 8 == 3) {
                    f.ahead(f.art.arg("reach", 4.8f), 0.05).forEach(t -> f.hit(t, f.power(), 0.6));
                }
            });
            return f.ahead(f.art.arg("reach", 4.8f), 0.05).size();
        });
        RUNS.put("nhac_da", f -> {
            f.show(Cut.UP, 0, 8, 4.2f, 10);
            f.s.busyUntil = f.player.tickCount + 16;
            sound(f, SoundEvents.PLAYER_ATTACK_SWEEP, 1, 0.7f);
            List<LivingEntity> path = f.ahead(4.2, 0.6);
            List<LivingEntity> few = List.copyOf(path.subList(0, Math.min(3, path.size())));
            Zones.later(f.player, 3, () -> few.forEach(t -> {
                f.hit(t, f.power() * 0.35f, 10, 0);
                mob(t, m -> m.woes().lift(f.art.ticks("lift", 14), 0.5));
            }));
            Zones.later(f.player, 10, () -> {
                f.show(Cut.DOWN, 0, 8, 4.4f, 14);
                Vec3 at = f.player.position().add(f.look().scale(2.2));
                quake(f, at, 2.4);
                for (int i = 0; i < few.size(); i++) {
                    LivingEntity t = few.get(i);
                    if (!t.onGround() && !(t instanceof RpgMob m && m.boss())) {
                        t.setDeltaMovement(0, -1, 0);
                        t.hurtMarked = true;
                    }
                    f.hit(t, f.power() * (i == 0 ? 0.65f : 0.5f), 0.2);
                }
            });
            return few.size();
        });
        RUNS.put("huc_cua", f -> {
            f.show(Cut.THRUST, 0, 8, f.art.arg("reach", 5), 18);
            sound(f, SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1, 0.6f);
            Vec3 look = f.look();
            f.player.push(look.x * 0.5, 0, look.z * 0.5);
            f.player.hurtMarked = true;
            return strike(f, f.art.arg("reach", 5), 0.72, f.power(), f.power() * 0.7f, 0, 3, t -> mob(t, m -> {
                if (!m.boss()) {
                    double p = f.art.arg("push", 3.2f) * (m.kind().rank == io.github.ducklearnit.vaeloria.core.Balance.Rank.ELITE ? 0.45 : 1) * 0.42;
                    m.foil();
                    m.setDeltaMovement(look.x * p, 0.3, look.z * p);
                    m.hurtMarked = true;
                }
            })).size();
        });
        RUNS.put("chat_cay", f -> {
            f.show(Cut.DOWN, 0, 8, 4.3f, 22);
            sound(f, SoundEvents.AXE_STRIP, 1, 0.5f);
            return strike(f, 4.3, 0.65, f.power(), f.power() * 0.4f, 0.2, 4, t -> mob(t, m -> m.woes().crack(m.boss() ? f.art.ticks("crack", 120) / 2 : f.art.ticks("crack", 120)))).size();
        });
        RUNS.put("coi_xay", f -> {
            int count = f.art.ticks("count", 8);
            PlayerCombat.State body = PlayerCombat.state(f.player);
            boolean[] on = {true};
            f.s.busyUntil = f.player.tickCount + count * 6;
            Zones.start(f.player, count * 6, tick -> {
                if (tick % 6 != 0 || !on[0]) {
                    return;
                }
                if (tick > 0 && body.stamina < f.art.arg("drain", 11)) {
                    on[0] = false;
                    f.s.busyUntil = f.player.tickCount + 4;
                    return;
                }
                body.stamina -= tick > 0 ? f.art.arg("drain", 11) : 0;
                body.restAt = f.player.tickCount + 14;
                f.show(Cut.LEFT, 0, 10, f.art.arg("reach", 4.4f), 7);
                sound(f, SoundEvents.PLAYER_ATTACK_SWEEP, 0.9f, 0.55f + tick * 0.006f);
                f.ahead(f.art.arg("reach", 4.4f), -1).forEach(t -> f.hit(t, f.power(), 0.25));
            });
            return f.ahead(f.art.arg("reach", 4.4f), -1).size();
        });
        RUNS.put("cam_co", f -> {
            f.show(Cut.DOWN, 0, 24, 3.6f, f.art.ticks("ward", 44));
            f.s.busyUntil = f.player.tickCount + 14;
            List<LivingEntity> path = f.ahead(4.2, 0.6);
            Zones.later(f.player, 4, () -> {
                quake(f, f.player.position().add(f.look().scale(1.5)), 2);
                for (int i = 0; i < path.size() && i < 4; i++) {
                    f.hit(path.get(i), f.power() * (i == 0 ? 1 : 0.5f), 0.8);
                }
                PlayerCombat.ward(f.player, f.art.arg("taken", 0.25f), f.art.ticks("ward", 44));
            });
            return path.size();
        });
        RUNS.put("truc_bang", f -> {
            f.show(Cut.UP, 0, 24, 4, 20);
            sound(f, SoundEvents.DEEPSLATE_BREAK, 1, 0.5f);
            double far = f.art.arg("far", 11);
            fly(f, Fx.Kind.RIFT, f.player.position(), f.look(), far, 10, 1.3);
            return f.ahead(far, 0.93).size();
        });
        RUNS.put("chuong_do", f -> {
            f.show(Cut.DOWN, 0, 24, 5, 26);
            PlayerCombat.state(f.player).safeUntil = f.player.tickCount + 24;
            slam(f, 0.95, 0.45, () -> {
                double radius = f.art.arg("radius", 6.5f);
                Vec3 at = f.player.position();
                quake(f, at, radius);
                Zones.later(f.player, 3, () -> quake(f, at, radius * 0.6));
                f.level().playSound(null, f.player.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 2, 0.45f);
                for (LivingEntity t : around(f, at, radius)) {
                    double part = Mth.clamp(1.15 - t.position().distanceTo(at) / radius * 0.5, 0.6, 1);
                    if (f.hit(t, (float) (f.power() * part), 0.7)) {
                        mob(t, m -> m.woes().stun(24));
                    }
                }
            });
            return f.ahead(7, -1).size();
        });
    }

    /** Gạt vũ khí: đòn đang ra thì hỏng, đòn kế dễ trượt. */
    private static int disarm(Form f, Cut way) {
        f.show(way, 0, 0, 3.9f, 11);
        swoosh(f, 1.6f);
        return strike(f, 3.9, 0.6, f.power(), 0, 0, 2, t -> mob(t, m -> {
            m.foil();
            m.woes().daze(f.art.ticks("daze", 70));
        })).size();
    }

    /** Chém liên hồi, mỗi nhát tốn sức; {@code gaps} là khoảng cách giữa các nhát. */
    private static int flurry(Form f, int[] gaps, double reach) {
        int count = f.art.ticks("count", 9), total = 0;
        Set<Integer> when = new HashSet<>();
        for (int i = 0; i < count; i++) {
            when.add(total);
            total += gaps[Math.min(i, gaps.length - 1)];
        }
        f.s.busyUntil = f.player.tickCount + total;
        PlayerCombat.State body = PlayerCombat.state(f.player);
        int[] n = {0};
        Zones.start(f.player, total, tick -> {
            if (!when.contains(tick) || n[0] < 0) {
                return;
            }
            if (body.stamina < f.art.arg("drain", 6)) {
                n[0] = -1;
                f.s.busyUntil = f.player.tickCount + 2;
                return;
            }
            body.stamina -= f.art.arg("drain", 6);
            body.restAt = f.player.tickCount + 12;
            int i = n[0]++;
            f.show(i % 4 < 2 ? i % 2 == 0 ? Cut.RIGHT : Cut.LEFT : i % 2 == 0 ? Cut.DOWN : Cut.UP, (i + 1) % 2, 1, 3.3f, 5);
            sound(f, SoundEvents.PLAYER_ATTACK_SWEEP, 0.5f, 1.3f + i * 0.06f);
            List<LivingEntity> path = f.ahead(reach, 0.4);
            if (!path.isEmpty()) {
                f.hit(path.get(0), f.power(), 0);
            }
        });
        return f.ahead(reach, 0.4).size();
    }

    /** Nhát chém hay vết nứt chạy thẳng ra xa, mỗi con dính một lần. */
    private static void fly(Form f, Fx.Kind kind, Vec3 from, Vec3 look, double far, int time, double half) {
        Vec3 end = from.add(look.scale(far));
        Fx.send(f.level(), kind, null, null, from.add(look), end, 1, time, f.player);
        Set<Integer> done = new HashSet<>();
        Zones.start(f.player, time, tick -> {
            double d = far * (tick + 1) / time;
            for (LivingEntity t : Skills.targets(f.player, from.add(look.scale(d)), half + far / time)) {
                Vec3 to = t.position().subtract(from).multiply(1, 0, 1);
                double along = to.dot(look);
                if (along > -0.3 && along < d + 0.8 && to.subtract(look.scale(along)).length() < half + t.getBbWidth() / 2 && done.add(t.getId())) {
                    f.hit(t, f.power() * (done.size() == 1 ? 1 : 0.7f), 0.3);
                }
            }
        });
    }

    /** Chém đứt tên và phép đang bay tới. */
    private static int sever(Form f) {
        int n = 0;
        Vec3 eye = f.player.getEyePosition();
        for (Entity e : f.level().getEntities(f.player, f.player.getBoundingBox().inflate(4.5), e -> e instanceof Projectile p && p.getOwner() != f.player && (p instanceof io.github.ducklearnit.vaeloria.mob.BoltEntity || p instanceof net.minecraft.world.entity.projectile.AbstractArrow a && a.getDeltaMovement().lengthSqr() > 0.05))) {
            if (e.position().subtract(eye).normalize().dot(f.player.getLookAngle()) > 0) {
                Fx.send(f.level(), Fx.Kind.LINES, null, null, e.position(), e.position(), 0.7, 0, null);
                sound(f, SoundEvents.SHIELD_BLOCK, 0.7f, 1.7f);
                e.discard();
                n++;
            }
        }
        return n;
    }

    /** Ngàn Tơ: né một cái thì tự trả một mũi vào con gần nhất. */
    static int silk(ServerPlayer player, State s) {
        Art art = Art.ALL.get("ngan_to");
        Form f = new Form(player, s, art, Cut.THRUST, Edge.factor(player.getMainHandItem()));
        List<LivingEntity> near = f.ahead(art.arg("reach", 5), -1);
        if (near.isEmpty()) {
            return 0;
        }
        LivingEntity one = near.get(0);
        Vec3 from = player.position().add(0, 1.2, 0), to = one.position().add(0, one.getBbHeight() * 0.6, 0);
        Fx.send(f.level(), Fx.Kind.LINES, null, null, to, from, 0.9, 3, one);
        PlayerCombat.sound(player, SoundEvents.PLAYER_ATTACK_SWEEP, 0.6f, 1.9f);
        Zones.later(player, 2, () -> {
            for (int i = 0; i < near.size() && i < 3; i++) {
                f.hit(near.get(i), f.power() * (i == 0 ? 1 : 0.5f), 0);
            }
        });
        return 1;
    }

    /** Tra kiếm ngay sau nhát trúng. */
    static void resheathe(ServerPlayer player, State s) {
        Art art = Art.match(Blade.DRAWN, "~", Blade.usable(io.github.ducklearnit.vaeloria.rpg.PlayerRpg.get(player), Blade.DRAWN));
        if (art != null && !s.wounds.isEmpty() && player.tickCount - s.woundAt <= 22) {
            perform(player, s, art, Cut.THRUST, 1);
        }
    }
}
