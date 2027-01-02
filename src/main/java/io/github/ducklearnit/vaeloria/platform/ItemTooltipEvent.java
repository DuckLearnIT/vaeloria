package io.github.ducklearnit.vaeloria.platform;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Dòng mô tả của món đồ, chỉ có ở máy khách. */
public class ItemTooltipEvent extends Event {
    private final ItemStack itemStack;
    private final List<Component> toolTip;

    public ItemTooltipEvent(ItemStack itemStack, List<Component> toolTip) {
        this.itemStack = itemStack;
        this.toolTip = toolTip;
    }

    public ItemStack getItemStack() {
        return itemStack;
    }

    public List<Component> getToolTip() {
        return toolTip;
    }
}
