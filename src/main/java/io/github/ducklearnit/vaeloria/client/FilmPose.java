package io.github.ducklearnit.vaeloria.client;

import io.github.ducklearnit.vaeloria.story.Films;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Mth;

/**
 * Dáng của diễn viên, đọc từ films.json. Góc tính bằng độ: {@code lean} cúi về trước, {@code twist} vặn sang phải, {@code tilt} nghiêng;
 * {@code ra}, {@code la} là vai phải và trái (âm là đưa ra trước), {@code re}, {@code le} là khuỷu; {@code rl}, {@code ll} đùi, {@code rk}, {@code lk} gối;
 * {@code down}, {@code fwd} dời cả người tính bằng điểm ảnh, {@code pitch}, {@code roll} ngả cả người.
 */
final class FilmPose {
    static final String[] NAMES = {"lean", "twist", "tilt", "hx", "hy", "hz", "rax", "ray", "raz", "re", "lax", "lay", "laz", "le",
            "rlx", "rly", "rlz", "rk", "llx", "lly", "llz", "lk", "down", "fwd", "pitch", "roll", "side"};
    static final int LEAN = 0, TWIST = 1, TILT = 2, HX = 3, HY = 4, HZ = 5, RA = 6, RE = 9, LA = 10, LE = 13, RL = 14, RK = 17, LL = 18, LK = 21, DOWN = 22, FWD = 23, PITCH = 24, ROLL = 25, SIDE = 26, SIZE = 27;
    private static Map<String, Map<String, Object>> source;
    private static final Map<String, FilmPose> ALL = new HashMap<>();

    /** Khung hình của dáng và lúc kết thúc từng khung; dáng tĩnh chỉ có một khung. */
    private final float[][] frames;
    private final float[] ends;
    private final boolean loop;
    /** Dáng này tự lo tay, chân; nếu không thì tay chân theo nhịp bước. */
    final boolean arms;
    final boolean legs;

    private FilmPose(float[][] frames, float[] ends, boolean loop, boolean arms, boolean legs) {
        this.frames = frames;
        this.ends = ends;
        this.loop = loop;
        this.arms = arms;
        this.legs = legs;
    }

    static FilmPose get(String name) {
        if (source != Films.poses()) {
            source = Films.poses();
            ALL.clear();
        }
        return ALL.computeIfAbsent(name == null ? "" : name, FilmPose::read);
    }

    @SuppressWarnings("unchecked")
    private static FilmPose read(String name) {
        Map<String, Object> def = source.get(name);
        if (def == null) {
            return new FilmPose(new float[][] {new float[SIZE]}, new float[] {1}, false, false, false);
        }
        Object frames = def.get("frames");
        if (frames == null) {
            return new FilmPose(new float[][] {joints(def)}, new float[] {1}, false, has(def, "ra", "la"), has(def, "rl", "ll"));
        }
        List<List<Object>> list = (List<List<Object>>) frames;
        float[][] all = new float[list.size()][];
        float[] ends = new float[all.length];
        float at = 0;
        boolean arms = false, legs = false;
        for (int i = 0; i < all.length; i++) {
            Map<String, Object> joints = (Map<String, Object>) list.get(i).get(1);
            at += ((Number) list.get(i).get(0)).floatValue();
            ends[i] = at;
            all[i] = joints(joints);
            arms |= has(joints, "ra", "la");
            legs |= has(joints, "rl", "ll");
        }
        return new FilmPose(all, ends, Boolean.TRUE.equals(def.get("loop")), arms, legs);
    }

    private static boolean has(Map<String, Object> joints, String a, String b) {
        return joints.keySet().stream().anyMatch(key -> key.startsWith(a) || key.startsWith(b));
    }

    private static float[] joints(Map<String, Object> def) {
        float[] out = new float[SIZE];
        for (int i = 0; i < SIZE; i++) {
            if (def.get(NAMES[i]) instanceof Number number) {
                out[i] = number.floatValue();
            }
        }
        return out;
    }

    /** Dáng ở {@code age} giây kể từ lúc bắt đầu. Khung thứ i là dáng đạt tới khi hết khung đó. */
    void sample(float age, float[] out) {
        float total = ends[ends.length - 1];
        float t = loop && frames.length > 1 ? age % total : Math.min(age, total);
        int i = 0;
        while (i < ends.length - 1 && t > ends[i]) {
            i++;
        }
        float start = i == 0 ? 0 : ends[i - 1];
        float[] from = i > 0 ? frames[i - 1] : loop ? frames[frames.length - 1] : frames[0], to = frames[i];
        float k = Mth.clamp((t - start) / Math.max(0.001f, ends[i] - start), 0, 1);
        k = k * k * (3 - 2 * k);
        for (int j = 0; j < SIZE; j++) {
            out[j] = Mth.lerp(k, from[j], to[j]);
        }
    }
}
