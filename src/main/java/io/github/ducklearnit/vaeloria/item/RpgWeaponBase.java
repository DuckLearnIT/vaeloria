package io.github.ducklearnit.vaeloria.item;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import java.util.List;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.common.ToolAction;
import net.minecraftforge.common.ToolActions;

/** Mọi vũ khí cầm tay. Cách đánh nằm ở nhánh {@code style} trong combat.json; vũ khí kéo dây dùng {@link RpgBow}. */
public class RpgWeaponBase extends SwordItem implements GearItem {
    private static final UUID REACH = UUID.fromString("6b1e6c9e-2f4b-4d57-9f0a-5a1c8f0e7d21");
    private final String style;
    private final float speed;
    private Multimap<Attribute, AttributeModifier> modifiers;
    private final int tier;
    private final int quality;

    protected RpgWeaponBase(String style, int tier, int quality, float speed) {
        super(Tiers.IRON, 3, speed - 4, new Item.Properties().stacksTo(1).setNoRepair());
        this.style = style;
        this.speed = speed;
        this.tier = tier;
        this.quality = quality;
    }

    /** Số nhát mỗi giây. */
    public float speed() {
        return speed;
    }

    @Override
    public int gearTier() {
        return tier;
    }

    @Override
    public int quality() {
        return quality;
    }

    @Override
    public int getDefaultTooltipHideFlags(ItemStack stack) {
        return ItemStack.TooltipPart.MODIFIERS.getMask();
    }

    @Override
    public String styleId() {
        return style;
    }

    /** Nhịp đánh theo từng món, tầm với theo nhánh. */
    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack) {
        if (slot != EquipmentSlot.MAINHAND) {
            return ImmutableMultimap.of();
        }
        if (modifiers == null) {
            modifiers = ImmutableMultimap.of(
                    Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "vaeloria speed", speed - 4, AttributeModifier.Operation.ADDITION),
                    ForgeMod.ENTITY_REACH.get(), new AttributeModifier(REACH, "vaeloria reach", style().reach() - 3, AttributeModifier.Operation.ADDITION));
        }
        return modifiers;
    }

    @Override
    public Component getName(ItemStack stack) {
        return GearItem.name(stack, super.getName(stack));
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        describe(stack, lines);
    }

    /** Chém lan của game gốc bỏ đi, chém lan của mod nằm ở đòn nặng và tuyệt kỹ. */
    @Override
    public boolean canPerformAction(ItemStack stack, ToolAction action) {
        return action != ToolActions.SWORD_SWEEP && super.canPerformAction(stack, action);
    }

    @Override
    public boolean isDamageable(ItemStack stack) {
        return false;
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }

    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment) {
        return false;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return GearItem.plus(stack) >= MAX_PLUS;
    }
}
