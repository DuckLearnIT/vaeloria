package io.github.ducklearnit.vaeloria.item;

import io.github.ducklearnit.vaeloria.combat.PlayerCombat;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/** Khiên cầm tay trái. Luật đỡ nằm ở {@link PlayerCombat}, không dùng luật khiên của game gốc. */
public final class RpgShield extends Item implements GearItem, Equipable {
    private final int tier;
    private final int quality;

    public RpgShield(int tier, int quality) {
        super(new Item.Properties().stacksTo(1));
        this.tier = tier;
        this.quality = quality;
    }

    @Override
    public int gearTier() {
        return tier;
    }

    @Override
    public int quality() {
        return quality;
    }

    /** Phần sát thương khiên chặn lại. */
    public float block(ItemStack stack) {
        return Math.min(0.85f, 0.6f + 0.05f * tier + 0.01f * grade(stack));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (hand == InteractionHand.MAIN_HAND && player.getOffhandItem().isEmpty()) {
            return swapWithEquipmentSlot(this, level, player, hand);
        }
        if (!level.isClientSide && PlayerCombat.state(player).stamina < 12) {
            return InteractionResultHolder.fail(stack);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public EquipmentSlot getEquipmentSlot() {
        return EquipmentSlot.OFFHAND;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BLOCK;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return 72000;
    }

    @Override
    public Component getName(ItemStack stack) {
        return GearItem.name(stack, super.getName(stack));
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("tooltip.vaeloria.tier", tier).withStyle(ChatFormatting.GRAY));
        lines.add(Component.literal("Chặn " + Math.round(block(stack) * 100) + "% sát thương từ phía trước").withStyle(ChatFormatting.GOLD));
        lines.add(Component.literal("Cầm tay trái, giữ chuột phải để giơ. Vừa giơ lên đúng lúc đòn tới là đỡ trọn.").withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable(getDescriptionId() + ".about").withStyle(ChatFormatting.DARK_AQUA, ChatFormatting.ITALIC));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return GearItem.plus(stack) >= MAX_PLUS;
    }
}
