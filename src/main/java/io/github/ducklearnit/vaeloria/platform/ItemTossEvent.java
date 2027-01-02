package io.github.ducklearnit.vaeloria.platform;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;

/** Người chơi vứt đồ. Hủy thì món đó không rơi ra. */
public class ItemTossEvent extends Event {
    private final ItemEntity entity;
    private final Player player;

    public ItemTossEvent(ItemEntity entity, Player player) {
        this.entity = entity;
        this.player = player;
    }

    public ItemEntity getEntity() {
        return entity;
    }

    public Player getPlayer() {
        return player;
    }
}
