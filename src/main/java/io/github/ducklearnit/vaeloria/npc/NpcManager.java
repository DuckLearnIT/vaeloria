package io.github.ducklearnit.vaeloria.npc;

import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.registry.ModEntities;
import io.github.ducklearnit.vaeloria.story.WorldStory;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Giữ cho mỗi NPC có đúng một bản, đúng chỗ theo giờ, đúng trạng thái cốt truyện. */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID)
public final class NpcManager {
    private static final double WATCH = 44;

    /** Giữ tham chiếu trực tiếp: người đứng ở mảnh đất ngoài rìa tầm tải không tìm được bằng UUID nhưng vẫn chiếm UUID đó. */
    private static final Map<String, NpcEntity> LIVE = new HashMap<>();

    private NpcManager() {}

    @SubscribeEvent
    public static void onStop(ServerStoppedEvent event) {
        LIVE.clear();
    }

    private static UUID uuid(String id) {
        return UUID.nameUUIDFromBytes(("vaeloria:npc/" + id).getBytes(StandardCharsets.UTF_8));
    }

    /** NPC đang có mặt trong thế giới, hoặc null. */
    public static NpcEntity find(ServerLevel level, String id) {
        return level.getEntity(uuid(id)) instanceof NpcEntity npc ? npc : null;
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.level instanceof ServerLevel level && level.dimension() == Level.OVERWORLD) {
            // Chia đều cả danh sách ra 20 tick để không dồn việc vào một nhịp.
            int slot = (int) (level.getGameTime() % 20), i = 0;
            for (var entry : NpcData.NPCS.entrySet()) {
                if (i++ % 20 == slot) {
                    update(level, entry.getKey(), entry.getValue());
                }
            }
        }
    }

    public static void refresh(ServerLevel level) {
        NpcData.NPCS.forEach((id, npc) -> update(level, id, npc));
    }

    private static void update(ServerLevel level, String id, NpcData.Npc npc) {
        NpcData.Station station = npc.now(level, WorldStory.get(level)::has);
        double[] at = station == null ? null : NpcData.anchor(station.at());
        NpcEntity current = LIVE.get(id);
        if (current != null && (current.isRemoved() || current.level() != level)) {
            current = null;
        }
        if (current != null && at != null && !station.equals(current.station()) && level.getEntity(uuid(id)) == null) {
            current.discard();
            current = null;
        }
        if (at == null) {
            if (current != null) {
                current.discard();
            }
            return;
        }
        if (current != null) {
            NpcEntity entity = current;
            if (!station.equals(entity.station())) {
                entity.go(station, at, !io.github.ducklearnit.vaeloria.story.Films.rolling() && level.getNearestPlayer(entity, WATCH) != null && level.isPositionEntityTicking(BlockPos.containing(at[0], at[1], at[2])));
            } else {
                entity.hold();
            }
            return;
        }
        if (!level.isPositionEntityTicking(BlockPos.containing(at[0], at[1], at[2]))) {
            return;
        }
        NpcEntity entity = new NpcEntity(ModEntities.NPC.get(), level);
        entity.setUUID(uuid(id));
        entity.moveTo(at[0], at[1], at[2], (float) at[3], 0);
        entity.setup(id);
        entity.go(station, at, false);
        if (level.addFreshEntity(entity)) {
            LIVE.put(id, entity);
        }
    }
}
