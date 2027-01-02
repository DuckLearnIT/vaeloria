package io.github.ducklearnit.vaeloria.world;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.logging.LogUtils;
import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.zip.GZIPInputStream;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;

/**
 * Công trình dựng sẵn, cắt theo chunk. File do tools/world sinh ra: mỗi file là một ô 8x8 chunk,
 * mỗi chunk là các đoạn cột (x, z, y đầu, số khối, loại khối) và dữ liệu của rương, bảng.
 */
public final class BakedWorld {
    private static final Logger LOGGER = LogUtils.getLogger();
    /** Khi làm mod có thể trỏ sang thư mục ngoài để dựng lại mà không phải build. */
    private static final String DEV_FOLDER = System.getProperty("vaeloria.baked");
    private static final Tile EMPTY = new Tile(new int[0], new short[0], Map.of(), List.of());
    public static final int NONE = Short.MIN_VALUE;
    private static final Map<Long, Map<Long, Tile>> REGIONS = new ConcurrentHashMap<>();

    /** Mỗi đoạn là 3 số: x*16+z, y đầu và số khối, chỉ số loại khối. {@code tops} là khối cao nhất của từng cột. */
    public record Tile(int[] runs, short[] tops, Map<BlockPos, CompoundTag> data, List<Spawn> entities) {}

    /** Khung treo đồ, giá giáp, tranh. */
    public record Spawn(double x, double y, double z, CompoundTag tag) {}

    private static final class Palette {
        private static BlockState[] states = load();

        private static BlockState[] load() {
            List<BlockState> states = new ArrayList<>();
            try (InputStream in = open("palette.txt")) {
                for (String line : new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\n")) {
                    try {
                        states.add(BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), line, false).blockState());
                    } catch (CommandSyntaxException e) {
                        LOGGER.error("Loại khối sai trong palette: {}", line);
                        states.add(Blocks.AIR.defaultBlockState());
                    }
                }
            } catch (IOException e) {
                LOGGER.error("Không đọc được palette công trình", e);
            }
            return states.toArray(BlockState[]::new);
        }
    }

    private BakedWorld() {}

    public static BlockState state(int index) {
        return Palette.states[index];
    }

    public static Tile tile(int chunkX, int chunkZ) {
        return REGIONS.computeIfAbsent(ChunkPos.asLong(chunkX >> 3, chunkZ >> 3), BakedWorld::read)
                .getOrDefault(ChunkPos.asLong(chunkX, chunkZ), EMPTY);
    }

    /** Cột này có khối của công trình dựng sẵn hay không. */
    public static boolean built(int x, int z) {
        return top(x, z) > NONE;
    }

    /** Khối cao nhất của công trình ở cột này, hoặc {@link #NONE}. */
    public static int top(int x, int z) {
        short[] tops = tile(x >> 4, z >> 4).tops();
        return tops.length == 0 ? NONE : tops[(x & 15) << 4 | z & 15];
    }

    /** Bỏ bản đã đọc, dùng khi vừa dựng lại file trong lúc làm mod. */
    public static void reload() {
        REGIONS.clear();
        Variants.reload();
        Palette.states = Palette.load();
    }

    private static CompoundTag readTag(DataInputStream in) throws IOException, CommandSyntaxException {
        byte[] text = new byte[in.readInt()];
        in.readFully(text);
        CompoundTag tag = TagParser.parseTag(new String(text, StandardCharsets.UTF_8));
        modern(tag);
        return tag;
    }

    private static final Map<String, String> PATTERNS = Map.of("ts", "minecraft:stripe_top", "mr", "minecraft:rhombus", "cre", "minecraft:creeper", "gru", "minecraft:gradient_up");

    /** Script dựng thế giới ghi đồ vật và cờ theo kiểu 1.20.1, ở đây đổi sang kiểu của 1.21. */
    private static void modern(Tag tag) {
        if (tag instanceof ListTag list) {
            list.forEach(BakedWorld::modern);
        } else if (tag instanceof CompoundTag all) {
            if (all.contains("id") && all.contains("Count")) {
                all.putInt("count", all.getByte("Count"));
                all.remove("Count");
            }
            if (all.contains("Patterns")) {
                ListTag patterns = new ListTag();
                all.getList("Patterns", Tag.TAG_COMPOUND).forEach(entry -> {
                    CompoundTag old = (CompoundTag) entry, now = new CompoundTag();
                    String code = old.getString("Pattern");
                    now.putString("pattern", Objects.requireNonNull(PATTERNS.get(code), () -> "Họa tiết cờ chưa có trong PATTERNS: " + code));
                    now.putString("color", DyeColor.byId(old.getInt("Color")).getSerializedName());
                    patterns.add(now);
                });
                all.remove("Patterns");
                all.put("patterns", patterns);
            }
            all.getAllKeys().forEach(key -> modern(all.get(key)));
        }
    }

    static InputStream open(String name) throws IOException {
        return DEV_FOLDER == null ? WorldMap.open("baked/" + name) : Files.newInputStream(Path.of(DEV_FOLDER, name));
    }

    private static Map<Long, Tile> read(long region) {
        String name = "r_" + ChunkPos.getX(region) + "_" + ChunkPos.getZ(region) + ".bin";
        InputStream raw;
        try {
            raw = open(name);
        } catch (IOException e) {
            return Map.of(); // ô này không có công trình
        }
        Map<Long, Tile> tiles = new HashMap<>();
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(new GZIPInputStream(raw)))) {
            for (int n = in.readInt(); n > 0; n--) {
                int cx = in.readShort(), cz = in.readShort();
                int[] runs = new int[in.readInt() * 3];
                short[] tops = new short[256];
                Arrays.fill(tops, (short) NONE);
                for (int i = 0; i < runs.length; i += 3) {
                    runs[i] = in.readUnsignedByte();
                    runs[i + 1] = in.readShort() << 9 | in.readShort();
                    runs[i + 2] = in.readUnsignedShort();
                    tops[runs[i]] = (short) Math.max(tops[runs[i]], (runs[i + 1] >> 9) + (runs[i + 1] & 511) - 1);
                }
                Map<BlockPos, CompoundTag> data = new HashMap<>();
                for (int k = in.readInt(); k > 0; k--) {
                    BlockPos pos = new BlockPos(in.readShort(), in.readShort(), in.readShort());
                    data.put(pos, readTag(in));
                }
                List<Spawn> entities = new ArrayList<>();
                for (int k = in.readInt(); k > 0; k--) {
                    double x = in.readDouble(), y = in.readDouble(), z = in.readDouble();
                    entities.add(new Spawn(x, y, z, readTag(in)));
                }
                tiles.put(ChunkPos.asLong(cx, cz), new Tile(runs, tops, data, entities));
            }
        } catch (IOException | CommandSyntaxException e) {
            LOGGER.error("Không đọc được {}", name, e);
        }
        return tiles;
    }
}
