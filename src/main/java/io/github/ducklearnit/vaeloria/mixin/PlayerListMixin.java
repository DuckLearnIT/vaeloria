package io.github.ducklearnit.vaeloria.mixin;

import io.github.ducklearnit.vaeloria.platform.EventBus;
import io.github.ducklearnit.vaeloria.platform.PlayerEvent;
import net.minecraft.network.Connection;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerList.class)
abstract class PlayerListMixin {
    @Inject(method = "placeNewPlayer", at = @At("TAIL"))
    private void vaeloria$login(Connection connection, ServerPlayer player, CommonListenerCookie cookie, CallbackInfo info) {
        EventBus.post(new PlayerEvent.PlayerLoggedInEvent(player));
    }

    @Inject(method = "remove", at = @At("HEAD"))
    private void vaeloria$logout(ServerPlayer player, CallbackInfo info) {
        EventBus.post(new PlayerEvent.PlayerLoggedOutEvent(player));
    }

    @Inject(method = "respawn", at = @At("RETURN"))
    private void vaeloria$respawn(ServerPlayer old, boolean alive, Entity.RemovalReason reason, CallbackInfoReturnable<ServerPlayer> info) {
        EventBus.post(new PlayerEvent.PlayerRespawnEvent(info.getReturnValue(), alive));
    }
}
