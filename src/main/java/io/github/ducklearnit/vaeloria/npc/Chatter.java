package io.github.ducklearnit.vaeloria.npc;

import com.google.gson.reflect.TypeToken;
import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.story.Flags;
import io.github.ducklearnit.vaeloria.story.WorldStory;
import io.github.ducklearnit.vaeloria.world.WorldMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Lời nói vu vơ hiện trên đầu: chào người đi qua, hai người đứng gần nói chuyện với nhau, ai đó lẩm bẩm một mình. */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID)
public final class Chatter {
    /** {@code who}: danh sách NPC hoặc giọng (trẻ con, lính, áo tro) nói được câu này, bỏ trống là ai cũng nói được. */
    private record Line(String town, String who, String when, String a, String b) {}

    private record Pending(NpcEntity npc, String text, long at) {}

    private record Book(List<Line> greet, List<Line> pairs, List<Line> solo) {}

    private static final Book BOOK = NpcData.read("/data/vaeloria/story/chatter.json", new TypeToken<Book>() {});
    private static final List<String> RAIN_LINES = List.of(
            "Mưa rồi, vô hiên chút đi.",
            "Lại mưa, đồ phơi chưa kịp cất.",
            "Trời ẩm thế này gỗ khó cháy.",
            "Đứng dưới mái cho đỡ ướt.",
            "Chắc lát tạnh thôi.");
    private static final Map<UUID, Long> NEXT = new HashMap<>();
    private static final List<Pending> REPLIES = new ArrayList<>();

    private Chatter() {}

    @SubscribeEvent
    public static void onTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD || level.getGameTime() % 10 != 3) {
            return;
        }
        long now = level.getGameTime();
        REPLIES.removeIf(reply -> {
            if (reply.at > now) {
                return false;
            }
            if (reply.npc.isAlive()) {
                reply.npc.say(reply.text, 40 + reply.text.length());
            }
            return true;
        });
        for (ServerPlayer player : level.players()) {
            if (now >= NEXT.getOrDefault(player.getUUID(), 0L) && !player.isSpectator()) {
                NEXT.put(player.getUUID(), now + (speak(level, player, now) ? 110 + level.random.nextInt(90) : 40));
            }
        }
    }

    private static boolean speak(ServerLevel level, ServerPlayer player, long now) {
        List<NpcEntity> near = level.getEntitiesOfClass(NpcEntity.class, player.getBoundingBox().inflate(13, 5, 13),
                npc -> !npc.asleep() && !npc.inBed() && !npc.isRoadEvent() && npc.bubble().isEmpty() && npc.npc() != null);
        if (near.isEmpty()) {
            return false;
        }
        WorldMap.Town town = WorldMap.get().townAt(player.getBlockX(), player.getBlockZ(), 20);
        String key = town == null ? "" : town.name();
        Predicate<String> has = Flags.world(level, WorldStory.get(level)::has);
        RandomSource random = level.random;
        Collections.shuffle(near, new java.util.Random(random.nextLong()));
        for (NpcEntity npc : near) {
            if (npc.distanceToSqr(player) < 26 && now - npc.greetedAt > 2400) {
                Line line = pick(BOOK.greet, npc, key, has, random);
                npc.greetedAt = now;
                if (line != null) {
                    npc.say(line.a, 40 + line.a.length());
                    return true;
                }
            }
        }
        for (NpcEntity npc : near) {
            for (NpcEntity other : near) {
                if (npc != other && npc.distanceToSqr(other) < 22) {
                    Line line = pick(BOOK.pairs, npc, key, has, random);
                    if (line != null) {
                        int first = 44 + line.a.length();
                        int replyAt = 46 + line.a.length();
                        npc.say(line.a, first);
                        npc.faceChat(other, replyAt);
                        other.faceChat(npc, replyAt + 40 + line.b.length());
                        REPLIES.add(new Pending(other, line.b, now + replyAt));
                        return true;
                    }
                }
            }
        }
        for (NpcEntity npc : near) {
            if (npc.sheltering() && random.nextInt(3) == 0) {
                String text = RAIN_LINES.get(random.nextInt(RAIN_LINES.size()));
                npc.say(text, 44 + text.length());
                return true;
            }
            Line line = random.nextInt(3) == 0 ? pick(BOOK.solo, npc, key, has, random) : null;
            if (line != null) {
                npc.say(line.a, 44 + line.a.length());
                return true;
            }
        }
        return false;
    }

    /** Câu dành riêng cho người này được ưu tiên hơn câu chung. */
    private static Line pick(List<Line> lines, NpcEntity npc, String town, Predicate<String> has, RandomSource random) {
        String voice = npc.npc().voice() == null ? "" : npc.npc().voice();
        List<Line> own = new ArrayList<>(), common = new ArrayList<>();
        for (Line line : lines) {
            if (line.town != null && !town.endsWith(line.town) || !Flags.holds(line.when, has)) {
                continue;
            }
            if (line.who == null) {
                if (voice.isEmpty()) {
                    common.add(line);
                }
            } else if (List.of(line.who.split(" ")).contains(npc.npcId()) || line.who.equals(voice)) {
                own.add(line);
            }
        }
        List<Line> from = !own.isEmpty() && (common.isEmpty() || random.nextInt(3) > 0) ? own : common;
        return from.isEmpty() ? null : from.get(random.nextInt(from.size()));
    }
}
