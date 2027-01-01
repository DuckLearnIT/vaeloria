package io.github.ducklearnit.vaeloria.world;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.story.Flags;
import io.github.ducklearnit.vaeloria.story.WorldStory;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Khối đổi theo cốt truyện: đèn tắt khi làng ngủ, nước rút khi van mở, cửa sập khi vào trận. */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID)
public final class Variants {
    private static final class Group {
        String when;
        List<int[]> blocks;
    }

    private record Cell(String group, BlockPos pos, int off, int on) {}

    private static volatile Map<String, Group> groups;
    private static volatile Map<Long, List<Cell>> byChunk;
    private static final Map<String, Boolean> STATE = new HashMap<>();
    private static final Queue<Long> LOADED = new ConcurrentLinkedQueue<>();

    private Variants() {}

    private static synchronized void load() {
        Map<String, Group> loaded;
        try (InputStreamReader in = new InputStreamReader(BakedWorld.open("variants.json"), StandardCharsets.UTF_8)) {
            loaded = new Gson().fromJson(in, new TypeToken<LinkedHashMap<String, Group>>() {}.getType());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        Map<Long, List<Cell>> all = new HashMap<>();
        loaded.forEach((id, group) -> group.blocks.forEach(b -> all.computeIfAbsent(ChunkPos.asLong(b[0] >> 4, b[2] >> 4), k -> new ArrayList<>())
                .add(new Cell(id, new BlockPos(b[0], b[1], b[2]), b[3], b[4]))));
        byChunk = all;
        groups = loaded;
    }

    /** Các khối đổi theo cốt truyện trong một chunk: x, y, z, khối lúc tắt, khối lúc bật. Máy khách dùng để tìm đường. */
    public static List<int[]> cells(long chunk) {
        Map<Long, List<Cell>> all = byChunk;
        if (all == null) {
            synchronized (Variants.class) {
                if (byChunk == null) {
                    load();
                }
                all = byChunk;
            }
        }
        List<Cell> cells = all.get(chunk);
        return cells == null ? List.of() : cells.stream().map(c -> new int[] {c.pos.getX(), c.pos.getY(), c.pos.getZ(), c.off, c.on}).toList();
    }

    public static void reload() {
        groups = null;
        STATE.clear();
    }

    @SubscribeEvent
    public static void onChunk(ChunkEvent.Load event) {
        if (event.getLevel() instanceof ServerLevel level && level.dimension() == Level.OVERWORLD) {
            LOADED.add(event.getChunk().getPos().toLong());
        }
    }

    @SubscribeEvent
    public static void onTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD || level.getGameTime() % 4 != 0) {
            return;
        }
        if (groups == null) {
            load();
        }
        WorldStory story = WorldStory.get(level);
        var has = Flags.world(level, story::has);
        List<String> changed = new ArrayList<>();
        groups.forEach((id, group) -> {
            boolean on = Flags.holds(group.when, has);
            Boolean before = STATE.put(id, on);
            if (before != null && before != on) {
                changed.add(id);
            }
        });
        if (!changed.isEmpty()) {
            byChunk.forEach((chunk, cells) -> {
                if (level.hasChunk(ChunkPos.getX(chunk), ChunkPos.getZ(chunk))) {
                    cells.stream().filter(cell -> changed.contains(cell.group)).forEach(cell -> put(level, cell));
                }
            });
        }
        for (Long chunk = LOADED.poll(); chunk != null; chunk = LOADED.poll()) {
            List<Cell> cells = byChunk.get(chunk);
            if (cells != null && level.hasChunk(ChunkPos.getX(chunk), ChunkPos.getZ(chunk))) {
                cells.forEach(cell -> put(level, cell));
            }
        }
    }

    private static void put(ServerLevel level, Cell cell) {
        BlockState want = BakedWorld.state(STATE.getOrDefault(cell.group, false) ? cell.on : cell.off);
        if (!level.getBlockState(cell.pos).is(want.getBlock()) || level.getBlockState(cell.pos) != want) {
            level.setBlock(cell.pos, want, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
        }
    }

    @SubscribeEvent
    public static void onStop(ServerStoppedEvent event) {
        STATE.clear();
        LOADED.clear();
    }
}
