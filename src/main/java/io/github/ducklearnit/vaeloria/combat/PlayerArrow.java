package io.github.ducklearnit.vaeloria.combat;

import io.github.ducklearnit.vaeloria.core.CombatData;
import io.github.ducklearnit.vaeloria.core.Element;
import io.github.ducklearnit.vaeloria.registry.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/** Đạn có look là arrow: rơi cong và cắm vào khối như tên của game gốc. */
public final class PlayerArrow extends AbstractArrow {
    /** null là tên chỉ để nhìn. */
    private CombatData.Shot shot;
    private Element element;
    private float power;
    private boolean full;

    public PlayerArrow(EntityType<? extends PlayerArrow> type, Level level) {
        super(type, level);
        pickup = Pickup.DISALLOWED;
    }

    static void shoot(ServerPlayer player, CombatData.Shot shot, Element element, float power, boolean full, Vec3 from, Vec3 dir, float speed, float shake) {
        PlayerArrow arrow = new PlayerArrow(ModEntities.ARROW.get(), player.level());
        arrow.setOwner(player);
        arrow.setPos(from);
        arrow.shot = shot;
        arrow.element = element;
        arrow.power = power;
        arrow.full = full;
        arrow.shoot(dir.x, dir.y, dir.z, speed, shake);
        player.level().addFreshEntity(arrow);
    }

    static void fall(ServerPlayer player, Vec3 from) {
        PlayerArrow arrow = new PlayerArrow(ModEntities.ARROW.get(), player.level());
        arrow.setOwner(player);
        arrow.setPos(from.x, from.y, from.z);
        arrow.shoot(0.05, -1, 0.05, 2.2f, 2);
        player.level().addFreshEntity(arrow);
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return shot != null && entity instanceof LivingEntity target && getOwner() instanceof ServerPlayer player && PlayerCombat.canHit(player, target);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (!(result.getEntity() instanceof LivingEntity target) || !(getOwner() instanceof ServerPlayer player)) {
            return;
        }
        Vec3 at = target.getBoundingBox().inflate(0.3).clip(position(), position().add(getDeltaMovement())).orElse(position());
        if (Shots.land(player, shot, element, power, full, target, at)) {
            io.github.ducklearnit.vaeloria.magic.Fx.send(player.serverLevel(), io.github.ducklearnit.vaeloria.magic.Fx.Kind.SPARK, null, null, at, at.add(getDeltaMovement().normalize()), 0.5, 0, null);
        }
        playSound(SoundEvents.ARROW_HIT, 1, 1.1f);
        discard();
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (shot != null && getOwner() instanceof ServerPlayer player) {
            Shots.hitBlock(player, shot, element, power, result.getBlockPos(), result.getLocation());
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && (inGround && inGroundTime > 50 || tickCount > 200)) {
            discard();
        }
    }

    @Override
    protected ItemStack getPickupItem() {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }
}
