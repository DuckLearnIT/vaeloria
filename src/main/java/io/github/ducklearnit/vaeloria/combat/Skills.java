package io.github.ducklearnit.vaeloria.combat;

import io.github.ducklearnit.vaeloria.core.CombatData;
import io.github.ducklearnit.vaeloria.core.Element;
import io.github.ducklearnit.vaeloria.mob.RpgMob;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Các cách ra đòn mà combat.json ghép thành chiêu, cùng những mảnh hiệu ứng dùng chung. */
public final class Skills {
    /** Một lần ra chiêu. {@code boost} gộp nghề phụ yếu hơn và phát đầu sau khi đổi hệ. */
    record Cast(ServerPlayer player, PlayerCombat.State state, CombatData.Skill skill, float boost) {
        ServerLevel level() {
            return player.serverLevel();
        }

        float arg(String key, float fallback) {
            return skill.arg(key, fallback);
        }

        int ticks(String key, int fallback) {
            return Math.round(arg(key, fallback));
        }

        Element element() {
            return "self".equals(skill.element()) ? state.element : Element.of(skill.element());
        }

        /** Đòn của chiêu này, {@code base} là hệ số khi dữ liệu không ghi power. */
        Strike strike(float base) {
            float power = arg("power", base);
            return Strike.of(power * boost).poise(arg("poise", power > 2 ? 25 : 10)).element(element());
        }
    }

    interface Run {
        /** @return false nếu không ra được */
        boolean go(Cast cast);
    }

    private static final Map<String, Run> RUNS = new HashMap<>();

    private static void run(String name, Consumer<Cast> body) {
        RUNS.put(name, cast -> {
            body.accept(cast);
            return true;
        });
    }

    static {
        // chém trước mặt: reach, cone (cos nửa góc), push
        run("sweep", c -> PlayerCombat.sweep(c.player, c.arg("reach", 3.6f), c.arg("cone", 0.25f), c.strike(2.2f), c.arg("push", 0.9f)));
        // bùng quanh người, không dính đòn trong safe tick
        run("nova", c -> {
            io.github.ducklearnit.vaeloria.magic.Fx.at(c.level(), io.github.ducklearnit.vaeloria.magic.Fx.Kind.BURST, io.github.ducklearnit.vaeloria.core.Element.LIGHT, null, c.player.position().add(0, 0.6, 0), c.arg("reach", 4.6f) * 0.8);
            c.state.safeUntil = c.player.tickCount + c.ticks("safe", 0);
            PlayerCombat.sweep(c.player, c.arg("reach", 4.6f), -1, c.strike(3.2f), c.arg("push", 1.6f));
        });
        // dậm đất ở cách người ahead khối
        run("quake", c -> quake(c.player, c.player.position().add(PlayerCombat.flat(c.player).scale(c.arg("ahead", 0))), c.arg("radius", 3.2f), c.strike(2.3f), c.arg("push", 0.7f)));
        // bắn đạn của chiêu: count viên xòe spread độ
        run("shot", c -> {
            int count = c.ticks("count", 1);
            for (int i = 0; i < count; i++) {
                Shots.fire(c.player, c.skill.shot(), c.state.element, c.arg("power", 1) * c.boost, 1, 0, (i - (count - 1) / 2f) * c.arg("spread", 8));
            }
        });
        // phả hình quạt
        run("cone", Skills::cone);
        // nổ tại chỗ đang nhìn, range 0 là ngay dưới chân
        run("burst", c -> burst(c.player, c.arg("range", 0) > 0 ? ground(c.player, c.arg("range", 0)) : c.player.position(), c.element(), c.arg("radius", 3), c.strike(1.1f), c.arg("push", 0.4f)));
        // gọi quái về phía mình
        run("taunt", c -> {
            double range = c.arg("range", 12);
            io.github.ducklearnit.vaeloria.magic.Fx.at(c.level(), io.github.ducklearnit.vaeloria.magic.Fx.Kind.PUFF, io.github.ducklearnit.vaeloria.core.Element.FIRE, null, c.player.position().add(0, 1, 0), 2);
            for (RpgMob mob : c.level().getEntitiesOfClass(RpgMob.class, c.player.getBoundingBox().inflate(range, 5, range), RpgMob::isAlive)) {
                mob.taunt(c.player, c.ticks("time", 120));
                io.github.ducklearnit.vaeloria.magic.Fx.at(c.level(), io.github.ducklearnit.vaeloria.magic.Fx.Kind.HIT, io.github.ducklearnit.vaeloria.core.Element.FIRE, null, mob.getEyePosition().add(0, 0.4, 0), 0.5);
            }
        });
        // giảm sát thương nhận vào còn taken, cho đồng đội trong share khối
        run("ward", c -> {
            for (ServerPlayer friend : Care.party(c.level(), c.player.position(), c.arg("share", 0.5f))) {
                PlayerCombat.ward(friend, c.arg("taken", 0.65f), c.ticks("time", 120));
                io.github.ducklearnit.vaeloria.magic.Fx.at(c.level(), io.github.ducklearnit.vaeloria.magic.Fx.Kind.PUFF, io.github.ducklearnit.vaeloria.core.Element.EARTH, null, friend.position().add(0, 1, 0), 1.1);
            }
        });
        // hồi mend phần máu cho nhóm trong share khối, cleanse 1 là xóa trạng thái xấu
        run("mend", c -> {
            for (ServerPlayer friend : Care.party(c.level(), c.player.position(), c.arg("share", 8))) {
                if (c.arg("cleanse", 0) > 0) {
                    Care.cleanse(friend);
                }
                Care.heal(c.player, friend, c.arg("mend", 0.2f) * c.boost);
            }
            io.github.ducklearnit.vaeloria.magic.Fx.at(c.level(), io.github.ducklearnit.vaeloria.magic.Fx.Kind.BURST, io.github.ducklearnit.vaeloria.core.Element.LIGHT, null, c.player.position(), 3);
        });
        RUNS.put("blink", Skills::blink);
        RUNS.put("mark", Skills::mark);
        run("dash", Zones::dash);
        run("whirl", Zones::whirl);
        run("aura", Zones::aura);
        run("storm", Zones::storm);
        run("rain", Zones::rain);
        run("floats", Zones::floats);
    }

    private Skills() {}

    /** Tên mọi cách ra đòn, để kiểm tra dữ liệu. */
    public static Set<String> runs() {
        return RUNS.keySet();
    }

    /** {@code run} có thể ghép nhiều cách, cách nhau bằng dấu cách; cách đầu hỏng thì cả chiêu hỏng. */
    static boolean cast(ServerPlayer player, PlayerCombat.State state, CombatData.Skill skill, float boost) {
        Cast cast = new Cast(player, state, skill, boost);
        boolean first = true;
        for (String name : skill.run().split(" ")) {
            if (!RUNS.get(name).go(cast) && first) {
                return false;
            }
            first = false;
        }
        player.swing(net.minecraft.world.InteractionHand.MAIN_HAND, true);
        if (skill.sound() != null) {
            player.level().playSound(null, player.blockPosition(), SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse(skill.sound())), SoundSource.PLAYERS, 0.9f, skill.pitch() > 0 ? skill.pitch() : 1);
        }
        return true;
    }

    private static void cone(Cast c) {
        ServerPlayer player = c.player;
        Element element = c.element();
        Vec3 look = PlayerCombat.flat(player);
        double reach = c.arg("reach", 7.5f);
        io.github.ducklearnit.vaeloria.magic.Fx.send(c.level(), io.github.ducklearnit.vaeloria.magic.Fx.Kind.FRONT, element == null ? Element.WIND : element, null, player.position(), player.position().add(look), reach, 42, player);
        for (LivingEntity target : targets(player, player.position(), reach)) {
            if (target.position().subtract(player.position()).multiply(1, 0, 1).normalize().dot(look) > c.arg("cone", 0.72f)) {
                c.strike(1.5f).van(PlayerCombat.rangedVan(player, target, 8)).hit(player, target, c.arg("push", 0));
            }
        }
    }

    /** Biến đi về hướng nhìn, để lại vụ nổ nếu chiêu có radius. */
    private static boolean blink(Cast c) {
        ServerPlayer player = c.player;
        Vec3 from = player.position(), to = landing(player, c.arg("range", 7));
        if (to.distanceToSqr(from) < 2) {
            return false;
        }
        if (c.arg("radius", 0) > 0) {
            burst(player, from, c.element(), c.arg("radius", 3), c.strike(1.1f), 0.4);
        }
        player.teleportTo(to.x, to.y, to.z);
        player.fallDistance = 0;
        c.state.safeUntil = player.tickCount + c.ticks("safe", 4);
        io.github.ducklearnit.vaeloria.magic.Fx.at(c.level(), io.github.ducklearnit.vaeloria.magic.Fx.Kind.PUFF, io.github.ducklearnit.vaeloria.core.Element.WIND, null, to.add(0, 1, 0), 1);
        return true;
    }

    private static boolean mark(Cast c) {
        LivingEntity target = aimed(c.player, c.arg("range", 34));
        if (!(target instanceof RpgMob mob)) {
            c.player.displayClientMessage(Component.literal("Nhìn thẳng vào một con quái rồi hãy đánh dấu."), true);
            return false;
        }
        mob.woes().mark(c.ticks("time", 200));
        io.github.ducklearnit.vaeloria.magic.Fx.at(c.level(), io.github.ducklearnit.vaeloria.magic.Fx.Kind.HIT, io.github.ducklearnit.vaeloria.core.Element.LIGHT, null, target.getEyePosition(), 0.8);
        return true;
    }

    /** Vụ nổ của một hệ quanh một điểm. */
    static void burst(ServerPlayer player, Vec3 at, Element element, double radius, Strike strike, double push) {
        ServerLevel level = player.serverLevel();
        io.github.ducklearnit.vaeloria.magic.Fx.at(level, io.github.ducklearnit.vaeloria.magic.Fx.Kind.BURST, element, null, at, radius);
        level.playSound(null, at.x, at.y, at.z, element == Element.FIRE ? SoundEvents.FIRECHARGE_USE : element == Element.ICE ? SoundEvents.GLASS_BREAK : SoundEvents.PHANTOM_SWOOP,
                SoundSource.PLAYERS, 0.9f, 0.9f);
        for (LivingEntity target : targets(player, at, radius)) {
            strike.van(PlayerCombat.rangedVan(player, target, 6)).hit(player, target, push);
        }
    }

    public static ParticleOptions particle(Element element) {
        return element == null ? ParticleTypes.END_ROD : switch (element) {
            case FIRE -> ParticleTypes.FLAME;
            case ICE -> ParticleTypes.SNOWFLAKE;
            case WIND -> ParticleTypes.CLOUD;
            case WATER -> ParticleTypes.SPLASH;
            case EARTH -> new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ROOTED_DIRT.defaultBlockState());
            case WOOD -> ParticleTypes.COMPOSTER;
            case THUNDER -> ParticleTypes.ELECTRIC_SPARK;
            case LIGHT -> ParticleTypes.END_ROD;
        };
    }

    /** Khói nhỏ ở đầu trượng khi đổi hệ. */
    static void puff(ServerPlayer player, Element element) {
        Vec3 at = player.getEyePosition().add(player.getLookAngle().scale(0.9)).add(0, -0.25, 0);
        io.github.ducklearnit.vaeloria.magic.Fx.at(player.serverLevel(), io.github.ducklearnit.vaeloria.magic.Fx.Kind.HIT, element, null, at, 0.5);
        PlayerCombat.sound(player, element == Element.FIRE ? SoundEvents.FLINTANDSTEEL_USE : element == Element.ICE ? SoundEvents.AMETHYST_BLOCK_HIT : SoundEvents.PHANTOM_FLAP, 0.6f, 1.4f);
    }

    public static void ring(ServerLevel level, ParticleOptions particle, Vec3 at, double radius, int dots) {
        for (int i = 0; i < dots; i++) {
            double a = i * Math.PI * 2 / dots;
            level.sendParticles(particle, at.x + Math.cos(a) * radius, at.y, at.z + Math.sin(a) * radius, 1, 0, 0.05, 0, 0.01);
        }
    }

    /** Dậm đất: đất đá bắn lên và mọi quái trong vòng dính đòn. */
    static void quake(ServerPlayer player, Vec3 at, double radius, Strike strike, double push) {
        ServerLevel level = player.serverLevel();
        BlockState ground = level.getBlockState(player.getOnPos());
        BlockParticleOption dust = new BlockParticleOption(ParticleTypes.BLOCK, ground.isAir() ? Blocks.STONE.defaultBlockState() : ground);
        for (double r = 0.8; r <= radius; r += 0.9) {
            for (int i = 0; i < r * 7; i++) {
                double a = i * Math.PI * 2 / (r * 7);
                level.sendParticles(dust, at.x + Math.cos(a) * r, at.y + 0.15, at.z + Math.sin(a) * r, 3, 0.15, 0.3, 0.15, 0.1);
            }
        }
        PlayerCombat.sound(player, SoundEvents.GENERIC_EXPLODE.value(), 0.5f, 1.2f);
        PlayerCombat.sound(player, SoundEvents.ANVIL_LAND, 0.35f, 0.7f);
        around(player, at, radius, strike, push);
        player.resetAttackStrengthTicker();
    }

    static void around(ServerPlayer player, Vec3 at, double radius, Strike strike, double push) {
        targets(player, at, radius).forEach(target -> strike.hit(player, target, push));
    }

    /** Quái trong một vòng tròn. Đòn lan không đụng tới gia súc và dân làng. */
    public static java.util.List<LivingEntity> targets(ServerPlayer player, Vec3 at, double radius) {
        return player.level().getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(radius + 1, 2.5, radius + 1),
                e -> e instanceof Enemy && PlayerCombat.canHit(player, e) && e.position().subtract(at).horizontalDistance() <= radius + e.getBbWidth() / 2);
    }

    /** Quái nằm ngay giữa tầm nhìn. */
    public static LivingEntity aimed(ServerPlayer player, double range) {
        Vec3 eye = player.getEyePosition(), look = player.getLookAngle(), end = eye.add(look.scale(range));
        HitResult wall = player.level().clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        end = wall.getLocation();
        Predicate<Entity> ok = e -> e instanceof LivingEntity living && PlayerCombat.canHit(player, living);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(player.level(), player, eye, end, new AABB(eye, end).inflate(1.5), ok, 0.6f);
        return hit == null ? null : (LivingEntity) hit.getEntity();
    }

    /** Điểm trên mặt đất mà người chơi đang nhìn tới. */
    public static Vec3 ground(ServerPlayer player, double range) {
        LivingEntity target = aimed(player, range);
        if (target != null) {
            return target.position();
        }
        Vec3 eye = player.getEyePosition();
        Vec3 end = player.level().clip(new ClipContext(eye, eye.add(player.getLookAngle().scale(range)), ClipContext.Block.COLLIDER, player.isUnderWater() ? ClipContext.Fluid.NONE : ClipContext.Fluid.WATER, player)).getLocation();
        Vec3 near = end.subtract(player.getLookAngle().scale(0.3));
        HitResult floor = player.level().clip(new ClipContext(near, near.add(0, -24, 0), ClipContext.Block.COLLIDER, player.isUnderWater() ? ClipContext.Fluid.NONE : ClipContext.Fluid.WATER, player));
        return floor.getLocation();
    }

    /** Chỗ đứng được xa nhất theo hướng nhìn, không xuyên tường. */
    public static Vec3 landing(ServerPlayer player, double range) {
        Vec3 look = PlayerCombat.flat(player), best = player.position();
        for (double d = 1; d <= range; d += 0.5) {
            Vec3 next = null;
            for (double up = 0; up <= 1.05 && next == null; up += 0.5) {
                Vec3 at = new Vec3(player.getX() + look.x * d, best.y + up, player.getZ() + look.z * d);
                if (player.level().noCollision(player, player.getDimensions(player.getPose()).makeBoundingBox(at))) {
                    next = at;
                }
            }
            if (next == null) {
                break;
            }
            // Đi theo mặt đất khi xuống dốc, nhưng không tự nhảy xuống vực.
            for (int down = 0; down < 6 && player.level().noCollision(player, player.getDimensions(player.getPose()).makeBoundingBox(next.add(0, -0.5, 0))); down++) {
                next = next.add(0, -0.5, 0);
            }
            best = next;
        }
        return best;
    }
}
