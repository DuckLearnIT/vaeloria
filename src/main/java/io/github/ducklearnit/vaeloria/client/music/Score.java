package io.github.ducklearnit.vaeloria.client.music;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import io.github.ducklearnit.vaeloria.Vaeloria;
import java.io.IOException;
import java.io.Reader;
import java.util.List;
import java.util.Map;
import net.minecraft.server.packs.resources.ResourceManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Bảng nhạc: nơi nào, lúc nào phát bài nào. Đọc từ {@code assets/vaeloria/music.json}.
 * Gói nhạc của modpack đè file này để thay cả bộ bài, không cần sửa mã.
 */
final class Score {
    private static final Logger LOG = LoggerFactory.getLogger("vaeloria/nhac");

    /** @param sound tên sự kiện trong sounds.json, gain: to nhỏ riêng của bài, từ 0 tới 1. */
    record Track(String sound, String title, String by, Float gain) {
        float volume() {
            return gain == null ? 1 : gain;
        }
    }

    /** @param rest khoảng lặng giữa hai bài, tính bằng giây: ít nhất, nhiều nhất. Không có bài nào nghĩa là im lặng. */
    record Scene(List<String> day, List<String> night, int[] rest, Float gain) {
        List<String> tracks(boolean dark) {
            return dark && night != null ? night : day == null ? List.of() : day;
        }

        float volume() {
            return gain == null ? 1 : gain;
        }
    }

    /** Một chỗ nhỏ có nhạc riêng: quanh các điểm có tên, hoặc theo một địa danh của mod. {@code when} là cờ cốt truyện. */
    record Zone(String scene, List<String> at, double radius, double height, String landmark, String when) {}

    private record Data(Map<String, Track> tracks, Map<String, Scene> scenes, List<Zone> zones, Map<String, String> towns,
                        Map<String, String> regions, Map<String, String> kingdoms, Map<String, String> foes) {}

    private static final Scene SILENCE = new Scene(List.of(), null, new int[] {5, 5}, 0f);
    private static Data data = new Data(Map.of(), Map.of(), List.of(), Map.of(), Map.of(), Map.of(), Map.of());

    private Score() {}

    static void load(ResourceManager manager) {
        try (Reader in = manager.openAsReader(Vaeloria.id("music.json"))) {
            Data read = new Gson().fromJson(in, Data.class);
            read.scenes.forEach((id, scene) -> {
                scene.tracks(false).forEach(track -> check(read, id, track));
                scene.tracks(true).forEach(track -> check(read, id, track));
            });
            data = read;
            LOG.info("Bảng nhạc: {} bài, {} cảnh", read.tracks.size(), read.scenes.size());
        } catch (IOException | JsonParseException | NullPointerException e) {
            LOG.error("Không đọc được music.json, giữ bảng nhạc cũ", e);
        }
    }

    private static void check(Data read, String scene, String track) {
        if (!read.tracks.containsKey(track)) {
            throw new JsonParseException("Cảnh " + scene + " gọi bài không có: " + track);
        }
    }

    static Track track(String id) {
        return data.tracks.get(id);
    }

    static Scene scene(String id) {
        return data.scenes.getOrDefault(id, SILENCE);
    }

    static boolean has(String id) {
        return data.scenes.containsKey(id);
    }

    static List<Zone> zones() {
        return data.zones;
    }

    /** Cảnh nhạc của khu dân cư, hoặc null nếu chưa có thì dùng nhạc của vùng. */
    static String town(String id, String kind) {
        return data.towns.getOrDefault(id, data.towns.get("*" + kind));
    }

    static String region(String id, String kingdom) {
        return data.regions.getOrDefault(id, data.kingdoms.getOrDefault(kingdom, "wild"));
    }

    /** Nhạc đánh nhau theo tên quái, rồi theo hạng. */
    static String foe(String kind, String rank) {
        return data.foes.getOrDefault(kind, data.foes.getOrDefault("*" + rank, "fight"));
    }
}
