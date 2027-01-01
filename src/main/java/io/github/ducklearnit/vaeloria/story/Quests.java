package io.github.ducklearnit.vaeloria.story;

import com.google.gson.reflect.TypeToken;
import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import io.github.ducklearnit.vaeloria.npc.NpcData;
import io.github.ducklearnit.vaeloria.rpg.PlayerRpg;
import io.github.ducklearnit.vaeloria.rpg.RpgData;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Máy chạy nhiệm vụ. Bước nào cũng hỏi lại sự thật của thế giới nên làm trước khi nhận vẫn tính. */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID)
public final class Quests {
    /**
     * Loại bước: talk (nói chuyện), kill (hạ quái), collect (có đủ vật phẩm), reach (tới nơi),
     * use (chạm vào vật mốc), flag (cờ thế giới), hit (đánh hình nhân: dummy hoặc dummy_<mã nhánh>), dodge (né), parry, riposte, block, headshot, element, heal, lamp, skill, ultimate (các mốc của nghề), doc (đọc xong một văn bản), see (nhìn người đang ngủ). {@code set} là cờ thế giới bật khi xong bước.
     */
    public record Stage(String type, String target, int count, float radius, String text, String at, String prompt, List<String> set, List<String> give, List<String> take, String play) {
        public int amount() {
            return Math.max(1, count);
        }
    }

    public record Quest(String name, boolean main, int level, String giver, String about, List<String> requires, List<Stage> stages,
                        int xp, int copper, List<String> items, List<String> set, String next) {}

    public static final Map<String, Quest> ALL = NpcData.read("/data/vaeloria/story/quests.json", new TypeToken<LinkedHashMap<String, Quest>>() {});

    private Quests() {}

    public static Stage stage(RpgData data, String id) {
        Quest quest = ALL.get(id);
        int stage = data.quests.getOrDefault(id, -1);
        return quest == null || stage < 0 || stage >= quest.stages.size() ? null : quest.stages.get(stage);
    }

    public static boolean available(ServerPlayer player, String id) {
        return available(PlayerRpg.get(player), WorldStory.get(player.serverLevel())::has, id);
    }

    public static boolean available(RpgData data, java.util.function.Predicate<String> world, String id) {
        Quest quest = ALL.get(id);
        return quest != null && !data.quests.containsKey(id) && data.level >= quest.level
                && (quest.requires == null || quest.requires.stream().allMatch(need -> need.startsWith("f:") ? world.test(need.substring(2)) : data.done(need)));
    }

    private static java.util.Set<String> chained;

    /** Người giao việc này đang chờ người chơi tới hỏi. Việc tự nối sau việc khác thì không tính, kẻo lộ trước cốt truyện. */
    public static boolean offered(RpgData data, java.util.function.Predicate<String> world, String id) {
        if (chained == null) {
            java.util.Set<String> next = new java.util.HashSet<>();
            ALL.values().forEach(quest -> next.add(quest.next));
            chained = next;
        }
        Quest quest = ALL.get(id);
        return quest != null && quest.giver != null && !quest.main && !chained.contains(id) && available(data, world, id);
    }

    public static void accept(ServerPlayer player, String id) {
        RpgData data = PlayerRpg.get(player);
        if (data.quests.containsKey(id) || !ALL.containsKey(id)) {
            return;
        }
        data.quests.put(id, 0);
        data.counts.remove(id);
        if (ALL.get(id).main || !data.active(data.tracked)) {
            data.tracked = id;
        }
        VaeloriaNetwork.toast(player, Component.translatable("toast.vaeloria.quest_new"), Component.literal(ALL.get(id).name));
        player.level().playSound(null, player.blockPosition(), SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.PLAYERS, 1, 0.9f);
        PlayerRpg.changed(player);
        check(player);
    }

    /** Hoàn thành bước nói chuyện đang chờ. */
    public static void talked(ServerPlayer player, String id) {
        Stage stage = stage(PlayerRpg.get(player), id);
        if (stage != null && stage.type.equals("talk")) {
            finishStage(player, id);
        }
    }

    public static void event(ServerPlayer player, String type, String target) {
        event(player, type, target, 1);
    }

    public static void event(ServerPlayer player, String type, String target, int amount) {
        RpgData data = PlayerRpg.get(player);
        for (String id : List.copyOf(data.quests.keySet())) {
            Stage stage = stage(data, id);
            if (stage != null && stage.type.equals(type) && List.of(stage.target.split("\\|")).contains(target)) {
                int count = data.counts.merge(id, amount, Integer::sum);
                if (count >= stage.amount()) {
                    finishStage(player, id);
                } else {
                    PlayerRpg.changed(player);
                }
            }
        }
    }

    /** Các bước xét theo trạng thái: tới nơi, đủ đồ, cờ thế giới. */
    private static boolean satisfied(ServerPlayer player, Stage stage) {
        return switch (stage.type) {
            case "reach" -> {
                Vec3 at = NpcData.position(stage.target);
                double r = stage.radius > 0 ? stage.radius : 8;
                yield at != null && at.distanceToSqr(player.position()) < r * r;
            }
            case "collect" -> countItem(player, stage.target) >= stage.amount();
            case "doc" -> PlayerRpg.get(player).flags.contains("doc:" + stage.target);
            case "flag" -> WorldStory.get(player.serverLevel()).has(stage.target);
            default -> false;
        };
    }

    public static void check(ServerPlayer player) {
        RpgData data = PlayerRpg.get(player);
        for (String id : List.copyOf(data.quests.keySet())) {
            for (Stage stage = stage(data, id); stage != null && satisfied(player, stage); stage = stage(data, id)) {
                finishStage(player, id);
            }
        }
    }

    public static void finishStage(ServerPlayer player, String id) {
        RpgData data = PlayerRpg.get(player);
        Quest quest = ALL.get(id);
        Stage stage = stage(data, id);
        if (stage == null) {
            return;
        }
        if (stage.take != null) {
            stage.take.forEach(entry -> takeItem(player, entry));
        }
        if (stage.give != null) {
            stage.give.forEach(entry -> give(player, entry));
        }
        if (stage.set != null) {
            stage.set.forEach(flag -> WorldStory.get(player.serverLevel()).set(flag, true));
        }
        if (stage.play != null) {
            Director.play(player.serverLevel(), stage.play);
        }
        int next = data.quests.get(id) + 1;
        data.counts.remove(id);
        if (next < quest.stages.size()) {
            data.quests.put(id, next);
            VaeloriaNetwork.toast(player, Component.literal(quest.name), Component.literal(quest.stages.get(next).text));
            player.level().playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.5f, 1.4f);
            PlayerRpg.changed(player);
        } else {
            complete(player, id, quest);
        }
    }

    private static void complete(ServerPlayer player, String id, Quest quest) {
        RpgData data = PlayerRpg.get(player);
        data.quests.put(id, RpgData.QUEST_DONE);
        data.copper += quest.copper;
        if (quest.items != null) {
            quest.items.forEach(entry -> give(player, entry));
        }
        if (quest.set != null) {
            quest.set.forEach(flag -> WorldStory.get(player.serverLevel()).set(flag, true));
        }
        if (id.equals(data.tracked)) {
            data.tracked = data.quests.keySet().stream().filter(data::active).findFirst().orElse("");
        }
        VaeloriaNetwork.toast(player, Component.translatable("toast.vaeloria.quest_done", quest.name),
                quest.copper > 0 ? Component.translatable("toast.vaeloria.reward", quest.xp, quest.copper) : Component.translatable("toast.vaeloria.reward_xp", quest.xp));
        player.level().playSound(null, player.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 0.5f, 1.2f);
        PlayerRpg.addXp(player, quest.xp);
        if (quest.next != null) {
            accept(player, quest.next);
        }
    }

    static int countItem(Player player, String id) {
        Item item = BuiltInRegistries.ITEM.get(ResourceLocation.tryParse(id));
        return player.getInventory().countItem(item);
    }

    /** Viết dạng "vaeloria:item*3". */
    public static void give(ServerPlayer player, String entry) {
        ItemStack stack = parse(entry);
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }

    public static void takeItem(ServerPlayer player, String entry) {
        ItemStack want = parse(entry);
        player.getInventory().clearOrCountMatchingItems(stack -> stack.is(want.getItem()), want.getCount(), player.inventoryMenu.getCraftSlots());
    }

    public static ItemStack parse(String entry) {
        String[] parts = entry.split("\\*");
        return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.tryParse(parts[0])), parts.length > 1 ? Integer.parseInt(parts[1]) : 1);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer player && player.tickCount % 10 == 0) {
            check(player);
        }
    }
}
