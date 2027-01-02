package io.github.ducklearnit.vaeloria.client;

import io.github.ducklearnit.vaeloria.client.fx.Effects;
import io.github.ducklearnit.vaeloria.client.fx.EmfBridge;
import io.github.ducklearnit.vaeloria.client.fx.FxConfig;
import io.github.ducklearnit.vaeloria.client.music.Jukebox;
import io.github.ducklearnit.vaeloria.platform.Listeners;
import java.nio.file.Path;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;

/** Cửa vào của mod ở máy khách. */
public final class VaeloriaClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Path config = FabricLoader.getInstance().getConfigDir();
        FxConfig.SPEC.load(config.resolve("vaeloria-client.toml"));
        GuideConfig.SPEC.load(config.resolve(GuideConfig.FILE));
        ClientSetup.register();
        Effects.register();
        Jukebox.register();
        QuestHud.register();
        Use.register();
        Listeners.register(Listeners.CLIENT);
        ClientHooks.register();
        ClientLifecycleEvents.CLIENT_STARTED.register(mc -> {
            Use.freeKey(mc);
            EmfBridge.connect();
        });
    }
}
