package io.github.ducklearnit.vaeloria.world;

import com.mojang.serialization.Codec;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.levelgen.DensityFunction;

/** Đưa ảnh độ cao vào bộ sinh địa hình: dương là đất, âm là khí hoặc nước. */
public record MapDensity(Kind kind) implements DensityFunction.SimpleFunction {
    public enum Kind implements StringRepresentable {
        /** Đất từ khối độ cao trở xuống. */
        TERRAIN("terrain"),
        /** Âm ở chỗ được phép có hang: đủ sâu, không nằm dưới khu dân cư hay rào chắn. */
        CAVE_LIMIT("cave_limit");

        private static final Codec<Kind> CODEC = StringRepresentable.fromEnum(Kind::values);
        private final String id;

        Kind(String id) {
            this.id = id;
        }

        @Override
        public String getSerializedName() {
            return id;
        }
    }

    private static final int CAVE_ROOF = 14;
    public static final KeyDispatchDataCodec<MapDensity> CODEC =
            KeyDispatchDataCodec.of(Kind.CODEC.fieldOf("kind").xmap(MapDensity::new, MapDensity::kind));

    @Override
    public double compute(FunctionContext context) {
        WorldMap map = WorldMap.get();
        int x = context.blockX(), z = context.blockZ();
        int depth = map.height(x, z) - context.blockY();
        if (kind == Kind.TERRAIN) {
            return Math.max(-1, Math.min(1, (depth + 0.5) / 8));
        }
        return map.barrier(x, z) || map.townAt(x, z, 24) != null ? 1 : Math.max(-1, Math.min(1, (CAVE_ROOF - depth) / 10.0));
    }

    @Override
    public double minValue() {
        return -1;
    }

    @Override
    public double maxValue() {
        return 1;
    }

    @Override
    public KeyDispatchDataCodec<? extends DensityFunction> codec() {
        return CODEC;
    }
}
