package io.github.ducklearnit.vaeloria.item;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** Một món là cả bộ giáp, mặc ở ô áo. Hình trên người vẽ bằng lớp phủ {@code textures/entity/armor/<look>.png}. */
public final class RpgArmor extends Item implements GearItem, Equipable {
    private final int tier;
    private final int quality;
    private final String look;

    public RpgArmor(int tier, int quality, String look) {
        super(new Item.Properties().stacksTo(1));
        this.tier = tier;
        this.quality = quality;
        this.look = look;
    }

    public String look() {
        return look;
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
    public boolean weapon() {
        return false;
    }

    @Override
    public EquipmentSlot getEquipmentSlot() {
        return EquipmentSlot.CHEST;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return swapWithEquipmentSlot(this, level, player, hand);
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
    public boolean isFoil(ItemStack stack) {
        return GearItem.plus(stack) >= MAX_PLUS;
    }
}
