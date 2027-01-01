package io.github.ducklearnit.vaeloria.story;

import com.google.gson.reflect.TypeToken;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import io.github.ducklearnit.vaeloria.npc.NpcData;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/** Đoạn kể: màn hình tối dần, từng câu hiện ra, trong lúc đó thế giới đổi. */
public final class Scenes {
    /** {@code after}: điểm mốc vừa dùng làm đoạn này chạy. {@code time}: giờ trong ngày sau đoạn kể, -1 là giữ nguyên. */
    public record Scene(List<String> lines, String after, int time, String moveTo) {}

    public static final Map<String, Scene> ALL = NpcData.read("/data/vaeloria/story/scenes.json", new TypeToken<LinkedHashMap<String, Scene>>() {});

    private Scenes() {}

    static void after(ServerPlayer player, String landmark) {
        ALL.forEach((id, scene) -> {
            if (landmark.equals(scene.after)) {
                play(player, id);
            }
        });
    }

    public static void play(ServerPlayer player, String id) {
        Scene scene = ALL.get(id);
        VaeloriaNetwork.send(player, new VaeloriaNetwork.Open("scene", id));
        if (scene.time >= 0) {
            long day = player.serverLevel().getDayTime();
            player.serverLevel().setDayTime(day - day % 24000 + (scene.time <= day % 24000 ? 24000 : 0) + scene.time);
        }
        if (scene.moveTo != null) {
            Vec3 at = NpcData.position(scene.moveTo);
            player.teleportTo(player.serverLevel(), at.x, at.y, at.z, (float) NpcData.anchor(scene.moveTo)[3], 0);
        }
    }
}
