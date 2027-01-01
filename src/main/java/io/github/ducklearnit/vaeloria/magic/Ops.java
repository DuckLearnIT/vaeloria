package io.github.ducklearnit.vaeloria.magic;

import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.combat.PlayerCombat;
import io.github.ducklearnit.vaeloria.combat.Skills;
import io.github.ducklearnit.vaeloria.combat.SpellEntity;
import io.github.ducklearnit.vaeloria.combat.SpellEntity.Flight;
import io.github.ducklearnit.vaeloria.combat.Strike;
import io.github.ducklearnit.vaeloria.core.Element;
import io.github.ducklearnit.vaeloria.mob.BoltEntity;
import io.github.ducklearnit.vaeloria.mob.RpgMob;
import io.github.ducklearnit.vaeloria.rules.WorldRules;
import io.github.ducklearnit.vaeloria.story.Quests;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.IntPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

/**
 * Các cách ra phép. Mỗi phép trong spells.json ghép một hay nhiều cách ở đây bằng tên.
 * Không cách nào đặt hay phá khối thật: tường, gai, cột đều là {@link PropEntity} nên hết giờ hoặc thoát game là tự hết.
 */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID)
public final class Ops {
    interface Op {
        /** @return false nếu không ra được, mana sẽ trả lại */
        boolean go(Weave w);
    }

    /** Việc chạy qua nhiều tick; trả false là xong. */
    private record Task(ServerPlayer player, ServerLevel level, int[] tick, IntPredicate step) {}

    private static final class Trap {
        Weave weave;
        Vec3 at;
        PropEntity prop;
        PropEntity circle;
        int grown;
        boolean sprung;
    }

    private record Rod(Vec3 at, long until, PropEntity prop) {}

    private static final Map<String, Op> OPS = new HashMap<>();
    private static final List<Task> TASKS = new ArrayList<>();
    private static final Map<ServerPlayer, List<Trap>> TRAPS = new HashMap<>();
    private static final Map<ServerPlayer, Rod> RODS = new HashMap<>();
    private static final int TRAP_LIMIT = 3;

    private static void op(String name, Consumer<Weave> body) {
        OPS.put(name, w -> {
            body.accept(w);
            return true;
        });
    }

    static {
        op("shot", Ops::shot);
        op("ray", Ops::ray);
        op("cone", Ops::cone);
        op("breath", Ops::breath);
        op("beam", Ops::beam);
        op("zone", w -> zone(w, w.arg("self", 0) > 0 || w.arg("here", 0) > 0 ? w.player.position() : w.aim(w.arg("range", 16)), w.ticks("time", 100), w.arg("tick", 0.3f)));
        op("fall", Ops::fall);
        op("topple", Ops::topple);
        op("erupt", Ops::erupt);
        op("armor", Ops::armor);
        op("wall", Ops::wall);
        op("trap", Ops::trap);
        OPS.put("bind", Ops::bind);
        op("dash", Ops::dash);
        OPS.put("blink", Ops::blink);
        op("leap", Ops::leap);
        op("slide", Ops::slide);
        OPS.put("burrow", Ops::burrow);
        OPS.put("grapple", Ops::grapple);
        op("decoy", Ops::decoy);
        OPS.put("chain", Ops::chain);
        op("orbit", Ops::orbit);
        op("rod", Ops::rod);
        op("pillar", Ops::pillar);
        op("lanterntree", Ops::lanternTree);
    }

    private Ops() {}

    public static Set<String> names() {
        return OPS.keySet();
    }

    static boolean weave(Weave w) {
        boolean first = true;
        for (String name : w.spell.run().split(" ")) {
            if (!OPS.get(name).go(w) && first) {
                return false;
            }
            first = false;
        }
        return true;
    }

    // ---- chạy qua nhiều tick

    private static void run(Weave w, IntPredicate step) {
        TASKS.add(new Task(w.player, w.level(), new int[1], step));
    }

    private static void after(Weave w, int ticks, Runnable body) {
        run(w, tick -> {
            if (tick < ticks) {
                return true;
            }
            body.run();
            return false;
        });
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || TASKS.isEmpty()) {
            return;
        }
        for (Task task : List.copyOf(TASKS)) {
            boolean alive = task.player.isAlive() && !task.player.hasDisconnected() && task.player.serverLevel() == task.level;
            if (!alive || !task.step.test(task.tick[0]++)) {
                TASKS.remove(task);
            }
        }
    }

    static void clear() {
        TASKS.clear();
        TRAPS.clear();
        RODS.clear();
    }

    /** Số việc đang chạy, để đo tải. */
    public static int load() {
        return TASKS.size();
    }

    // ---- hình ảnh

    private static Element either(Weave w, int n) {
        return w.spell.other() != null && n % 2 == 1 ? w.spell.other() : w.element;
    }

    private static PropEntity rune(Weave w, String style, Vec3 at, double radius, int life) {
        return rune(w, style, at, radius, 2, false, life);
    }

    private static PropEntity rune(Weave w, String style, Vec3 at, double radius, double tall, boolean bare, int life) {
        return PropEntity.rune(w.level(), w.element, w.spell.other(), style, at, radius, tall, bare, life, w.player.getYRot());
    }

    private static void show(Weave w, Fx.Kind kind, Vec3 at, double size) {
        Fx.at(w.level(), kind, w.element, w.spell.other(), at, size);
    }

    private static void burst(Weave w, Vec3 at, double radius) {
        Scenery.touch(w, at, radius);
        show(w, Fx.Kind.BURST, at, radius);
        String sound = switch (w.element) {
            case FIRE -> "minecraft:entity.generic.explode";
            case ICE -> "minecraft:block.glass.break";
            case WIND -> "minecraft:entity.phantom.swoop";
            case WATER -> "minecraft:entity.generic.splash";
            case EARTH -> "minecraft:block.deepslate.break";
            case WOOD -> "minecraft:block.azalea_leaves.break";
            case THUNDER -> "minecraft:entity.lightning_bolt.impact";
            case LIGHT -> "minecraft:block.amethyst_cluster.break";
        };
        w.sound(at, sound, w.element == Element.FIRE ? 0.6f : 1, 1.1f);
    }

    private static void line(Weave w, Vec3 from, Vec3 to) {
        Fx.line(w.level(), w.element, w.spell.other(), from, to, 1);
    }

    /** Sét đánh xuống đất: tia sét là hiệu ứng riêng, còn lửa bén ở chỗ trúng là lửa thật của game, tự tắt. */
    private static void lightning(Weave w, Vec3 at) {
        show(w, Fx.Kind.STRIKE, at, 1);
        w.sound(at, "minecraft:entity.lightning_bolt.thunder", 2.5f, 1.1f);
        Scenery.ignite(w.level(), at);
    }

    /** Mặt đất đứng được gần {@code at} nhất theo chiều dọc. */
    private static Vec3 floor(ServerLevel level, Vec3 at) {
        BlockHitResult hit = level.clip(new ClipContext(at.add(0, 2.2, 0), at.add(0, -6, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.WATER, null));
        return hit.getType() == HitResult.Type.MISS ? at : hit.getLocation();
    }

    private static PropEntity prop(Weave w, Vec3 at, float scale, int life) {
        return w.spell.prop() == null ? null : PropEntity.put(w.level(), w.spell.prop(), at, scale, life);
    }

    // ---- đạn

    private static Vec3 turned(Vec3 look, double yaw) {
        return look.yRot((float) Math.toRadians(-yaw));
    }

    private static Flight flight(Weave w) {
        return new Flight(w.spell.prop() != null && w.arg("thrown", 0) > 0 ? "prop:" + w.spell.prop() : w.element.id(), null, w.element, w.arg("look", 0.8f) * w.size, w.arg("speed", 1.4f),
                w.ticks("life", 26), w.arg("gravity", 0), w.arg("homing", 0), w.arg("back", 0) > 0);
    }

    private static void shot(Weave w) {
        int count = w.ticks("count", 1);
        Map<Integer, Integer> landed = new HashMap<>();
        for (int i = 0; i < count; i++) {
            double turn = (i - (count - 1) / 2.0) * w.arg("spread", 7);
            if (w.arg("gap", 0) > 0 && i > 0) {
                after(w, i * w.ticks("gap", 2), () -> fire(w, w.look(), (w.player.getRandom().nextDouble() - 0.5) * w.arg("spread", 7), landed));
            } else {
                fire(w, w.look(), turn, landed);
            }
        }
    }

    private static void fire(Weave w, Vec3 look, double turn, Map<Integer, Integer> landed) {
        Vec3 eye = w.player.getEyePosition(), from = eye.add(look.scale(0.5)).add(0, -0.12, 0);
        // Lăng Kính tách tia đi qua nó; tổng sát thương chỉ tăng một phần ba.
        int split = Screens.split(w.level(), eye, eye.add(look.scale(8)));
        for (int k = 0; k < split; k++) {
            Vec3 dir = eye.add(turned(look, turn + (k - (split - 1) / 2.0) * 7).scale(24)).subtract(from);
            SpellEntity.shoot(w.player, flight(w), impact(w, split > 1 ? 1.35f / split : 1, landed), from, dir, w.shake * 0.45f);
        }
    }

    private static SpellEntity.Impact impact(Weave w, float share, Map<Integer, Integer> landed) {
        double burst = w.radius("burst", 0);
        float power = w.spell.power() * share;
        return new SpellEntity.Impact() {
            @Override
            public boolean entity(LivingEntity target, Vec3 at) {
                if (burst > 0) {
                    boom(at);
                    return false;
                }
                if (w.hit(target, power, w.arg("push", 0.2f)) && landed.merge(target.getId(), 1, Integer::sum) == w.ticks("full", 0) && target instanceof RpgMob mob) {
                    mob.woes().stun(w.ticks("fullstun", 20)); // trúng đủ số mảnh thì khựng
                }
                return w.arg("pierce", 0) > 0;
            }

            @Override
            public void block(BlockPos pos, Vec3 at) {
                if (WorldRules.dummy(w.player.level(), pos)) {
                    WorldRules.struckDummy(w.player, pos);
                    Quests.event(w.player, "element", w.element.id());
                    w.help();
                }
                end(at);
            }

            @Override
            public void end(Vec3 at) {
                if (burst > 0) {
                    boom(at);
                }
            }

            private void boom(Vec3 at) {
                burst(w, at, burst);
                w.area(at, burst, power, w.arg("push", 0.4f));
                leave(w, at);
            }
        };
    }

    /** Để lại một vùng nhỏ nếu phép có leave (số tick) và ember (sát thương mỗi nhịp). */
    private static void leave(Weave w, Vec3 at) {
        if (w.arg("leave", 0) > 0) {
            zone(w, floor(w.level(), at), w.ticks("leave", 60), w.arg("ember", 0.12f));
        }
    }

    /** Đạn bị Gương Sáng trả lại. */
    public static void reflect(BoltEntity bolt, RpgMob mob) {
        ServerPlayer near = (ServerPlayer) bolt.level().getNearestPlayer(bolt, 20);
        if (near != null) {
            Vec3 dir = mob.position().add(0, mob.getBbHeight() * 0.6, 0).subtract(bolt.position());
            SpellEntity.shoot(near, new Flight("light", null, Element.LIGHT, 0.7f, 1.2f, 30, 0, 0.1f, false), new SpellEntity.Impact() {
                @Override
                public boolean entity(LivingEntity target, Vec3 at) {
                    Strike.of(0.8f).element(Element.LIGHT).van(2).hit(near, target, 0.2);
                    return false;
                }

                @Override
                public void block(BlockPos pos, Vec3 at) {}
            }, bolt.position(), dir, 0);
        }
    }

    /** Tới ngay lập tức, không có đạn bay. */
    private static void ray(Weave w) {
        strikeLine(w, w.spell.power(), w.arg("range", 24), w.arg("pierce", 0) > 0, w.shake * 0.35f);
    }

    private static void strikeLine(Weave w, float power, double range, boolean pierce, float shake) {
        Vec3 eye = w.player.getEyePosition();
        Vec3 look = w.look().yRot((float) Math.toRadians(w.player.getRandom().nextGaussian() * shake * 0.5)).xRot((float) Math.toRadians(w.player.getRandom().nextGaussian() * shake * 0.3));
        int split = Screens.split(w.level(), eye, eye.add(look.scale(8)));
        for (int k = 0; k < split; k++) {
            Vec3 dir = turned(look, (k - (split - 1) / 2.0) * 7);
            BlockHitResult wall = w.level().clip(new ClipContext(eye, eye.add(dir.scale(range)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, w.player));
            Vec3 end = wall.getLocation();
            Vec3 stop = end;
            List<LivingEntity> hits = w.level().getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(eye, end).inflate(1),
                    e -> e instanceof RpgMob && PlayerCombat.canHit(w.player, e) && e.getBoundingBox().inflate(0.35).clip(eye, end).isPresent());
            hits.sort(Comparator.comparingDouble(e -> e.distanceToSqr(eye)));
            for (LivingEntity target : pierce ? hits : hits.subList(0, Math.min(1, hits.size()))) {
                w.hit(target, power * (split > 1 ? 1.35f / split : 1), w.arg("push", 0.1f));
                stop = pierce ? end : target.position().add(0, target.getBbHeight() * 0.6, 0);
            }
            if (wall.getType() == HitResult.Type.BLOCK && hits.isEmpty() && WorldRules.dummy(w.level(), wall.getBlockPos())) {
                WorldRules.struckDummy(w.player, wall.getBlockPos());
                Quests.event(w.player, "element", w.element.id());
                w.help();
            }
            line(w, eye.add(dir.scale(0.8)).add(0, -0.2, 0), stop);
            if (w.radius("burst", 0) > 0) {
                burst(w, stop, w.radius("burst", 0));
                w.area(stop, w.radius("burst", 0), power * 0.4f, 0.3);
            }
        }
    }

    // ---- hình quạt

    private static void cone(Weave w) {
        cone(w, w.spell.power(), true);
        if (w.arg("leave", 0) > 0) {
            leave(w, w.player.position().add(w.flat().scale(w.radius("reach", 7) * 0.6)));
        }
    }

    private static void cone(Weave w, float power, boolean full) {
        Vec3 look = w.flat(), from = w.player.position();
        double reach = w.radius("reach", 7);
        float wide = w.arg("cone", 0.68f);
        ServerLevel level = w.level();
        for (double d = 1.5; d < reach; d += 1.8) {
            Scenery.touch(w, from.add(look.scale(d)), 0.5 + d * 0.45);
        }
        Fx.send(level, Fx.Kind.FRONT, w.element, w.spell.other(), from, from.add(look), reach, (int) Math.toDegrees(Math.acos(wide)), w.player);
        List<LivingEntity> targets = new ArrayList<>(Skills.targets(w.player, from, reach));
        targets.removeIf(target -> {
            Vec3 to = target.position().subtract(from).multiply(1, 0, 1);
            return to.length() >= 1.2 && to.normalize().dot(look) <= wide || !w.player.hasLineOfSight(target);
        });
        targets.forEach(target -> w.hit(target, power * Weave.shared(targets.size()), w.arg("push", 0.3f), full));
    }

    /** Phun liên tục khi còn giữ chuột. */
    private static void breath(Weave w) {
        channel(w, () -> cone(w, w.arg("tick", 0.35f), false));
    }

    private static void beam(Weave w) {
        int[] heat = new int[1];
        channel(w, () -> strikeLine(w, w.arg("tick", 0.35f) * (1 + Math.min(4, heat[0]++) * 0.15f), w.arg("range", 20), true, w.shake * 0.2f));
    }

    private static void channel(Weave w, Runnable pulse) {
        int every = w.ticks("every", 5), most = w.ticks("time", 40), least = every * 3;
        Magic.State state = Magic.state(w.player);
        run(w, tick -> {
            state.castAt = w.player.tickCount;
            if (tick > most || tick > least && !state.holding) {
                return false;
            }
            if (tick % every == 0) {
                if (tick > least && !Magic.pay(w.player, state, w.arg("upkeep", 1.6f))) {
                    return false;
                }
                pulse.run();
                if (tick % (every * 2) == 0) {
                    w.sound(w.player.position(), w.element == Element.FIRE ? "minecraft:item.firecharge.use" : "minecraft:block.beacon.ambient", 0.5f, 1.4f);
                }
            }
            return true;
        });
    }

    // ---- vùng phép

    /**
     * Vùng phép. tick: sát thương mỗi nhịp; pull: lực hút; drift: tốc độ trôi theo hướng nhìn; chase: tự đi tìm quái;
     * self: đi theo người; lift: nhấc quái; mend, mana: hồi mỗi giây; hide: quái bên trong mất dấu.
     */
    private static void zone(Weave w, Vec3 start, int time, float tickPower) {
        ServerLevel level = w.level();
        double base = w.radius("radius", 3.5f);
        float grow = w.arg("grow", 0);
        int chill = w.ticks("chill", 0);
        Map<Integer, Integer> cold = new HashMap<>();
        int every = w.ticks("every", 10);
        Vec3 drift = w.flat().scale(w.arg("drift", 0));
        Vec3[] at = {start};
        boolean self = w.arg("self", 0) > 0, tall = w.arg("tall", 0) > 0;
        float pull = w.arg("pull", 0), chase = w.arg("chase", 0);
        boolean patch = w.arg("leave", 0) > 0;
        String style = w.arg("rain", 0) > 0 ? "rain" : w.arg("mend", 0) > 0 ? "heal" : w.arg("swirl", 0) > 0 ? "swirl" : patch ? "patch" : "zone";
        PropEntity circle = rune(w, style, start, base, time);
        PropEntity center = w.arg("leave", 0) > 0 || w.arg("bare", 0) > 0 ? null : prop(w, start, 1, time);
        run(w, tick -> {
            if (tick >= time) {
                return false;
            }
            if (self) {
                at[0] = w.player.position();
            } else if (chase > 0 || drift.lengthSqr() > 0) {
                Vec3 step = drift;
                if (chase > 0) {
                    List<LivingEntity> near = Skills.targets(w.player, at[0], 12);
                    near.sort(Comparator.comparingDouble(e -> e.distanceToSqr(at[0])));
                    step = near.isEmpty() ? drift : near.get(0).position().subtract(at[0]).multiply(1, 0, 1);
                    step = step.length() > chase ? step.normalize().scale(chase) : step;
                }
                Vec3 next = floor(level, at[0].add(step));
                if (Math.abs(next.y - at[0].y) < 1.6 || tall) {
                    at[0] = tall ? at[0].add(step) : next;
                }
                if (center != null) {
                    center.setPos(at[0]);
                }
            }
            Vec3 c = at[0];
            double radius = base * (1 + grow * tick / time);
            circle.setPos(c);
            if (tick % 20 == 0) {
                Scenery.touch(w, c, radius);
            }
            if (grow > 0 && tick % 10 == 0) {
                circle.resize(radius);
            }
            if (tick % every == 0 || pull > 0) {
                List<LivingEntity> inside = Skills.targets(w.player, c, radius);
                for (LivingEntity target : inside) {
                    if (pull > 0 && target instanceof RpgMob mob && !mob.boss()) {
                        Vec3 to = c.subtract(mob.position()).multiply(1, 0, 1);
                        if (to.length() > 0.7) {
                            mob.setDeltaMovement(mob.getDeltaMovement().multiply(0.6, 1, 0.6).add(to.normalize().scale(pull)));
                        }
                    }
                    if (tick % every == 0) {
                        if (tickPower > 0) {
                            w.hit(target, tickPower * Weave.shared(inside.size()), 0, false);
                        } else {
                            w.afflict(target);
                            w.help();
                        }
                        if (chill > 0 && cold.merge(target.getId(), 1, Integer::sum) % chill == 0 && target instanceof RpgMob mob) {
                            mob.woes().freeze(36);
                        }
                    }
                }
            }
            if (tick % 20 == 0 && tick > 0) {
                if (w.arg("mend", 0) > 0) {
                    Magic.mend(w, level, c, radius, w.arg("mend", 0.02f));
                }
                if (w.element == Element.WATER && w.arg("douse", 0) > 0) {
                    level.players().stream().filter(p -> p.position().distanceTo(c) < radius).forEach(net.minecraft.world.entity.Entity::clearFire);
                }
            }
            return true;
        });
    }

    // ---- từ trên trời xuống

    private static void fall(Weave w) {
        Vec3 aim = w.aim(w.arg("range", 22));
        int count = w.ticks("count", 1), delay = w.ticks("delay", 24), gap = w.ticks("gap", 5);
        double radius = w.radius("radius", 3), scatter = w.radius("scatter", 0);
        boolean follow = w.arg("follow", 0) > 0;
        for (int i = 0; i < count; i++) {
            boolean first = i == 0;
            int wait = gap * i;
            Vec3[] spot = {null};
            run(w, tick -> {
                int t = tick - wait;
                if (t < 0) {
                    return true;
                }
                if (spot[0] == null) {
                    Vec3 base = follow ? w.aim(w.arg("range", 22)) : aim;
                    double a = w.player.getRandom().nextDouble() * Math.PI * 2, r = first ? 0 : Math.sqrt(w.player.getRandom().nextDouble()) * scatter;
                    spot[0] = floor(w.level(), base.add(Math.cos(a) * r, 0.5, Math.sin(a) * r));
                    rune(w, "sky", spot[0], radius, delay + 8);
                }
                Vec3 at = spot[0];
                if (t == Math.max(0, delay - 8) && w.spell.prop() != null) {
                    PropEntity rock = PropEntity.put(w.level(), w.spell.prop(), at.add(0, 8, 0), 1, 9);
                    if (rock != null) {
                        rock.setDeltaMovement(0, -1, 0);
                    }
                }
                if (t < delay) {
                    return true;
                }
                if (w.arg("bolt", 0) > 0) {
                    lightning(w, at);
                } else if (w.spell.prop() == null) {
                    show(w, Fx.Kind.STRIKE, at, radius * 0.7);
                }
                burst(w, at, radius);
                w.area(at, radius, w.spell.power(), w.arg("push", 0.5f));
                if (w.arg("stay", 0) > 0) {
                    prop(w, at, 0.8f, w.ticks("stay", 60));
                }
                if (first) {
                    leave(w, at);
                }
                return false;
            });
        }
    }

    /** Thân cây đổ dọc theo hướng nhìn, mỗi con chỉ bị đè một lần. */
    private static void topple(Weave w) {
        Vec3 from = w.player.position(), dir = turned(w.flat(), w.player.getRandom().nextGaussian() * w.shake * 0.4);
        int delay = w.ticks("delay", 22), n = (int) Math.round(w.radius("length", 8) / 1.2);
        run(w, tick -> {
            if (tick == 0) {
                for (int i = 0; i < n; i += 2) {
                    rune(w, "ground", floor(w.level(), from.add(dir.scale((i + 1) * 1.2))), 1.1, delay + 6);
                }
            }
            if (tick == delay - 8) {
                for (int i = 1; i <= n; i++) {
                    PropEntity log = PropEntity.put(w.level(), w.spell.prop(), floor(w.level(), from.add(dir.scale(i * 1.2))).add(0, 8, 0), 1, 9);
                    if (log != null) {
                        log.setDeltaMovement(0, -1, 0);
                    }
                }
            }
            if (tick < delay) {
                return true;
            }
            Vec3 middle = from.add(dir.scale(n * 0.6));
            burst(w, middle, 2);
            for (LivingEntity target : Skills.targets(w.player, middle, n * 0.6 + 1)) {
                Vec3 to = target.position().subtract(from).multiply(1, 0, 1);
                double along = to.dot(dir);
                if (along > 0 && along < n * 1.2 + 0.8 && to.subtract(dir.scale(along)).length() < 1.3 * w.size + target.getBbWidth() / 2) {
                    w.hit(target, w.spell.power(), 0.1);
                }
            }
            return false;
        });
    }

    // ---- từ dưới đất lên

    private static void erupt(Weave w) {
        int steps = w.ticks("line", 0), stay = w.ticks("stay", 24), again = w.ticks("again", 1), every = w.ticks("every", 20);
        double radius = w.radius("radius", 2.2f);
        if (steps > 0) {
            Vec3 dir = turned(w.flat(), w.player.getRandom().nextGaussian() * w.shake * 0.4), from = w.player.position();
            Set<Integer> struck = new HashSet<>();
            Vec3[] last = {from};
            int n = Math.round(steps * w.size);
            run(w, tick -> {
                int i = tick / 2;
                if (tick % 2 == 0) {
                    Vec3 at = floor(w.level(), last[0].add(dir.scale(i == 0 ? 1.6 : 1.1)));
                    if (Math.abs(at.y - last[0].y) > 2.1) {
                        return false;
                    }
                    last[0] = at;
                    prop(w, at, 0.75f + (i % 3) * 0.15f, stay);
                    Scenery.touch(w, at, 1.5);
                    show(w, Fx.Kind.HIT, at.add(0, 0.5, 0), 1.3);
                    if (i % 2 == 0) {
                        w.sound(at, "minecraft:block.stone.break", 0.7f, 0.8f);
                    }
                    for (LivingEntity target : Skills.targets(w.player, at, radius * 0.7)) {
                        if (struck.add(target.getId())) {
                            w.hit(target, w.spell.power(), w.arg("push", 0.2f));
                        }
                    }
                }
                return i < n;
            });
            return;
        }
        Vec3 at = w.aim(w.arg("range", 18));
        int delay = w.ticks("delay", 10);
        run(w, tick -> {
            if (tick < delay) {
                if (tick == 0) {
                    rune(w, "ground", at, radius, delay + (again > 1 ? again * every : 8));
                }
                return true;
            }
            int t = tick - delay;
            if (t == 0) {
                prop(w, at, 1, again > 1 ? again * every + 10 : stay);
                for (int i = 1; i < w.ticks("many", 1); i++) {
                    double a = i * 2.4, r = radius * (0.35 + 0.55 * i / w.arg("many", 1));
                    prop(w, floor(w.level(), at.add(Math.cos(a) * r, 0.3, Math.sin(a) * r)), 0.8f + i % 3 * 0.15f, stay);
                }
            }
            if (t % every == 0) {
                burst(w, at, radius);
                show(w, Fx.Kind.ERUPT, at, radius);
                w.area(at, radius, t == 0 ? w.spell.power() : w.arg("tick", 0.4f), w.arg("push", 0.1f), t == 0);
                if (w.arg("boost", 0) > 0) { // cột gió nâng cả người mình
                    w.level().players().stream().filter(p -> p.position().distanceTo(at) < radius + 0.5).forEach(p -> {
                        p.setDeltaMovement(p.getDeltaMovement().x, 1.05, p.getDeltaMovement().z);
                        p.hurtMarked = true;
                        Magic.state(p).feather = p.tickCount + 80;
                    });
                }
                if (t == 0) {
                    leave(w, at);
                }
            }
            return t < (again - 1) * every;
        });
    }

    // ---- phòng thủ

    private static void armor(Weave w) {
        Magic.State state = Magic.state(w.player);
        Magic.Armor armor = new Magic.Armor();
        armor.weave = w;
        armor.until = w.player.tickCount + Math.round(w.arg("time", 160) * Math.min(1.25f, w.size));
        armor.deflect = w.arg("deflect", 0) > 0;
        armor.absorb = w.ticks("absorb", 0);
        armor.reflect = w.arg("reflect", 0);
        if (state.armor != null && state.armor.circle != null) {
            state.armor.circle.fadeSoon();
        }
        state.armor = armor;
        int ticks = armor.until - w.player.tickCount;
        armor.circle = rune(w, "armor", w.player.position(), 1, ticks);
        if (w.arg("taken", 1) < 1) {
            // Áo phép méo thì che kém hơn, chuẩn thì che tốt hơn một chút, nhưng không bao giờ quá nửa.
            PlayerCombat.ward(w.player, Math.max(0.5f, 1 - (1 - w.arg("taken", 1)) * Math.min(1.15f, w.force)), ticks);
        }
        if (w.arg("heavy", 0) > 0) {
            w.player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 0, false, false));
        }
        if (w.arg("see", 0) > 0) {
            w.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, ticks + 200, 0, false, false));
        }
        if (w.arg("cleanse", 0) > 0) {
            if (!w.player.getActiveEffects().isEmpty() || w.player.isOnFire()) {
                w.help();
            }
            io.github.ducklearnit.vaeloria.combat.Care.cleanse(w.player);
        }
        show(w, Fx.Kind.HIT, w.player.position().add(0, 1, 0), 1.5);
    }

    /** Mỗi tick khi đang mặc áo phép. */
    static void wear(ServerPlayer player, Magic.Armor armor) {
        Weave w = armor.weave;
        armor.circle.setPos(player.position());
        if (player.tickCount % 20 == 0 && w.arg("mend", 0) > 0) {
            Magic.mend(w, w.level(), player.position(), w.arg("share", 0.5f), w.arg("mend", 0.01f));
        }
        if (w.arg("aura", 0) > 0 && player.tickCount % 20 == 10) {
            w.area(player.position(), w.radius("radius", 2.4f), w.arg("aura", 0.1f), 0, false);
        }
    }

    /**
     * Tường ngang trước mặt. Có prop đặc thì chặn người và quái; có pass thì ai đi qua bị đau; block: 1 chặn đạn, 2 trả đạn lại.
     */
    private static void wall(Weave w) {
        Vec3 look = w.flat(), along = new Vec3(-look.z, 0, look.x);
        Vec3 at = floor(w.level(), w.player.position().add(look.scale(w.arg("ahead", 3.2f))));
        double length = w.radius("length", 5);
        int time = w.ticks("time", 160);
        float tall = w.arg("tall", 2.4f);
        int n = (int) Math.max(2, Math.round(length));
        for (int i = 0; i < n; i++) {
            Vec3 p = floor(w.level(), at.add(along.scale(i - (n - 1) / 2.0)));
            if (Math.abs(p.y - at.y) < 2.6 && (w.arg("posts", 0) == 0 || i == 0 || i == n - 1)) {
                if (w.spell.prop() != null) {
                    PropEntity.put(w.level(), w.spell.prop(), p, 1, time, w.player.getYRot());
                }
            }
        }
        int block = w.ticks("block", 1);
        Screens.wall(w.player, at, along, length / 2 + 0.3, tall + 0.8, time, block == 0 ? null : block == 2 ? Screens.Act.REFLECT : Screens.Act.STOP, w.arg("boost", 0) > 0, w.ticks("split", 1));
        w.sound(at, w.element == Element.ICE ? "minecraft:block.glass.place" : w.element == Element.FIRE ? "minecraft:item.firecharge.use" : "minecraft:block.stone.place", 1, 0.7f);
        float pass = w.arg("pass", 0);
        boolean woeful = w.spell.woes() != null;
        rune(w, "wall", at, length / 2, tall, w.spell.prop() == null || w.arg("posts", 0) > 0, time);
        run(w, tick -> {
            if (tick % 10 == 0 && (pass > 0 || woeful)) {
                for (LivingEntity target : Skills.targets(w.player, at, length / 2 + 1)) {
                    Vec3 to = target.position().subtract(at);
                    if (Math.abs(to.dot(look)) < 0.7 + target.getBbWidth() / 2 && Math.abs(to.dot(along)) < length / 2 + 0.5) {
                        if (pass > 0) {
                            w.hit(target, pass, w.arg("push", 0), false);
                        } else {
                            w.afflict(target);
                            w.help();
                        }
                    }
                }
            }
            return tick < time;
        });
    }

    // ---- bẫy

    private static void trap(Weave w) {
        List<Trap> traps = TRAPS.computeIfAbsent(w.player, p -> new ArrayList<>());
        traps.removeIf(t -> t.sprung);
        while (traps.size() >= TRAP_LIMIT) { // đặt thêm thì cái cũ nhất tắt
            Trap old = traps.remove(0);
            old.sprung = true;
            old.circle.fadeSoon();
            if (old.prop != null) {
                old.prop.fadeSoon();
            }
        }
        Trap trap = new Trap();
        trap.weave = w;
        trap.at = w.aim(w.arg("range", 9));
        int time = w.ticks("time", 600);
        trap.prop = prop(w, trap.at, 1, time);
        traps.add(trap);
        double reach = w.arg("trigger", 1.5f);
        trap.circle = rune(w, "trap", trap.at, Math.max(0.9, reach * 0.8), time);
        run(w, tick -> {
            if (trap.sprung || tick > time) {
                trap.sprung = true;
                return false;
            }
            if (w.arg("grow", 0) > 0 && tick > 0 && tick % 80 == 0 && trap.grown < 3) { // nấm mọc thêm
                trap.grown++;
                double a = trap.grown * 2.1;
                prop(w, floor(w.level(), trap.at.add(Math.cos(a), 0.3, Math.sin(a))), 0.8f, time - tick);
            }
            if (w.arg("lure", 0) > 0 && tick % 20 == 0) {
                for (LivingEntity target : Skills.targets(w.player, trap.at, 11)) {
                    if (target instanceof RpgMob mob && !mob.boss() && mob.distanceToSqr(w.player) > 9) {
                        mob.woes().lose(25);
                        mob.setTarget(null);
                        mob.getNavigation().moveTo(trap.at.x, trap.at.y, trap.at.z, 1);
                    }
                }
            }
            if (tick > 12 && tick % 2 == 0 && !Skills.targets(w.player, trap.at, reach).isEmpty()) {
                spring(w.player, trap);
                return false;
            }
            return true;
        });
    }

    private static void spring(ServerPlayer player, Trap trap) {
        if (trap.sprung) {
            return;
        }
        trap.sprung = true;
        Weave w = trap.weave;
        trap.circle.fadeSoon();
        if (trap.prop != null) {
            trap.prop.fadeSoon();
        }
        double radius = w.radius("radius", 2.6f);
        burst(w, trap.at, radius);
        float power = w.spell.power() * (1 + 0.22f * trap.grown);
        if (w.arg("single", 0) > 0) { // hoa chỉ ngoạm một con
            Skills.targets(player, trap.at, radius).stream().min(Comparator.comparingDouble(e -> e.distanceToSqr(trap.at))).ifPresent(t -> w.hit(t, power, 0));
        } else {
            w.area(trap.at, radius, power, w.arg("push", 0.3f));
        }
        leave(w, trap.at);
        if (w.arg("chain", 0) > 0) {
            for (Trap other : List.copyOf(TRAPS.getOrDefault(player, List.of()))) {
                if (!other.sprung && other.weave.arg("chain", 0) > 0 && other.at.distanceTo(trap.at) < 6) {
                    after(w, 5, () -> spring(player, other));
                }
            }
        }
    }

    // ---- trói

    private static boolean bind(Weave w) {
        LivingEntity aimed = Skills.aimed(w.player, w.arg("range", 18));
        List<LivingEntity> targets = new ArrayList<>();
        int many = w.ticks("many", 1);
        if (many > 1) {
            Vec3 at = aimed == null ? w.aim(w.arg("range", 18)) : aimed.position();
            targets.addAll(Skills.targets(w.player, at, w.radius("radius", 3.5f)));
            targets.sort(Comparator.comparingDouble(e -> e.distanceToSqr(at)));
        } else if (aimed instanceof RpgMob) {
            targets.add(aimed);
        }
        if (targets.isEmpty()) {
            w.player.displayClientMessage(Component.literal("Nhìn thẳng vào một con quái rồi hãy trói."), true);
            return false;
        }
        targets = targets.subList(0, Math.min(Math.round(many * (many > 1 ? w.size : 1)), targets.size()));
        int time = w.ticks("time", 60);
        for (LivingEntity target : targets) {
            line(w, w.player.getEyePosition().add(0, -0.4, 0), target.position().add(0, target.getBbHeight() * 0.5, 0));
            w.hit(target, w.spell.power(), 0);
            if (w.arg("pull", 0) > 0 && target instanceof RpgMob mob && !mob.boss()) {
                Vec3 to = w.player.position().subtract(mob.position()).multiply(1, 0, 1);
                double far = Math.max(0, to.length() - 2.5);
                Vec3 v = to.normalize().scale(Math.min(1.6, far * 0.15 * w.arg("pull", 1)));
                mob.setDeltaMovement(v.x, 0.3, v.z);
                mob.hurtMarked = true;
            }
            PropEntity prop = prop(w, target.position(), Math.max(1, target.getBbWidth() * 1.2f), time);
            float tick = w.arg("tick", 0);
            PropEntity ties = rune(w, "bind", target.position(), Math.max(0.6, target.getBbWidth() * 0.85), target.getBbHeight(), prop == null, time);
            run(w, t -> {
                if (t > time || !target.isAlive()) {
                    ties.fadeSoon();
                    if (prop != null) {
                        prop.fadeSoon();
                    }
                    return false;
                }
                ties.setPos(target.position());
                if (prop != null) {
                    prop.setPos(target.position());
                }
                if (tick > 0 && t > 0 && t % 20 == 0) {
                    w.hit(target, tick, 0, false);
                }
                return true;
            });
        }
        if (w.arg("link", 0) > 0 && targets.size() > 1) {
            link(w, targets, time);
        }
        return true;
    }

    private record Link(LivingEntity a, LivingEntity b, Weave weave, long until) {}

    private static final List<Link> LINKS = new ArrayList<>();
    private static boolean sharing;

    private static void link(Weave w, List<LivingEntity> targets, int time) {
        LINKS.removeIf(l -> l.until < w.level().getGameTime() || !l.a.isAlive() || !l.b.isAlive() || l.weave.player == w.player);
        LINKS.add(new Link(targets.get(0), targets.get(1), w, w.level().getGameTime() + time));
    }

    /** Một trong hai con bị xích dính đòn: con kia chịu ba phần mười. Phần chia không lan tiếp. */
    public static void share(ServerPlayer player, LivingEntity struck, float power) {
        if (sharing || LINKS.isEmpty()) {
            return;
        }
        for (Link link : List.copyOf(LINKS)) {
            LivingEntity other = link.a == struck ? link.b : link.b == struck ? link.a : null;
            if (other != null && other.isAlive() && link.until >= struck.level().getGameTime()) {
                sharing = true;
                try {
                    Strike.dot(power * 0.3f, null).hit(player, other, 0);
                } finally {
                    sharing = false;
                }
            }
        }
    }

    // ---- di chuyển

    private static void dash(Weave w) {
        ServerPlayer player = w.player;
        Vec3 dir = w.flat();
        int time = w.ticks("time", 7);
        double speed = w.arg("speed", 1.05f);
        Set<Integer> struck = new HashSet<>();
        if (w.arg("safe", 0) > 0) {
            PlayerCombat.state(player).safeUntil = player.tickCount + w.ticks("safe", 7);
        }
        Vec3 from = player.position();
        follow(w, time);
        run(w, tick -> {
            player.setDeltaMovement(dir.x * speed, Math.min(0.1, player.getDeltaMovement().y), dir.z * speed);
            player.hurtMarked = true;
            player.fallDistance = 0;
            for (LivingEntity target : Skills.targets(player, player.position(), 1.5)) {
                if (struck.add(target.getId())) {
                    w.hit(target, w.spell.power(), w.arg("push", 0.2f));
                }
            }
            if (tick >= time) {
                player.setDeltaMovement(dir.x * 0.2, 0, dir.z * 0.2);
                player.hurtMarked = true;
                if (w.arg("leave", 0) > 0) { // vệt phép dọc đường vừa đi, hai vùng nhỏ nối nhau
                    Vec3 to = player.position();
                    zone(w, floor(w.level(), from.lerp(to, 0.3)), w.ticks("leave", 60), w.arg("ember", 0.12f));
                    zone(w, floor(w.level(), from.lerp(to, 0.75)), w.ticks("leave", 60), w.arg("ember", 0.12f));
                }
                return false;
            }
            return true;
        });
    }

    /** Vệt phép bám theo người đang lướt. */
    private static void follow(Weave w, int time) {
        Fx.send(w.level(), Fx.Kind.TRAIL, w.element, w.spell.other(), w.player.position(), w.player.position(), 1, time, w.player);
    }

    private static boolean blink(Weave w) {
        ServerPlayer player = w.player;
        Vec3 from = player.position(), to = Skills.landing(player, w.radius("range", 7));
        if (to.distanceToSqr(from) < 2) {
            player.displayClientMessage(Component.literal("Phía trước bị chắn."), true);
            return false;
        }
        line(w, from.add(0, 1, 0), to.add(0, 1, 0));
        if (w.spell.power() > 0) {
            for (LivingEntity target : Skills.targets(player, from.lerp(to, 0.5), from.distanceTo(to) / 2 + 0.6)) {
                if (target.getBoundingBox().inflate(0.8).clip(from.add(0, 1, 0), to.add(0, 1, 0)).isPresent()) {
                    w.hit(target, w.spell.power(), 0.2);
                }
            }
        }
        player.teleportTo(to.x, to.y, to.z);
        player.fallDistance = 0;
        return true;
    }

    private static void leap(Weave w) {
        ServerPlayer player = w.player;
        Vec3 dir = w.flat();
        player.setDeltaMovement(player.getDeltaMovement().x * 0.5 + dir.x * w.arg("forward", 0.35f), w.arg("up", 0.95f), player.getDeltaMovement().z * 0.5 + dir.z * w.arg("forward", 0.35f));
        player.hurtMarked = true;
        player.fallDistance = 0;
        Magic.state(player).feather = player.tickCount + w.ticks("feather", 100);
        if (w.arg("glide", 0) > 0) {
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, w.ticks("glide", 60), 0, false, false));
            int time = w.ticks("glide", 60);
            run(w, tick -> {
                if (tick > 8 && player.onGround() || tick > time) {
                    player.removeEffect(MobEffects.SLOW_FALLING);
                    return false;
                }
                Vec3 look = w.look().multiply(1, 0, 1).normalize().scale(0.055);
                Vec3 v = player.getDeltaMovement();
                if (tick > 6 && v.horizontalDistance() < 0.6) {
                    player.setDeltaMovement(v.add(look));
                    player.hurtMarked = true;
                }
                return true;
            });
        }
        show(w, Fx.Kind.BURST, player.position().add(0, 0.1, 0), 1.5);
        follow(w, w.ticks("glide", 14));
        if (w.spell.power() > 0) {
            w.area(player.position(), w.radius("radius", 2.4f), w.spell.power(), 0.9);
        }
    }

    /** Đường băng dưới chân: chạy nhanh, đi được trên mặt nước. */
    private static void slide(Weave w) {
        ServerPlayer player = w.player;
        int time = w.ticks("time", 100);
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, time, 2, false, false));
        follow(w, time);
        run(w, tick -> {
            BlockPos under = BlockPos.containing(player.getX() + player.getDeltaMovement().x * 4, player.getY() - 0.2, player.getZ() + player.getDeltaMovement().z * 4);
            if (tick % 2 == 0) {
                for (BlockPos pos : new BlockPos[] {under, player.blockPosition().below(), player.blockPosition()}) {
                    boolean water = w.level().getFluidState(pos).isSource() && w.level().getBlockState(pos.above()).isAir();
                    Vec3 at = Vec3.atBottomCenterOf(pos);
                    if (water && w.level().getEntitiesOfClass(PropEntity.class, new net.minecraft.world.phys.AABB(pos)).isEmpty()) {
                        PropEntity.put(w.level(), w.spell.prop(), at, 1, 50);
                    }
                }
            }
            if (player.isInWater()) { // đang lội thì nổi lên mặt băng
                player.setDeltaMovement(player.getDeltaMovement().add(0, 0.12, 0));
                player.hurtMarked = true;
            }
            return tick < time;
        });
    }

    /** Lặn xuống rồi trồi lên phía trước. Đi theo mặt đất trống nên không chui qua tường hay cửa khóa. */
    private static boolean burrow(Weave w) {
        ServerPlayer player = w.player;
        Vec3 from = player.position(), to = Skills.landing(player, w.radius("range", 8));
        if (!player.onGround() || to.distanceToSqr(from) < 2) {
            player.displayClientMessage(Component.literal("Ở đây không lặn xuống đất được."), true);
            return false;
        }
        int time = 12;
        PlayerCombat.state(player).safeUntil = player.tickCount + time + 2;
        player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, time, 0, false, false));
        run(w, tick -> {
            Vec3 at = from.lerp(to, Math.min(1, tick / (double) time));
            if (tick % 2 == 0) {
                show(w, Fx.Kind.PUFF, at.add(0, 0.15, 0), 1.6);
            }
            player.setDeltaMovement(Vec3.ZERO);
            player.hurtMarked = true;
            if (tick < time) {
                return true;
            }
            player.teleportTo(to.x, to.y, to.z);
            player.fallDistance = 0;
            burst(w, to, 2);
            w.area(to, w.radius("radius", 2.4f), w.spell.power(), 0.3);
            return false;
        });
        return true;
    }

    private static boolean grapple(Weave w) {
        ServerPlayer player = w.player;
        Vec3 eye = player.getEyePosition();
        BlockHitResult hit = w.level().clip(new ClipContext(eye, eye.add(w.look().scale(w.radius("range", 16))), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (hit.getType() != HitResult.Type.BLOCK || hit.getLocation().distanceTo(eye) < 3) {
            player.displayClientMessage(Component.literal("Dây leo chưa với tới chỗ bám nào."), true);
            return false;
        }
        Vec3 to = hit.getLocation();
        Magic.state(player).feather = player.tickCount + 100;
        run(w, tick -> {
            Vec3 pull = to.subtract(player.position().add(0, 1, 0));
            if (tick % 3 == 0) {
                line(w, player.position().add(0, 1.1, 0), to);
            }
            if (pull.length() < 1.8 || tick > 28 || player.isCrouching()) {
                player.setDeltaMovement(player.getDeltaMovement().multiply(0.4, 0, 0.4).add(0, 0.42, 0));
                player.hurtMarked = true;
                return false;
            }
            player.setDeltaMovement(pull.normalize().scale(0.85));
            player.hurtMarked = true;
            player.fallDistance = 0;
            return true;
        });
        return true;
    }

    private static void decoy(Weave w) {
        Vec3 at = w.player.position();
        PropEntity image = prop(w, at, 1, w.ticks("time", 90));
        for (LivingEntity target : Skills.targets(w.player, at, 14)) {
            if (target instanceof RpgMob mob && !mob.boss()) {
                mob.woes().lose(w.ticks("time", 90));
                mob.setTarget(null);
                mob.getNavigation().moveTo(at.x, at.y, at.z, 1.1);
                w.help();
            }
        }
        w.player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 1, false, false));
        run(w, tick -> {
            if (tick >= w.ticks("time", 90)) {
                if (w.spell.power() > 0) {
                    burst(w, at, w.radius("radius", 2.5f));
                    w.area(at, w.radius("radius", 2.5f), w.spell.power(), 0.4);
                }
                return false;
            }
            return true;
        });
    }

    // ---- riêng lẻ

    /** Sét nhảy từ con này sang con kia, yếu dần; con bị ướt thì nhảy xa hơn. */
    private static boolean chain(Weave w) {
        LivingEntity first = Skills.aimed(w.player, w.arg("range", 14));
        if (first == null) {
            first = Skills.targets(w.player, w.player.position().add(w.flat().scale(5)), 5).stream().findFirst().orElse(null);
        }
        if (first == null) {
            cone(w, 0, true);
            return true;
        }
        Set<LivingEntity> struck = new HashSet<>();
        Vec3 from = w.player.getEyePosition().add(0, -0.3, 0);
        float power = w.spell.power();
        for (int hop = 0; hop < Math.round(w.arg("hops", 4) * w.size) && first != null; hop++) {
            LivingEntity now = first;
            Vec3 at = now.position().add(0, now.getBbHeight() * 0.6, 0);
            line(w, from, at);
            boolean wet = now instanceof RpgMob mob && mob.woes().wet();
            w.hit(now, power, 0.1);
            struck.add(now);
            power *= 0.82f;
            from = at;
            first = Skills.targets(w.player, now.position(), wet ? 8 : 5).stream().filter(e -> !struck.contains(e)).min(Comparator.comparingDouble(e -> e.distanceToSqr(now))).orElse(null);
        }
        return true;
    }

    private static void orbit(Weave w) {
        Magic.State state = Magic.state(w.player);
        int count = w.ticks("count", 4), time = w.ticks("time", 240);
        state.stones = count;
        state.stoneWeave = w;
        List<PropEntity> stones = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            stones.add(prop(w, w.player.position().add(0, 1, 0), 0.5f, time));
        }
        run(w, tick -> {
            if (tick >= time || state.stones <= 0 || state.stoneWeave != w) {
                stones.forEach(s -> {
                    if (s != null) {
                        s.discard();
                    }
                });
                state.stones = state.stoneWeave == w ? 0 : state.stones;
                return false;
            }
            while (stones.size() > state.stones) {
                PropEntity gone = stones.remove(stones.size() - 1);
                if (gone != null) {
                    gone.discard();
                }
            }
            for (int i = 0; i < stones.size(); i++) {
                double a = tick * 0.12 + i * Math.PI * 2 / stones.size();
                if (stones.get(i) != null) {
                    stones.get(i).setPos(w.player.getX() + Math.cos(a) * 1.7, w.player.getY() + 0.9, w.player.getZ() + Math.sin(a) * 1.7);
                }
            }
            if (tick % 20 == 0) {
                w.area(w.player.position(), 2.3, w.arg("tick", 0.15f), 0.4, false);
            }
            return true;
        });
    }

    /** Bắn một viên đá đang bay quanh. */
    static void stone(Weave w) {
        fire(w, w.look(), 0, new HashMap<>());
        w.sound(w.player.position(), "minecraft:entity.ender_dragon.shoot", 0.3f, 1.8f);
    }

    private static void rod(Weave w) {
        Vec3 at = w.aim(w.arg("range", 16));
        int time = w.ticks("time", 240);
        Rod old = RODS.put(w.player, new Rod(at, w.level().getGameTime() + time, prop(w, at, 1, time)));
        if (old != null && old.prop != null) {
            old.prop.fadeSoon();
        }
        burst(w, at, 2);
        w.area(at, w.radius("radius", 2.2f), w.spell.power(), 0.3);
    }

    /** Phép Lôi vừa trúng thì một nhánh sét chạy về cọc thu lôi, mỗi lần phóng chỉ một nhánh. */
    static void conduct(Weave w, LivingEntity struck) {
        Rod rod = RODS.get(w.player);
        if (rod == null || rod.until < w.level().getGameTime() || w.spell.run().contains("rod") || rod.at.distanceTo(struck.position()) > 14) {
            return;
        }
        line(w, struck.position().add(0, 1, 0), rod.at.add(0, 2, 0));
        for (LivingEntity target : Skills.targets(w.player, rod.at, 3.5)) {
            w.hit(target, 0.7f, 0.2, false);
        }
    }

    /** Cột đá: ngắm xa thì hất quái, ngắm ngay chân mình thì nâng mình lên. */
    private static void pillar(Weave w) {
        Vec3 at = w.aim(w.arg("range", 14));
        int stay = w.ticks("stay", 100);
        boolean self = at.subtract(w.player.position()).horizontalDistance() < 1.6;
        if (self) {
            Vec3 foot = w.player.position();
            double up = Spell.PROPS.get(w.spell.prop()).blocks().size();
            if (!w.level().noCollision(w.player, w.player.getBoundingBox().expandTowards(0, up, 0))) {
                up = 0;
            }
            if (up > 0) {
                w.player.teleportTo(foot.x, foot.y + up + 0.05, foot.z);
                w.player.setDeltaMovement(0, 0.1, 0);
                w.player.hurtMarked = true;
                PropEntity.put(w.level(), w.spell.prop(), foot, 1, stay);
                w.help();
            }
        } else {
            burst(w, at, 1.8);
            w.area(at, w.radius("radius", 1.8f), w.spell.power(), 0.2);
            after(w, 6, () -> prop(w, at, 1, stay));
        }
    }

    /** Cây Đèn Trời: hồi mana cho người đứng gần, mỗi cây chỉ cho một lượng có hạn nên không nuôi được mình mãi. */
    private static void lanternTree(Weave w) {
        Vec3 at = w.aim(w.arg("range", 12));
        int time = w.ticks("time", 200);
        prop(w, at, 1, time);
        double radius = w.radius("radius", 4.5f);
        float[] left = {w.arg("give", 26)};
        rune(w, "zone", at, radius, time);
        burst(w, at, 2);
        run(w, tick -> {
            if (tick % 20 == 0 && tick > 0) {
                float give = Math.min(left[0], w.arg("give", 26) * 20 / time);
                for (ServerPlayer friend : w.level().players()) {
                    Magic.State state = Magic.state(friend);
                    if (friend.position().distanceTo(at) < radius && state.mana >= 0) {
                        state.mana += give;
                        w.help();
                    }
                }
                left[0] -= give;
                w.area(at, radius, w.arg("tick", 0.15f), 0, false);
            }
            return tick < time;
        });
    }
}
