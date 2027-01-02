package io.github.ducklearnit.vaeloria.mixin;

import io.github.ducklearnit.vaeloria.platform.EventBus;
import io.github.ducklearnit.vaeloria.platform.SpawnPositionEvent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.ServerLevelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftServer.class)
abstract class MinecraftServerMixin {
    @Inject(method = "setInitialSpawn", at = @At("HEAD"), cancellable = true)
    private static void vaeloria$spawn(ServerLevel level, ServerLevelData data, boolean chest, boolean debug, CallbackInfo info) {
        if (!debug && EventBus.post(new SpawnPositionEvent(level)).isCanceled()) {
            info.cancel();
        }
    }
}
