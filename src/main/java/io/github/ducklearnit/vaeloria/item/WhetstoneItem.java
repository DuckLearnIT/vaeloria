package io.github.ducklearnit.vaeloria.item;

import io.github.ducklearnit.vaeloria.combat.Edge;
import io.github.ducklearnit.vaeloria.mob.RpgMob;
import io.github.ducklearnit.vaeloria.platform.ItemData;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/** Đá mài: ngồi xuống, giữ chuột phải là mài thanh kiếm cùn nhất trong thanh đồ. Có quái bên cạnh thì không mài được. */
public final class WhetstoneItem extends LoreItem {
    private static final int TIME = 50;

    /** WHET mài kiếm, STRING thay dây cung và nỏ, HAMMER nắn khiên, găng, rìu bị móp. */
    public enum Use { WHET, STRING, HAMMER }

    private final Use use;
    private final boolean string;

    public WhetstoneItem(Properties properties) {
        this(properties, Use.WHET);
    }

    public WhetstoneItem(Properties properties, Use use) {
        super(properties);
        this.use = use;
        string = use == Use.STRING;
    }

    private static Use of(String style) {
        return io.github.ducklearnit.vaeloria.combat.Hunt.strung(style) ? Use.STRING : io.github.ducklearnit.vaeloria.combat.Bulwark.is(style) ? Use.HAMMER : Use.WHET;
    }

    private ItemStack dullest(Player player) {
        ItemStack worst = ItemStack.EMPTY;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (Edge.has(stack) && use == of(((GearItem) stack.getItem()).styleId()) && Edge.worn(stack) > (worst.isEmpty() ? 0 : Edge.worn(worst))) {
                worst = stack;
            }
        }
        return worst;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stone = player.getItemInHand(hand);
        String no = dullest(player).isEmpty() ? string ? "Dây cung trong thanh đồ còn tốt." : use == Use.HAMMER ? "Khiên trong thanh đồ chưa móp." : "Kiếm trong thanh đồ còn sắc." : !player.isShiftKeyDown() ? string ? "Ngồi xuống rồi hãy thay dây." : use == Use.HAMMER ? "Ngồi xuống rồi hãy nắn." : "Ngồi xuống rồi hãy mài."
                : !level.getEntitiesOfClass(RpgMob.class, player.getBoundingBox().inflate(12), m -> m.isAlive() && m.getTarget() == player).isEmpty() ? "Đang đánh nhau, chưa làm được." : null;
        if (no != null) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.literal(no), true);
            }
            return InteractionResultHolder.fail(stone);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stone);
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stone, int left) {
        if (!level.isClientSide && left % 12 == 0) {
            level.playSound(null, user.blockPosition(), string ? SoundEvents.LEASH_KNOT_PLACE : use == Use.HAMMER ? SoundEvents.SMITHING_TABLE_USE : SoundEvents.GRINDSTONE_USE, SoundSource.PLAYERS, 0.5f, 1.3f);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stone, Level level, LivingEntity user) {
        if (user instanceof Player player && !level.isClientSide) {
            ItemStack blade = dullest(player);
            Edge.whet(blade, string ? 1 : 0.6f);
            if (string) { // dây mới đã vuốt sáp, mưa không làm chùng
                ItemData.edit(blade, tag -> tag.putBoolean("vaeloria_wax", true));
            }
            player.displayClientMessage(Component.literal(blade.getHoverName().getString() + (string ? ": đã thay dây mới, có vuốt sáp" : (use == Use.HAMMER ? ": còn lành " : ": còn sắc ") + Math.round(Edge.left(blade) * 100) + "%")), true);
            stone.shrink(1);
        }
        return stone;
    }

    @Override
    public int getUseDuration(ItemStack stone, LivingEntity user) {
        return TIME;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stone) {
        return UseAnim.BRUSH;
    }
}
