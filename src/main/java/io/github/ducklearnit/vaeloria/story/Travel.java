package io.github.ducklearnit.vaeloria.story;

import com.google.gson.reflect.TypeToken;
import io.github.ducklearnit.vaeloria.combat.PlayerCombat;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import io.github.ducklearnit.vaeloria.npc.NpcData;
import io.github.ducklearnit.vaeloria.platform.PlayerEvent;
import io.github.ducklearnit.vaeloria.platform.SubscribeEvent;
import io.github.ducklearnit.vaeloria.platform.TickEvent;
import io.github.ducklearnit.vaeloria.rpg.PlayerRpg;
import io.github.ducklearnit.vaeloria.rpg.RpgData;
import io.github.ducklearnit.vaeloria.world.Continent;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Đền nghỉ: tới gần là mở, dùng làm điểm hồi sinh và dịch chuyển giữa các đền đã mở. */
public final class Travel {
    /** Mã là tên điểm mốc, giá trị là tên hiện cho người chơi. */
    public static final Map<String, String> SHRINES = NpcData.read("/data/vaeloria/story/shrines.json", new TypeToken<LinkedHashMap<String, String>>() {});

    /** Địa danh có tên: lần đầu tới nơi thì ghi lên bản đồ. {@code low}: chỉ tính khi đứng thấp hơn độ cao này. */
    public record Landmark(String name, String note, String at, int radius, Integer low) {
        public boolean contains(Vec3 pos) {
            Vec3 center = NpcData.position(at);
            return center != null && Math.hypot(pos.x - center.x, pos.z - center.z) < radius && (low == null ? Math.abs(pos.y - center.y) < 26 : pos.y < low);
        }
    }

    public static final Map<String, Landmark> LANDMARKS = NpcData.read("/data/vaeloria/story/landmarks.json", new TypeToken<LinkedHashMap<String, Landmark>>() {});

    private Travel() {}

    /** Địa danh nhỏ nhất đang đứng trong, hoặc null. */
    public static Landmark landmarkAt(Vec3 pos) {
        Landmark best = null;
        for (Landmark mark : LANDMARKS.values()) {
            if (mark.contains(pos) && (best == null || mark.radius < best.radius)) {
                best = mark;
            }
        }
        return best;
    }

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player) || player.tickCount % 20 != 3 || !Continent.is(player.level())) {
            return;
        }
        RpgData data = PlayerRpg.get(player);
        LANDMARKS.forEach((id, mark) -> {
            if (!data.places.contains(id) && !player.isSpectator() && mark.contains(player.position())) {
                data.places.add(id);
                VaeloriaNetwork.toast(player, Component.translatable("toast.vaeloria.landmark"), Component.literal(mark.name));
                PlayerRpg.addXp(player, 20);
                PlayerRpg.changed(player);
            }
        });
        SHRINES.forEach((id, name) -> {
            Vec3 at = NpcData.position(id);
            if (at == null || at.distanceToSqr(player.position()) > 7 * 7 || id.equals(data.shrine)) {
                return;
            }
            boolean first = data.places.add(id);
            data.shrine = id;
            player.setRespawnPosition(Level.OVERWORLD, BlockPos.containing(at), (float) NpcData.anchor(id)[3], true, false);
            if (first) {
                VaeloriaNetwork.toast(player, Component.translatable("toast.vaeloria.shrine"), Component.literal(name));
                player.level().playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.7f, 1.3f);
                player.setHealth(player.getMaxHealth());
            }
            PlayerRpg.changed(player);
        });
    }

    public static void go(ServerPlayer player, String id) {
        Vec3 at = NpcData.position(id);
        if (at == null || !Continent.is(player.level()) || !SHRINES.containsKey(id) || !PlayerRpg.get(player).places.contains(id)) {
            return;
        }
        if (PlayerCombat.fighting(player)) {
            VaeloriaNetwork.toast(player, Component.translatable("toast.vaeloria.no_travel"), Component.translatable("toast.vaeloria.no_travel.detail"));
            return;
        }
        player.stopRiding();
        player.teleportTo(player.serverLevel(), at.x, at.y, at.z, (float) NpcData.anchor(id)[3], 0);
        player.level().playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.5f, 1.4f);
    }

    /** Hồi sinh ở đền gần nhất đã mở, mất 10% đồng. */
    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && !event.isEndConquered() && Continent.is(player.level())) {
            RpgData data = PlayerRpg.get(player);
            int lost = data.copper / 10;
            data.copper -= lost;
            if (lost > 0) {
                VaeloriaNetwork.toast(player, Component.translatable("toast.vaeloria.respawn"), Component.translatable("toast.vaeloria.respawn.detail", lost));
            }
        }
    }
}
