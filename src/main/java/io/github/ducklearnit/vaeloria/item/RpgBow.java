package io.github.ducklearnit.vaeloria.item;

import io.github.ducklearnit.vaeloria.combat.PlayerCombat;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** Vũ khí kéo dây. Không cần mang tên: ống tên coi như luôn đầy, cái giá là thể lực kéo dây. */
public final class RpgBow extends BowItem implements GearItem {
    private final String style;
    private final int tier;
    private final int quality;

    public RpgBow(String style, int tier, int quality) {
        super(new Item.Properties().stacksTo(1));
        this.style = style;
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

    @Override
    public String styleId() {
        return style;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity shooter, int left) {
        float draw = getPowerForTime(getUseDuration(stack, shooter) - left);
        if (shooter instanceof ServerPlayer player && draw >= 0.15f) {
            PlayerCombat.loose(player, style(), draw);
        }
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
