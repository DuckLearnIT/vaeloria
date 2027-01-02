package io.github.ducklearnit.vaeloria.story;

import com.google.gson.reflect.TypeToken;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import io.github.ducklearnit.vaeloria.npc.NpcData;
import io.github.ducklearnit.vaeloria.rpg.PlayerRpg;
import io.github.ducklearnit.vaeloria.rpg.RpgData;
import io.github.ducklearnit.vaeloria.world.Continent;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

/** Vật chạm được: bia đọc, van xoay, đồ nhặt, và vật mốc của bước nhiệm vụ. Máy khách hiện lời nhắc, server xét lại rồi mới làm. */
public final class Interacts {
    public static final double REACH = 3.6;

    /** {@code act} viết như hành động hội thoại. {@code once}: mỗi người chơi chỉ dùng một lần. {@code spark}: máy khách vẽ ánh sáng nhẹ gọi mắt nhìn. */
    public record Point(String at, String when, String prompt, String act, String sound, boolean once, boolean spark) {}

    /** {@code kind}: bia, thu, ghichep, so. */
    public record Doc(String title, String kind, String place, List<String> pages) {}

    public record Prompt(String id, String text, Vec3 at) {}

    public static final Map<String, Point> POINTS = NpcData.read("/data/vaeloria/story/interacts.json", new TypeToken<LinkedHashMap<String, Point>>() {});
    public static final Map<String, Doc> DOCS = NpcData.read("/data/vaeloria/story/docs.json", new TypeToken<LinkedHashMap<String, Doc>>() {});

    private Interacts() {}

    private static boolean open(RpgData data, Predicate<String> world, String id, Point point) {
        return !(point.once && data.flags.contains("used:" + id)) && Dialogues.holds(data, world, point.when);
    }

    /** Điểm gần nhất nằm trước mắt người chơi, hoặc null. */
    public static Prompt aim(RpgData data, Predicate<String> world, Vec3 eye, Vec3 look) {
        Prompt best = null;
        double score = 0.72;
        for (String quest : data.quests.keySet()) {
            Quests.Stage stage = Quests.stage(data, quest);
            if (stage != null && stage.type().equals("use")) {
                Vec3 at = NpcData.position(stage.target());
                double now = score(at, eye, look) + 0.1;
                if (now > score) {
                    score = now;
                    best = new Prompt("q:" + quest, stage.prompt() == null ? stage.text() : stage.prompt(), at);
                }
            }
        }
        for (Map.Entry<String, Point> entry : POINTS.entrySet()) {
            Vec3 at = NpcData.position(entry.getValue().at);
            double now = score(at, eye, look);
            if (now > score && open(data, world, entry.getKey(), entry.getValue())) {
                score = now;
                best = new Prompt(entry.getKey(), entry.getValue().prompt, at);
            }
        }
        return best;
    }

    private static double score(Vec3 at, Vec3 eye, Vec3 look) {
        if (at == null) {
            return 0;
        }
        Vec3 to = at.add(0, 0.7, 0).subtract(eye);
        double flat = Math.hypot(to.x, to.z);
        if (flat > REACH || Math.abs(at.y - eye.y + 1.6) > 3) {
            return 0;
        }
        // Đứng sát vật thì không cần nhìn chính xác.
        return Math.max(to.normalize().dot(look), flat < 1.3 ? 0.8 : 0);
    }

    public static void touch(ServerPlayer player, String id) {
        if (!Continent.is(player.level())) {
            return;
        }
        RpgData data = PlayerRpg.get(player);
        if (id.startsWith("q:")) {
            String quest = id.substring(2);
            Quests.Stage stage = Quests.stage(data, quest);
            if (stage != null && stage.type().equals("use") && close(player, stage.target())) {
                player.level().playSound(null, player.blockPosition(), SoundEvents.ARMOR_EQUIP_CHAIN.value(), SoundSource.PLAYERS, 0.8f, 0.9f);
                String target = stage.target();
                Quests.event(player, "use", target);
                Scenes.after(player, target);
            }
            return;
        }
        Point point = POINTS.get(id);
        if (point == null || !close(player, point.at) || !open(data, Flags.world(player.level(), WorldStory.get(player.serverLevel())::has), id, point)) {
            return;
        }
        if (point.once) {
            data.flags.add("used:" + id);
            PlayerRpg.changed(player);
        }
        if (point.sound != null) {
            var sound = net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.get(net.minecraft.resources.ResourceLocation.tryParse(point.sound));
            if (sound != null) {
                player.level().playSound(null, player.blockPosition(), sound, SoundSource.BLOCKS, 1, 1);
            }
        }
        for (String act : point.act.split(" ")) {
            Dialogues.act(player, act);
        }
    }

    private static boolean close(ServerPlayer player, String anchor) {
        Vec3 at = NpcData.position(anchor);
        return at != null && at.distanceToSqr(player.position()) < (REACH + 2) * (REACH + 2);
    }

    /** Mở văn bản và ghi vào sổ tay của người chơi. */
    public static void read(ServerPlayer player, String doc) {
        VaeloriaNetwork.send(player, new VaeloriaNetwork.Open("doc", doc));
        if (PlayerRpg.get(player).flags.add("doc:" + doc)) {
            PlayerRpg.addXp(player, 15);
        }
        Quests.check(player);
    }
}
