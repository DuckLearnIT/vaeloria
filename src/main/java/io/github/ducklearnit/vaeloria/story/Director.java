package io.github.ducklearnit.vaeloria.story;

import com.google.gson.reflect.TypeToken;
import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.mob.MobKind;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import io.github.ducklearnit.vaeloria.npc.NpcData;
import io.github.ducklearnit.vaeloria.npc.NpcEntity;
import io.github.ducklearnit.vaeloria.npc.NpcManager;
import io.github.ducklearnit.vaeloria.rpg.PlayerRpg;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Dàn cảnh: những đoạn diễn chạy theo giây ngay trong thế giới, không khóa tay người chơi. */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID)
public final class Director {
    /**
     * Một việc ở giây {@code t}. {@code act}: sub (phụ đề), say (NPC {@code who} nói trên đầu), set, clear, sound, cue, time, tp, quest, puff.
     * {@code at} là điểm trong anchors.json.
     */
    public record Beat(float t, String act, String who, String text, String at, int value) {}

    private static final Map<String, List<Beat>> ALL = NpcData.read("/data/vaeloria/story/plays.json", new TypeToken<LinkedHashMap<String, List<Beat>>>() {});
    /** Trước lễ, trời dừng ở chạng vạng để người chơi thong thả dạo làng. */
    private static final int DUSK = 12650;
    /** Đấu trường của boss: cờ đang đánh, cờ đã hạ, điểm giữa sân và bán kính. */
    private record Arena(String fight, String down, String at, double radius) {}

    private static final List<Arena> ARENAS = List.of(new Arena("vaelen_fight", "vaelen_down", "vaelen", 24), new Arena("ve_fight", "ve_down", "enc_thach_ve", 34));
    private static final int[] EMPTY = new int[ARENAS.size()];

    private Director() {}

    public static void play(ServerLevel level, String id) {
        if (!ALL.containsKey(id)) {
            throw new IllegalArgumentException("Chưa có đoạn diễn " + id);
        }
        WorldStory story = WorldStory.get(level);
        story.plays.putIfAbsent(id, 0);
        story.setDirty();
    }

    public static java.util.Set<String> names() {
        return ALL.keySet();
    }

    @SubscribeEvent
    public static void onTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD || level.players().isEmpty()) {
            return;
        }
        WorldStory story = WorldStory.get(level);
        for (String id : List.copyOf(story.plays.keySet())) {
            int tick = story.plays.get(id);
            List<Beat> beats = ALL.getOrDefault(id, List.of());
            int last = 0;
            for (Beat beat : beats) {
                int at = Math.round(beat.t * 20);
                last = Math.max(last, at);
                if (at == tick) {
                    run(level, story, beat);
                }
            }
            if (tick >= last) {
                story.plays.remove(id);
            } else {
                story.plays.put(id, tick + 1);
            }
            story.setDirty();
        }
        if (!story.has("le_xong") && !story.has("le_dang") && !story.has("den_roi") && !story.has("mist") && level.getDayTime() % 24000 > DUSK) {
            level.setDayTime(level.getDayTime() - level.getDayTime() % 24000 + DUSK);
        }
        if (level.getGameTime() % 20 == 0) {
            arena(level, story);
        }
        if (story.unsent) {
            story.unsent = false;
            NpcManager.refresh(level);
            for (ServerPlayer player : level.players()) {
                PlayerRpg.changed(player);
                Quests.check(player);
            }
        }
    }

    private static void run(ServerLevel level, WorldStory story, Beat beat) {
        Vec3 at = beat.at == null ? null : NpcData.position(beat.at);
        switch (beat.act) {
            case "sub" -> cue(level, "sub", beat.who == null ? "" : beat.who, beat.text, beat.value > 0 ? beat.value : 50 + beat.text.length());
            case "cue" -> cue(level, beat.text, "", "", beat.value);
            case "title" -> cue(level, "title", beat.who == null ? "" : beat.who, beat.text, beat.value > 0 ? beat.value : 90);
            case "say" -> {
                NpcEntity npc = NpcManager.find(level, beat.who);
                if (npc != null) {
                    npc.say(beat.text, 50 + beat.text.length());
                }
            }
            case "set" -> List.of(beat.text.split(" ")).forEach(flag -> story.set(flag, true));
            case "clear" -> List.of(beat.text.split(" ")).forEach(flag -> story.set(flag, false));
            case "time" -> {
                long day = level.getDayTime();
                level.setDayTime(day - day % 24000 + (beat.value <= day % 24000 ? 24000 : 0) + beat.value);
            }
            case "weather" -> level.setWeatherParameters(beat.value == 0 ? 24000 : 0, beat.value, beat.value > 0, false);
            case "tp" -> level.players().forEach(player -> {
                if (at.distanceToSqr(player.position()) < 260 * 260) {
                    double[] a = NpcData.anchor(beat.at);
                    player.teleportTo(level, at.x, at.y, at.z, (float) a[3], 0);
                }
            });
            case "heal" -> level.players().forEach(player -> player.setHealth(player.getMaxHealth()));
            case "sound" -> {
                var sound = net.minecraft.sounds.SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse(beat.text));
                for (ServerPlayer player : level.players()) {
                    Vec3 from = at == null ? player.position() : at;
                    // Tiếng ở xa vẫn nghe được: đặt nguồn về phía đó nhưng ở gần tai.
                    Vec3 to = from.subtract(player.position());
                    Vec3 near = to.length() > 24 ? player.position().add(to.normalize().scale(24)) : from;
                    player.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound), SoundSource.RECORDS,
                            near.x, near.y, near.z, beat.value > 0 ? beat.value / 100f : 2, 1, level.random.nextLong()));
                }
            }
            case "puff" -> {
                level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, at.x, at.y + 0.8, at.z, beat.value > 0 ? beat.value : 30, 0.6, 0.7, 0.6, 0.02);
                level.sendParticles(ParticleTypes.CLOUD, at.x, at.y + 0.8, at.z, 30, 0.6, 0.7, 0.6, 0.05);
            }
            case "accept" -> level.players().forEach(player -> Quests.accept(player, beat.text));
            case "give" -> level.players().forEach(player -> Quests.give(player, "vaeloria:" + beat.text));
            case "horse" -> level.players().forEach(io.github.ducklearnit.vaeloria.rules.Mounts::unlock);
            default -> throw new IllegalArgumentException("Chưa có việc dàn cảnh " + beat.act);
        }
    }

    public static void cue(ServerLevel level, String kind, String who, String text, int value) {
        level.players().forEach(player -> VaeloriaNetwork.send(player, new VaeloriaNetwork.Cue(kind, who, text, value)));
    }

    /** Ba van phải mở theo chiều nước chảy; sai thì đường ống giật ngược, mở lại từ đầu. */
    static void valve(ServerPlayer player, int number) {
        ServerLevel level = player.serverLevel();
        WorldStory story = WorldStory.get(level);
        if (story.has("van_xong") || story.has("van_" + number)) {
            return;
        }
        level.playSound(null, player.blockPosition(), SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 1, 0.6f);
        if (number == 1 || story.has("van_" + (number - 1))) {
            story.set("van_" + number, true);
            if (number == 3) {
                play(level, "van_xong");
            } else {
                cue(level, "sub", "", number == 1 ? "Đường ống rung lên. Nước chảy tới một khoanh đồng, rồi dừng ở hai khoanh." : "Nước đen rút thêm một gang. Còn một van nữa.", 90);
            }
        } else {
            for (int i = 1; i <= 3; i++) {
                story.set("van_" + i, false);
            }
            level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.BLOCKS, 1, 0.7f);
            level.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 1, player.getZ(), 40, 0.8, 0.8, 0.8, 0.1);
            player.hurt(level.damageSources().generic(), player.getMaxHealth() * 0.08f);
            cue(level, "sub", "", "Hơi lạnh phụt ngược. Các van bật về chỗ cũ, phải mở theo chiều nước chảy.", 100);
        }
    }

    /** Cửa đấu trường chỉ khóa khi còn người chơi sống bên trong. */
    private static void arena(ServerLevel level, WorldStory story) {
        for (int i = 0; i < EMPTY.length; i++) {
            Arena arena = ARENAS.get(i);
            Vec3 at = NpcData.position(arena.at);
            if (!story.has(arena.fight) || story.has(arena.down)) {
                EMPTY[i] = 0;
                continue;
            }
            boolean anyone = level.players().stream().anyMatch(p -> p.isAlive() && !p.isSpectator() && Math.abs(p.getY() - at.y) < 14 && p.position().distanceToSqr(at) < arena.radius * arena.radius);
            EMPTY[i] = anyone ? 0 : EMPTY[i] + 1;
            if (EMPTY[i] > 4) {
                EMPTY[i] = 0;
                story.set(arena.fight, false);
            }
        }
    }

    /** Cửa Đập Cổ: ba bầu nước a, b, c đang ở mức 3, 0, 3. Mỗi tay quay rót một nấc sang bầu kế bên, cả ba bằng nhau thì cửa giữa nhả ra. */
    static void dam(ServerPlayer player, int wheel) {
        ServerLevel level = player.serverLevel();
        WorldStory story = WorldStory.get(level);
        if (story.has("dap_xong") || wheel < 1 || wheel > 3) {
            return;
        }
        int[] water = {3, 0, 3};
        if (story.has("dap_on")) {
            for (int i = 0; i < 3; i++) {
                water[i] = 0;
                for (int n = 1; n <= 4; n++) {
                    water[i] += story.has("dap_" + "abc".charAt(i) + n) ? 1 : 0;
                }
            }
        }
        int from = wheel - 1, to = wheel % 3;
        level.playSound(null, player.blockPosition(), SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 1, 0.6f);
        if (water[from] == 0 || water[to] == 4) {
            level.playSound(null, player.blockPosition(), SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 1, 0.5f);
            cue(level, "sub", "", water[from] == 0 ? "Tay quay trượt không. Bầu này đã cạn." : "Tay quay cứng ngắc. Bầu bên kia đầy tới miệng rồi.", 70);
            return;
        }
        water[from]--;
        water[to]++;
        story.set("dap_on", true);
        for (int i = 0; i < 3; i++) {
            for (int n = 1; n <= 4; n++) {
                story.set("dap_" + "abc".charAt(i) + n, water[i] >= n);
            }
        }
        level.playSound(null, player.blockPosition(), SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1, 0.7f);
        if (water[0] == 2 && water[1] == 2 && water[2] == 2) {
            play(level, "dap_xong");
        }
    }

    /** Hàng tượng: xoay một cặp thì hai cặp kề bên cũng xoay theo. {@code arg}: nhóm-số thứ tự-tổng số. */
    static void flip(ServerPlayer player, String arg) {
        String[] parts = arg.split("-");
        ServerLevel level = player.serverLevel();
        WorldStory story = WorldStory.get(level);
        int index = Integer.parseInt(parts[1]), count = Integer.parseInt(parts[2]);
        if (story.has(parts[0] + "_xong")) {
            return;
        }
        for (int i = Math.max(1, index - 1); i <= Math.min(count, index + 1); i++) {
            story.set(parts[0] + "_" + i, !story.has(parts[0] + "_" + i));
        }
        level.playSound(null, player.blockPosition(), SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 1, 0.5f);
        cue(level, "shake", "", "", 8);
        for (int i = 1; i <= count; i++) {
            if (!story.has(parts[0] + "_" + i)) {
                return;
            }
        }
        story.set(parts[0] + "_xong", true);
        if (ALL.containsKey(parts[0] + "_xong")) {
            play(level, parts[0] + "_xong");
        }
    }

    /** Boss vừa đổi giai đoạn. */
    public static void phase(ServerLevel level, MobKind kind, int phase) {
        String id = kind.id() + "_" + phase;
        if (ALL.containsKey(id)) {
            play(level, id);
        }
    }
}
