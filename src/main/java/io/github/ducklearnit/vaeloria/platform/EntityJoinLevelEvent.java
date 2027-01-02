package io.github.ducklearnit.vaeloria.platform;

import net.minecraft.world.entity.Entity;

/** Thực thể sắp vào thế giới. Hủy thì nó không vào. */
public class EntityJoinLevelEvent extends Event {
    private final Entity entity;
    private final boolean disk;

    public EntityJoinLevelEvent(Entity entity, boolean disk) {
        this.entity = entity;
        this.disk = disk;
    }

    public Entity getEntity() {
        return entity;
    }

    public boolean loadedFromDisk() {
        return disk;
    }
}
