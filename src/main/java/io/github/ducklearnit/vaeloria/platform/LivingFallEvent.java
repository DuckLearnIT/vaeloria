package io.github.ducklearnit.vaeloria.platform;

import net.minecraft.world.entity.LivingEntity;

/** Vừa rơi chạm đất. */
public class LivingFallEvent extends Event {
    private final LivingEntity entity;

    public LivingFallEvent(LivingEntity entity) {
        this.entity = entity;
    }

    public LivingEntity getEntity() {
        return entity;
    }
}
