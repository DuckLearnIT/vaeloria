package io.github.ducklearnit.vaeloria.client;

import io.github.ducklearnit.vaeloria.npc.NpcData;
import io.github.ducklearnit.vaeloria.npc.NpcEntity;
import io.github.ducklearnit.vaeloria.rpg.RpgData;
import io.github.ducklearnit.vaeloria.story.Dialogues;
import io.github.ducklearnit.vaeloria.story.Flags;
import io.github.ducklearnit.vaeloria.story.Interacts;
import io.github.ducklearnit.vaeloria.story.Quests;
import io.github.ducklearnit.vaeloria.story.Travel;
import io.github.ducklearnit.vaeloria.world.WorldMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Trả lời câu "bước này phải tới đâu, làm gì": điểm đến, loại việc, tên nơi và hướng đi. */
final class Goals {
    enum Kind {
        TALK(Icon.TALK), USE(Icon.USE), READ(Icon.READ), FIGHT(Icon.FIGHT), GO(Icon.GO);

        final Icon icon;

        Kind(Icon icon) {
            this.icon = icon;
        }
    }

    /** {@code tall} là độ cao của dấu so với {@code at}; {@code who} là người đang đứng đó, nếu đã thấy. */
    record Goal(Vec3 at, Kind kind, double tall, Entity who) {}

    private Goals() {}

    static Goal of(RpgData data, String quest) {
        Quests.Stage stage = Quests.stage(data, quest);
        if (stage == null) {
            return null;
        }
        Kind kind = switch (stage.type()) {
            case "talk", "see" -> Kind.TALK;
            case "use", "collect" -> Kind.USE;
            case "doc" -> Kind.READ;
            case "kill", "clear", "hit", "parry", "riposte", "block", "headshot", "turn", "dodge" -> Kind.FIGHT;
            case "flag" -> stage.target().endsWith("_down") || stage.target().endsWith("_het") ? Kind.FIGHT : Kind.GO;
            default -> Kind.GO;
        };
        if (kind == Kind.TALK) {
            NpcEntity npc = person(stage.target());
            if (npc != null) {
                return new Goal(npc.position(), kind, npc.getBbHeight() + 0.55, npc);
            }
            Vec3 home = home(data, stage.target());
            if (stage.at() == null || home != null) {
                return home == null ? null : new Goal(home, kind, 2.3, null);
            }
        }
        Vec3 at = stage.at() != null ? NpcData.position(stage.at()) : NpcData.position(stage.target());
        if (at == null && kind == Kind.READ) {
            at = Interacts.POINTS.values().stream().filter(p -> p.act() != null && List.of(p.act().split(" ")).contains("doc:" + stage.target())).map(p -> NpcData.position(p.at())).findFirst().orElse(null);
        }
        return at == null ? null : new Goal(at, kind, kind == Kind.USE || kind == Kind.READ ? 1.5 : 2.2, null);
    }

    /** Người này đang ở gần và đã hiện trên máy khách. */
    private static NpcEntity person(String id) {
        for (Entity entity : Minecraft.getInstance().level.entitiesForRendering()) {
            if (entity instanceof NpcEntity npc && npc.npcId().equals(id)) {
                return npc;
            }
        }
        return null;
    }

    /** Chỗ của người này vào giờ này, theo lịch trong ngày. */
    static Vec3 home(RpgData data, String id) {
        NpcData.Npc npc = NpcData.NPCS.get(id);
        NpcData.Station station = npc == null ? null : npc.now(Minecraft.getInstance().level, flag -> data.flags.contains("world:" + flag));
        return station == null ? null : NpcData.position(station.at());
    }

    /** Các vật chạm được của bước đang theo khi bước đó có nhiều vật: ba van, ba tay quay, bốn cặp tượng. */
    static List<Vec3> parts(RpgData data, String quest) {
        List<Vec3> out = new ArrayList<>();
        Quests.Stage stage = Quests.stage(data, quest);
        if (stage == null || !stage.type().equals("flag") || stage.at() == null || NpcData.position(stage.at()) == null) {
            return out;
        }
        Vec3 middle = NpcData.position(stage.at());
        var world = Flags.world(Minecraft.getInstance().level, ClientState::world);
        for (Map.Entry<String, Interacts.Point> entry : Interacts.POINTS.entrySet()) {
            Interacts.Point point = entry.getValue();
            if (point.act() != null && point.act().matches("(valve|dam|flip):.*") && Dialogues.holds(data, world, point.when())) {
                Vec3 at = NpcData.position(point.at());
                if (at != null && at.distanceToSqr(middle) < 45 * 45) {
                    out.add(at);
                }
            }
        }
        return out;
    }

    /** Tên nơi để nói với người chơi: địa danh, khu dân cư, hoặc vùng. */
    static String place(Vec3 at) {
        Travel.Landmark mark = Travel.landmarkAt(at);
        WorldMap map = WorldMap.get();
        int x = (int) Math.floor(at.x), z = (int) Math.floor(at.z);
        WorldMap.Town town = map.townAt(x, z, 6);
        if (mark != null) {
            return town == null || mark.name().contains(town.name()) ? mark.name() : mark.name() + ", " + town.name();
        }
        if (town != null) {
            return town.name();
        }
        for (int r = 0; r <= 48; r += 8) { // đang đứng trên đường hay sông thì lấy tên vùng sát bên
            for (int[] d : new int[][] {{r, 0}, {-r, 0}, {0, r}, {0, -r}}) {
                String id = map.regionId(x + d[0], z + d[1]);
                if (!id.equals("road") && !id.equals("river") && !id.equals("town") && map.region(id) != null) {
                    return map.region(id).name();
                }
            }
        }
        return "";
    }

    static int metres(Vec3 at) {
        return Minecraft.getInstance().player == null ? 0 : (int) Math.round(at.distanceTo(Minecraft.getInstance().player.position()));
    }

    /** "240 m về phía đông bắc" hoặc "ngay đây". */
    static String way(Vec3 at) {
        Vec3 me = Minecraft.getInstance().player.position();
        int far = metres(at);
        if (far < 7) {
            return "ngay cạnh bạn";
        }
        if (Math.hypot(at.x - me.x, at.z - me.z) < 7) {
            return far + (at.y > me.y ? " m, phía trên" : " m, phía dưới");
        }
        String[] names = {"nam", "tây nam", "tây", "tây bắc", "bắc", "đông bắc", "đông", "đông nam"};
        int i = Math.floorMod((int) Math.round((Math.toDegrees(Math.atan2(at.z - me.z, at.x - me.x)) - 90) / 45), 8);
        return far + " m về phía " + names[i];
    }

    /** Hai chữ cho bảng nhỏ: "240 m". */
    static String far(Vec3 at) {
        int far = metres(at);
        return far < 1000 ? far + " m" : String.format(java.util.Locale.ROOT, "%.1f km", far / 1000f).replace('.', ',');
    }
}
