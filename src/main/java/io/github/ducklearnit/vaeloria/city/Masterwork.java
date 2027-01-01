package io.github.ducklearnit.vaeloria.city;

import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.item.GearItem;
import io.github.ducklearnit.vaeloria.mob.MobKind;
import io.github.ducklearnit.vaeloria.mob.RpgMob;
import io.github.ducklearnit.vaeloria.npc.NpcData;
import io.github.ducklearnit.vaeloria.registry.ModEntities;
import io.github.ducklearnit.vaeloria.rpg.PlayerRpg;
import io.github.ducklearnit.vaeloria.story.Quests;
import io.github.ducklearnit.vaeloria.story.Trade;
import io.github.ducklearnit.vaeloria.story.Yard;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Dấu Hoàng Gia: bước cuối cho món đồ đã rèn đủ năm nấc, chỉ khắc được ở Lò Rèn Hoàng Gia. Kèm chỗ gọi lính ra đấu tập ở doanh trại. */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID)
final class Masterwork {
    private static final String MARK = "vaeloria_dau";
    private static final float GAIN = 0.04f;
    private static final int COPPER = 260;
    private static final List<String> COST = List.of("vaeloria:whitestone_ingot*6", "vaeloria:iron_feather*1", "vaeloria:stone_back*1");

    private Masterwork() {}

    private static boolean marked(ItemStack stack) {
        return stack.hasTag() && stack.getTag().getBoolean(MARK);
    }

    private static List<ItemStack> gear(Player player) {
        return Stream.concat(player.getInventory().items.stream(), player.getInventory().armor.stream()).filter(s -> s.getItem() instanceof GearItem).toList();
    }

    static void open(ServerPlayer player) {
        Board.open(player, "Khắc Dấu Hoàng Gia", (p, tiles) -> {
            int slot = 0;
            for (ItemStack stack : gear(p)) {
                if (slot >= 27) {
                    break;
                }
                boolean full = GearItem.plus(stack) >= GearItem.MAX_PLUS, done = marked(stack);
                boolean can = full && !done && PlayerRpg.get(p).copper >= COPPER && Trade.has(p, COST);
                String state = done ? "Đã có dấu" : !full ? "Phải nâng đủ 5 nấc trước" : can ? "Bấm để khắc" : "Chưa đủ đồ";
                tiles.put(slot++, new Board.Tile(Board.icon(stack.copy(), stack.getHoverName().getString(), ChatFormatting.GOLD, "Vũ khí: gây thêm 4% sát thương", "Giáp: bớt 4% sát thương phải chịu",
                        "Cần: 6 Thỏi Bạch Thạch, 1 Lông Cánh Sắt, 1 Giáp Lưng Đá Cuội", "Công: " + COPPER + " đồng", state), !can ? null : q -> carve(q, stack)));
            }
            if (slot == 0) {
                tiles.put(13, new Board.Tile(Board.icon(new ItemStack(Items.ANVIL), "Chưa có đồ để khắc", ChatFormatting.GRAY, "Mang vũ khí hoặc giáp theo người."), null));
            }
        });
    }

    private static void carve(ServerPlayer player, ItemStack stack) {
        if (marked(stack) || GearItem.plus(stack) < GearItem.MAX_PLUS || !Trade.has(player, COST) || !City.pay(player, COPPER)) {
            return;
        }
        COST.forEach(entry -> Quests.takeItem(player, entry));
        stack.getOrCreateTag().putBoolean(MARK, true);
        player.level().playSound(null, player.blockPosition(), SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 1, 0.8f);
        City.toast(player, "Đã khắc Dấu Hoàng Gia", stack.getHoverName().getString());
        City.fame(player, 3);
    }

    /** Gọi một người ra giữa sân tập, cùng cấp với người chơi. */
    static void spar(ServerPlayer player, String kind) {
        Vec3 at = NpcData.position("san_dau_tap");
        if (at == null) {
            return;
        }
        player.serverLevel().getEntitiesOfClass(RpgMob.class, player.getBoundingBox().inflate(40), m -> Yard.SPAR.equals(m.encounter)).forEach(RpgMob::discard);
        MobKind type = MobKind.valueOf(kind.toUpperCase(Locale.ROOT));
        RpgMob mob = new RpgMob(ModEntities.MOBS.get(type).get(), player.serverLevel(), type);
        mob.moveTo(at.x, at.y, at.z, player.getYRot() + 180, 0);
        mob.encounter = Yard.SPAR;
        mob.setLevel(Math.max(1, PlayerRpg.get(player).level));
        mob.restrictTo(BlockPos.containing(at), 12);
        player.serverLevel().addFreshEntity(mob);
        City.say(player, "Người tập đang đứng giữa sân.");
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onHurt(LivingHurtEvent event) {
        if (event.getSource().getEntity() instanceof Player attacker && marked(attacker.getMainHandItem())) {
            event.setAmount(event.getAmount() * (1 + GAIN));
        }
        if (event.getEntity() instanceof Player victim && event.getSource().getEntity() instanceof LivingEntity) {
            for (ItemStack armor : victim.getArmorSlots()) {
                if (marked(armor)) {
                    event.setAmount(event.getAmount() * (1 - GAIN));
                    break;
                }
            }
        }
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        if (marked(event.getItemStack())) {
            event.getToolTip().add(1, Component.literal("Dấu Hoàng Gia").withStyle(ChatFormatting.GOLD));
        }
    }
}
