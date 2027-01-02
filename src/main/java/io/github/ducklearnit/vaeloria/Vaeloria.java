package io.github.ducklearnit.vaeloria;

import io.github.ducklearnit.vaeloria.city.Relics;
import io.github.ducklearnit.vaeloria.combat.Skills;
import io.github.ducklearnit.vaeloria.core.CombatData;
import io.github.ducklearnit.vaeloria.magic.Ops;
import io.github.ducklearnit.vaeloria.magic.Spell;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import io.github.ducklearnit.vaeloria.platform.CommonHooks;
import io.github.ducklearnit.vaeloria.platform.Listeners;
import io.github.ducklearnit.vaeloria.registry.ModBlocks;
import io.github.ducklearnit.vaeloria.registry.ModEntities;
import io.github.ducklearnit.vaeloria.registry.ModItems;
import io.github.ducklearnit.vaeloria.world.WorldRegistry;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;

public final class Vaeloria implements ModInitializer {
    public static final String MOD_ID = "vaeloria";

    @Override
    public void onInitialize() {
        var bad = CombatData.problems(Skills.runs());
        bad.addAll(Spell.problems(Ops.names()));
        if (!bad.isEmpty()) {
            throw new IllegalStateException("combat.json: " + String.join("; ", bad));
        }
        VaeloriaNetwork.register();
        WorldRegistry.register();
        ModBlocks.register();
        ModEntities.register();
        ModItems.register();
        Relics.register();
        ModItems.registerTabs();
        Listeners.register(Listeners.COMMON);
        CommonHooks.register();
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
