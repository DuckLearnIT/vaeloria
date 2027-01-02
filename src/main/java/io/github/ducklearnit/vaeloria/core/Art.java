package io.github.ducklearnit.vaeloria.core;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Một chiêu. Của Kiếm Sĩ là một chuỗi nhát chém thật, số liệu sinh ra từ tools/sword/arts.py.
 * Của Tiên Phong cũng là tình huống, số liệu sinh ra từ tools/guard/holds.py.
 * Của Cung Thủ là một tình huống, {@code keys} tả bằng lời, số liệu sinh ra từ tools/bow/hunts.py.
 *
 * @param keys  chuỗi nhát, rỗng là tuyệt kỹ; né trái, phải, tới, lùi ghi là {@code < > ^ v}
 * @param hint  câu trong kiếm phổ, gợi thứ tự chứ không nói thẳng
 * @param learn chiêu của địch mà đỡ đúng ba lần thì ngộ ra chiêu này, dạng "deserter:chem"
 */
public record Art(String id, String name, String style, String keys, String about, String hint, float stamina, List<String> learn, Map<String, Float> args) {
    public static final Map<String, Art> ALL = new LinkedHashMap<>();
    /** Số lần dùng trúng để lên bậc: Mới học, Quen tay, Thuần, Tinh, Nhập thần. */
    private static final Set<String> SWORDS = new java.util.HashSet<>();
    private static final int[] STEPS = {12, 40, 100, 220};
    public static final String[] RANKS = {"Mới học", "Quen tay", "Thuần", "Tinh", "Nhập thần"};

    static {
        read("arts");
        ALL.values().forEach(a -> SWORDS.add(a.style));
        read("hunts");
        read("holds");
    }

    private static void read(String file) {
        try (Reader in = new InputStreamReader(Art.class.getResourceAsStream("/data/vaeloria/combat/" + file + ".json"), StandardCharsets.UTF_8)) {
            Map<String, Art> read = new Gson().fromJson(in, new TypeToken<LinkedHashMap<String, Art>>() {}.getType());
            read.forEach((id, a) -> ALL.put(id, new Art(id, a.name, a.style, a.keys, a.about, a.hint, a.stamina, a.learn, a.args)));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public float arg(String key, float fallback) {
        return args.getOrDefault(key, fallback);
    }

    public int ticks(String key, int fallback) {
        return Math.round(arg(key, fallback));
    }

    public boolean ultimate() {
        return keys.isEmpty();
    }

    public static boolean sword(String style) {
        return SWORDS.contains(style);
    }

    public static List<Art> of(String style) {
        return ALL.values().stream().filter(a -> a.style.equals(style) && !a.ultimate()).toList();
    }

    public static Art ultimate(String style) {
        return ALL.values().stream().filter(a -> a.style.equals(style) && a.ultimate()).findFirst().orElse(null);
    }

    /** Chiêu đã biết mà chuỗi vừa chém kết thúc đúng bằng nó, null nếu chưa thành chiêu nào. */
    public static Art match(String style, String typed, Set<String> known) {
        for (Art art : ALL.values()) {
            if (art.style.equals(style) && !art.ultimate() && typed.endsWith(art.keys) && known.contains(art.id)) {
                return art;
            }
        }
        return null;
    }

    public static int rank(int uses) {
        int rank = 0;
        while (rank < STEPS.length && uses >= STEPS[rank]) {
            rank++;
        }
        return rank;
    }

    /** Còn bao nhiêu phần đường tới bậc kế, 1 là đã nhập thần. */
    public static float toward(int uses) {
        int rank = rank(uses);
        if (rank == STEPS.length) {
            return 1;
        }
        int from = rank == 0 ? 0 : STEPS[rank - 1];
        return (uses - from) / (float) (STEPS[rank] - from);
    }
}
