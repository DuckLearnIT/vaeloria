package io.github.ducklearnit.vaeloria.item;

import io.github.ducklearnit.vaeloria.combat.Edge;
import io.github.ducklearnit.vaeloria.core.Art;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Kiếm và vũ khí cầm tay khác. Kiếm có hình dựng riêng ở client/fx/Swords, có độ sắc và không đánh kiểu game gốc. */
public final class RpgWeapon extends RpgWeaponBase {
    public RpgWeapon(String style, int tier, int quality, float speed) {
        super(style, tier, quality, speed);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return Edge.has(stack) && Edge.left(stack) < 0.6f;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13 * Edge.left(stack));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0xC8D4E0;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext level, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, level, lines, flag);
        if (Edge.has(stack)) {
            int left = Math.round(Edge.left(stack) * 100);
            if (io.github.ducklearnit.vaeloria.combat.Bulwark.is(styleId())) {
                int scars = Edge.scars(stack);
                lines.add(Component.literal("Còn lành " + left + "%" + (left < 60 ? ", nên nắn lại" : "")).withStyle(left < 60 ? ChatFormatting.YELLOW : ChatFormatting.GRAY));
                if (scars > 0) {
                    lines.add(Component.literal("Vết của boss để lại: " + scars).withStyle(ChatFormatting.DARK_GRAY));
                }
                return;
            }
            lines.add(Component.literal((Art.sword(styleId()) ? "Độ sắc " : "Dây cung còn căng ") + left + "%" + (left < 60 ? Art.sword(styleId()) ? ", nên mài" : ", nên thay dây" : "")).withStyle(left < 60 ? ChatFormatting.YELLOW : ChatFormatting.GRAY));
        }
    }
}
