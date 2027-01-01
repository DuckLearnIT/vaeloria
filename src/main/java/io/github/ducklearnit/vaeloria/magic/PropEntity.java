package io.github.ducklearnit.vaeloria.magic;

import io.github.ducklearnit.vaeloria.npc.NpcEntity;
import io.github.ducklearnit.vaeloria.registry.ModEntities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

/** Tường băng, cột đá, gai, cây do phép dựng lên. Không lưu đĩa, hết giờ thì lún xuống rồi mất. */
public final class PropEntity extends Entity {
    private static final EntityDataAccessor<String> PROP = SynchedEntityData.defineId(PropEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> LIFE = SynchedEntityData.defineId(PropEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> SCALE = SynchedEntityData.defineId(PropEntity.class, EntityDataSerializers.FLOAT);
    private static final String RUNE = "rune:";
    public static final int RISE = 5;
    public static final int SINK = 8;
    private Vec3 goal;

    public PropEntity(EntityType<? extends PropEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
        noCulling = true;
        setNoGravity(true);
    }

    /** @return null nếu chỗ đó vướng người hoặc dân làng */
    static PropEntity put(ServerLevel level, String prop, Vec3 at, float scale, int life) {
        return put(level, prop, at, scale, life, level.random.nextFloat() * 360);
    }

    public static PropEntity put(ServerLevel level, String prop, Vec3 at, float scale, int life, float yaw) {
        PropEntity entity = new PropEntity(ModEntities.PROP.get(), level);
        entity.entityData.set(PROP, prop);
        entity.entityData.set(SCALE, scale);
        entity.entityData.set(LIFE, life);
        entity.refreshDimensions();
        entity.setPos(at);
        entity.setYRot(yaw);
        if (entity.prop() != null && entity.prop().solid() && !level.getEntitiesOfClass(LivingEntity.class, entity.getBoundingBox(), e -> e instanceof net.minecraft.world.entity.player.Player || e instanceof NpcEntity).isEmpty()) {
            return null;
        }
        level.addFreshEntity(entity);
        return entity;
    }

    /**
     * Vòng phép và mọi hiệu ứng kéo dài đi cùng nó, xem client/fx/Auras.
     *
     * @param style kiểu diễn: zone, swirl, patch, rain, heal, sky, ground, armor, wall, bind, trap, threat (quái báo trước chỗ sắp đánh)
     * @param tall  chiều cao, cho tường và trói
     * @param bare  tường không có khối đỡ thì hiệu ứng phải tự dựng cả bức
     */
    public static PropEntity rune(ServerLevel level, io.github.ducklearnit.vaeloria.core.Element one, io.github.ducklearnit.vaeloria.core.Element two, String style, Vec3 at, double radius, double tall, boolean bare, int life, float yaw) {
        return put(level, RUNE + one.id() + ":" + (two == null ? "" : two.id()) + ":" + style + ":" + Math.round(tall * 10) + ":" + (bare ? 1 : 0), at, (float) radius, life, yaw);
    }

    void resize(double scale) {
        entityData.set(SCALE, (float) scale);
    }

    public record Rune(io.github.ducklearnit.vaeloria.core.Element one, io.github.ducklearnit.vaeloria.core.Element two, String style, float tall, boolean bare) {}

    /** Phía người chơi gắn vào đây để thả mảnh bay mỗi tick. */
    public static java.util.function.Consumer<PropEntity> look = prop -> {};
    private Rune rune;
    private String runeFrom = "";

    /** @return vòng phép, null nếu đây là hình khối */
    public Rune rune() {
        String name = entityData.get(PROP);
        if (!name.equals(runeFrom)) {
            runeFrom = name;
            String[] p = name.split(":");
            rune = name.startsWith(RUNE) ? new Rune(io.github.ducklearnit.vaeloria.core.Element.of(p[1]), io.github.ducklearnit.vaeloria.core.Element.of(p[2]), p[3], Integer.parseInt(p[4]) / 10f, p[5].equals("1")) : null;
        }
        return rune;
    }

    public String name() {
        return entityData.get(PROP);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 96 * 96;
    }

    public Spell.Prop prop() {
        return Spell.PROPS.get(entityData.get(PROP));
    }

    public float size() {
        return entityData.get(SCALE) * (prop() == null ? 1 : prop().scale());
    }

    public int life() {
        return entityData.get(LIFE);
    }

    void fadeSoon() {
        entityData.set(LIFE, Math.min(life(), tickCount + SINK));
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(PROP, "");
        entityData.define(LIFE, 100);
        entityData.define(SCALE, 1f);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (PROP.equals(key) || SCALE.equals(key)) {
            refreshDimensions();
        }
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        Spell.Prop prop = prop();
        return prop == null ? EntityDimensions.fixed(0.5f, 0.5f) : EntityDimensions.fixed(size(), size() * prop.blocks().size());
    }

    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int steps, boolean teleport) {
        if (getDeltaMovement().lengthSqr() > 1e-6 || tickCount < 2) {
            super.lerpTo(x, y, z, yaw, pitch, steps, teleport);
        } else {
            goal = new Vec3(x, y, z);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            look.accept(this);
        }
        if (goal != null && level().isClientSide) { // trượt tới chỗ mới cho mượt
            setPos(position().lerp(goal, 0.35));
        }
        if (getDeltaMovement().lengthSqr() > 1e-6) {
            setPos(position().add(getDeltaMovement()));
        }
        if (!level().isClientSide && tickCount > life()) {
            discard();
        }
    }

    @Override
    public boolean canBeCollidedWith() {
        return prop() != null && prop().solid() && tickCount < life() - 2;
    }

    /** Có vật chắn nào của phép nằm trên đường bay này không. */
    public static boolean stops(Level level, Vec3 from, Vec3 to) {
        return !level.getEntitiesOfClass(PropEntity.class, new AABB(from, to).inflate(0.2), p -> p.canBeCollidedWith() && p.getBoundingBox().inflate(0.1).clip(from, to).isPresent()).isEmpty();
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {}

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {}

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
