package io.github.ducklearnit.vaeloria.item;

import io.github.ducklearnit.vaeloria.core.Element;
import io.github.ducklearnit.vaeloria.magic.Spell;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** Trượng phép ráp từ thân, lõi và đầu. Phép lớn làm trượng nứt; gãy thì không vẽ được cho tới khi sửa. */
public final class StaffItem extends RpgWeaponBase {
    /** Thân: độ bền và mana. */
    public enum Shaft {
        OAK("Gỗ sồi", "Bền nhất", 500, 0), WILLOW("Gỗ liễu", "Nhẹ tay, chứa thêm 15 mana", 360, 15), BONE("Xương thú", "Chứa thêm 35 mana nhưng giòn", 280, 35);

        public final String title;
        public final String about;
        final int strong;
        final int mana;

        Shaft(String title, String about, int strong, int mana) {
            this.title = title;
            this.about = about;
            this.strong = strong;
            this.mana = mana;
        }
    }

    /** Lõi: hệ được lợi, mạnh thêm một phần mười. */
    public enum Core {
        PLAIN("Lõi trơn", "Không thiên về hệ nào", null, null), AMBER("Hổ phách Phong Lâm", "Hợp Hỏa và Quang", Element.FIRE, Element.LIGHT),
        MIST("Túi sương", "Hợp Băng và Thủy", Element.ICE, Element.WATER), FEATHER("Lông cánh sắt", "Hợp Phong và Lôi", Element.WIND, Element.THUNDER),
        STONE("Đá cuội sống", "Hợp Thổ", Element.EARTH, Element.EARTH), THORN("Gai mạch đỏ", "Hợp Mộc", Element.WOOD, Element.WOOD);

        public final String title;
        public final String about;
        final Element one;
        final Element two;

        Core(String title, String about, Element one, Element two) {
            this.title = title;
            this.about = about;
            this.one = one;
            this.two = two;
        }

        boolean suits(Element element) {
            return element != null && (element == one || element == two);
        }
    }

    /** Đầu: cách phép bay ra. */
    public enum Head {
        POINT("Đầu nhọn", "Phép bay thẳng hơn"), RING("Đầu vòng", "Phép tỏa rộng hơn một phần mười"), LAMP("Đầu đèn", "Nhìn rõ nét vẽ, dễ vẽ chuẩn hơn");

        public final String title;
        public final String about;

        Head(String title, String about) {
            this.title = title;
            this.about = about;
        }
    }

    private static final String PARTS = "vaeloria_staff";

    public StaffItem(int tier, int quality) {
        super("truong_phep", tier, quality, 1.5f);
    }

    /** Trượng có hình dựng riêng, xem client/fx/Staffs. */
    @Override
    public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientItemExtensions> consumer) {
        consumer.accept(new net.minecraftforge.client.extensions.common.IClientItemExtensions() {
            @Override
            public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return io.github.ducklearnit.vaeloria.client.fx.Staffs.get();
            }
        });
    }

    public static int part(ItemStack stack, String key, int count) {
        return stack.hasTag() && stack.getTag().contains(PARTS) ? Math.floorMod(stack.getTag().getCompound(PARTS).getInt(key), count) : 0;
    }

    public static Shaft shaft(ItemStack stack) {
        return Shaft.values()[part(stack, "shaft", Shaft.values().length)];
    }

    public static Core core(ItemStack stack) {
        return Core.values()[part(stack, "core", Core.values().length)];
    }

    public static Head head(ItemStack stack) {
        return Head.values()[part(stack, "head", Head.values().length)];
    }

    public static void fit(ItemStack stack, String slot, int index) {
        stack.getOrCreateTagElement(PARTS).putInt(slot, index);
        if (slot.equals("shaft")) {
            stack.getOrCreateTagElement(PARTS).putInt("worn", 0);
        }
    }

    public static int strong(ItemStack stack) {
        return shaft(stack).strong * ((GearItem) stack.getItem()).gearTier();
    }

    public static int worn(ItemStack stack) {
        return stack.hasTag() ? stack.getTag().getCompound(PARTS).getInt("worn") : 0;
    }

    public static boolean broken(ItemStack stack) {
        return stack.getItem() instanceof StaffItem && worn(stack) >= strong(stack);
    }

    /** Còn bao nhiêu phần, từ 0 tới 1. */
    public static float left(ItemStack stack) {
        return 1 - worn(stack) / (float) strong(stack);
    }

    /** @return true nếu trượng vừa gãy */
    public static boolean wear(ItemStack stack, int amount) {
        if (amount <= 0 || broken(stack)) {
            return false;
        }
        stack.getOrCreateTagElement(PARTS).putInt("worn", Math.min(strong(stack), worn(stack) + amount));
        return broken(stack);
    }

    public static void mend(ItemStack stack, float part) {
        stack.getOrCreateTagElement(PARTS).putInt("worn", Math.max(0, Math.round(worn(stack) - strong(stack) * part)));
    }

    public static String engraved(ItemStack stack) {
        return stack.hasTag() ? stack.getTag().getCompound(PARTS).getString("kept") : "";
    }

    public static void engrave(ItemStack stack, String spell) {
        stack.getOrCreateTagElement(PARTS).putString("kept", spell);
    }

    public static long restUntil(ItemStack stack) {
        return stack.hasTag() ? stack.getTag().getCompound(PARTS).getLong("rest") : 0;
    }

    public static void rest(ItemStack stack, long until) {
        stack.getOrCreateTagElement(PARTS).putLong("rest", until);
    }

    public static int mana(ItemStack stack) {
        return stack.getItem() instanceof StaffItem ? shaft(stack).mana : 0;
    }

    public static float power(ItemStack stack, Spell spell) {
        return stack.getItem() instanceof StaffItem && (core(stack).suits(spell.element()) || core(stack).suits(spell.other())) ? 1.1f : 1;
    }

    public static float width(ItemStack stack) {
        return stack.getItem() instanceof StaffItem && head(stack) == Head.RING ? 1.1f : 1;
    }

    /** Nhân với độ lệch: đầu nhọn bắn thẳng, trượng nứt thì rung. */
    public static float steady(ItemStack stack) {
        return stack.getItem() instanceof StaffItem ? (head(stack) == Head.POINT ? 0.6f : 1) * (left(stack) < 0.25f ? 1.6f : 1) : 1;
    }

    /** Cộng vào độ chuẩn của từng nét. */
    public static float clear(ItemStack stack) {
        return stack.getItem() instanceof StaffItem ? (head(stack) == Head.LAMP ? 0.05f : 0) - (left(stack) < 0.25f ? 0.08f : 0) : 0;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return worn(stack) > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13 * left(stack));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return net.minecraft.util.Mth.hsvToRgb(Math.max(0, left(stack)) / 3, 1, 1);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, level, lines, flag);
        lines.add(Component.literal(shaft(stack).title + "  ·  " + core(stack).title + "  ·  " + head(stack).title).withStyle(ChatFormatting.AQUA));
        if (!engraved(stack).isEmpty() && Spell.ALL.containsKey(engraved(stack))) {
            lines.add(Component.literal("Khắc sẵn: " + Spell.ALL.get(engraved(stack)).name()).withStyle(ChatFormatting.LIGHT_PURPLE));
        }
        lines.add(Component.literal(broken(stack) ? "Đã gãy, cần sửa" : "Độ bền " + (strong(stack) - worn(stack)) + "/" + strong(stack)).withStyle(broken(stack) ? ChatFormatting.RED : ChatFormatting.GRAY));
    }
}
