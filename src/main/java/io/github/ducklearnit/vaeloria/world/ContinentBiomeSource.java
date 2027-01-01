package io.github.ducklearnit.vaeloria.world;

import com.mojang.serialization.Codec;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;

/** Nguồn biome đọc ảnh phân vùng. Danh sách biome trong preset phải cùng thứ tự với world.json. */
public final class ContinentBiomeSource extends BiomeSource {
    public static final Codec<ContinentBiomeSource> CODEC = Biome.CODEC.listOf().fieldOf("biomes")
            .xmap(ContinentBiomeSource::new, source -> source.biomes).codec();

    private final List<Holder<Biome>> biomes;

    private ContinentBiomeSource(List<Holder<Biome>> biomes) {
        this.biomes = biomes;
    }

    @Override
    protected Codec<? extends BiomeSource> codec() {
        return CODEC;
    }

    @Override
    protected Stream<Holder<Biome>> collectPossibleBiomes() {
        return biomes.stream();
    }

    @Override
    public Holder<Biome> getNoiseBiome(int quartX, int quartY, int quartZ, Climate.Sampler sampler) {
        return biomes.get(WorldMap.get().biomeIndex(quartX << 2, quartZ << 2));
    }
}
