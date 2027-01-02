package io.github.ducklearnit.vaeloria.item;

import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.core.CombatData;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Mọi vũ khí cầm tay. Không phải SwordItem của game gốc, vì loại đó có độ bền và chém lan riêng. Cách đánh nằm ở nhánh {@code style} trong combat.json; vũ khí kéo dây dùng {@link RpgBow}. */
public class RpgWeaponBase extends Item implements GearItem {
    private static final ResourceLocation REACH = Vaeloria.id("reach");
    private final String style;
    private final float speed;
    private final int tier;
    private final int quality;

    protected RpgWeaponBase(String style, int tier, int quality, float speed) {
        super(new Item.Properties().stacksTo(1).component(DataComponents.TOOL, SwordItem.createToolProperties()).attributes(modifiers(style, speed)));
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
    public String styleId() {
        return style;
    }

    /** Nhịp đánh theo từng món, tầm với theo nhánh. Không hiện trong mô tả. */
    private static ItemAttributeModifiers modifiers(String style, float speed) {
        return ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, speed - 4, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ENTITY_INTERACTION_RANGE, new AttributeModifier(REACH, CombatData.STYLES.get(style).reach() - 3, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .build().withTooltip(false);
    }

    /** Như kiếm của game gốc: ở chế độ sáng tạo không vô tình đập vỡ khối. */
    @Override
    public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
        return !player.isCreative();
    }

    @Override
    public Component getName(ItemStack stack) {
        return GearItem.name(stack, super.getName(stack));
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext level, List<Component> lines, TooltipFlag flag) {
        describe(stack, lines);
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return GearItem.plus(stack) >= MAX_PLUS;
    }
}
