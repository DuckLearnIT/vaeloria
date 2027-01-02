package io.github.ducklearnit.vaeloria.npc;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** Diễn viên của cutscene. Chỉ sống ở máy khách trong lúc cảnh chạy, không có ở máy chủ và không lưu ra đĩa. */
public final class FilmActor extends Entity {
    /** Vai đang đóng, lớp vẽ tự hiểu. */
    public Object role;

    public FilmActor(EntityType<? extends FilmActor> type, Level level) {
        super(type, level);
        noPhysics = true;
        noCulling = true;
    }

    @Override
    public void tick() {}

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {}

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {}
}
