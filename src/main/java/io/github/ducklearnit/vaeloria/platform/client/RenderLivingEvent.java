package io.github.ducklearnit.vaeloria.platform.client;

import io.github.ducklearnit.vaeloria.platform.Event;
import net.minecraft.world.entity.LivingEntity;

/** Vẽ một sinh vật. Hủy {@link Pre} thì không vẽ. */
public abstract class RenderLivingEvent<T extends LivingEntity> extends Event {
    private final T entity;

    protected RenderLivingEvent(T entity) {
        this.entity = entity;
    }

    public T getEntity() {
        return entity;
    }

    public static class Pre<T extends LivingEntity> extends RenderLivingEvent<T> {
        public Pre(T entity) {
            super(entity);
        }
    }

    public static class Post<T extends LivingEntity> extends RenderLivingEvent<T> {
        public Post(T entity) {
            super(entity);
        }
    }
}
