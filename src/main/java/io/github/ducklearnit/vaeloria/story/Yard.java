package io.github.ducklearnit.vaeloria.story;

import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.combat.Blade;
import io.github.ducklearnit.vaeloria.mob.MobKind;
import io.github.ducklearnit.vaeloria.mob.RpgMob;
import io.github.ducklearnit.vaeloria.npc.NpcData;
import io.github.ducklearnit.vaeloria.registry.ModEntities;
import io.github.ducklearnit.vaeloria.rpg.PlayerRpg;
import io.github.ducklearnit.vaeloria.rpg.RpgData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Chỗ tập ở Trại Lính Đào Ngũ: mượn kiếm của nước khác, dùng thử trọn bộ chiêu, ra khỏi trại thì trả. Tháp của Kaelen cũng vậy, với đồ thợ săn. Không đổi khối nào trong thế giới. */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID)
public final class Yard {
    /** Tên nhóm của người đấu tập: hạ được cũng không có đồ hay kinh nghiệm. */
    public static final String SPAR = "yard";
    private static final double REACH = 30;
    private static final String PREFIX = "yard_";

    private Yard() {}

    private static boolean borrowed(ItemStack stack) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return id.getNamespace().equals(Vaeloria.MOD_ID) && id.getPath().startsWith(PREFIX);
    }

    private static boolean inside(ServerPlayer player) {
        return near(player, "cuu_binh") || near(player, "thap_canh") || near(player, "harek");
    }

    private static boolean near(ServerPlayer player, String anchor) {
        Vec3 at = NpcData.position(anchor);
        return at != null && at.distanceToSqr(player.position()) < REACH * REACH;
    }

    /** Ở tháp của Kaelen thì là cung tên, ở trại lính thì là kiếm. */
    private static boolean tower(ServerPlayer player) {
        return near(player, "thap_canh");
    }

    /** Ở chỗ ông Harek thì là đồ của Tiên Phong. */
    private static boolean dam(ServerPlayer player) {
        return near(player, "harek");
    }

    /** @param item mã thanh kiếm tập, rỗng là trả lại */
    static void borrow(ServerPlayer player, String item) {
        boolean had = collect(player);
        RpgData data = PlayerRpg.get(player);
        if (item.isEmpty()) {
            if (had) {
                player.displayClientMessage(Component.literal(tower(player) || dam(player) ? "Đã trả đồ tập." : "Đã trả kiếm tập."), true);
            }
            return;
        }
        data.flags.add(Blade.YARD);
        PlayerRpg.changed(player);
        ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.get(new ResourceLocation(Vaeloria.MOD_ID, item)));
        ItemStack held = player.getMainHandItem();
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, stack);
        if (!held.isEmpty() && !player.getInventory().add(held)) {
            player.drop(held, false);
        }
        player.level().playSound(null, player.blockPosition(), SoundEvents.ARMOR_EQUIP_IRON, SoundSource.PLAYERS, 1, 1);
        player.displayClientMessage(Component.literal(dam(player) ? "Quanh cửa đập thì dùng được mọi chiêu của món này. Mở Sổ khiên để xem." : tower(player) ? "Quanh tháp thì dùng được mọi chiêu của món này. Mở Sổ thợ săn để xem." : "Trong trại thì dùng được mọi chiêu của thanh này. Mở Sổ kiếm để xem."), true);
    }

    private static boolean collect(ServerPlayer player) {
        boolean had = PlayerRpg.get(player).flags.remove(Blade.YARD);
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (borrowed(player.getInventory().getItem(i))) {
                player.getInventory().setItem(i, ItemStack.EMPTY);
                had = true;
            }
        }
        if (had) {
            PlayerRpg.changed(player);
        }
        return had;
    }

    static void spar(ServerPlayer player, String kind) {
        player.serverLevel().getEntitiesOfClass(RpgMob.class, player.getBoundingBox().inflate(60), m -> SPAR.equals(m.encounter)).forEach(RpgMob::discard);
        RpgMob mob = new RpgMob(ModEntities.MOBS.get(MobKind.valueOf(kind.toUpperCase(java.util.Locale.ROOT))).get(), player.serverLevel(), MobKind.valueOf(kind.toUpperCase(java.util.Locale.ROOT)));
        Vec3 at = tower(player) || dam(player) ? player.position().add(player.getLookAngle().multiply(8, 0, 8)) : NpcData.position("xe_gach");
        at = at == null ? player.position().add(player.getLookAngle().multiply(4, 0, 4)) : at;
        BlockPos.MutableBlockPos pos = BlockPos.containing(at.x, at.y + 2, at.z - 2).mutable();
        while (pos.getY() > at.y - 4 && player.level().getBlockState(pos.below()).getCollisionShape(player.level(), pos.below()).isEmpty()) {
            pos.move(0, -1, 0);
        }
        mob.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
        mob.encounter = SPAR;
        mob.setLevel(Math.max(1, PlayerRpg.get(player).level));
        mob.restrictTo(pos.immutable(), 24);
        player.serverLevel().addFreshEntity(mob);
    }

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player) || player.tickCount % 20 != 3 || Boolean.getBoolean("vaeloria.meter") || inside(player)) {
            return;
        }
        if (collect(player)) {
            player.displayClientMessage(Component.literal("Đi xa quá nên bạn đã trả lại đồ tập."), true);
            player.serverLevel().getEntitiesOfClass(RpgMob.class, player.getBoundingBox().inflate(80), m -> SPAR.equals(m.encounter)).forEach(RpgMob::discard);
        }
    }

    /** Kiếm mượn thì không vứt được. */
    @SubscribeEvent
    public static void onToss(ItemTossEvent event) {
        if (borrowed(event.getEntity().getItem())) {
            event.setCanceled(true);
            event.getPlayer().getInventory().add(event.getEntity().getItem());
        }
    }
}
