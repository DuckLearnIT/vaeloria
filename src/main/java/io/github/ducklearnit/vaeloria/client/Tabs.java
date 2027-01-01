package io.github.ducklearnit.vaeloria.client;

import io.github.ducklearnit.vaeloria.combat.Blade;
import io.github.ducklearnit.vaeloria.core.Art;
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
        add("Sổ kiếm", () -> ClientState.DATA.arts.keySet().stream().anyMatch(Tabs::sword) || Blade.held(Minecraft.getInstance().player) != null, BladeBookScreen::new);
        add("Sổ thợ săn", HunterBookScreen::open, HunterBookScreen::new);
        add("Sổ khiên", ShieldBookScreen::open, ShieldBookScreen::new);
    }

    private Tabs() {}

    private static boolean sword(String id) {
        return Art.ALL.containsKey(id) && Art.sword(Art.ALL.get(id).style());
    }

    static void add(String name, BooleanSupplier when, Supplier<Screen> open) {
        ALL.add(new Tab(name, when, open));
    }

    static List<Tab> shown() {
        return ALL.stream().filter(tab -> tab.when.getAsBoolean()).toList();
    }
}
