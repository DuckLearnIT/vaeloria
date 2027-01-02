package io.github.ducklearnit.vaeloria.platform;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/** Người chơi đánh thường vào một thực thể. */
public class AttackEntityEvent extends Event {
    private final Player entity;
    private final Entity target;

    public AttackEntityEvent(Player entity, Entity target) {
        this.entity = entity;
        this.target = target;
    }

    public Player getEntity() {
        return entity;
    }

    public Entity getTarget() {
        return target;
    }
}
