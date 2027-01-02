package io.github.ducklearnit.vaeloria.block;

import io.github.ducklearnit.vaeloria.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Chỗ ngồi vô hình trên ghế, tự biến mất khi người ngồi đứng dậy. */
public final class SeatEntity extends Entity {
    public SeatEntity(EntityType<? extends SeatEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    static void sit(LivingEntity who, BlockPos pos, double height, float yaw) {
        Level level = who.level();
        if (!level.getEntitiesOfClass(SeatEntity.class, new net.minecraft.world.phys.AABB(pos)).isEmpty()) {
            return;
        }
        SeatEntity seat = new SeatEntity(ModEntities.SEAT.get(), level);
        seat.moveTo(pos.getX() + 0.5, pos.getY() + height - 0.25, pos.getZ() + 0.5, yaw, 0);
        level.addFreshEntity(seat);
        if (who instanceof ServerPlayer player) { // quay mặt theo hướng ghế
            player.connection.teleport(player.getX(), player.getY(), player.getZ(), yaw, 0);
        }
        who.startRiding(seat);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && getPassengers().isEmpty()) {
            discard();
        }
    }

    /** Người chơi có điểm ngồi cao 0,6 tính từ gót; cộng 0,25 để mông vừa chạm mặt ghế. */
    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions size, float scale) {
        return passenger instanceof Player ? new Vec3(0, 0.25, 0) : Vec3.ZERO;
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        Vec3 ahead = position().add(calculateViewVector(0, getYRot()).scale(0.9));
        return level().noCollision(passenger, passenger.getDimensions(passenger.getPose()).makeBoundingBox(ahead)) ? ahead : position().add(0, 0.6, 0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {}

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {}

    @Override
    public boolean shouldBeSaved() {
        return false;
    }
}
