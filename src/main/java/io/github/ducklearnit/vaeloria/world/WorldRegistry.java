package io.github.ducklearnit.vaeloria.world;

import com.mojang.serialization.MapCodec;
import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.platform.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.feature.Feature;

public final class WorldRegistry {
    private static final DeferredRegister<MapCodec<? extends BiomeSource>> BIOME_SOURCES =
            DeferredRegister.create(BuiltInRegistries.BIOME_SOURCE, Vaeloria.MOD_ID);
    private static final DeferredRegister<MapCodec<? extends DensityFunction>> DENSITY =
            DeferredRegister.create(BuiltInRegistries.DENSITY_FUNCTION_TYPE, Vaeloria.MOD_ID);
    private static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(BuiltInRegistries.FEATURE, Vaeloria.MOD_ID);

    static {
        BIOME_SOURCES.register("continent", () -> ContinentBiomeSource.CODEC);
        DENSITY.register("map", MapDensity.CODEC::codec);
        FEATURES.register("baked", BakedFeature::new);
        FEATURES.register("tree", TreeFeature::new);
    }

    private WorldRegistry() {}

    public static void register() {
        BIOME_SOURCES.register();
        DENSITY.register();
        FEATURES.register();
    }
}
