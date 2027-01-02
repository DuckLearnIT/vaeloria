package io.github.ducklearnit.vaeloria.world;

import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Đặt phần công trình dựng sẵn nằm trong chunk đang sinh. Mọi thế giới đều ra cùng một chỗ. */
public final class BakedFeature extends Feature<NoneFeatureConfiguration> {
    /** Gắn vào mọi thực thể trang trí của công trình. */
    public static final String TAG = "vaeloria_baked";

    public BakedFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        ChunkPos chunkPos = new ChunkPos(context.origin());
        BakedWorld.Tile tile = BakedWorld.tile(chunkPos.x, chunkPos.z);
        GroundCover.apply(level, chunkPos);
        if (tile.runs().length == 0) {
            return true;
        }
        ChunkAccess chunk = level.getChunk(chunkPos.x, chunkPos.z);
        build(level, chunkPos, tile, chunk::markPosForPostprocessing);
        return true;
    }

    /** {@code joint} nhận vị trí các khối cần nối hình với hàng xóm. */
    static void build(ServerLevelAccessor level, ChunkPos chunkPos, BakedWorld.Tile tile, Consumer<BlockPos> joint) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int[] runs = tile.runs();
        for (int i = 0; i < runs.length; i += 3) {
            int x = chunkPos.getMinBlockX() + (runs[i] >> 4), z = chunkPos.getMinBlockZ() + (runs[i] & 15);
            int start = runs[i + 1] >> 9, count = runs[i + 1] & 511;
            BlockState state = BakedWorld.state(runs[i + 2]);
            boolean connects = connects(state.getBlock());
            for (int y = start; y < start + count; y++) {
                level.setBlock(pos.set(x, y, z), state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                if (connects) {
                    joint.accept(pos.immutable());
                }
            }
        }
        tile.data().forEach((where, tag) -> {
            BlockEntity entity = level.getBlockEntity(where);
            if (entity != null) {
                entity.loadWithComponents(tag.copy(), level.registryAccess());
            }
        });
        for (BakedWorld.Spawn spawn : tile.entities()) {
            CompoundTag tag = spawn.tag().copy();
            ListTag at = new ListTag();
            for (double value : new double[] {spawn.x(), spawn.y(), spawn.z()}) {
                at.add(DoubleTag.valueOf(value));
            }
            tag.put("Pos", at);
            EntityType.create(tag, level.getLevel()).ifPresent(entity -> {
                entity.moveTo(spawn.x(), spawn.y(), spawn.z(), entity.getYRot(), entity.getXRot());
                entity.addTag(TAG);
                level.addFreshEntity(entity);
            });
        }
    }

    /** Hàng rào, tường, kính tấm và bậc thang tự nối hình khi chunk hoàn tất. */
    private static boolean connects(Block block) {
        return block instanceof CrossCollisionBlock || block instanceof WallBlock || block instanceof StairBlock;
    }
}
