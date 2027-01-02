package io.github.ducklearnit.vaeloria.client;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.block.FurnitureBlock;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import io.github.ducklearnit.vaeloria.npc.NpcEntity;
import io.github.ducklearnit.vaeloria.platform.EventPriority;
import io.github.ducklearnit.vaeloria.platform.SubscribeEvent;
import io.github.ducklearnit.vaeloria.platform.TickEvent;
import io.github.ducklearnit.vaeloria.platform.client.InputEvent;
import io.github.ducklearnit.vaeloria.story.Flags;
import io.github.ducklearnit.vaeloria.story.Interacts;
import io.github.ducklearnit.vaeloria.world.Continent;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

/**
 * Phím thao tác (mặc định F): một phím cho nói chuyện, nhặt, đọc, mở, ngồi, lên ngựa. Mỗi lúc chỉ có một việc được chọn, là việc người chơi
 * đang nhìn vào; không có gì trước mặt thì phím này hỏi đường tới nhiệm vụ. Chuột phải vẫn dùng như cũ.
 */
final class Use {
    static final KeyMapping KEY = new KeyMapping("key.vaeloria.use", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F, "key.categories.vaeloria");

    /** {@code verb} là việc, {@code name} là người hay vật, có thể rỗng. */
    record Act(String verb, String name, Runnable run) {}

    private static Act act;
    /** Vật chạm được của cốt truyện đang ở trước mặt; chuột phải cũng dùng được nó. */
    private static Interacts.Prompt point;
    private static boolean down;
    private static final Map<Block, Boolean> USABLE = new HashMap<>();

    private Use() {}

    static Act act() {
        return act;
    }

    static boolean prompting() {
        return point != null;
    }

    static String key() {
        return KEY.getTranslatedKeyMessage().getString().toUpperCase(java.util.Locale.ROOT);
    }

    static void register() {
        KeyBindingHelper.registerKeyBinding(KEY);
    }

    /** Game gốc để F là đổi món sang tay trái. Còn trùng phím thì dời việc đó sang H, người chơi vẫn đổi lại được trong Cài đặt. */
    static void freeKey(Minecraft mc) {
        KeyMapping swap = mc.options.keySwapOffhand;
        if (KeyBindingHelper.getBoundKeyOf(swap).equals(KeyBindingHelper.getBoundKeyOf(KEY))) {
            swap.setKey(InputConstants.Type.KEYSYM.getOrCreate(GLFW.GLFW_KEY_H));
            KeyMapping.resetMapping();
            mc.options.save();
        }
    }

    // ---- chọn việc

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (event.phase != TickEvent.Phase.END || player == null || mc.level == null) {
            return;
        }
        boolean free = mc.screen == null && !player.isSpectator() && player.isAlive() && !Curtain.down;
        point = free && Continent.is(mc.level) && !sitting(player) ? Interacts.aim(ClientState.DATA, Flags.world(mc.level, ClientState::world), player.getEyePosition(), player.getLookAngle()) : null;
        act = free ? choose(mc, player) : null;
        int clicks = 0;
        while (KEY.consumeClick()) { // giữ phím thì game đếm thêm lần bấm: chỉ nhận lần đầu
            clicks++;
        }
        boolean pressed = clicks > 0 && !down;
        down = KEY.isDown();
        if (!pressed || !free || Pen.drawing()) {
            return;
        }
        if (act != null) {
            act.run.run();
        } else if (!QuestHud.fighting()) {
            Guide.ask();
        }
    }

    /** Đang ngồi ghế, kể cả ghế của mod khác: thứ cưỡi được mà không phải con vật, thuyền hay xe. */
    private static boolean sitting(LocalPlayer player) {
        Entity on = player.getVehicle();
        return on != null && !(on instanceof net.minecraft.world.entity.LivingEntity) && !(on instanceof Boat) && !(on instanceof net.minecraft.world.entity.vehicle.AbstractMinecart);
    }

    private static Act choose(Minecraft mc, LocalPlayer player) {
        if (sitting(player)) {
            return new Act("Đứng dậy", "", () -> player.connection.send(new ServerboundPlayerInputPacket(0, 0, false, true)));
        }
        HitResult look = mc.hitResult;
        Entity facing = look instanceof EntityHitResult hit ? hit.getEntity() : null;
        Act block = look instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK ? block(mc, player, hit) : null;
        // Đang ngắm đúng một khối dùng được thì khối đó được chọn, trừ khi người đứng ngay đó là người nhiệm vụ bảo tìm.
        NpcEntity near = facing == null ? beside(player) : null;
        boolean wanted = near != null && Guide.goal() != null && Guide.goal().who() == near;
        NpcEntity npc = facing instanceof NpcEntity direct ? direct : block == null || wanted ? near : null;
        if (point != null) {
            Vec3 eye = player.getEyePosition(), to = point.at().add(0, 0.7, 0).subtract(eye);
            double aim = to.normalize().dot(player.getLookAngle());
            // Nhìn thẳng vào người hay cánh cửa khác thì người, cửa đó được chọn; còn lại vật của cốt truyện được ưu tiên.
            boolean other = npc != null && npc == facing && aim < 0.985 || block != null && aim < 0.93 && look.getLocation().distanceTo(point.at()) > 1.7;
            if (!other) {
                Interacts.Prompt now = point;
                return new Act(now.text(), "", () -> touch(player, now));
            }
        }
        if (npc != null) {
            return new Act(npc.asleep() || npc.inBed() ? "Xem" : "Nói chuyện với", npc.npc() == null ? "" : npc.npc().name(), () -> interact(mc, player, npc));
        }
        if (facing instanceof AbstractHorse horse && !player.isPassenger() && horse.isTamed()) {
            return new Act("Lên", horse.getName().getString(), () -> interact(mc, player, horse));
        }
        if (facing instanceof Boat && !player.isPassenger()) {
            return new Act("Lên thuyền", "", () -> interact(mc, player, facing));
        }
        return block;
    }

    private static void touch(LocalPlayer player, Interacts.Prompt now) {
        player.swing(InteractionHand.MAIN_HAND);
        VaeloriaNetwork.sendToServer(new VaeloriaNetwork.Request("touch", now.id()));
    }

    private static void interact(Minecraft mc, LocalPlayer player, Entity who) {
        mc.gameMode.interact(player, who, InteractionHand.MAIN_HAND);
    }

    /** Người ở ngay trước mặt dù tâm ngắm chưa trúng hẳn: đứng sau quầy, ngồi thấp sau bụi cỏ. */
    private static NpcEntity beside(LocalPlayer player) {
        Vec3 eye = player.getEyePosition(), look = player.getLookAngle();
        NpcEntity best = null;
        double score = 0.86;
        for (NpcEntity npc : player.level().getEntitiesOfClass(NpcEntity.class, player.getBoundingBox().inflate(4.6))) {
            boolean wanted = Guide.goal() != null && Guide.goal().who() == npc; // người của nhiệm vụ thường đứng khuất sau đe, sau quầy
            double reach = wanted ? 4.6 : 3.4;
            Vec3 to = npc.getBoundingBox().getCenter().subtract(eye);
            double now = new Vec3(to.x, 0, to.z).normalize().dot(new Vec3(look.x, 0, look.z).normalize());
            if (now > score && player.distanceToSqr(npc) < reach * reach && Math.abs(look.y) < 0.9 && (player.hasLineOfSight(npc) || wanted && player.distanceToSqr(npc) < 9 && Math.abs(player.getY() - npc.getY()) < 1)) {
                best = npc;
                score = now;
            }
        }
        return best;
    }

    // ---- khối

    private static Act block(Minecraft mc, LocalPlayer player, BlockHitResult hit) {
        Level level = player.level();
        BlockPos pos = hit.getBlockPos();
        BlockState state = level.getBlockState(pos);
        String[] words = words(level, pos, state);
        return words == null ? null : new Act(words[0], words[1], () -> {
            InteractionResult result = mc.gameMode.useItemOn(player, InteractionHand.MAIN_HAND, hit);
            if (result.shouldSwing()) {
                player.swing(InteractionHand.MAIN_HAND);
            }
        });
    }

    private static String[] of(String verb) {
        return new String[] {verb, ""};
    }

    /** Việc và tên vật, hoặc null nếu khối này bấm vào không có gì. */
    private static String[] words(Level level, BlockPos pos, BlockState state) {
        Block block = state.getBlock();
        if (block instanceof DoorBlock door) {
            return door.type().canOpenByHand() ? of(state.getValue(DoorBlock.OPEN) ? "Đóng cửa" : "Mở cửa") : null;
        }
        if (block instanceof TrapDoorBlock) {
            return state.is(Blocks.IRON_TRAPDOOR) ? null : of(state.getValue(TrapDoorBlock.OPEN) ? "Đóng" : "Mở");
        }
        if (block instanceof FenceGateBlock) {
            return of(state.getValue(FenceGateBlock.OPEN) ? "Đóng cổng" : "Mở cổng");
        }
        if (Continent.is(level) && (state.is(BlockTags.ANVIL) || state.is(Blocks.SMITHING_TABLE))) {
            return of("Dùng lò rèn");
        }
        if (block instanceof FurnitureBlock furniture) {
            return furniture.seat() ? of("Ngồi") : null;
        }
        if (block instanceof BedBlock) {
            return of("Nằm nghỉ");
        }
        if (block instanceof ButtonBlock) {
            return of("Bấm nút");
        }
        if (block instanceof LeverBlock) {
            return of("Gạt cần");
        }
        if (block instanceof BellBlock) {
            return of("Rung chuông");
        }
        if (block instanceof LecternBlock) {
            return state.getValue(LecternBlock.HAS_BOOK) ? of("Đọc sách") : null;
        }
        if (block instanceof SignBlock || block instanceof StairBlock || block instanceof FenceBlock) {
            return null;
        }
        boolean opens = block instanceof EnderChestBlock || state.getMenuProvider(level, pos) != null;
        var key = BuiltInRegistries.BLOCK.getKey(block);
        if (key.getNamespace().equals("minecraft") || key.getNamespace().equals(Vaeloria.MOD_ID)) {
            // Khối gốc không mở ra được thì chỉ phản ứng khi cầm đúng món, để chuột phải lo.
            return opens ? new String[] {"Mở", block.getName().getString().toLowerCase(java.util.Locale.ROOT)} : null;
        }
        // Khối của mod khác thường chưa có tên tiếng Việt, nên gọi theo loại.
        String id = key.getPath();
        for (String[] kind : KINDS) {
            if (id.matches(".*(" + kind[0] + ").*")) {
                return kind[1].isEmpty() ? null : of(kind[1]);
            }
        }
        return opens ? of("Mở") : state.hasBlockEntity() && USABLE.computeIfAbsent(block, Use::overrides) ? of("Dùng") : null;
    }

    private static final String[][] KINDS = {
        {"chair|bench|stool|couch|sofa|seat", "Ngồi"}, {"_bed$", "Nằm nghỉ"}, {"nightstand|drawer", "Mở ngăn kéo"}, {"counter", "Mở tủ bếp"}, {"desk", "Mở ngăn bàn"},
        {"cupboard|cabinet|shelf|safe", "Mở tủ"}, {"crate|basket|sack|jar|urn", "Mở"}, {"table|trim|board|cushion|sheet|pillow|plate|cup|bowl|trophy|flag|sign|candle|lamp|lantern", ""}};

    /** Khối của mod khác: hỏi xem lớp của nó có tự viết việc xảy ra khi bấm vào hay không. Dò theo kiểu tham số vì tên hàm lúc chạy khác lúc viết. */
    private static boolean overrides(Block block) {
        try {
            for (Class<?> type = block.getClass(); type != null && type != BlockBehaviour.class; type = type.getSuperclass()) {
                for (var method : type.getDeclaredMethods()) {
                    Class<?>[] takes = method.getParameterTypes();
                    if (method.getReturnType() == InteractionResult.class && Arrays.equals(takes, BARE) || method.getReturnType() == ItemInteractionResult.class && Arrays.equals(takes, HOLDING)) {
                        return true;
                    }
                }
            }
        } catch (RuntimeException | LinkageError e) {
            return false;
        }
        return false;
    }

    private static final Class<?>[] BARE = {BlockState.class, Level.class, BlockPos.class, Player.class, BlockHitResult.class};
    private static final Class<?>[] HOLDING = {ItemStack.class, BlockState.class, Level.class, BlockPos.class, Player.class, InteractionHand.class, BlockHitResult.class};

    // ---- chuột phải

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onUse(InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isUseItem()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null || mc.gameMode == null) {
            return;
        }
        boolean main = event.getHand() == InteractionHand.MAIN_HAND;
        if (point != null) {
            event.setCanceled(true);
            event.setSwingHand(true);
            if (main) {
                VaeloriaNetwork.sendToServer(new VaeloriaNetwork.Request("touch", point.id()));
            }
        } else if (!(mc.hitResult instanceof EntityHitResult)) {
            // Người ngồi thấp sau bụi cỏ hay mép bàn vẫn bắt chuyện được nếu nhìn gần trúng họ.
            Vec3 eye = player.getEyePosition(), end = eye.add(player.getLookAngle().scale(4));
            NpcEntity near = null;
            double best = 4;
            for (NpcEntity npc : mc.level.getEntitiesOfClass(NpcEntity.class, player.getBoundingBox().inflate(4))) {
                var hit = npc.getBoundingBox().inflate(0.35).clip(eye, end);
                if (hit.isPresent() && hit.get().distanceTo(eye) < best && player.hasLineOfSight(npc)) {
                    near = npc;
                    best = hit.get().distanceTo(eye);
                }
            }
            if (near != null) {
                event.setCanceled(true);
                event.setSwingHand(false);
                if (main) {
                    interact(mc, player, near);
                }
            }
        }
    }
}
