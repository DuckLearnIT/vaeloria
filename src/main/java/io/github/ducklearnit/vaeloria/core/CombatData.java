package io.github.ducklearnit.vaeloria.core;

import com.google.gson.Gson;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Nghề, nhánh vũ khí, chiêu và đạn, tất cả đọc từ combat.json nên thêm nhánh mới không phải sửa mã.
 * Lúc thử có thể nạp thêm một file nữa bằng -Dvaeloria.combat=đường_dẫn; file đó không nằm trong jar.
 */
public final class CombatData {
    /** Nghề. {@code traits} là nội tại, chỉ người theo nghề chính mới có: xem {@link #trait}. */
    public record Job(String name, String color, String about, Map<String, Float> traits, List<String> styles) {
        public int rgb() {
            return 0xFF000000 | Integer.parseInt(color, 16);
        }

        public float trait(String key, float fallback) {
            return traits == null ? fallback : traits.getOrDefault(key, fallback);
        }
    }

    /**
     * Một nhánh vũ khí.
     *
     * @param kind   melee: đòn gần của game; shot: chuột trái bắn {@code shot}; bow: kéo dây, chuột trái là chiêu {@code bash}; hunt: vũ khí của Cung Thủ, xem combat/Hunt
     * @param power  hệ số đòn thường
     * @param splash phần đòn lan sang kẻ đứng sát mục tiêu, 0 là không lan
     * @param combo  hệ số từng nhát trong chuỗi
     * @param every  số tick giữa hai phát của vũ khí bắn
     * @param right  chuột phải: parry, element (đổi hệ), draw (vẽ phép), sheathe, left_hand, none (để món đồ tự lo) hoặc mã một chiêu
     * @param heavy  chiêu khi giữ chuột trái
     * @param skills chiêu riêng, học theo độ thuần thục; nghề phụ chỉ tới chiêu thứ hai
     * @param use    dòng chỉ dẫn hiện ở mô tả món đồ
     */
    public record Style(String name, String job, String kind, float reach, float power, float poise, float splash, List<Float> combo,
                        float stamina, int every, String shot, String bash, String right, String heavy, List<String> skills, String ultimate, List<String> use) {
        public boolean melee() {
            return kind.equals("melee");
        }
    }

    /**
     * Một chiêu. {@code run} là tên một hay nhiều cách ra đòn ở Skills, {@code args} là các con số của nó.
     *
     * @param cooldown tính bằng tick
     * @param van      Vân tốn, có giá trị thì là tuyệt kỹ
     * @param element  fire, ice, wind, hoặc self là theo hệ đang chọn
     */
    public record Skill(String name, String about, String run, int cooldown, float stamina, int van, String element, String shot,
                        String sound, float pitch, Map<String, Float> args) {
        public float arg(String key, float fallback) {
            return args == null ? fallback : args.getOrDefault(key, fallback);
        }
    }

    /**
     * Đạn hoặc phép bay.
     *
     * @param look   tên ảnh trong textures/entity/spell, hoặc arrow
     * @param trail  hạt để lại phía sau
     * @param burst  bán kính nổ, 0 là không nổ
     * @param mend   phần máu hồi cho người bắn khi trúng
     * @param weak   true thì trúng đầu được tính là trúng điểm yếu
     */
    public record Shot(String look, String trail, String element, float size, float speed, int life, float power, float poise, float push,
                       float gravity, boolean pierce, boolean weak, float burst, float mend, String sound) {}

    private record Table(Map<String, Job> jobs, Map<String, Style> styles, Map<String, Skill> skills, Map<String, Shot> shots) {}

    public static final Map<String, Job> JOBS = new LinkedHashMap<>();
    public static final Map<String, Style> STYLES = new LinkedHashMap<>();
    public static final Map<String, Skill> SKILLS = new LinkedHashMap<>();
    public static final Map<String, Shot> SHOTS = new LinkedHashMap<>();
    /** Tuyệt kỹ chung, cho người chưa theo nghề của món đang cầm. */
    public static final String COMMON_ULTIMATE = "bung_van";
    /** Có file thử nạp thêm hay không; chỉ khi đó mới đăng ký món đồ thử. */
    public static final boolean TESTING = System.getProperty("vaeloria.combat") != null;

    static {
        try (Reader in = new InputStreamReader(CombatData.class.getResourceAsStream("/data/vaeloria/combat/combat.json"), StandardCharsets.UTF_8)) {
            add(in);
            if (TESTING) {
                try (Reader extra = Files.newBufferedReader(Path.of(System.getProperty("vaeloria.combat")))) {
                    add(extra);
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private CombatData() {}

    static void add(Reader in) {
        Table table = new Gson().fromJson(in, Table.class);
        JOBS.putAll(table.jobs);
        STYLES.putAll(table.styles);
        SKILLS.putAll(table.skills);
        SHOTS.putAll(table.shots);
    }

    /** Mọi chỗ dữ liệu trỏ tới thứ không có. Rỗng là ổn. */
    public static List<String> problems(Set<String> runs) {
        List<String> bad = new ArrayList<>();
        JOBS.forEach((id, job) -> need(bad, id, job.styles, STYLES));
        STYLES.forEach((id, s) -> {
            need(bad, id, s.job, JOBS);
            need(bad, id, s.heavy, SKILLS);
            need(bad, id, s.bash, SKILLS);
            need(bad, id, s.ultimate, SKILLS);
            need(bad, id, s.skills, SKILLS);
            need(bad, id, s.shot, SHOTS);
            if (s.right != null && !Set.of("parry", "element", "draw", "none", "sheathe", "left_hand").contains(s.right)) {
                need(bad, id, s.right, SKILLS);
            }
            if (!Set.of("melee", "shot", "bow", "hunt", "hold").contains(s.kind) || !s.melee() && !s.kind.equals("hunt") && !s.kind.equals("hold") && s.shot == null || s.power <= 0) {
                bad.add(id + ": kind, shot hoặc power chưa đúng");
            }
        });
        SKILLS.forEach((id, s) -> {
            need(bad, id, s.shot, SHOTS);
            for (String run : s.run.split(" ")) {
                if (!runs.contains(run)) {
                    bad.add(id + ": không có cách ra đòn " + run);
                }
            }
        });
        need(bad, "chung", COMMON_ULTIMATE, SKILLS);
        return bad;
    }

    private static void need(List<String> bad, String from, List<String> ids, Map<String, ?> in) {
        if (ids != null) {
            ids.forEach(id -> need(bad, from, id, in));
        }
    }

    private static void need(List<String> bad, String from, String id, Map<String, ?> in) {
        if (id != null && !in.containsKey(id)) {
            bad.add(from + ": không có " + id);
        }
    }
}
