package io.github.ducklearnit.vaeloria.world;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.GZIPInputStream;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

/** Đặt cây, bụi, tảng đá từ các dáng vẽ sẵn trong trees.bin, xoay ngẫu nhiên. */
public final class TreeFeature extends Feature<TreeFeature.Config> {
    public record Config(String species) implements FeatureConfiguration {
        static final Codec<Config> CODEC = Codec.STRING.fieldOf("species").xmap(Config::new, Config::species).codec();
    }

    private record Shape(byte[] at, BlockState[] states) {}

    private static final class Shapes {
        private static final Map<String, Shape[]> ALL = load();

        private static Map<String, Shape[]> load() {
            Map<String, Shape[]> all = new HashMap<>();
            try (InputStream names = WorldMap.open("trees.txt");
                    DataInputStream in = new DataInputStream(new BufferedInputStream(new GZIPInputStream(WorldMap.open("trees.bin"))))) {
                String[] lines = new String(names.readAllBytes(), StandardCharsets.UTF_8).split("\n");
                BlockState[] palette = new BlockState[lines.length];
                for (int i = 0; i < lines.length; i++) {
                    palette[i] = BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), lines[i], false).blockState();
                }
                for (int n = in.readShort(); n > 0; n--) {
                    String name = in.readUTF();
                    Shape[] shapes = new Shape[in.readShort()];
                    for (int s = 0; s < shapes.length; s++) {
                        int count = in.readInt();
                        shapes[s] = new Shape(new byte[count * 3], new BlockState[count]);
                        for (int i = 0; i < count; i++) {
                            in.readFully(shapes[s].at, i * 3, 3);
                            shapes[s].states[i] = palette[in.readShort()];
                        }
                    }
                    all.put(name, shapes);
                }
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            } catch (CommandSyntaxException e) {
                throw new IllegalStateException("trees.txt có loại khối sai", e);
            }
            return all;
        }
    }

    public TreeFeature() {
        super(Config.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> context) {
        WorldGenLevel level = context.level();
        BlockPos base = context.origin();
        RandomSource random = context.random();
        BlockState ground = level.getBlockState(base.below());
        String species = context.config().species;
        boolean rock = species.startsWith("boulder");
        WorldMap map = WorldMap.get();
        if (map.townAt(base.getX(), base.getZ(), 10) != null || !level.getFluidState(base).isEmpty()
                || ground.getBlock() instanceof SlabBlock
                || !(ground.is(BlockTags.DIRT) || rock && ground.is(BlockTags.BASE_STONE_OVERWORLD))) {
            return false;
        }
        // Chặn tuyệt đối cây, bụi, tảng đá, khúc gỗ sinh gần nhà rìa làng, nhà lẻ ngoài hoang dã, cầu hoặc đường cái.
        int clear = species.equals("log") || species.startsWith("bush") ? 4 : 6;
        int bx = base.getX(), bz = base.getZ();
        for (int dx = -clear; dx <= clear; dx += 2) {
            for (int dz = -clear; dz <= clear; dz += 2) {
                int qx = bx + dx, qz = bz + dz;
                if (BakedWorld.built(qx, qz)) {
                    return false;
                }
                if (Math.abs(dx) <= 4 && Math.abs(dz) <= 4) {
                    String reg = map.regionId(qx, qz);
                    if (reg.equals("road") || reg.equals("town") || reg.equals("river")) {
                        return false;
                    }
                }
            }
        }
        // Đá tảng và khúc gỗ chỉ đặt trên nền đủ phẳng để không treo lơ lửng nửa thân trên dốc.
        int centerH = map.height(bx, bz);
        int minH = centerH, maxH = centerH;
        for (int[] off : new int[][] {{-2, 0}, {2, 0}, {0, -2}, {0, 2}}) {
            int h = map.height(bx + off[0], bz + off[1]);
            minH = Math.min(minH, h);
            maxH = Math.max(maxH, h);
        }
        if (maxH - minH > (rock || species.equals("log") ? 1 : 3)) {
            return false;
        }
        Shape[] shapes = Shapes.ALL.get(species);
        Shape shape = shapes[random.nextInt(shapes.length)];
        Rotation turn = Rotation.getRandom(random);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < shape.states.length; i++) {
            BlockPos offset = new BlockPos(shape.at[i * 3], shape.at[i * 3 + 1], shape.at[i * 3 + 2]).rotate(turn);
            pos.setWithOffset(base, offset);
            if (pos.getY() <= BakedWorld.top(pos.getX(), pos.getZ())) {
                continue; // không mọc xuyên nhà
            }
            BlockState state = shape.states[i];
            BlockState old = level.getBlockState(pos);
            boolean leaf = state.getBlock() instanceof LeavesBlock;
            if (old.isAir() || old.canBeReplaced() && old.getFluidState().isEmpty() || !leaf && (old.is(BlockTags.DIRT) || old.is(BlockTags.LEAVES))) {
                level.setBlock(pos, state.rotate(turn), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }
        return true;
    }
}
