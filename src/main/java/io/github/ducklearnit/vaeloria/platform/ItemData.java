package io.github.ducklearnit.vaeloria.platform;

import java.util.function.Consumer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/** Dữ liệu riêng của mod trên một món đồ. Nằm trong custom_data, cũng là chỗ game chuyển NBT của bản 1.20.1 tới, nên đồ cũ vẫn giữ nguyên. */
public final class ItemData {
    private ItemData() {}

    public static boolean has(ItemStack stack) {
        return stack.has(DataComponents.CUSTOM_DATA);
    }

    /** Chỉ để đọc. Muốn sửa thì dùng {@link #edit}. */
    @SuppressWarnings("deprecation")
    public static CompoundTag read(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).getUnsafe();
    }

    public static void edit(ItemStack stack, Consumer<CompoundTag> change) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, change);
    }

    /** Sửa một ngăn con, tạo mới nếu chưa có. */
    public static void edit(ItemStack stack, String part, Consumer<CompoundTag> change) {
        edit(stack, tag -> {
            CompoundTag inner = tag.getCompound(part);
            change.accept(inner);
            tag.put(part, inner);
        });
    }
}
