package io.github.ducklearnit.vaeloria.platform;

import net.minecraft.world.entity.LivingEntity;

/** Sắp bị đẩy lùi. */
public class LivingKnockBackEvent extends Event {
    private final LivingEntity entity;
    private double strength;

    public LivingKnockBackEvent(LivingEntity entity, double strength) {
        this.entity = entity;
        this.strength = strength;
    }

    public LivingEntity getEntity() {
        return entity;
    }

    public double getStrength() {
        return strength;
    }

    public void setStrength(double strength) {
        this.strength = strength;
    }
}
