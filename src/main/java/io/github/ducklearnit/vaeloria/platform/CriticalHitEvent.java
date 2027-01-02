package io.github.ducklearnit.vaeloria.platform;

import net.minecraft.world.entity.player.Player;

/** Đòn chí mạng khi nhảy của game gốc. DENY thì không có. */
public class CriticalHitEvent extends Event {
    private final Player entity;

    public CriticalHitEvent(Player entity) {
        this.entity = entity;
    }

    public Player getEntity() {
        return entity;
    }
}
