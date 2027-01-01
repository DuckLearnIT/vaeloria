package io.github.ducklearnit.vaeloria.story;

import java.util.function.Predicate;
import net.minecraft.world.level.Level;

/** Biểu thức điều kiện dùng chung cho công trình, NPC, vật mốc: cách nhau bằng dấu cách là "và", dấu | là "hoặc", dấu ! là phủ định. */
public final class Flags {
    private Flags() {}

    public static boolean holds(String when, Predicate<String> has) {
        if (when == null || when.isBlank()) {
            return true;
        }
        for (String part : when.split(" ")) {
            boolean any = false;
            for (String token : part.split("\\|")) {
                any |= token.startsWith("!") ? !has.test(token.substring(1)) : has.test(token);
            }
            if (!any) {
                return false;
            }
        }
        return true;
    }

    /** Cờ cốt truyện cộng với giờ và thời tiết: t:day, t:eve, t:night, t:rain. */
    public static Predicate<String> world(Level level, Predicate<String> story) {
        long time = level.getDayTime() % 24000;
        return token -> token.startsWith("t:") ? switch (token.substring(2)) {
            case "day" -> time < 11500 || time > 23500;
            case "eve" -> time >= 11500 && time < 14500;
            case "night" -> time >= 13500 && time <= 23000;
            case "morning" -> time < 4000 || time > 23000;
            case "rain" -> level.isRaining();
            default -> false;
        } : story.test(token);
    }
}
