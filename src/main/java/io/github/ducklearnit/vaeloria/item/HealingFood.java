package io.github.ducklearnit.vaeloria.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/** Món ăn và thuốc: hồi theo phần trăm máu tối đa, một phần ngay, phần còn lại dần dần. */
public final class HealingFood extends LoreItem {
    private final int percent;
    private final int useTicks;
    private final boolean drink;

    public HealingFood(int percent, int useTicks, boolean drink) {
        super(new Properties().stacksTo(16).food(new FoodProperties.Builder().nutrition(0).saturationModifier(0).alwaysEdible().build()));
        this.percent = percent;
        this.useTicks = useTicks;
        this.drink = drink;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity eater) {
        if (!level.isClientSide) {
            float total = eater.getMaxHealth() * percent / 100f;
            eater.heal(total * 0.4f);
            // Hồi phục cấp 0 cho 1 máu mỗi 50 tick; tính cấp để cho đủ phần còn lại trong 6 giây.
            int amplifier = 0;
            while (amplifier < 5 && 120 / Math.max(1, 50 >> amplifier) < total * 0.6f) {
                amplifier++;
            }
            eater.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, amplifier, false, false, true));
        }
        return super.finishUsingItem(stack, level, eater);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return useTicks;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return drink ? UseAnim.DRINK : UseAnim.EAT;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("tooltip.vaeloria.heals", percent).withStyle(ChatFormatting.GREEN));
        super.appendHoverText(stack, level, lines, flag);
    }
}
