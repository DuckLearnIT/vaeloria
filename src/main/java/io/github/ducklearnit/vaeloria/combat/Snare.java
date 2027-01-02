package io.github.ducklearnit.vaeloria.combat;

import io.github.ducklearnit.vaeloria.mob.RpgMob;
import io.github.ducklearnit.vaeloria.registry.ModEntities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Một cái bẫy đặt dưới đất. Không phải khối nên không làm hỏng gì của thế giới, không lưu đĩa. */
public final class Snare extends Entity {
    public enum Kind {
        JAW("Bẫy Kẹp", "bay_kep"), NOOSE("Dây Treo", "day_treo"), PIT("Hố Chông", "ho_chong"), BAIT("Mồi Thơm", "moi_thom");

        public final String title;
        public final String art;

        Kind(String title, String art) {
            this.title = title;
            this.art = art;
        }
    }

    private static final int SPRUNG_LIFE = 50;
    private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(Snare.class, EntityDataSerializers.INT);
    /** Tick bẫy sập, -1 là chưa. */
    private static final EntityDataAccessor<Integer> SPRUNG = SynchedEntityData.defineId(Snare.class, EntityDataSerializers.INT);
    /** Cành cây phía trên cao bao nhiêu, cho dây treo. */
    private static final EntityDataAccessor<Float> TALL = SynchedEntityData.defineId(Snare.class, EntityDataSerializers.FLOAT);
    ServerPlayer owner;

    public Snare(EntityType<? extends Snare> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    static Snare put(ServerPlayer player, Kind kind, Vec3 at, float tall) {
        Snare snare = new Snare(ModEntities.SNARE.get(), player.level());
        snare.owner = player;
        snare.entityData.set(KIND, kind.ordinal());
        snare.entityData.set(TALL, tall);
        snare.setPos(at);
        snare.setYRot(player.getYRot());
        player.level().addFreshEntity(snare);
        return snare;
    }

    public Kind kind() {
        return Kind.values()[entityData.get(KIND)];
    }

    public float tall() {
        return entityData.get(TALL);
    }

    public boolean sprung() {
        return entityData.get(SPRUNG) >= 0;
    }

    /** Đã sập được bao nhiêu tick, tính ở cả hai phía. */
    public float since(float partial) {
        return sprung() ? tickCount - sprungSeen + partial : -1;
    }

    private int sprungSeen;

    void spring() {
        entityData.set(SPRUNG, tickCount);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (SPRUNG.equals(key)) {
            sprungSeen = tickCount;
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(KIND, 0);
        builder.define(SPRUNG, -1);
        builder.define(TALL, 0f);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            return;
        }
        if (owner == null || owner.hasDisconnected() || !owner.isAlive() || owner.level() != level() || distanceTo(owner) > 60 || tickCount > 2400) {
            discard();
            return;
        }
        if (sprung()) {
            if (since(0) > SPRUNG_LIFE) {
                discard();
            }
            return;
        }
        if (kind() == Kind.BAIT) {
            Hunt.lure(owner, this);
            return;
        }
        if (tickCount > 8 && tickCount % 2 == 0) {
            for (RpgMob mob : level().getEntitiesOfClass(RpgMob.class, getBoundingBox().inflate(0.35, 0.5, 0.35), RpgMob::isAlive)) {
                Hunt.spring(owner, this, mob);
                return;
            }
        }
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {}

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {}
}
