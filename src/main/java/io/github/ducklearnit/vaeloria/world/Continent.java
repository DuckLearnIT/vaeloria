package io.github.ducklearnit.vaeloria.world;

import io.github.ducklearnit.vaeloria.Vaeloria;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.presets.WorldPreset;

/**
 * Lục địa là một kiểu thế giới riêng, chọn lúc tạo thế giới. Mọi thứ gắn với bản đồ vẽ sẵn (dân, nhiệm vụ, công trình, luật cấm phá)
 * phải hỏi {@link #is} trước, không thì nó chạy cả trong thế giới thường của game gốc.
 */
public final class Continent {
    public static final ResourceKey<WorldPreset> PRESET = ResourceKey.create(Registries.WORLD_PRESET, Vaeloria.id("luc_dia"));
    /** Cờ máy chủ gửi kèm tiến trình, vì máy khách không biết đất do ai sinh ra. */
    public static final String FLAG = "world:luc_dia";
    /** Máy khách: thế giới đang chơi có phải lục địa không. */
    public static volatile boolean seen;

    private Continent() {}

    public static boolean is(Level level) {
        if (level == null || level.dimension() != Level.OVERWORLD) {
            return false;
        }
        return level instanceof ServerLevel server ? server.getChunkSource().getGenerator().getBiomeSource() instanceof ContinentBiomeSource : seen;
    }
}
