package io.github.ducklearnit.vaeloria.story;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import io.github.ducklearnit.vaeloria.npc.NpcData;
import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Cutscene, phía máy chủ. Một cảnh là máy quay và diễn viên gắn lên một đoạn diễn của {@link Director}, trùng tên.
 * Máy chủ giữ đồng hồ và mọi việc đổi thế giới; máy khách chỉ quay. Bỏ qua, thoát giữa chừng hay rớt mạng thì {@link Director}
 * làm nốt những việc còn lại, nên thế giới luôn kết thúc giống như khi xem hết.
 */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID)
public final class Films {
    /** Một mốc máy quay: {@code path} là đường đi, {@code look} là đường điểm nhìn, cả hai được làm cong mượt. {@code fov}, {@code roll} đi từ số đầu tới số sau. */
    public record Shot(float t, double[][] path, double[][] look, String ease, float[] fov, float[] roll, float hand) {}

    /** Một mốc của diễn viên: lúc {@code t} có mặt ở {@code at}. {@code look} là điểm nhìn, {@code who} là nhìn diễn viên khác. {@code cut}: nhảy tới chứ không đi tới. */
    public record Key(float t, double[] at, Float yaw, String pose, String hand, String off, double[] look, String who, boolean cut, boolean hide) {}

    /** {@code look}: hero (người chơi), npc:tên skin, mob:mã quái, item:mã vật phẩm, block:mã khối, mang: cả một mảng khối theo {@code blocks}, mỗi dòng "x y z khối" tính từ chỗ đứng. */
    public record Cast(String look, boolean slim, float scale, boolean glow, List<Key> keys, List<String> blocks) {}

    /** Hiệu ứng riêng của mod, xem {@link io.github.ducklearnit.vaeloria.magic.Fx.Kind}. */
    public record Spark(float t, String kind, String element, double[] at, double[] to, float size, int time) {}

    /** Làn sương tự vẽ: {@code from} tới {@code to} là lúc có mặt. */
    public record Mist(float from, float to, double[] at, double[] size, double[] drift, int color, float alpha, int count) {}

    /** Tiếng chỉ có trong cảnh. {@code id} là {@code "nhac_tat"} thì tắt nhạc. */
    public record Noise(float t, String id, float volume, float pitch) {}

    /**
     * {@code radius}: ai ở trong tầm này thì cùng xem. {@code length}: số giây của cảnh, đoạn diễn có thể dài hơn. {@code hide}: dân không lên hình.
     * {@code fades}: lúc bắt đầu tối, số giây tối dần, giữ đen, sáng dần.
     */
    public record Film(String at, float radius, float length, List<Shot> shots, Map<String, Cast> cast, List<String> hide, boolean mobs, String music,
                       List<float[]> fades, List<Spark> sparks, List<Mist> mists, List<Noise> noises) {
        public int ticks() {
            return Math.round(length * 20);
        }
    }

    /** {@code poses}: góc các khớp tính bằng độ, xem FilmPose. */
    public record Reel(Map<String, Map<String, Object>> poses, Map<String, Film> films) {}

    private static final class Show {
        final Set<UUID> watchers = new HashSet<>();
        final Set<UUID> bored = new HashSet<>();
    }

    private static Reel reel = load();
    private static final Map<String, Show> SHOWS = new HashMap<>();
    /** Người đang xem và người vừa xem xong, còn được che chở tới lúc này (game time). */
    private static final Map<UUID, Long> SAFE = new HashMap<>();

    private Films() {}

    private static Reel load() {
        String dev = System.getProperty("vaeloria.films"); // dựng cảnh không cần build lại jar
        if (dev != null) {
            try (Reader reader = Files.newBufferedReader(Path.of(dev), StandardCharsets.UTF_8)) {
                return new Gson().fromJson(reader, Reel.class);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
        return NpcData.read("/data/vaeloria/story/films.json", new TypeToken<Reel>() {});
    }

    public static Film get(String id) {
        return reel.films.get(id);
    }

    public static Map<String, Map<String, Object>> poses() {
        return reel.poses;
    }

    public static Set<String> names() {
        return new java.util.LinkedHashSet<>(reel.films.keySet());
    }

    public static void reload() {
        if (System.getProperty("vaeloria.films") != null) {
            reel = load();
        }
    }

    // ---- vòng đời

    static void open(ServerLevel level, String id) {
        reload();
        Film film = get(id);
        if (film == null || SHOWS.containsKey(id)) {
            return;
        }
        Show show = new Show();
        Vec3 at = NpcData.position(film.at);
        for (ServerPlayer player : level.players()) {
            if (player.isAlive() && !player.isSpectator() && player.position().distanceToSqr(at) < film.radius * film.radius && !watching(player)) {
                show.watchers.add(player.getUUID());
                SAFE.put(player.getUUID(), Long.MAX_VALUE);
                for (Mob mob : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(40), m -> m.getTarget() == player)) {
                    mob.setTarget(null);
                }
                player.clearFire();
                VaeloriaNetwork.send(player, new VaeloriaNetwork.Cue("film", "", id, 0));
            }
        }
        if (!show.watchers.isEmpty()) {
            SHOWS.put(id, show);
        }
    }

    /** Còn ai đang xem cảnh này không. */
    static boolean watched(String id) {
        return SHOWS.containsKey(id);
    }

    /** Đang có cảnh nào quay thì người dân vào chỗ ngay, không thong thả đi bộ tới. */
    public static boolean rolling() {
        return !SHOWS.isEmpty();
    }

    public static boolean watching(ServerPlayer player) {
        return SHOWS.values().stream().anyMatch(show -> show.watchers.contains(player.getUUID()));
    }

    static List<ServerPlayer> audience(ServerLevel level, String id) {
        Show show = SHOWS.get(id);
        return show == null ? level.players() : level.players().stream().filter(p -> show.watchers.contains(p.getUUID())).toList();
    }

    static void beat(ServerLevel level, String id, int tick) {
        if (tick % 10 == 0) {
            audience(level, id).forEach(player -> VaeloriaNetwork.send(player, new VaeloriaNetwork.Cue("film_at", "", id, tick)));
        }
    }

    static void close(ServerLevel level, String id) {
        Show show = SHOWS.remove(id);
        if (show == null) {
            return;
        }
        for (ServerPlayer player : level.players()) {
            if (show.watchers.contains(player.getUUID())) {
                VaeloriaNetwork.send(player, new VaeloriaNetwork.Cue("film_end", "", id, 0));
            }
        }
        show.watchers.forEach(uuid -> SAFE.put(uuid, level.getGameTime() + 50));
    }

    /** Một người giữ phím bỏ qua. Xem chung thì chờ tất cả cùng bỏ qua, để không ai bị bỏ lại ở nửa chừng. */
    public static void skip(ServerPlayer player) {
        for (String id : List.copyOf(SHOWS.keySet())) {
            Show show = SHOWS.get(id);
            if (show.watchers.contains(player.getUUID())) {
                show.bored.add(player.getUUID());
                if (show.bored.containsAll(show.watchers)) {
                    Director.finish(player.serverLevel(), id);
                } else {
                    audience(player.serverLevel(), id).forEach(p -> VaeloriaNetwork.send(p, new VaeloriaNetwork.Cue("film_vote", "", id, show.bored.size() * 100 + show.watchers.size())));
                }
            }
        }
    }

    @SubscribeEvent
    public static void onLeave(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            for (String id : List.copyOf(SHOWS.keySet())) {
                Show show = SHOWS.get(id);
                if (show.watchers.contains(player.getUUID())) {
                    if (show.watchers.size() == 1 || show.bored.size() == show.watchers.size() - 1 && !show.bored.contains(player.getUUID())) {
                        Director.finish(player.serverLevel(), id); // làm nốt khi người này còn ở đây, để chỗ đứng và đồ nhận được lưu đúng
                    } else {
                        show.watchers.remove(player.getUUID());
                        show.bored.remove(player.getUUID());
                    }
                }
            }
            SAFE.remove(player.getUUID());
        }
    }

    @SubscribeEvent
    public static void onStop(ServerStoppedEvent event) {
        SHOWS.clear();
        SAFE.clear();
    }

    // ---- không ai bị đánh lúc đang xem

    private static boolean safe(net.minecraft.world.entity.Entity entity) {
        Long until = entity instanceof ServerPlayer ? SAFE.get(entity.getUUID()) : null;
        if (until != null && until < entity.level().getGameTime()) {
            SAFE.remove(entity.getUUID());
            return false;
        }
        return until != null;
    }

    @SubscribeEvent
    public static void onAttack(LivingAttackEvent event) {
        if (safe(event.getEntity()) && !event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onTarget(LivingChangeTargetEvent event) {
        if (event.getNewTarget() != null && safe(event.getNewTarget())) {
            event.setCanceled(true);
        }
    }
}
