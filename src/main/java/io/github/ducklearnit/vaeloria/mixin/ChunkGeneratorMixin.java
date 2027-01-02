package io.github.ducklearnit.vaeloria.mixin;

import io.github.ducklearnit.vaeloria.world.ContinentBiomeSource;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Trên lục địa không có làng, pháo đài hay hầm của game gốc; các kiểu thế giới khác vẫn đủ. */
@Mixin(ChunkGenerator.class)
abstract class ChunkGeneratorMixin {
    @Shadow
    @Final
    protected BiomeSource biomeSource;

    @Inject(method = "createState", at = @At("HEAD"), cancellable = true)
    private void vaeloria$structures(HolderLookup<StructureSet> sets, RandomState random, long seed, CallbackInfoReturnable<ChunkGeneratorStructureState> info) {
        if (biomeSource instanceof ContinentBiomeSource) {
            info.setReturnValue(ChunkGeneratorStructureState.createForFlat(random, seed, biomeSource,
                    sets.listElements().filter(set -> !set.key().location().getNamespace().equals("minecraft")).map(set -> set)));
        }
    }
}
