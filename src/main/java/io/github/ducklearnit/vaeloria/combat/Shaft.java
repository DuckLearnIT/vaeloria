package io.github.ducklearnit.vaeloria.combat;

import io.github.ducklearnit.vaeloria.core.Spots;
import io.github.ducklearnit.vaeloria.core.Tip;
import io.github.ducklearnit.vaeloria.magic.Screens;
import io.github.ducklearnit.vaeloria.mob.RpgMob;
import io.github.ducklearnit.vaeloria.registry.ModEntities;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** Tên, dao, mũi nỏ và lao của Cung Thủ. Bay cong, trúng từng phần thân, cắm lại vào chỗ trúng; dao thì gọi về được. */
public final class Shaft extends Projectile {
    public enum Look { ARROW, SHORT, KNIFE, BOLT, AMBER, SUN, SPEAR }

    private static final byte FLY = 0;
    private static final byte GROUND = 1;
    private static final byte BODY = 2;
    private static final byte HOME = 3;
    private static final EntityDataAccessor<Integer> LOOK = SynchedEntityData.defineId(Shaft.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TIP = SynchedEntityData.defineId(Shaft.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Byte> MODE = SynchedEntityData.defineId(Shaft.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Integer> HOST = SynchedEntityData.defineId(Shaft.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Vector3f> SPOT = SynchedEntityData.defineId(Shaft.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Vector3f> WAY = SynchedEntityData.defineId(Shaft.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Integer> GLOW = SynchedEntityData.defineId(Shaft.class, EntityDataSerializers.INT);
    /** Phía người chơi gắn vào đây để vẽ vệt bay. */
    public static java.util.function.Consumer<Shaft> trace = shaft -> {};

    float power = 1;
    float poise = 10;
    float push;
    int van;
    /** Đi xuyên thêm được mấy con, mỗi con mất bao nhiêu lực. */
    int pierce;
    float keep = 1;
    /** Thả đúng lúc vòng ngắm nhỏ nhất. */
    boolean perfect;
    boolean bounced;
    /** Lửa đã bén vào đầu tên. */
    boolean lit;
    /** Chiêu đang đi theo mũi này. */
    final Set<String> arts = new HashSet<>();
    final Set<Integer> struck = new HashSet<>();
    Vec3 from = Vec3.ZERO;
    private double gravity = 0.045;
    int stuckAt;
    private int life = 200;
    /** Việc phải làm khi đang cắm mà tới giờ: mũi hổ phách. */
    Runnable fuse;
    int fuseAt = -1;
    private int age;

    public Shaft(EntityType<? extends Shaft> type, Level level) {
        super(type, level);
        noCulling = true;
    }

    static Shaft make(ServerPlayer player, Look look, Tip tip, Vec3 from, Vec3 dir, double speed, double gravity, float shake) {
        Shaft shaft = new Shaft(ModEntities.SHAFT.get(), player.level());
        shaft.setOwner(player);
        shaft.entityData.set(LOOK, look.ordinal());
        shaft.entityData.set(TIP, tip.ordinal());
        shaft.setPos(from);
        shaft.from = from;
        shaft.gravity = gravity;
        shaft.entityData.set(WAY, new Vector3f((float) gravity, 0, 0));
        Vec3 way = dir.normalize();
        if (shake > 0) { // lệch trong một hình nón, tính bằng độ
            double a = player.getRandom().nextDouble() * Math.PI * 2, r = Math.tan(Math.toRadians(shake)) * Math.sqrt(player.getRandom().nextDouble());
            Vec3 side = way.cross(Math.abs(way.y) > 0.95 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0)).normalize(), up = side.cross(way);
            way = way.add(side.scale(Math.cos(a) * r)).add(up.scale(Math.sin(a) * r)).normalize();
        }
        shaft.setDeltaMovement(way.scale(Math.min(3.85, speed)));
        shaft.turn(way);
        return shaft;
    }

    void launch() {
        level().addFreshEntity(this);
    }

    void glow(int color) {
        entityData.set(GLOW, color);
    }

    public int glow() {
        return entityData.get(GLOW);
    }

    public Look look() {
        return Look.values()[entityData.get(LOOK)];
    }

    public Tip tip() {
        return Tip.at(entityData.get(TIP));
    }

    public boolean flying() {
        return entityData.get(MODE) == FLY || entityData.get(MODE) == HOME;
    }

    public boolean returning() {
        return entityData.get(MODE) == HOME;
    }

    public boolean grounded() {
        return entityData.get(MODE) == GROUND;
    }

    /** Con quái đang mang mũi này trên người. */
    public Entity host() {
        return entityData.get(MODE) == BODY ? level().getEntity(entityData.get(HOST)) : null;
    }

    /** Chỗ cắm và hướng mũi, tính cả khi con quái đang xoay người. */
    public Vec3[] pinned(float partial) {
        Entity host = host();
        if (host == null) {
            Vec3 way = flying() ? getDeltaMovement() : Vec3.directionFromRotation(-getXRot(), -getYRot());
            return new Vec3[] {getPosition(partial), way.lengthSqr() < 1e-6 ? new Vec3(0, -1, 0) : way.normalize()};
        }
        float yaw = (host instanceof LivingEntity living ? Mth.lerp(partial, living.yBodyRotO, living.yBodyRot) : host.getYRot()) * Mth.DEG_TO_RAD;
        return new Vec3[] {turn(entityData.get(SPOT), yaw).add(host.getPosition(partial)), turn(entityData.get(WAY), yaw)};
    }

    private static Vec3 turn(Vector3f v, float yaw) {
        double s = Math.sin(yaw), c = Math.cos(yaw);
        return new Vec3(v.x * c - v.z * s, v.y, v.x * s + v.z * c);
    }

    private static Vector3f back(Vec3 v, float yaw) {
        double s = Math.sin(yaw), c = Math.cos(yaw);
        return new Vector3f((float) (v.x * c + v.z * s), (float) v.y, (float) (-v.x * s + v.z * c));
    }

    private void turn(Vec3 way) {
        setYRot((float) Math.toDegrees(Math.atan2(way.x, way.z)));
        setXRot((float) Math.toDegrees(Math.atan2(way.y, way.horizontalDistance())));
        yRotO = getYRot();
        xRotO = getXRot();
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(LOOK, 0);
        entityData.define(TIP, 0);
        entityData.define(MODE, FLY);
        entityData.define(HOST, -1);
        entityData.define(SPOT, new Vector3f());
        entityData.define(WAY, new Vector3f());
        entityData.define(GLOW, 0);
    }

    @Override
    public void tick() {
        super.tick();
        age++;
        if (level().isClientSide) {
            if (flying()) {
                trace.accept(this);
            }
            client();
            return;
        }
        if (!(getOwner() instanceof ServerPlayer player) || player.hasDisconnected() || player.level() != level()) {
            discard();
            return;
        }
        if (fuseAt >= 0 && age >= fuseAt) {
            fuseAt = -1;
            fuse.run();
            discard();
            return;
        }
        switch (entityData.get(MODE)) {
            case FLY -> fly(player);
            case HOME -> home(player);
            default -> rest(player);
        }
    }

    private void client() {
        byte mode = entityData.get(MODE);
        Vec3 v = getDeltaMovement();
        if (mode == HOME && getOwner() != null) {
            v = homeward(getOwner());
            setDeltaMovement(v);
            turn(v.normalize());
            setPos(position().add(v));
        } else if (mode == FLY) {
            BlockHitResult wall = level().clip(new ClipContext(position(), position().add(v), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            if (wall.getType() != HitResult.Type.MISS) {
                setPos(wall.getLocation());
                return;
            }
            setPos(position().add(v));
            setDeltaMovement(v.add(0, -entityData.get(WAY).x, 0));
            turn(getDeltaMovement().normalize());
        } else if (host() != null) {
            Vec3 at = pinned(1)[0];
            setPos(at);
        }
    }

    /** Gói tin vị trí của mũi tên đang bay tới trễ vài nhịp, nghe theo thì mũi tên giật lùi. */
    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int steps, boolean teleport) {
        if (!flying() || distanceToSqr(x, y, z) > 100) {
            setPos(x, y, z);
            if (!flying()) {
                setRot(yaw, pitch);
            }
        }
    }

    private Vec3 homeward(Entity owner) {
        Vec3 to = owner.position().add(0, owner.getBbHeight() * 0.62, 0).subtract(position());
        double speed = Math.min(1.9, 0.9 + tickSinceHome() * 0.09);
        return to.length() <= speed ? to : to.normalize().scale(speed);
    }

    private int homeSince = -1;

    private int tickSinceHome() {
        homeSince = homeSince < 0 ? tickCount : homeSince;
        return tickCount - homeSince;
    }

    private void fly(ServerPlayer player) {
        ServerLevel level = (ServerLevel) level();
        Vec3 at = position(), v = getDeltaMovement();
        if (age > life || at.y < level.getMinBuildHeight() - 20) {
            lost(player);
            return;
        }
        if (age > 22) { // gió chỉ lệch ở tầm rất xa
            v = v.add(Hunt.wind(level).scale(0.006));
        }
        if (age < 90 && !lit && hot(level, blockPosition())) {
            lit = true;
            glow(0xFF9030);
        }
        BlockHitResult wall = level.clip(new ClipContext(at, at.add(v), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        Vec3 end = wall.getType() == HitResult.Type.MISS ? at.add(v) : wall.getLocation();
        if (age == 1 && Screens.boosts(level, at, end)) { // vòng gió của pháp sư đẩy cả tên
            v = v.scale(1.2);
        }
        for (Mark mark : marks(player, at, end, 0.07)) {
            struck.add(mark.target.getId());
            Hunt.struck(player, this, mark.target, mark.spot, mark.at);
            if (isRemoved()) {
                return;
            }
            if (pierce-- <= 0) {
                pin(mark.target, mark.at, v.normalize());
                return;
            }
            power *= keep;
        }
        setPos(end);
        if (wall.getType() != HitResult.Type.MISS) {
            if (!Hunt.ground(player, this, wall)) {
                ground(end, v.normalize());
            }
            return;
        }
        setDeltaMovement(v.add(0, -gravity, 0));
        turn(getDeltaMovement().normalize());
    }

    private record Mark(LivingEntity target, Spots.Spot spot, double t, Vec3 at) {}

    private List<Mark> marks(ServerPlayer player, Vec3 from, Vec3 to, double fat) {
        List<Mark> found = new ArrayList<>();
        for (LivingEntity target : level().getEntitiesOfClass(LivingEntity.class, new AABB(from, to).inflate(2.6), e -> PlayerCombat.canHit(player, e) && !struck.contains(e.getId()))) {
            if (target instanceof RpgMob mob) {
                Spots.Hit hit = mob.spots().hit(mob.position(), mob.yBodyRot, from, to, fat);
                if (hit != null) {
                    found.add(new Mark(target, hit.spot(), hit.t(), hit.at()));
                }
            } else {
                target.getBoundingBox().inflate(0.12).clip(from, to).ifPresent(at -> found.add(new Mark(target, at.y > target.getY() + target.getBbHeight() * 0.78 ? Spots.Spot.HEAD : Spots.Spot.BODY, at.distanceTo(from) / Math.max(0.01, to.distanceTo(from)), at)));
            }
        }
        found.sort(Comparator.comparingDouble(m -> m.t));
        return found;
    }

    private static boolean hot(Level level, net.minecraft.core.BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.is(net.minecraft.tags.BlockTags.FIRE) || state.is(net.minecraft.tags.BlockTags.CAMPFIRES) || state.getBlock() instanceof net.minecraft.world.level.block.TorchBlock || state.getFluidState().is(net.minecraft.tags.FluidTags.LAVA);
    }

    /** Cắm vào thân con quái và đi theo nó. */
    void pin(LivingEntity target, Vec3 at, Vec3 way) {
        float yaw = target.yBodyRot * Mth.DEG_TO_RAD;
        entityData.set(SPOT, back(at.subtract(target.position()).add(way.scale(0.1)), yaw));
        entityData.set(WAY, back(way, yaw));
        entityData.set(HOST, target.getId());
        entityData.set(MODE, BODY);
        setDeltaMovement(Vec3.ZERO);
        stuckAt = age;
    }

    void ground(Vec3 at, Vec3 way) {
        setPos(at);
        turn(way);
        setDeltaMovement(Vec3.ZERO);
        entityData.set(MODE, GROUND);
        hasImpulse = true;
        stuckAt = age;
    }

    /** Con quái mất xác thì thứ cắm trên nó rơi xuống đất, không treo giữa trời. */
    private Vec3 under(Vec3 at) {
        var hit = level().clip(new net.minecraft.world.level.ClipContext(at, at.add(0, -12, 0), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, this));
        return hit.getLocation().add(0, 0.05, 0);
    }

    /** Đổi hướng bay, dùng cho dao nảy tường. */
    void redirect(Vec3 at, Vec3 way) {
        setPos(at);
        setDeltaMovement(way);
        turn(way.normalize());
        hasImpulse = true;
        hurtMarked = true;
    }

    void fuse(int ticks, Runnable work) {
        fuse = work;
        fuseAt = age + ticks;
    }

    void recall() {
        struck.clear();
        entityData.set(HOST, -1);
        entityData.set(MODE, HOME);
    }

    private void rest(ServerPlayer player) {
        int since = age - stuckAt;
        Entity host = host();
        if (entityData.get(MODE) == BODY && (host == null || !host.isAlive())) {
            if (look() == Look.KNIFE || fuseAt >= 0) {
                ground(under(position()), new Vec3(0, -1, 0));
            } else {
                discard();
            }
            return;
        }
        if (host != null) {
            setPos(pinned(1)[0]);
        }
        if (fuseAt >= 0) {
            return;
        }
        if (look() == Look.KNIFE) {
            if (since > 400 || distanceTo(player) > 48) {
                recall();
            }
            return;
        }
        boolean mine = tip() != Tip.STEEL && host == null;
        if (mine && since > 6 && player.distanceToSqr(this) < 2.6) { // bắn trượt thì nhặt lại đầu tên
            Hunt.pick(player, tip());
            discard();
        } else if (since > (mine ? 900 : host != null ? 140 : 60)) {
            discard();
        }
    }

    private void home(ServerPlayer player) {
        Vec3 at = position(), v = homeward(player);
        for (Mark mark : marks(player, at, at.add(v), 0.35)) {
            struck.add(mark.target.getId());
            Hunt.slash(player, this, mark.target, mark.at, v.normalize());
        }
        setPos(at.add(v));
        setDeltaMovement(v);
        if (position().distanceTo(player.position().add(0, player.getBbHeight() * 0.62, 0)) < 0.9 || tickSinceHome() > 120) {
            Hunt.caught(player, this);
            discard();
        }
    }

    private void lost(ServerPlayer player) {
        if (look() == Look.KNIFE) {
            recall();
        } else {
            discard();
        }
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 110 * 110;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {}
}
