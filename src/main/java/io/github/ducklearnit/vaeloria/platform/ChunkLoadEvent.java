package io.github.ducklearnit.vaeloria.platform;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;

/** Một chunk vừa nạp ở máy chủ. */
public class ChunkLoadEvent extends Event {
    private final ServerLevel level;
    private final ChunkPos pos;

    public ChunkLoadEvent(ServerLevel level, ChunkPos pos) {
        this.level = level;
        this.pos = pos;
    }

    public ServerLevel getLevel() {
        return level;
    }

    public ChunkPos getPos() {
        return pos;
    }
}
