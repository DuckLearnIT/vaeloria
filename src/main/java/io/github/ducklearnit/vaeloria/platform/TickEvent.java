package io.github.ducklearnit.vaeloria.platform;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Nhịp của game, mỗi nhịp gửi hai lần: lúc bắt đầu và lúc xong. */
public abstract class TickEvent extends Event {
    public enum Phase { START, END }

    public final Phase phase;

    protected TickEvent(Phase phase) {
        this.phase = phase;
    }

    public static class ServerTickEvent extends TickEvent {
        private final MinecraftServer server;

        public ServerTickEvent(Phase phase, MinecraftServer server) {
            super(phase);
            this.server = server;
        }

        public MinecraftServer getServer() {
            return server;
        }
    }

    public static class ClientTickEvent extends TickEvent {

        public ClientTickEvent(Phase phase) {
            super(phase);
        }
    }

    public static class LevelTickEvent extends TickEvent {
        public final Level level;

        public LevelTickEvent(Phase phase, Level level) {
            super(phase);
            this.level = level;
        }
    }

    public static class PlayerTickEvent extends TickEvent {
        public final Player player;

        public PlayerTickEvent(Phase phase, Player player) {
            super(phase);
            this.player = player;
        }
    }

    public static class RenderTickEvent extends TickEvent {
        public final float renderTickTime;

        public RenderTickEvent(Phase phase, float renderTickTime) {
            super(phase);
            this.renderTickTime = renderTickTime;
        }
    }
}
