package io.github.ducklearnit.vaeloria.platform;

import net.minecraft.world.entity.LivingEntity;

/** Quái đổi mục tiêu. */
public class LivingChangeTargetEvent extends Event {
    private final LivingEntity entity;
    private final LivingEntity newTarget;

    public LivingChangeTargetEvent(LivingEntity entity, LivingEntity newTarget) {
        this.entity = entity;
        this.newTarget = newTarget;
    }

    public LivingEntity getEntity() {
        return entity;
    }

    public LivingEntity getNewTarget() {
        return newTarget;
    }
}
