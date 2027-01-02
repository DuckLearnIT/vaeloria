package io.github.ducklearnit.vaeloria.platform;

import net.minecraft.server.MinecraftServer;

/** Thế giới đã đóng. */
public class ServerStoppedEvent extends Event {
    private final MinecraftServer server;

    public ServerStoppedEvent(MinecraftServer server) {
        this.server = server;
    }

    public MinecraftServer getServer() {
        return server;
    }
}
