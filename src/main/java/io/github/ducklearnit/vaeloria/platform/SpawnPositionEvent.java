package io.github.ducklearnit.vaeloria.platform;

import net.minecraft.server.level.ServerLevel;

/** Thế giới mới đang chọn chỗ bắt đầu. */
public class SpawnPositionEvent extends Event {
    private final ServerLevel level;

    public SpawnPositionEvent(ServerLevel level) {
        this.level = level;
    }

    public ServerLevel getLevel() {
        return level;
    }
}
