package io.github.ducklearnit.vaeloria.world;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** Dựng lại công trình quanh một điểm trong thế giới đang mở, chỉ dùng khi làm mod. */
public final class BakedRebuild {
    private BakedRebuild() {}

    public static int around(ServerLevel level, BlockPos center, int radius) {
        BakedWorld.reload();
        io.github.ducklearnit.vaeloria.npc.NpcData.reload();
        ChunkPos middle = new ChunkPos(center);
        List<BlockPos> joints = new ArrayList<>();
        AABB area = new AABB(center).inflate(radius * 16 + 24, 400, radius * 16 + 24);
        level.getEntitiesOfClass(Entity.class, area, e -> e.getTags().contains(BakedFeature.TAG)).forEach(Entity::discard);
        List<ChunkPos> chunks = ChunkPos.rangeClosed(middle, radius).toList();
        for (ChunkPos chunk : chunks) {
            if (BakedWorld.tile(chunk.x, chunk.z).runs().length > 0) {
                clear(level, chunk);
            }
        }
        for (ChunkPos chunk : chunks) {
            BakedFeature.build(level, chunk, BakedWorld.tile(chunk.x, chunk.z), joints::add);
        }
        for (BlockPos pos : joints) {
            BlockState state = level.getBlockState(pos);
            level.setBlock(pos, Block.updateFromNeighbourShapes(state, level, pos), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
        return joints.size();
    }

    private static void clear(ServerLevel level, ChunkPos chunk) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = chunk.getMinBlockX(); x <= chunk.getMaxBlockX(); x++) {
            for (int z = chunk.getMinBlockZ(); z <= chunk.getMaxBlockZ(); z++) {
                int height = WorldMap.get().height(x, z);
                for (int y = height + 90; y > height - 12; y--) {
                    BlockState natural = y > height
                            ? (y > WorldMap.SEA_LEVEL - 1 ? Blocks.AIR : Blocks.WATER).defaultBlockState()
                            : (y == height && y >= WorldMap.SEA_LEVEL - 1 ? Blocks.GRASS_BLOCK : y > height - 4 ? Blocks.DIRT : Blocks.STONE).defaultBlockState();
                    if (level.getBlockState(pos.set(x, y, z)) != natural) {
                        level.setBlock(pos, natural, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                    }
                }
            }
        }
    }
}
