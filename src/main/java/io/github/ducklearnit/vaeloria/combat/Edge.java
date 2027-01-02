package io.github.ducklearnit.vaeloria.combat;

import io.github.ducklearnit.vaeloria.core.Art;
import io.github.ducklearnit.vaeloria.item.GearItem;
import io.github.ducklearnit.vaeloria.mob.MobKind;
import io.github.ducklearnit.vaeloria.mob.RpgMob;
import io.github.ducklearnit.vaeloria.platform.ItemData;
import net.minecraft.world.item.ItemStack;

/** Độ sắc của lưỡi kiếm, và độ căng của dây cung. Chém giáp và đá thì mòn, chém đúng chỗ hở thì gần như không; cùn hẳn cũng chỉ yếu đi một phần năm. */
public final class Edge {
    private static final String WORN = "vaeloria_edge";
    public static final int MAX = 1000;
    private static final float DULL = 0.2f;

    private Edge() {}

    public static boolean has(ItemStack stack) {
        return stack.getItem() instanceof GearItem gear && (Art.sword(gear.styleId()) || Hunt.strung(gear.styleId()) || Bulwark.dents(gear.styleId()));
    }

    public static int worn(ItemStack stack) {
        return Math.min(MAX, ItemData.read(stack).getInt(WORN));
    }

    /** Còn sắc bao nhiêu phần, từ 0 tới 1. */
    public static float left(ItemStack stack) {
        return 1 - worn(stack) / (float) MAX;
    }

    /** Hệ số sát thương. Nửa đầu chưa thấy khác, sau đó mới giảm dần. */
    public static float factor(ItemStack stack) {
        return has(stack) ? factor(left(stack)) : 1;
    }

    static float factor(float left) {
        return 1 - DULL * Math.min(1, Math.max(0, (0.6f - left) / 0.6f));
    }

    static void wear(ItemStack stack, int amount) {
        if (has(stack) && amount > 0) {
            ItemData.edit(stack, tag -> tag.putInt(WORN, Math.min(MAX, tag.getInt(WORN) + amount)));
        }
    }

    /** Đòn nặng của boss để lại một vết riêng trên khiên, nắn rồi vẫn còn. */
    static void scar(ItemStack stack) {
        ItemData.edit(stack, tag -> tag.putInt("vaeloria_scars", Math.min(6, tag.getInt("vaeloria_scars") + 1)));
    }

    public static int scars(ItemStack stack) {
        return ItemData.read(stack).getInt("vaeloria_scars");
    }

    public static void whet(ItemStack stack, float part) {
        if (has(stack) && ItemData.has(stack)) {
            int worn = Math.max(0, Math.round(worn(stack) - MAX * part));
            ItemData.edit(stack, tag -> {
                if (worn == 0) {
                    tag.remove(WORN);
                } else {
                    tag.putInt(WORN, worn);
                }
            });
        }
    }

    /** Chém con này thì mòn bao nhiêu. */
    static int cost(RpgMob mob, boolean opened) {
        return opened ? 0 : stony(mob.kind()) ? 5 : mob.kind().iron() ? 3 : 1;
    }

    static boolean stony(MobKind kind) {
        return kind == MobKind.SERVITOR || kind == MobKind.GUARDIAN || kind == MobKind.STONE_BOAR;
    }

    /** Mặc giáp: đâm vào khe giáp thì tốt hơn chém. */
    public static boolean armored(MobKind kind) {
        return kind.iron() || stony(kind);
    }
}
