package io.github.ducklearnit.vaeloria.world;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Đổ nước vào lòng sông, hồ, biển (bộ sinh gốc bỏ sót nước ở thung lũng hẹp) và thay lớp cỏ bằng đá lộ, sỏi, tuyết ở sườn dốc, đỉnh núi và bờ sông theo ảnh cover.png. */
final class GroundCover {
    private static final int SOIL = 4;
    private static final List<BlockState[]> COVERS = WorldMap.get().covers().stream()
            .map(cover -> (cover.mix() == null ? cover.bands() : cover.mix()).stream()
                    .map(id -> BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath("minecraft", id)).defaultBlockState()).toArray(BlockState[]::new))
            .toList();

    private GroundCover() {}

    static void apply(WorldGenLevel level, ChunkPos chunk) {
        WorldMap map = WorldMap.get();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = chunk.getMinBlockX(); x <= chunk.getMaxBlockX(); x++) {
            for (int z = chunk.getMinBlockZ(); z <= chunk.getMaxBlockZ(); z++) {
                for (int y = Math.max(map.height(x, z), WorldMap.SEA_LEVEL - 40) + 1; y < WorldMap.SEA_LEVEL; y++) {
                    level.setBlock(pos.set(x, y, z), Blocks.WATER.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                }
                int index = map.coverIndex(x, z);
                if (index == 0) {
                    continue;
                }
                BlockState[] blocks = COVERS.get(index - 1);
                boolean bands = map.covers().get(index - 1).mix() == null;
                int top = map.height(x, z);
                int low = Math.min(Math.min(map.height(x - 1, z), map.height(x + 1, z)), Math.min(map.height(x, z - 1), map.height(x, z + 1)));
                int bottom = Math.min(top, low + 1) - (bands ? SOIL : 0);
                for (int y = top; y >= bottom; y--) {
                    int pick = bands ? Math.floorMod(y + (int) Math.floor(5 * wave(x, z, 83) + 1.5 * wave(x, z, 29)), blocks.length)
                            : Math.min(blocks.length - 1, (int) ((0.9 * (wave(x + y, z, 13) + 1) / 2 + 0.1 * hash(x, y, z)) * blocks.length));
                    BlockState state = blocks[pick];
                    level.setBlock(pos.set(x, y, z), state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                }
            }
        }
    }

    /** Sóng mượt từ -1 đến 1, cùng tọa độ luôn cho cùng kết quả. */
    private static double wave(int x, int z, double size) {
        return 0.5 * (Math.sin(x / size * 2.1 + 1.7 * Math.sin(z / size * 1.3)) + Math.cos(z / size * 1.9 + 1.4 * Math.sin(x / size * 1.1 + 2)));
    }

    private static double hash(int x, int y, int z) {
        int n = x * 73428767 ^ y * 912931 ^ z * 42317861;
        n = (n ^ n >>> 13) * 1274126177;
        return (n >>> 8 & 0xFFFF) / 65536.0;
    }
}
