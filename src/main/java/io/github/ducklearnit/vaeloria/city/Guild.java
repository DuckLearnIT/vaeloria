package io.github.ducklearnit.vaeloria.city;

import com.google.gson.reflect.TypeToken;
import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.mob.RpgMob;
import io.github.ducklearnit.vaeloria.npc.NpcData;
import io.github.ducklearnit.vaeloria.rpg.PlayerRpg;
import io.github.ducklearnit.vaeloria.rpg.RpgData;
import io.github.ducklearnit.vaeloria.story.Quests;
import io.github.ducklearnit.vaeloria.story.Yard;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Ba hội ở Ngoại Thành: Mạo Hiểm, Thương Nhân, Thợ Rèn. Mỗi ngày bảng việc đổi năm việc, làm xong về nhận tiền và điểm hội.
 * Đủ điểm thì phải qua bài thử (nhiệm vụ trong congtrinh.py) mới được nâng hạng; hạng là cờ người chơi "hội_số".
 */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID)
final class Guild {
    /** {@code type}: kill (hạ quái loại target) hoặc bring (nộp món target). {@code level}: cấp tối thiểu. */
    record Job(String type, String target, String name, String note, int count, int copper, int points, int level, int rank) {}

    record Info(String name, List<String> ranks, Map<String, Job> jobs) {}

    private static final Map<String, Info> GUILDS = NpcData.read("/data/vaeloria/story/guilds.json", new TypeToken<LinkedHashMap<String, Info>>() {});
    /** Điểm cần để được xin thử lên hạng 2, 3, 4. */
    static final int[] NEED = {0, 0, 24, 70, 150};
    private static final int BOARD = 5;
    private static final int HOLD = 3;

    private Guild() {}

    static int rank(RpgData data, String guild) {
        int rank = 0;
        while (data.flags.contains(guild + "_" + (rank + 1))) {
            rank++;
        }
        return rank;
    }

    static void promote(ServerPlayer player, String arg) {
        String guild = arg.split(":")[0];
        int rank = Integer.parseInt(arg.split(":")[1]);
        RpgData data = PlayerRpg.get(player);
        for (int i = 1; i <= rank; i++) {
            data.flags.add(guild + "_" + i);
        }
        ready(player, guild);
        Info info = GUILDS.get(guild);
        City.toast(player, info.name, "Hạng của bạn: " + info.ranks.get(rank));
        City.fame(player, rank * 4);
    }

    /** Đủ điểm thì bật cờ "hội_thu_hạng" để người ở quầy giao bài thử. */
    private static void ready(ServerPlayer player, String guild) {
        RpgData data = PlayerRpg.get(player);
        int next = rank(data, guild) + 1, points = CityData.of(player).get("diem:" + guild);
        if (next >= 2 && next < NEED.length && points >= NEED[next] && data.flags.add(guild + "_thu_" + next)) {
            City.toast(player, GUILDS.get(guild).name, "Bạn đủ điểm thử lên hạng. Hỏi người ở quầy.");
            PlayerRpg.changed(player);
        }
    }

    private static List<String> board(ServerPlayer player, String guild) {
        RpgData data = PlayerRpg.get(player);
        int rank = rank(data, guild);
        List<String> ids = new ArrayList<>();
        GUILDS.get(guild).jobs.forEach((id, job) -> {
            if (job.rank <= rank && job.level <= data.level + 1) {
                ids.add(id);
            }
        });
        Collections.sort(ids);
        Collections.shuffle(ids, new Random(CityData.day(player) * 9973 + guild.hashCode()));
        return ids.subList(0, Math.min(BOARD, ids.size()));
    }

    private static int reward(RpgData data, String guild, Job job) {
        return Math.round(job.copper * (1 + 0.1f * Math.max(0, rank(data, guild) - 1)));
    }

    static void open(ServerPlayer player, String guild) {
        Info info = GUILDS.get(guild);
        Board.open(player, "Bảng việc " + info.name, (p, tiles) -> {
            CityData.Person person = CityData.of(p);
            RpgData data = PlayerRpg.get(p);
            int rank = rank(data, guild), points = person.get("diem:" + guild);
            String next = rank + 1 >= NEED.length ? "Bạn ở hạng cao nhất." : "Hạng kế cần " + NEED[rank + 1] + " điểm và một bài thử.";
            tiles.put(4, new Board.Tile(Board.icon(Items.NAME_TAG, info.ranks.get(rank), "Điểm hội: " + points, next), null));
            int slot = 9;
            for (String id : board(p, guild)) {
                String key = guild + "/" + id;
                boolean done = person.get(CityData.today(p, "viec:" + key)) > 0, held = person.jobs.containsKey(key);
                if (!held) {
                    Job job = info.jobs.get(id);
                    tiles.put(slot, new Board.Tile(Board.icon(new ItemStack(done ? Items.MAP : Items.PAPER), job.name, done ? ChatFormatting.DARK_GRAY : ChatFormatting.GOLD, job.note,
                            reward(data, guild, job) + " đồng, " + job.points + " điểm hội", done ? "Hôm nay bạn làm rồi." : "Bấm để nhận"), done ? null : q -> take(q, guild, id)));
                }
                slot++;
            }
            slot = 18;
            for (Map.Entry<String, Integer> entry : person.jobs.entrySet()) {
                if (!entry.getKey().startsWith(guild + "/") || slot > 26) {
                    continue;
                }
                Job job = info.jobs.get(entry.getKey().substring(guild.length() + 1));
                int now = progress(p, job, entry.getValue());
                boolean ready = now >= job.count;
                tiles.put(slot++, new Board.Tile(Board.icon(new ItemStack(ready ? Items.LIME_CONCRETE : Items.WRITABLE_BOOK), job.name, ready ? ChatFormatting.GREEN : ChatFormatting.YELLOW, job.note,
                        "Đã làm: " + Math.min(now, job.count) + "/" + job.count, ready ? "Bấm để nhận " + reward(data, guild, job) + " đồng" : "Bấm để bỏ việc này"), q -> hand(q, guild, entry.getKey(), job)));
            }
        });
    }

    private static int progress(ServerPlayer player, Job job, int counted) {
        return job.type.equals("bring") ? player.getInventory().countItem(Quests.parse(job.target).getItem()) : counted;
    }

    private static void take(ServerPlayer player, String guild, String id) {
        CityData.Person person = CityData.of(player);
        if (person.jobs.size() >= HOLD) {
            City.say(player, "Nhận tối đa " + HOLD + " việc một lúc thôi.");
            return;
        }
        person.jobs.put(guild + "/" + id, 0);
        person.touch();
        City.toast(player, "Đã nhận việc", GUILDS.get(guild).jobs.get(id).name);
    }

    private static void hand(ServerPlayer player, String guild, String key, Job job) {
        CityData.Person person = CityData.of(player);
        if (!person.jobs.containsKey(key)) {
            return;
        }
        boolean ready = progress(player, job, person.jobs.get(key)) >= job.count;
        person.jobs.remove(key);
        person.touch();
        if (!ready) {
            City.say(player, "Đã bỏ việc.");
            return;
        }
        if (job.type.equals("bring")) {
            Quests.takeItem(player, job.target + "*" + job.count);
        }
        RpgData data = PlayerRpg.get(player);
        person.set(CityData.today(player, "viec:" + key), 1);
        person.add("diem:" + guild, job.points);
        int copper = reward(data, guild, job);
        PlayerRpg.addCopper(player, copper);
        PlayerRpg.addXp(player, 12 + job.points * 4 + data.level * 3);
        City.ring(player);
        City.toast(player, job.name, "Nhận " + copper + " đồng, " + job.points + " điểm hội");
        ready(player, guild);
        Quests.event(player, "guild", guild);
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof RpgMob mob) || Yard.SPAR.equals(mob.encounter) || !(event.getSource().getEntity() instanceof ServerPlayer player)) {
            return;
        }
        CityData.Person person = CityData.of(player);
        for (Map.Entry<String, Integer> entry : person.jobs.entrySet()) {
            String[] key = entry.getKey().split("/");
            Job job = GUILDS.containsKey(key[0]) ? GUILDS.get(key[0]).jobs.get(key[1]) : null;
            if (job != null && job.type.equals("kill") && List.of(job.target.split("\\|")).contains(mob.kind().id()) && entry.getValue() < job.count) {
                entry.setValue(entry.getValue() + 1);
                person.touch();
                City.say(player, job.name + ": " + entry.getValue() + "/" + job.count + (entry.getValue() >= job.count ? ", về quầy nhận tiền" : ""));
            }
        }
    }
}
