package io.github.ducklearnit.vaeloria.platform;

import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;

/** Thứ đã đăng ký vào game, lấy ra bằng {@link #get()}. */
public final class RegistryObject<T> implements Supplier<T> {
    private final ResourceLocation id;
    private final Supplier<? extends T> maker;
    private T value;

    RegistryObject(ResourceLocation id, Supplier<? extends T> maker) {
        this.id = id;
        this.maker = maker;
    }

    T make() {
        value = maker.get();
        return value;
    }

    public ResourceLocation getId() {
        return id;
    }

    @Override
    public T get() {
        if (value == null) {
            throw new IllegalStateException("Chưa đăng ký: " + id);
        }
        return value;
    }
}
