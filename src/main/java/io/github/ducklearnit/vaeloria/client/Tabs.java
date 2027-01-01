package io.github.ducklearnit.vaeloria.client;

import io.github.ducklearnit.vaeloria.combat.Blade;
import io.github.ducklearnit.vaeloria.magic.Magic;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/** Các thẻ dẫn từ sổ tay sang sổ riêng của từng nghề. Nghề mới chỉ cần thêm một dòng {@link #add}. */
final class Tabs {
    /** {@code when}: lúc nào thẻ hiện ra. */
    record Tab(String name, BooleanSupplier when, Supplier<Screen> open) {}

    private static final List<Tab> ALL = new ArrayList<>();

    static {
        add("Sổ phép", () -> Magic.mage(ClientState.DATA), SpellBookScreen::new);
        add("Sổ kiếm", () -> !ClientState.DATA.arts.isEmpty() || Blade.held(Minecraft.getInstance().player) != null, BladeBookScreen::new);
    }

    private Tabs() {}

    static void add(String name, BooleanSupplier when, Supplier<Screen> open) {
        ALL.add(new Tab(name, when, open));
    }

    static List<Tab> shown() {
        return ALL.stream().filter(tab -> tab.when.getAsBoolean()).toList();
    }
}
