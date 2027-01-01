package io.github.ducklearnit.vaeloria.story;

import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.combat.Bulwark;
import io.github.ducklearnit.vaeloria.core.Element;
import io.github.ducklearnit.vaeloria.magic.Fx;
import io.github.ducklearnit.vaeloria.magic.PropEntity;
import io.github.ducklearnit.vaeloria.npc.NpcData;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Bài thử của Harek: đứng trên tảng đá giữa dòng, trước cửa đập cổ. Nước xả từng đợt kèm gỗ trôi, mỗi đợt phải chọn đúng thế chân để con thuyền sau lưng không bị cuốn.
 * Chỗ đứng tính từ mốc fx_dap và harek nên map đổi thì vẫn đúng. Không đặt hay phá khối nào.
 */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID)
public final class Sluice {
    /** Một đợt nước: cái mắt thấy và thế chân phải chọn. */
    private enum Wave {
        LEVEL("Nước dâng đều khắp mặt: giơ khiên, đứng yên mà trụ.", Bulwark.STILL),
        LOG_LEFT("Khúc gỗ lệch bên trái: giơ khiên, giữ phím sang trái để lái nó đi.", Bulwark.LEFT),
        LOG_RIGHT("Khúc gỗ lệch bên phải: giơ khiên, giữ phím sang phải để lái nó đi.", Bulwark.RIGHT),
        SURGE("Nước dồn cao quá đầu: giơ khiên, giữ phím lùi mà nhường.", Bulwark.BACK),
        JAM("Đám gỗ kẹt trôi chậm tới: giơ khiên, giữ phím tiến mà ép nó ra.", Bulwark.AHEAD);

        final String hint;
        final int lean;

        Wave(String hint, int lean) {
            this.hint = hint;
            this.lean = lean;
        }
    }

    private static final int COUNT = 9, LIVES = 3;

    private static final class Run {
        ServerLevel level;
        Vec3 stand;
        /** Hướng nước chảy. */
        Vec3 flow;
        double length;
        Boat boat;
        PropEntity rock;
        final List<PropEntity> wood = new ArrayList<>();
        final List<Vec3> offs = new ArrayList<>();
        int index = -1;
        Wave wave;
        int clock;
        int travel;
        int missed;
        int shove;
    }

    private static final Map<UUID, Run> RUNS = new HashMap<>();

    private Sluice() {}

    public static boolean running(ServerPlayer player) {
        return RUNS.containsKey(player.getUUID());
    }

    /** Mặt nước ở cột này. */
    private static double surface(ServerLevel level, Vec3 at) {
        BlockPos.MutableBlockPos pos = BlockPos.containing(at.x, at.y + 6, at.z).mutable();
        for (int i = 0; i < 16; i++, pos.move(0, -1, 0)) {
            if (level.getFluidState(pos).is(FluidTags.WATER)) {
                return pos.getY() + 0.89;
            }
        }
        return at.y;
    }

    static void start(ServerPlayer player) {
        Vec3 gate = NpcData.position("fx_dap"), teacher = NpcData.position("harek"), down = NpcData.position("den_chim");
        if (gate == null || teacher == null || running(player)) {
            return;
        }
        if (Bulwark.held(player) == null) {
            player.displayClientMessage(Component.literal("Cầm khiên lên tay đã."), true);
            return;
        }
        Run run = new Run();
        run.level = player.serverLevel();
        run.flow = (down == null ? teacher : down).subtract(gate).multiply(1, 0, 1).normalize();
        run.length = Math.max(10, teacher.subtract(gate).multiply(1, 0, 1).dot(run.flow));
        Vec3 at = gate.add(run.flow.scale(run.length));
        double water = surface(run.level, at);
        run.stand = new Vec3(at.x, water + 0.35, at.z);
        float back = yaw(run.flow.scale(-1));
        run.rock = PropEntity.put(run.level, "cot_da", new Vec3(at.x, run.stand.y - 7.2, at.z), 2.4f, 20 * 200, back);
        run.boat = new Boat(run.level, at.x + run.flow.x * 3.4, water - 0.3, at.z + run.flow.z * 3.4);
        run.boat.setInvulnerable(true);
        run.boat.setNoGravity(true);
        run.boat.setYRot(back);
        run.boat.setCustomName(Component.literal("Thuyền của Harek"));
        run.level.addFreshEntity(run.boat);
        player.teleportTo(run.level, run.stand.x, run.stand.y + 0.1, run.stand.z, back, 8);
        player.setDeltaMovement(Vec3.ZERO);
        player.hurtMarked = true;
        run.clock = -50;
        RUNS.put(player.getUUID(), run);
        Bulwark.root(player, true);
        player.displayClientMessage(Component.literal("Giữ con thuyền sau lưng. Nhìn nước rồi chọn thế chân."), false);
    }

    private static float yaw(Vec3 way) {
        return (float) (Mth.atan2(way.z, way.x) * Mth.RAD_TO_DEG) - 90;
    }

    private static Vec3 side(Run run) { // bên phải của người đang nhìn về cửa đập
        return new Vec3(run.flow.z, 0, -run.flow.x);
    }

    private static void send(Run run, int seed) {
        run.index++;
        Wave[] all = Wave.values();
        int[] first = {0, 1, 3, 4, 2};
        run.wave = run.index < first.length ? all[first[run.index]] : all[run.level.random.nextInt(all.length)];
        run.clock = 0;
        if (Boolean.getBoolean("vaeloria.meter")) {
            com.mojang.logging.LogUtils.getLogger().info("NUOC {} {}", run.index, run.wave);
        }
        run.travel = run.wave == Wave.JAM ? 56 : run.wave == Wave.SURGE ? 34 : 42;
        Vec3 side = side(run), gate = run.stand.subtract(run.flow.scale(run.length - 2));
        run.level.playSound(null, gate.x, gate.y, gate.z, SoundEvents.PISTON_CONTRACT, SoundSource.BLOCKS, 2, 0.5f);
        run.level.playSound(null, gate.x, gate.y, gate.z, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 2, 0.6f);
        float yaw = yaw(side);
        double shift = run.wave == Wave.LOG_LEFT ? -0.95 : run.wave == Wave.LOG_RIGHT ? 0.95 : 0;
        int logs = run.wave == Wave.JAM ? 4 : run.wave == Wave.LOG_LEFT || run.wave == Wave.LOG_RIGHT ? 1 : 0;
        for (int i = 0; i < logs; i++) {
            Vec3 off = side.scale(run.wave == Wave.JAM ? (i - 1.5) * 0.9 : shift).add(run.flow.scale(run.wave == Wave.JAM ? -(i % 2) * 0.8 : 0)).add(0, -0.35 - 0.1 * (i % 2), 0);
            PropEntity log = PropEntity.put(run.level, "go_lon", gate.add(off), run.wave == Wave.JAM ? 0.85f : 1.15f, run.travel + 60, run.wave == Wave.JAM ? yaw + 20 * (i - 1.5f) : yaw);
            run.wood.add(log);
            run.offs.add(off);
        }
    }

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        Run run = RUNS.get(player.getUUID());
        if (run == null) {
            return;
        }
        if (!player.isAlive() || player.level() != run.level || player.position().subtract(run.stand).horizontalDistance() > 2.6 || player.getY() < run.stand.y - 1.6) {
            end(player, run, false, "Bạn rời khỏi tảng đá rồi. Nói với ông Harek để làm lại.");
            return;
        }
        Vec3 rest = run.stand.add(run.flow.scale(3.4 + 0.5 * run.missed + Math.max(0, run.shove) * 0.05)).add(0, -0.65 + 0.06 * Mth.sin(player.tickCount * 0.12f), 0);
        run.boat.setPos(rest);
        run.boat.setDeltaMovement(Vec3.ZERO);
        run.shove--;
        run.clock++;
        if (run.wave == null) {
            if (run.clock >= 0) {
                if (run.index + 1 >= COUNT) {
                    end(player, run, true, "");
                    return;
                }
                send(run, player.tickCount);
                player.displayClientMessage(Component.literal(run.index < 5 ? run.wave.hint : "Đợt " + (run.index + 1) + " trên " + COUNT), true);
            }
            return;
        }
        double go = Math.min(1, run.clock / (double) run.travel), left = (1 - go) * (run.length - 3);
        Vec3 head = run.stand.subtract(run.flow.scale(left + 1)), side = side(run);
        for (int i = 0; i < run.wood.size(); i++) {
            Vec3 at = head.add(run.offs.get(i));
            run.wood.get(i).setPos(at);
        }
        boolean wave = run.wave == Wave.LEVEL || run.wave == Wave.SURGE;
        if (run.clock % 2 == 0) { // mặt nước chạy tới
            double wide = wave ? 3.2 : 1.1, high = run.wave == Wave.SURGE ? 1.8 : 0.7;
            Vec3 mid = head.add(side.scale(run.wave == Wave.LOG_LEFT ? -0.95 : run.wave == Wave.LOG_RIGHT ? 0.95 : 0));
            Fx.send(run.level, Fx.Kind.SWELL, Element.WATER, null, mid.add(0, -0.4, 0), mid.add(run.flow).add(0, -0.4, 0), wide, (int) (high * 10), null);
        }
        if (run.index < 5 && run.clock == run.travel / 2) {
            player.displayClientMessage(Component.literal(run.wave.hint), true);
        }
        if (go >= 1) {
            arrive(player, run);
        }
    }

    private static void arrive(ServerPlayer player, Run run) {
        Wave wave = run.wave;
        int lean = Bulwark.leaning(player);
        boolean held = lean == wave.lean;
        Vec3 side = side(run), at = player.position().add(0, 1.1, 0).subtract(run.flow.scale(0.8));
        if (held) {
            Fx.send(run.level, Fx.Kind.CLANG, null, null, at, at.subtract(run.flow), 1.6, 2, player);
            run.level.playSound(null, player.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 1, 0.7f);
            player.displayClientMessage(Component.literal(switch (wave) {
                case LEVEL -> "Trụ vững.";
                case LOG_LEFT, LOG_RIGHT -> "Khúc gỗ trượt qua bên.";
                case SURGE -> "Nước qua đầu, chân vẫn còn.";
                case JAM -> "Đẩy bật đám gỗ.";
            }), true);
        } else {
            run.missed++;
            run.shove = 14;
            player.setDeltaMovement(run.flow.x * 0.12, 0.12, run.flow.z * 0.12);
            player.hurtMarked = true;
            run.level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.PLAYERS, 1, 0.8f);
            player.displayClientMessage(Component.literal((lean < 0 ? "Khiên chưa giơ kịp." : "Chọn sai thế rồi.") + " Thuyền trôi thêm, còn " + (LIVES - run.missed) + " lần."), true);
        }
        Fx.send(run.level, Fx.Kind.SWELL, Element.WATER, null, at.add(0, -1, 0), at.add(run.flow).add(0, -1, 0), 2.4, held ? 22 : 12, null);
        for (int i = 0; i < run.wood.size(); i++) { // gỗ trượt qua bên, hoặc bị đẩy ngược, hoặc đâm vào thuyền
            double way = run.offs.get(i).dot(side) >= 0 ? 1 : -1;
            Vec3 to = held && wave == Wave.JAM ? run.flow.scale(-0.3).add(side.scale(0.12 * way)) : held ? run.flow.scale(0.22).add(side.scale(0.2 * way)) : run.flow.scale(0.25).add(side.scale(0.05 * way));
            PropEntity log = run.wood.get(i);
            log.setDeltaMovement(to);
            log.hurtMarked = true;
        }
        run.wood.clear();
        run.offs.clear();
        run.wave = null;
        run.clock = -26;
        if (run.missed >= LIVES) {
            end(player, run, false, "Thuyền trôi mất rồi. Nói với ông Harek để làm lại.");
        }
    }

    private static void end(ServerPlayer player, Run run, boolean won, String why) {
        RUNS.remove(player.getUUID());
        Bulwark.root(player, false);
        run.wood.forEach(PropEntity::discard);
        run.boat.discard();
        if (run.rock != null) {
            run.rock.discard();
        }
        Vec3 teacher = NpcData.position("harek");
        if (teacher != null && player.isAlive() && player.level() == run.level) { // lên lại sàn câu
            player.teleportTo(run.level, teacher.x - run.flow.x * 1.6, teacher.y, teacher.z - run.flow.z * 1.6, player.getYRot(), 0);
        }
        if (won) {
            player.displayClientMessage(Component.literal("Con thuyền còn nguyên."), true);
            run.level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.7f, 1);
            Quests.event(player, "sluice", "any");
        } else if (!why.isEmpty()) {
            player.displayClientMessage(Component.literal(why), false);
        }
    }

    @SubscribeEvent
    public static void onLeave(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && running(player)) {
            end(player, RUNS.get(player.getUUID()), false, "");
        }
    }

    @SubscribeEvent
    public static void onStop(ServerStoppedEvent event) {
        RUNS.clear();
    }
}
