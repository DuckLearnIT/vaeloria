package io.github.ducklearnit.vaeloria.client;

import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.block.VeinBlock;
import io.github.ducklearnit.vaeloria.combat.PlayerCombat;
import io.github.ducklearnit.vaeloria.combat.PlayerCombat.Move;
import io.github.ducklearnit.vaeloria.core.CombatData;
import io.github.ducklearnit.vaeloria.item.RpgShield;
import io.github.ducklearnit.vaeloria.mob.RpgMob;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Đổi phím bấm thành ý định gửi lên server. Giữ chuột trái để ra đòn nặng, chuột phải tùy vũ khí. */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID, value = Dist.CLIENT)
final class ClientInput {
    private static final int HEAVY_TICKS = 9;
    private static int held;
    /** Đang giữ chuột trái từ lúc phóng phép, chưa nhả. */
    private static boolean casting;

    private ClientInput() {}

    private static void send(Move move, LocalPlayer player) {
        VaeloriaNetwork.sendToServer(new VaeloriaNetwork.Action(move, player.input.leftImpulse, player.input.forwardImpulse));
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (event.phase != TickEvent.Phase.END || player == null || mc.screen != null) {
            held = 0;
            return;
        }
        if (casting && !mc.options.keyAttack.isDown()) {
            casting = false;
            send(Move.LET_GO, player);
        }
        while (ClientSetup.DODGE.consumeClick()) {
            send(Move.DODGE, player);
        }
        while (ClientSetup.ULTIMATE.consumeClick()) {
            send(Move.ULTIMATE, player);
        }
        while (ClientSetup.SKILL.consumeClick()) {
            send(Move.SKILL, player);
        }
        while (ClientSetup.MOUNT.consumeClick()) {
            VaeloriaNetwork.sendToServer(new VaeloriaNetwork.Request("mount", ""));
        }
        if (ClientSetup.MAP.consumeClick()) {
            mc.setScreen(new MapScreen());
            return;
        }
        if (ClientSetup.JOURNAL.consumeClick()) {
            mc.setScreen(new JournalScreen());
            return;
        }
        CombatData.Style style = PlayerCombat.style(player);
        String sword = Fence.style(player);
        boolean block = mc.hitResult != null && mc.hitResult.getType() == HitResult.Type.BLOCK && style != null && style.melee();
        held = style != null && style.heavy() != null && (sword == null || sword.equals(io.github.ducklearnit.vaeloria.combat.Blade.LONG)) && mc.options.keyAttack.isDown() && !block ? held + 1 : 0;
        if (held == HEAVY_TICKS) {
            send(Move.HEAVY, player);
        }
    }

    @SubscribeEvent
    public static void onUse(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || event.isCanceled()) {
            return;
        }
        if (Fence.style(player) != null || Archery.style(player) != null || Brace.style(player) != null) { // kiếm và cung có tay lái riêng
            return;
        }
        CombatData.Style style = PlayerCombat.style(player);
        HitResult look = mc.hitResult;
        if (event.isUseItem() && Pen.begin(player, look) || Pen.drawing()) {
            event.setCanceled(true);
            event.setSwingHand(false);
            return;
        }
        if (event.isAttack() && Pen.able(player) && (!ClientState.ready.isEmpty() || ClientState.stones > 0 || casting)) {
            event.setCanceled(true);
            event.setSwingHand(false);
            if (!casting) {
                casting = true;
                send(Move.BASIC, player);
            }
            return;
        }
        if (event.isAttack() && style != null && !style.melee()) {
            if (look instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK && mc.level.getBlockState(hit.getBlockPos()).getBlock() instanceof VeinBlock) {
                return;
            }
            event.setCanceled(true);
            event.setSwingHand(false);
            if (held == 0) {
                send(Move.BASIC, player);
            }
        } else if (event.isUseItem() && !Stage.prompting() && event.getHand() == InteractionHand.MAIN_HAND && style != null && style.right() != null && !style.right().equals("none") && !style.right().equals("draw")
                && !(player.getOffhandItem().getItem() instanceof RpgShield && style.right().equals("parry"))
                && (!style.right().equals("parry") || look == null || look.getType() == HitResult.Type.MISS || look instanceof EntityHitResult hit && hit.getEntity() instanceof RpgMob)) {
            send(Move.PARRY, player);
            event.setSwingHand(false);
        }
    }

    /** Game gốc bắt đi rất chậm khi kéo cung hay giơ khiên; ở đây chỉ chậm vừa phải. */
    @SubscribeEvent
    public static void onMove(MovementInputUpdateEvent event) {
        if (!(event.getEntity() instanceof LocalPlayer player) || !player.isUsingItem() || player.isPassenger()) {
            return;
        }
        boolean bow = player.getUseItem().getItem() instanceof io.github.ducklearnit.vaeloria.item.RpgBow;
        if (bow || player.getUseItem().getItem() instanceof RpgShield) {
            CombatData.Job job = CombatData.JOBS.get(ClientState.DATA.job);
            float factor = bow && job != null ? job.trait("draw_walk", 2.3f) : 2.3f;
            event.getInput().leftImpulse *= factor;
            event.getInput().forwardImpulse *= factor;
        }
    }
}
