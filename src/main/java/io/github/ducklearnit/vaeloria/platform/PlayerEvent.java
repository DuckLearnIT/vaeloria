package io.github.ducklearnit.vaeloria.platform;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;

/** Việc của một người chơi. */
public abstract class PlayerEvent extends Event {
    private final Player entity;

    protected PlayerEvent(Player entity) {
        this.entity = entity;
    }

    public Player getEntity() {
        return entity;
    }

    public static class PlayerLoggedInEvent extends PlayerEvent {
        public PlayerLoggedInEvent(Player entity) {
            super(entity);
        }
    }

    public static class PlayerLoggedOutEvent extends PlayerEvent {
        public PlayerLoggedOutEvent(Player entity) {
            super(entity);
        }
    }

    public static class PlayerRespawnEvent extends PlayerEvent {
        private final boolean endConquered;

        public PlayerRespawnEvent(Player entity, boolean endConquered) {
            super(entity);
            this.endConquered = endConquered;
        }

        /** Về nhà sau khi hạ rồng, không phải vì chết. */
        public boolean isEndConquered() {
            return endConquered;
        }
    }

    public static class PlayerChangedDimensionEvent extends PlayerEvent {
        public PlayerChangedDimensionEvent(Player entity) {
            super(entity);
        }
    }

    public static class Clone extends PlayerEvent {
        private final Player original;

        public Clone(Player entity, Player original) {
            super(entity);
            this.original = original;
        }

        public Player getOriginal() {
            return original;
        }
    }

    public static class BreakSpeed extends PlayerEvent {
        private final BlockPos pos;

        public BreakSpeed(Player entity, BlockPos pos) {
            super(entity);
            this.pos = pos;
        }

        public BlockPos getPos() {
            return pos;
        }
    }
}
