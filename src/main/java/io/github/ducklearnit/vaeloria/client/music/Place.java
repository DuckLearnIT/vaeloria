package io.github.ducklearnit.vaeloria.client.music;

import io.github.ducklearnit.vaeloria.npc.NpcData;
import io.github.ducklearnit.vaeloria.story.Flags;
import io.github.ducklearnit.vaeloria.story.Travel;
import io.github.ducklearnit.vaeloria.world.WorldMap;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

/** Người chơi đang đứng ở cảnh nhạc nào. Chỗ nhỏ xét trước, rồi khu dân cư, rồi vùng. */
final class Place {
    /** @param small chỗ nhỏ hay khu dân cư: bước vào là đổi nhạc. Vùng ngoài đồng thì để bài đang phát chạy hết. */
    record Spot(String scene, boolean small) {}

    private Place() {}

    static Spot of(LocalPlayer player, Predicate<String> story) {
        Vec3 at = player.position();
        for (Score.Zone zone : Score.zones()) {
            if (Flags.holds(zone.when(), story) && inside(zone, at)) {
                return new Spot(zone.scene(), true);
            }
        }
        WorldMap map = WorldMap.get();
        int x = player.getBlockX(), z = player.getBlockZ();
        WorldMap.Town town = map.townAt(x, z, 10);
        if (town != null) {
            for (Map.Entry<String, WorldMap.Town> entry : map.towns().entrySet()) {
                String scene = entry.getValue() == town ? Score.town(entry.getKey(), town.kind()) : null;
                if (scene != null) {
                    return new Spot(scene, true);
                }
            }
        }
        String id = map.regionId(x, z);
        WorldMap.Region region = map.region(id);
        return new Spot(Score.region(id, region == null ? "" : region.kingdom()), false);
    }

    private static boolean inside(Score.Zone zone, Vec3 at) {
        if (zone.landmark() != null) {
            Travel.Landmark mark = Travel.LANDMARKS.get(zone.landmark());
            return mark != null && mark.contains(at);
        }
        for (String name : zone.at()) {
            Vec3 middle = NpcData.position(name);
            if (middle != null && Math.abs(at.y - middle.y) < zone.height() && Math.hypot(at.x - middle.x, at.z - middle.z) < zone.radius()) {
                return true;
            }
        }
        return false;
    }
}
