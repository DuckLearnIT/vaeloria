package io.github.ducklearnit.vaeloria.platform;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** Một sinh vật dễ bị nhìn thấy tới đâu. */
public class LivingVisibilityEvent extends Event {
    private final LivingEntity entity;
    private final Entity lookingEntity;
    private double visibility;

    public LivingVisibilityEvent(LivingEntity entity, Entity lookingEntity, double visibility) {
        this.entity = entity;
        this.lookingEntity = lookingEntity;
        this.visibility = visibility;
    }

    public LivingEntity getEntity() {
        return entity;
    }

    public Entity getLookingEntity() {
        return lookingEntity;
    }

    public double getVisibility() {
        return visibility;
    }

    public void modifyVisibility(double factor) {
        visibility *= factor;
    }
}
