package io.github.ducklearnit.vaeloria.platform;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

/** Pít tông sắp chạy. */
public class PistonEvent extends Event {
    private final Level level;
    private final BlockPos pos;
    private final Direction direction;

    public PistonEvent(Level level, BlockPos pos, Direction direction) {
        this.level = level;
        this.pos = pos;
        this.direction = direction;
    }

    public Level getLevel() {
        return level;
    }

    public BlockPos getPos() {
        return pos;
    }

    public Direction getDirection() {
        return direction;
    }
}
