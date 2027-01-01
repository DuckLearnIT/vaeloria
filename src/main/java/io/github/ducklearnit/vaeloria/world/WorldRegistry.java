package io.github.ducklearnit.vaeloria.world;

import com.mojang.serialization.Codec;
import io.github.ducklearnit.vaeloria.Vaeloria;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class WorldRegistry {
    private static final DeferredRegister<Codec<? extends BiomeSource>> BIOME_SOURCES =
            DeferredRegister.create(Registries.BIOME_SOURCE, Vaeloria.MOD_ID);
    private static final DeferredRegister<Codec<? extends DensityFunction>> DENSITY =
            DeferredRegister.create(Registries.DENSITY_FUNCTION_TYPE, Vaeloria.MOD_ID);
    private static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(ForgeRegistries.FEATURES, Vaeloria.MOD_ID);

    static {
        BIOME_SOURCES.register("continent", () -> ContinentBiomeSource.CODEC);
        DENSITY.register("map", MapDensity.CODEC::codec);
        FEATURES.register("baked", BakedFeature::new);
        FEATURES.register("tree", TreeFeature::new);
    }

    private WorldRegistry() {}

    public static void register(IEventBus bus) {
        BIOME_SOURCES.register(bus);
        DENSITY.register(bus);
        FEATURES.register(bus);
    }
}
