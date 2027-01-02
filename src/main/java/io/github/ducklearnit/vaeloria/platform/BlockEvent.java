package io.github.ducklearnit.vaeloria.platform;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Khối sắp bị đổi. */
public abstract class BlockEvent extends Event {
    private final Level level;
    private final BlockPos pos;

    protected BlockEvent(Level level, BlockPos pos) {
        this.level = level;
        this.pos = pos;
    }

    public Level getLevel() {
        return level;
    }

    public BlockPos getPos() {
        return pos;
    }

    public static class BreakEvent extends BlockEvent {
        private final Player player;

        public BreakEvent(Level level, BlockPos pos, Player player) {
            super(level, pos);
            this.player = player;
        }

        public Player getPlayer() {
            return player;
        }
    }

    public static class EntityPlaceEvent extends BlockEvent {
        private final Entity entity;
        private final BlockState placedBlock;

        public EntityPlaceEvent(Level level, BlockPos pos, Entity entity, BlockState placedBlock) {
            super(level, pos);
            this.entity = entity;
            this.placedBlock = placedBlock;
        }

        public Entity getEntity() {
            return entity;
        }

        public BlockState getPlacedBlock() {
            return placedBlock;
        }
    }

    public static class FarmlandTrampleEvent extends BlockEvent {
        public FarmlandTrampleEvent(Level level, BlockPos pos) {
            super(level, pos);
        }
    }
}
