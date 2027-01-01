package io.github.ducklearnit.vaeloria.mob;

import io.github.ducklearnit.vaeloria.registry.ModEntities;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Mũi tên, cầu mạch, đá bay: bay thẳng, tan sau 3 giây. */
public final class BoltEntity extends Projectile {
    private MobKind.Move move;

    public BoltEntity(EntityType<? extends BoltEntity> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    static void shoot(RpgMob owner, LivingEntity target, MobKind.Move move, double spread) {
        BoltEntity bolt = new BoltEntity(ModEntities.BOLT.get(), owner.level());
        bolt.setOwner(owner);
        bolt.move = move;
        bolt.entityData.set(ELEMENT, owner.kind() == MobKind.DESERTER_ARCHER ? -1 : (owner.drawing() == null ? io.github.ducklearnit.vaeloria.core.Element.ICE : owner.drawing()).ordinal());
        Vec3 from = owner.position().add(owner.facing().scale(owner.getBbWidth() / 2 + 0.4)).add(0, owner.getBbHeight() * 0.7, 0);
        bolt.setPos(from);
        Vec3 dir = target.position().add(0, target.getBbHeight() * 0.55, 0).subtract(from).normalize().yRot((float) Math.toRadians(spread));
        bolt.shoot(dir.x, dir.y, dir.z, 0.85f, 0);
        owner.level().addFreshEntity(bolt);
    }

    /** Phía người chơi gắn vào đây để vẽ đuôi đạn. */
    public static java.util.function.Consumer<BoltEntity> trace = bolt -> {};

    /** Hệ của viên phép, số thứ tự trong Element; -1 là mũi tên thường. */
    private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> ELEMENT = net.minecraft.network.syncher.SynchedEntityData.defineId(BoltEntity.class, net.minecraft.network.syncher.EntityDataSerializers.INT);

    public io.github.ducklearnit.vaeloria.core.Element element() {
        int i = entityData.get(ELEMENT);
        return i < 0 ? null : io.github.ducklearnit.vaeloria.core.Element.values()[i];
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(ELEMENT, -1);
    }

    @Override
    public void tick() {
        super.tick();
        Vec3 motion = getDeltaMovement();
        if (!level().isClientSide) {
            var act = io.github.ducklearnit.vaeloria.magic.Screens.enemyShot((net.minecraft.server.level.ServerLevel) level(), position(), position().add(motion));
            if (act != null) {
                if (act == io.github.ducklearnit.vaeloria.magic.Screens.Act.REFLECT && getOwner() instanceof RpgMob mob) {
                    io.github.ducklearnit.vaeloria.magic.Ops.reflect(this, mob);
                }
                discard();
                return;
            }
            HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
            if (hit.getType() != HitResult.Type.MISS) {
                onHit(hit);
            }
            if (tickCount > 60) {
                discard();
            }
        } else {
            trace.accept(this);
        }
        setPos(position().add(motion));
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return entity instanceof Player && super.canHitEntity(entity);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (result.getEntity() instanceof Player player && getOwner() instanceof RpgMob mob && move != null) {
            mob.strikePlayer(player, move, this);
        }
        discard();
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        discard();
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {}
}
