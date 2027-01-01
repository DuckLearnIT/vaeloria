package io.github.ducklearnit.vaeloria;

import io.github.ducklearnit.vaeloria.combat.Skills;
import io.github.ducklearnit.vaeloria.core.CombatData;
import io.github.ducklearnit.vaeloria.magic.Ops;
import io.github.ducklearnit.vaeloria.magic.Spell;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import io.github.ducklearnit.vaeloria.registry.ModBlocks;
import io.github.ducklearnit.vaeloria.registry.ModEntities;
import io.github.ducklearnit.vaeloria.registry.ModItems;
import io.github.ducklearnit.vaeloria.world.WorldRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Vaeloria.MOD_ID)
public final class Vaeloria {
    public static final String MOD_ID = "vaeloria";

    public Vaeloria() {
        var bad = CombatData.problems(Skills.runs());
        bad.addAll(Spell.problems(Ops.names()));
        if (!bad.isEmpty()) {
            throw new IllegalStateException("combat.json: " + String.join("; ", bad));
        }
        VaeloriaNetwork.register();
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        WorldRegistry.register(bus);
        ModBlocks.register(bus);
        ModItems.register(bus);
        io.github.ducklearnit.vaeloria.city.Relics.register(bus);
        ModEntities.register(bus);
        net.minecraftforge.fml.ModLoadingContext.get().registerConfig(net.minecraftforge.fml.config.ModConfig.Type.CLIENT, io.github.ducklearnit.vaeloria.client.fx.FxConfig.SPEC);
        net.minecraftforge.fml.ModLoadingContext.get().registerConfig(net.minecraftforge.fml.config.ModConfig.Type.CLIENT, io.github.ducklearnit.vaeloria.client.GuideConfig.SPEC, io.github.ducklearnit.vaeloria.client.GuideConfig.FILE);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
