package io.github.ducklearnit.vaeloria.client;

import java.lang.reflect.Field;
import java.util.IdentityHashMap;
import java.util.Map;
import org.slf4j.LoggerFactory;

/**
 * Nối với mod AmbientSounds khi có: đêm Tĩnh Miên mọi tiếng chim, dế, gió phải tắt dần, hết sương thì trở lại.
 * Chỉ vặn nút âm lượng mà mod đó để công khai, không cần có mod đó lúc dựng jar. Mod đó đổi cách làm thì thôi, không sập.
 */
final class Wilds {
    private static final Map<Object, Double> BEFORE = new IdentityHashMap<>();
    private static boolean broken;

    private Wilds() {}

    /** Gọi mỗi giây một lần là đủ. Tiếng tự nhỏ dần chứ không tắt phụt. */
    static void mute(boolean quiet) {
        if (broken || !quiet && BEFORE.isEmpty()) {
            return;
        }
        try {
            Object handler = Class.forName("team.creative.ambientsounds.AmbientSounds").getField("TICK_HANDLER").get(null);
            Object engine = handler.getClass().getField("engine").get(handler);
            if (engine == null) {
                return; // mod đó còn đang nạp, lượt sau thử lại
            }
            Field all = engine.getClass().getDeclaredField("dimensions");
            all.setAccessible(true);
            for (Object dimension : ((Map<?, ?>) all.get(engine)).values()) {
                Field volume = dimension.getClass().getField("volumeSetting");
                if (quiet) {
                    BEFORE.putIfAbsent(dimension, volume.getDouble(dimension));
                    volume.setDouble(dimension, 0);
                } else {
                    volume.setDouble(dimension, BEFORE.getOrDefault(dimension, 1.0)); // trả đúng mức người chơi đã chỉnh
                }
            }
            if (!quiet) {
                BEFORE.clear();
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            broken = true;
            LoggerFactory.getLogger("vaeloria/am-thanh").warn("Không vặn được AmbientSounds", e);
        }
    }
}
