package io.github.ducklearnit.vaeloria.item;

import io.github.ducklearnit.vaeloria.core.Balance;
import io.github.ducklearnit.vaeloria.core.CombatData;
import io.github.ducklearnit.vaeloria.platform.ItemData;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;

/** Trang bị RPG: có bậc 1 đến 4 và nấc rèn +0 đến +5 lưu trong {@link ItemData}. */
public interface GearItem {
    int MAX_PLUS = 5;
    String PLUS = "vaeloria_plus";

    int gearTier();

    /** Đồ tốt hơn trong cùng một bậc, tính như đã rèn sẵn mấy nấc. */
    int quality();

    default int grade(ItemStack stack) {
        return quality() + plus(stack);
    }

    /** Mã nhánh vũ khí trong combat.json, null nếu không phải vũ khí. */
    default String styleId() {
        return null;
    }

    default CombatData.Style style() {
        return styleId() == null ? null : CombatData.STYLES.get(styleId());
    }

    default boolean weapon() {
        return styleId() != null;
    }

    static int plus(ItemStack stack) {
        return Math.min(MAX_PLUS, ItemData.read(stack).getInt(PLUS));
    }

    static void setPlus(ItemStack stack, int plus) {
        ItemData.edit(stack, tag -> tag.putInt(PLUS, plus));
    }

    default void describe(ItemStack stack, List<Component> lines) {
        int plus = grade(stack);
        double gain = weapon()
                ? Balance.attack(1, gearTier(), plus) - Balance.attack(1, 0, 0)
                : Balance.defense(1, gearTier(), plus) - Balance.defense(1, 0, 0);
        lines.add(Component.translatable("tooltip.vaeloria.tier", gearTier()).withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable(weapon() ? "tooltip.vaeloria.attack" : "tooltip.vaeloria.defense", Math.round(gain)).withStyle(ChatFormatting.GOLD));
        if (weapon() && style().use() != null) {
            style().use().forEach(line -> lines.add(Component.literal(line).withStyle(ChatFormatting.GRAY)));
        }
        lines.add(Component.translatable(stack.getDescriptionId() + ".about").withStyle(ChatFormatting.DARK_AQUA, ChatFormatting.ITALIC));
    }

    static Component name(ItemStack stack, Component base) {
        int plus = plus(stack);
        MutableComponent name = base.copy();
        return plus == 0 ? name : name.append(" +" + plus);
    }
}
