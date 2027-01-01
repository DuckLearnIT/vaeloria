package io.github.ducklearnit.vaeloria.story;

import com.google.gson.reflect.TypeToken;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import io.github.ducklearnit.vaeloria.npc.NpcData;
import io.github.ducklearnit.vaeloria.npc.NpcEntity;
import io.github.ducklearnit.vaeloria.rpg.PlayerRpg;
import io.github.ducklearnit.vaeloria.rpg.RpgData;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

/** Hội thoại đọc từ dialogue.json. Server chọn câu, máy khách chỉ hiện và gửi lại số lựa chọn. */
public final class Dialogues {
    /** {@code act}: accept:q, next:q, shop:id, forge, rest, set:cờ, cách nhau bằng dấu cách. Không có {@code to} là đóng. */
    public record Option(String say, String when, String act, String to) {}

    /** {@code when}: job:mã nghề (nghề chính), side:mã nghề (nghề phụ), q (đang làm), q:2 (đúng bước 2), q:0-3 (từ bước 0 tới 3), q+ (đã xong), can:q (nhận được), f:cờ. Dấu ! để phủ định. */
    public record Node(String when, String text, List<Option> options) {}

    private record Session(int entity, String npc, List<Option> options) {}

    private static final Map<String, LinkedHashMap<String, Node>> ALL =
            NpcData.read("/data/vaeloria/story/dialogue.json", new TypeToken<LinkedHashMap<String, LinkedHashMap<String, Node>>>() {});
    private static final Map<UUID, Session> SESSIONS = new ConcurrentHashMap<>();

    private Dialogues() {}

    public static void open(ServerPlayer player, NpcEntity entity) {
        String npc = entity.npcId();
        if (entity.asleep() || entity.inBed()) {
            Map<String, Node> own = ALL.get(npc);
            Node dream = own == null ? null : own.get(entity.asleep() ? "_mien" : "_ngu");
            VaeloriaNetwork.sendDialogue(player, entity.getId(), npc, dream != null ? dream.text : ALL.get(entity.asleep() ? "_asleep" : "_bed").get("start").text, List.of());
            Quests.event(player, "see", npc);
            return;
        }
        LinkedHashMap<String, Node> nodes = ALL.getOrDefault(npc, ALL.get("_none"));
        nodes.entrySet().stream().filter(e -> !e.getKey().startsWith("_") && holds(player, e.getValue().when)).findFirst()
                .ifPresent(e -> show(player, entity.getId(), npc, e.getValue()));
        player.level().playSound(null, entity.blockPosition(), SoundEvents.VILLAGER_AMBIENT, SoundSource.NEUTRAL, 0.35f,
                0.85f + (npc.hashCode() & 7) * 0.05f);
    }

    private static void show(ServerPlayer player, int entity, String npc, Node node) {
        List<Option> options = new ArrayList<>();
        if (node.options != null) {
            node.options.stream().filter(option -> holds(player, option.when)).forEach(options::add);
        }
        SESSIONS.put(player.getUUID(), new Session(entity, npc, options));
        VaeloriaNetwork.sendDialogue(player, entity, npc, node.text.replace("{name}", player.getGameProfile().getName()), options.stream().map(Option::say).toList());
    }

    public static void choose(ServerPlayer player, int index) {
        Session session = SESSIONS.remove(player.getUUID());
        if (session == null || index < 0 || index >= session.options.size()) {
            return;
        }
        if (player.level().getEntity(session.entity) == null || player.level().getEntity(session.entity).distanceToSqr(player) > 100) {
            return;
        }
        Option option = session.options.get(index);
        if (option.act != null) {
            for (String act : option.act.split(" ")) {
                act(player, act);
            }
        }
        Node next = option.to == null ? null : ALL.get(session.npc).get(option.to);
        if (next != null) {
            show(player, session.entity, session.npc, next);
        }
    }

    static void act(ServerPlayer player, String act) {
        int colon = act.indexOf(':');
        String verb = colon < 0 ? act : act.substring(0, colon), arg = colon < 0 ? "" : act.substring(colon + 1);
        switch (verb) {
            case "accept" -> Quests.accept(player, arg);
            case "next" -> Quests.talked(player, arg);
            case "set" -> WorldStory.get(player.serverLevel()).set(arg, true);
            case "clear" -> WorldStory.get(player.serverLevel()).set(arg, false);
            case "flag" -> {
                PlayerRpg.get(player).flags.add(arg);
                PlayerRpg.changed(player);
            }
            case "rest" -> {
                player.setHealth(player.getMaxHealth());
                PlayerRpg.addCopper(player, -Integer.parseInt(arg));
                player.serverLevel().setDayTime((player.serverLevel().getDayTime() / 24000 + 1) * 24000 + 500);
            }
            default -> StoryActions.run(player, verb, arg);
        }
    }

    public static boolean holds(ServerPlayer player, String when) {
        WorldStory story = WorldStory.get(player.serverLevel());
        return holds(PlayerRpg.get(player), Flags.world(player.level(), story::has), when);
    }

    /** Dùng được ở cả hai phía: máy khách truyền cờ thế giới đã nhận được. */
    public static boolean holds(RpgData data, Predicate<String> world, String when) {
        return Flags.holds(when, token -> test(data, world, token));
    }

    private static boolean test(RpgData data, Predicate<String> world, String token) {
        if (token.startsWith("can:")) {
            return Quests.available(data, world, token.substring(4));
        }
        if (token.startsWith("f:")) {
            return world.test(token.substring(2));
        }
        if (token.startsWith("t:")) {
            return world.test(token);
        }
        if (token.startsWith("p:")) {
            return data.flags.contains(token.substring(2));
        }
        if (token.startsWith("a:")) { // đã học chiêu kiếm này
            return data.arts.containsKey(token.substring(2));
        }
        if (token.startsWith("side:")) {
            return data.side.equals(token.substring(5));
        }
        if (token.startsWith("job:")) {
            return data.job.equals(token.substring(4)) || data.job.isEmpty() && token.equals("job:none");
        }
        if (token.startsWith("gold:")) {
            return data.copper >= Integer.parseInt(token.substring(5));
        }
        if (token.endsWith("+")) {
            return data.done(token.substring(0, token.length() - 1));
        }
        int colon = token.indexOf(':');
        if (colon < 0) {
            return data.active(token);
        }
        int stage = data.quests.getOrDefault(token.substring(0, colon), -1);
        String want = token.substring(colon + 1);
        int dash = want.indexOf('-');
        return dash < 0 ? stage == Integer.parseInt(want) : stage >= Integer.parseInt(want.substring(0, dash)) && stage <= Integer.parseInt(want.substring(dash + 1));
    }

    /** Dấu hiệu trên đầu NPC: 1 có nhiệm vụ mới, 2 đang chờ mình tới nói chuyện, 0 không có gì. */
    public static int marker(RpgData data, String npc) {
        for (String id : data.quests.keySet()) {
            Quests.Stage stage = Quests.stage(data, id);
            if (stage != null && stage.type().equals("talk") && stage.target().equals(npc)) {
                return 2;
            }
        }
        for (Map.Entry<String, Quests.Quest> entry : Quests.ALL.entrySet()) {
            Quests.Quest quest = entry.getValue();
            if (npc.equals(quest.giver()) && !data.quests.containsKey(entry.getKey()) && data.level >= quest.level()
                    && Quests.available(data, flag -> data.flags.contains("world:" + flag), entry.getKey())) {
                return 1;
            }
        }
        return 0;
    }
}
