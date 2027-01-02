package io.github.ducklearnit.vaeloria.platform;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;

/** Gom các thứ cần đăng ký rồi đưa vào game một lượt, theo đúng thứ tự khai báo. */
public final class DeferredRegister<T> {
    private final Registry<T> registry;
    private final String mod;
    private final List<RegistryObject<? extends T>> entries = new ArrayList<>();

    private DeferredRegister(Registry<T> registry, String mod) {
        this.registry = registry;
        this.mod = mod;
    }

    public static <T> DeferredRegister<T> create(Registry<T> registry, String mod) {
        return new DeferredRegister<>(registry, mod);
    }

    public <I extends T> RegistryObject<I> register(String id, Supplier<? extends I> maker) {
        RegistryObject<I> entry = new RegistryObject<>(ResourceLocation.fromNamespaceAndPath(mod, id), maker);
        entries.add(entry);
        return entry;
    }

    public List<RegistryObject<? extends T>> getEntries() {
        return Collections.unmodifiableList(entries);
    }

    public void register() {
        entries.forEach(entry -> Registry.register(registry, entry.getId(), entry.make()));
    }
}
