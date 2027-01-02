package io.github.ducklearnit.vaeloria.platform;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/** Vụ nổ đã chọn xong các khối sẽ vỡ. */
public class ExplosionEvent extends Event {
    private final Level level;
    private final List<BlockPos> affectedBlocks;

    public ExplosionEvent(Level level, List<BlockPos> affectedBlocks) {
        this.level = level;
        this.affectedBlocks = affectedBlocks;
    }

    public Level getLevel() {
        return level;
    }

    public List<BlockPos> getAffectedBlocks() {
        return affectedBlocks;
    }
}
