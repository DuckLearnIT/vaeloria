package io.github.ducklearnit.vaeloria.platform;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** Vừa ăn, uống hay dùng xong một món. Món là bản chép trước khi dùng. */
public class ItemFinishEvent extends Event {
    private final LivingEntity entity;
    private final ItemStack item;

    public ItemFinishEvent(LivingEntity entity, ItemStack item) {
        this.entity = entity;
        this.item = item;
    }

    public LivingEntity getEntity() {
        return entity;
    }

    public ItemStack getItem() {
        return item;
    }
}
