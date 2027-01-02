package io.github.ducklearnit.vaeloria.platform;

import com.mojang.serialization.Dynamic;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;

/** Đổi dữ liệu mod tự lưu từ kiểu 1.20.1 sang kiểu của bản game đang chạy. Dữ liệu của game thì game tự đổi. */
public final class OldData {
    /** Số hiệu dữ liệu của Minecraft 1.20.1. */
    private static final int FROM = 3465;

    private OldData() {}

    /** Một món đồ; kiểu cũ ghi số lượng ở "Count", kiểu mới ở "count". */
    public static CompoundTag item(CompoundTag tag) {
        if (!tag.contains("Count")) {
            return tag;
        }
        int now = SharedConstants.getCurrentVersion().getDataVersion().getVersion();
        return (CompoundTag) DataFixers.getDataFixer().update(References.ITEM_STACK, new Dynamic<>(NbtOps.INSTANCE, tag), FROM, now).getValue();
    }
}
