package io.github.ducklearnit.vaeloria.npc;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.phys.Vec3;

/** Danh sách NPC và các điểm có tên trong thế giới, đọc từ data của mod. */
public final class NpcData {
    /**
     * Một chỗ trong ngày của NPC. Xét từ trên xuống, chỗ đầu tiên hợp điều kiện {@code when} và giờ {@code from}..{@code to} được chọn;
     * không có chỗ nào hợp thì người này không có mặt. {@code at} là tên điểm trong anchors.json.
     */
    public record Station(String when, int from, int to, String at, String pose, String hand) {
        boolean fits(long time) {
            return from == to || (from < to ? time >= from && time < to : time >= from || time < to);
        }
    }

    public record Npc(String name, String title, String skin, boolean slim, float scale, String voice, List<Station> stations) {
        public Station now(net.minecraft.world.level.Level level, java.util.function.Predicate<String> flags) {
            long time = level.getDayTime() % 24000;
            var has = io.github.ducklearnit.vaeloria.story.Flags.world(level, flags);
            for (Station station : stations) {
                if (station.fits(time) && io.github.ducklearnit.vaeloria.story.Flags.holds(station.when, has)) {
                    return station;
                }
            }
            return null;
        }
    }

    private static final Gson GSON = new Gson();
    public static final Map<String, Npc> NPCS = read("/data/vaeloria/story/npcs.json", new TypeToken<LinkedHashMap<String, Npc>>() {});
    private static final Map<String, Npc> EVENT_NPCS = loadEventNpcs();
    private static Map<String, double[]> anchors = loadAnchors();

    private NpcData() {}

    /** Tìm NPC làng hoặc người tạm của sự kiện ven đường (mã bắt đầu bằng {@code ev:}). */
    public static Npc lookup(String id) {
        if (id == null) {
            return null;
        }
        Npc fixed = NPCS.get(id);
        return fixed != null ? fixed : EVENT_NPCS.get(id);
    }

    private static Map<String, Npc> loadEventNpcs() {
        Map<String, Npc> out = new LinkedHashMap<>();
        try (InputStream in = NpcData.class.getResourceAsStream("/data/vaeloria/story/road_events.json")) {
            if (in == null) {
                return out;
            }
            var book = GSON.fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), io.github.ducklearnit.vaeloria.story.RoadEventRules.Book.class);
            if (book != null && book.events() != null) {
                for (var def : book.events()) {
                    if (def.actor() != null) {
                        var a = def.actor();
                        out.put("ev:" + def.id(), new Npc(a.name(), a.title(), a.skin(), a.slim(), a.scale(), "event", List.of()));
                    }
                }
            }
        } catch (IOException ignored) {
            return out;
        }
        return out;
    }

    /** Điểm có tên: x, y, z và hướng nhìn, hoặc null nếu chưa có. */
    public static double[] anchor(String name) {
        return anchors.get(name);
    }

    public static Vec3 position(String name) {
        double[] a = anchors.get(name);
        return a == null ? null : new Vec3(a[0], a[1], a[2]);
    }

    public static Map<String, double[]> anchors() {
        return anchors;
    }

    public static void reload() {
        anchors = loadAnchors();
    }

    private static Map<String, double[]> loadAnchors() {
        TypeToken<LinkedHashMap<String, double[]>> type = new TypeToken<>() {};
        String dev = System.getProperty("vaeloria.baked");
        if (dev != null) {
            try (Reader reader = Files.newBufferedReader(Path.of(dev, "anchors.json"))) {
                return more(GSON.fromJson(reader, type.getType()));
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
        return more(read("/data/vaeloria/world/baked/anchors.json", type));
    }

    /** Điểm của cốt truyện đặt ngoài trời, không thuộc công trình nào nên không nằm trong phần dựng sẵn. */
    private static Map<String, double[]> more(Map<String, double[]> baked) {
        read("/data/vaeloria/story/anchors.json", new TypeToken<LinkedHashMap<String, double[]>>() {}).forEach(baked::putIfAbsent);
        return baked;
    }

    public static <T> T read(String path, TypeToken<T> type) {
        try (InputStream in = NpcData.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new IOException("Thiếu " + path);
            }
            return GSON.fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), type.getType());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
