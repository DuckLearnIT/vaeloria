package io.github.ducklearnit.vaeloria.combat;

import io.github.ducklearnit.vaeloria.core.Element;
import io.github.ducklearnit.vaeloria.magic.Fx;
import io.github.ducklearnit.vaeloria.magic.Screens;
import io.github.ducklearnit.vaeloria.registry.ModEntities;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Mọi thứ bay không phải mũi tên: phép, chưởng, đá ném, đèn treo. Trúng thì làm gì là việc của {@link Impact}. */
public final class SpellEntity extends Projectile {
    /** Chuyện xảy ra khi bay trúng. */
    public interface Impact {
        /** @return true nếu đạn bay tiếp xuyên qua */
        boolean entity(LivingEntity target, Vec3 at);

        void block(BlockPos pos, Vec3 at);

        /** Bay hết đời mà không trúng gì. */
        default void end(Vec3 at) {}
    }

    /**
     * Hình dáng và cách bay.
     *
     * @param look   tên ảnh trong textures/entity/spell, hoặc "prop:tên" để vẽ bằng khối
     * @param trail  hạt để lại phía sau, rỗng là theo hệ
     * @param homing độ bẻ lái về phía quái gần nhất, 0 là bay thẳng
     * @param back   true thì bay nửa đường rồi quay về tay người bắn
     */
    public record Flight(String look, String trail, Element element, float size, float speed, int life, float gravity, float homing, boolean back) {}

    private static final EntityDataAccessor<String> LOOK = SynchedEntityData.defineId(SpellEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> TRAIL = SynchedEntityData.defineId(SpellEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Float> SIZE = SynchedEntityData.defineId(SpellEntity.class, EntityDataSerializers.FLOAT);
    /** Số thứ tự của hệ, -1 là không có. */
    private static final EntityDataAccessor<Integer> ELEMENT = SynchedEntityData.defineId(SpellEntity.class, EntityDataSerializers.INT);
    private Flight flight;
    /** null là hình treo để nhìn, không va vào gì. */
    private Impact impact;
    private int life = 20;
    private final Set<Integer> struck = new HashSet<>();

    public SpellEntity(EntityType<? extends SpellEntity> type, Level level) {
        super(type, level);
        setNoGravity(true);
        noCulling = true; // đuôi dài hơn thân
    }

    private static SpellEntity make(ServerPlayer player, Flight flight, Vec3 at, int life) {
        SpellEntity spell = new SpellEntity(ModEntities.SPELL.get(), player.level());
        spell.setOwner(player);
        spell.flight = flight;
        spell.entityData.set(LOOK, flight.look);
        spell.entityData.set(TRAIL, flight.trail == null ? "" : flight.trail);
        spell.entityData.set(SIZE, flight.size);
        spell.entityData.set(ELEMENT, flight.element == null ? -1 : flight.element.ordinal());
        spell.life = life;
        spell.setPos(at);
        return spell;
    }

    public static SpellEntity shoot(ServerPlayer player, Flight flight, Impact impact, Vec3 from, Vec3 dir, float shake) {
        SpellEntity spell = make(player, flight, from, flight.life);
        spell.impact = impact;
        spell.shoot(dir.x, dir.y, dir.z, flight.speed, shake);
        player.level().addFreshEntity(spell);
        return spell;
    }

    public static void hang(ServerPlayer player, Flight flight, Vec3 at, Vec3 drift, int life) {
        SpellEntity spell = make(player, flight, at, life);
        spell.setDeltaMovement(drift);
        player.level().addFreshEntity(spell);
    }

    public String look() {
        return entityData.get(LOOK);
    }

    public float size() {
        return entityData.get(SIZE);
    }

    public Element element() {
        int index = entityData.get(ELEMENT);
        return index < 0 ? null : Element.values()[index];
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(LOOK, "");
        entityData.define(TRAIL, "");
        entityData.define(SIZE, 1f);
        entityData.define(ELEMENT, -1);
    }

    @Override
    public void tick() {
        super.tick();
        Vec3 motion = getDeltaMovement();
        if (level().isClientSide) {
            trace.accept(this);
        } else if (flight == null || tickCount > life) {
            if (impact != null) {
                impact.end(position());
            }
            discard();
            return;
        } else if (impact != null) {
            if (Screens.boosts((ServerLevel) level(), position(), position().add(motion)) && life < 200) {
                life += 200; // mỗi viên chỉ được gió đẩy một lần
                setDeltaMovement(motion = motion.scale(1.3));
            }
            if (element() == Element.ICE && level().getFluidState(blockPosition()).isSource()) { // mũi băng chạm nước thì đông một mảng nhỏ
                io.github.ducklearnit.vaeloria.magic.Scenery.chill((ServerLevel) level(), position());
                impact.end(position());
                discard();
                return;
            }
            HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
            if (hit.getType() != HitResult.Type.MISS) {
                onHit(hit);
            }
            steer();
            motion = getDeltaMovement();
        }
        if (!isRemoved()) {
            setPos(position().add(motion));
            if (flight != null && flight.gravity > 0 && impact != null) {
                setDeltaMovement(motion.x, motion.y - flight.gravity, motion.z);
            }
        }
    }

    private void steer() {
        if (flight.back && tickCount > flight.life / 2 && getOwner() != null) {
            Vec3 home = getOwner().getEyePosition().add(0, -0.4, 0).subtract(position());
            if (tickCount == flight.life / 2 + 1) {
                struck.clear();
            }
            if (home.length() < 1.2) {
                discard();
            } else {
                setDeltaMovement(getDeltaMovement().scale(0.7).add(home.normalize().scale(flight.speed * 0.3)));
            }
        } else if (flight.homing > 0) {
            LivingEntity best = null;
            for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(7), this::canHitEntity)) {
                if (best == null || e.distanceToSqr(this) < best.distanceToSqr(this)) {
                    best = e;
                }
            }
            if (best != null) {
                Vec3 to = best.position().add(0, best.getBbHeight() * 0.5, 0).subtract(position()).normalize();
                setDeltaMovement(getDeltaMovement().normalize().scale(1 - flight.homing).add(to.scale(flight.homing)).normalize().scale(flight.speed));
            }
        }
    }

    /** Phía người chơi gắn vào đây để vẽ đuôi phép. */
    public static java.util.function.Consumer<SpellEntity> trace = spell -> {};

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 96 * 96;
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return entity instanceof LivingEntity target && getOwner() instanceof ServerPlayer player && PlayerCombat.canHit(player, target) && !struck.contains(entity.getId());
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (result.getEntity() instanceof LivingEntity target) {
            struck.add(target.getId());
            Vec3 at = target.getBoundingBox().inflate(0.3).clip(position(), position().add(getDeltaMovement())).orElse(position());
            Fx.at((ServerLevel) level(), Fx.Kind.HIT, element(), null, at, Math.max(0.7, size()));
            if (!impact.entity(target, at)) {
                discard();
            }
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        impact.block(result.getBlockPos(), result.getLocation());
        Fx.at((ServerLevel) level(), Fx.Kind.HIT, element(), null, result.getLocation(), Math.max(0.7, size()));
        discard();
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {}
}
