package io.github.ducklearnit.vaeloria.client;

import io.github.ducklearnit.vaeloria.world.BakedWorld;
import io.github.ducklearnit.vaeloria.world.Variants;
import io.github.ducklearnit.vaeloria.world.WorldMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ByteOpenHashMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Tìm đường đi bộ. Chỗ gần dùng khối thật đang hiện trên máy, chỗ xa dùng bản đồ vẽ sẵn của mod (độ cao và công trình),
 * nên dẫn được cả quãng đường dài lẫn lối xuống hầm. Chạy trong luồng riêng, mỗi lần tìm dùng một đối tượng mới.
 */
final class Walk {
    private static final byte AIR = 0;
    private static final byte SOLID = 1;
    private static final byte WATER = 2;
    private static final byte CLIMB = 3;
    /** Chắn đường nhưng không đứng lên được: hàng rào, lá cây, cửa sắt. */
    private static final byte RAIL = 4;
    private static final byte HURT = 5;
    /** Cửa: chỉ bước qua theo hướng cửa, đi ngang từ bên cạnh thì vướng cánh. */
    private static final byte DOOR_X = 6;
    private static final byte DOOR_Z = 7;
    /** Cạnh ô lưới thô, tính bằng khối. */
    private static final int CELL = 4;
    private static final int GRID = WorldMap.SIZE / CELL;
    private static final Reference2ByteOpenHashMap<BlockState> KINDS = new Reference2ByteOpenHashMap<>();

    private record Column(int low, byte[] kinds) {}

    private final ClientLevel level;
    private final WorldMap map = WorldMap.get();
    private final Long2ObjectOpenHashMap<Column> columns = new Long2ObjectOpenHashMap<>();
    private final BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
    private final Long2ObjectOpenHashMap<LevelChunk> chunks = new Long2ObjectOpenHashMap<>();

    /** @param level thế giới đang hiện, hoặc null để chỉ dùng bản đồ vẽ sẵn */
    Walk(ClientLevel level) {
        this.level = level;
    }

    /** Số ô dưới nước và số lần rơi quá hai khối trên đường vừa tìm, để kiểm tra. */
    int[] rough(Route route) {
        int wet = 0, drops = 0;
        for (int i = 0; i < route.points.length; i += 3) {
            if (kind((int) Math.floor(route.points[i]), (int) Math.floor(route.points[i + 1] + 0.3), (int) Math.floor(route.points[i + 2])) == WATER && wet++ % 6 == 0) {
                lost += " " + (int) route.points[i] + "," + (int) route.points[i + 1] + "," + (int) route.points[i + 2];
            }
            drops += i > 0 && route.points[i - 2] - route.points[i + 1] > 2.2 ? 1 : 0;
        }
        return new int[] {wet, drops};
    }

    // ---- khối nào đi qua được

    private static byte kind(BlockState state) {
        byte known = KINDS.getOrDefault(state, (byte) -1);
        if (known < 0) {
            known = classify(state);
            KINDS.put(state, known);
        }
        return known;
    }

    private static byte classify(BlockState s) {
        if (s.isAir()) {
            return AIR;
        }
        if (s.getFluidState().is(FluidTags.LAVA) || s.getBlock() instanceof BaseFireBlock || s.getBlock() instanceof CampfireBlock || s.is(Blocks.MAGMA_BLOCK) || s.is(Blocks.CACTUS) || s.is(Blocks.SWEET_BERRY_BUSH)) {
            return HURT;
        }
        if (s.getBlock() instanceof DoorBlock) {
            return s.is(Blocks.IRON_DOOR) && !s.getValue(DoorBlock.OPEN) ? RAIL : s.getValue(DoorBlock.FACING).getAxis() == net.minecraft.core.Direction.Axis.X ? DOOR_X : DOOR_Z;
        }
        if (s.getBlock() instanceof FenceGateBlock || s.getBlock() instanceof TrapDoorBlock && s.getValue(TrapDoorBlock.OPEN)) {
            return AIR;
        }
        if (s.is(BlockTags.CLIMBABLE)) {
            return CLIMB;
        }
        if (s.getBlock() instanceof LeavesBlock) {
            return RAIL;
        }
        VoxelShape shape;
        try {
            shape = s.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
        } catch (RuntimeException e) { // khối của mod khác cần cả thế giới mới biết hình dạng
            return SOLID;
        }
        if (shape.isEmpty() || shape.max(net.minecraft.core.Direction.Axis.Y) < 0.2) {
            return s.getFluidState().isEmpty() ? AIR : WATER;
        }
        boolean thin = shape.max(net.minecraft.core.Direction.Axis.X) - shape.min(net.minecraft.core.Direction.Axis.X) < 0.45 || shape.max(net.minecraft.core.Direction.Axis.Z) - shape.min(net.minecraft.core.Direction.Axis.Z) < 0.45;
        return thin || shape.max(net.minecraft.core.Direction.Axis.Y) > 1.01 ? RAIL : SOLID;
    }

    private LevelChunk chunk(int cx, int cz) {
        long key = ChunkPos.asLong(cx, cz);
        LevelChunk chunk = chunks.get(key);
        if (chunk == null && !chunks.containsKey(key)) {
            chunk = level == null ? null : level.getChunkSource().getChunk(cx, cz, ChunkStatus.FULL, false);
            chunks.put(key, chunk);
        }
        return chunk;
    }

    private byte kind(int x, int y, int z) {
        LevelChunk chunk = chunk(x >> 4, z >> 4);
        if (chunk != null) {
            return kind(chunk.getBlockState(at.set(x, y, z)));
        }
        Column column = columns.computeIfAbsent(ChunkPos.asLong(x >> 4, z >> 4), this::read);
        int i = (y - column.low) * 256 + ((x & 15) << 4 | z & 15);
        byte built = i >= 0 && i < column.kinds.length ? column.kinds[i] : -1;
        return built >= 0 ? built : y <= map.height(x, z) ? SOLID : y < WorldMap.SEA_LEVEL ? WATER : AIR;
    }

    /** Giải nén công trình của một chunk chưa hiện. */
    private Column read(long key) {
        int[] runs = BakedWorld.tile(ChunkPos.getX(key), ChunkPos.getZ(key)).runs();
        int low = 400, high = -400;
        for (int i = 0; i < runs.length; i += 3) {
            low = Math.min(low, runs[i + 1] >> 9);
            high = Math.max(high, (runs[i + 1] >> 9) + (runs[i + 1] & 511));
        }
        if (high < low) {
            return new Column(0, new byte[0]);
        }
        byte[] kinds = new byte[(high - low) * 256];
        Arrays.fill(kinds, (byte) -1);
        for (int i = 0; i < runs.length; i += 3) {
            byte kind = kind(BakedWorld.state(runs[i + 2]));
            for (int y = runs[i + 1] >> 9, n = runs[i + 1] & 511; n > 0; n--, y++) {
                kinds[(y - low) * 256 + runs[i]] = kind;
            }
        }
        for (int[] cell : Variants.cells(key)) { // cửa đóng mở theo cốt truyện: coi như sẽ mở
            int i = (cell[1] - low) * 256 + ((cell[0] & 15) << 4 | cell[2] & 15);
            byte off = kind(BakedWorld.state(cell[3])), on = kind(BakedWorld.state(cell[4]));
            if (i >= 0 && i < kinds.length && (off != SOLID && off != RAIL || on != SOLID && on != RAIL)) {
                kinds[i] = off == SOLID || off == RAIL ? on : off;
            }
        }
        return new Column(low, kinds);
    }

    private static boolean open(byte kind) {
        return kind == AIR || kind == WATER || kind == CLIMB || kind == DOOR_X || kind == DOOR_Z;
    }

    private static boolean sideways(byte kind, int dx, int dz) {
        return kind == DOOR_X && dz != 0 || kind == DOOR_Z && dx != 0;
    }

    private boolean fits(int x, int y, int z) {
        return open(kind(x, y, z)) && open(kind(x, y + 1, z));
    }

    private boolean stands(int x, int y, int z) {
        if (!fits(x, y, z)) {
            return false;
        }
        byte here = kind(x, y, z), below = kind(x, y - 1, z);
        return below == SOLID || here == WATER || here == CLIMB || below == CLIMB;
    }

    // ---- tìm đường từng khối

    private interface Goal {
        boolean reached(int x, int y, int z);
    }

    private final Long2IntOpenHashMap index = new Long2IntOpenHashMap();
    private long[] nodes = new long[4096];
    private float[] cost = new float[4096];
    private int[] from = new int[4096];
    private int count;
    private int[] heap = new int[4096];
    private float[] rank = new float[4096];
    private int heaped;

    private void push(int node, float value) {
        if (heaped == heap.length) {
            heap = Arrays.copyOf(heap, heaped * 2);
            rank = Arrays.copyOf(rank, heaped * 2);
        }
        int i = heaped++;
        while (i > 0 && rank[(i - 1) / 2] > value) {
            heap[i] = heap[(i - 1) / 2];
            rank[i] = rank[(i - 1) / 2];
            i = (i - 1) / 2;
        }
        heap[i] = node;
        rank[i] = value;
    }

    private int pop() {
        int top = heap[0], last = heap[--heaped];
        float value = rank[heaped];
        int i = 0;
        while (i * 2 + 1 < heaped) {
            int child = i * 2 + 1;
            if (child + 1 < heaped && rank[child + 1] < rank[child]) {
                child++;
            }
            if (rank[child] >= value) {
                break;
            }
            heap[i] = heap[child];
            rank[i] = rank[child];
            i = child;
        }
        heap[i] = last;
        rank[i] = value;
        return top;
    }

    private float guess(int x, int y, int z, Vec3 to) {
        return to == null ? 0 : (float) (Math.hypot(x + 0.5 - to.x, z + 0.5 - to.z) + Math.abs(y - to.y) * 0.6) * 1.15f;
    }

    private void visit(int parent, float base, int x, int y, int z, float step, Vec3 to) {
        long key = BlockPos.asLong(x, y, z);
        float now = base + step;
        int id = index.getOrDefault(key, -1);
        if (id < 0) {
            if (count == nodes.length) {
                nodes = Arrays.copyOf(nodes, count * 2);
                cost = Arrays.copyOf(cost, count * 2);
                from = Arrays.copyOf(from, count * 2);
            }
            id = count++;
            index.put(key, id);
            nodes[id] = key;
        } else if (now >= cost[id] - 1e-4f) {
            return;
        }
        cost[id] = now;
        from[id] = parent;
        push(id, now + guess(x, y, z, to));
    }

    /** Sát tường, sát gốc cây thì đắt hơn chút, để vệt đi giữa lối cho dễ bước. */
    private float tight(int x, int y, int z) {
        float sum = 0;
        for (int i = 0; i < 4; i++) {
            sum += open(kind(x + SIDES[i][0], y + 1, z + SIDES[i][1])) ? 0 : 0.35f;
        }
        return sum;
    }

    private static final int[][] SIDES = {{1, 0}, {0, 1}, {-1, 0}, {0, -1}, {1, 1}, {-1, 1}, {-1, -1}, {1, -1}};

    /** @param drop rơi xuống nhiều nhất mấy khối; tìm ngược từ đích ra thì để 1, vì lên lại không được */
    private List<int[]> search(int[] start, Goal goal, Vec3 to, int drop, int limit) {
        index.clear();
        count = heaped = 0;
        visit(-1, 0, start[0], start[1], start[2], 0, to);
        boolean[] closed = new boolean[limit + 64];
        int done = 0;
        while (heaped > 0 && done < limit) {
            int id = pop();
            if (id < closed.length && closed[id]) {
                continue;
            }
            if (id < closed.length) {
                closed[id] = true;
            }
            done++;
            int x = BlockPos.getX(nodes[id]), y = BlockPos.getY(nodes[id]), z = BlockPos.getZ(nodes[id]);
            if (goal.reached(x, y, z)) {
                List<int[]> path = new ArrayList<>();
                for (int i = id; i >= 0; i = from[i]) {
                    path.add(0, new int[] {BlockPos.getX(nodes[i]), BlockPos.getY(nodes[i]), BlockPos.getZ(nodes[i])});
                }
                return path;
            }
            float base = cost[id];
            byte here = kind(x, y, z), below = kind(x, y - 1, z);
            boolean roof = !open(kind(x, y + 2, z));
            byte over = kind(x, y + 1, z); // khỏi mặt nước thì không trèo tiếp vào không khí được, bờ cao hơn một khối là phải vòng
            if ((here == CLIMB || here == WATER && (over == WATER || over == CLIMB)) && !roof) {
                visit(id, base, x, y + 1, z, 1.3f, to);
            }
            if (below == CLIMB || below == WATER) {
                visit(id, base, x, y - 1, z, 1.3f, to);
            }
            boolean[] side = new boolean[4];
            for (int i = 0; i < 8; i++) {
                int dx = SIDES[i][0], dz = SIDES[i][1];
                float step = i < 4 ? 1 : 1.42f;
                if (i >= 4 && !(side[i - 4] && side[(i - 3) % 4])) { // đi chéo thì hai góc bên phải trống
                    continue;
                }
                if (sideways(here, dx, dz) || sideways(kind(x + dx, y, z + dz), dx, dz)) {
                    continue;
                }
                if (fits(x + dx, y, z + dz)) {
                    if (i < 4) {
                        side[i] = true;
                    }
                    int b = y;
                    while (b > y - drop && kind(x + dx, b, z + dz) == AIR && open(kind(x + dx, b - 1, z + dz))) {
                        b--;
                    }
                    if (stands(x + dx, b, z + dz)) {
                        float wet = kind(x + dx, b, z + dz) == WATER ? 3.5f : open(kind(x + dx, b + 2, z + dz)) ? 0 : 2.5f; // tránh chỗ thấp phải chui
                        visit(id, base, x + dx, b, z + dz, step + (y - b) * 0.7f + wet + tight(x + dx, b, z + dz), to);
                    } else if (i < 4 && !roof && here != WATER && fits(x + 2 * dx, y, z + 2 * dz)) { // nhảy qua một ô hổng hoặc hàng rào thấp hơn chân
                        int land = stands(x + 2 * dx, y, z + 2 * dz) ? y : y - 1;
                        if (stands(x + 2 * dx, land, z + 2 * dz)) {
                            visit(id, base, x + 2 * dx, land, z + 2 * dz, 6, to);
                        }
                    }
                } else if (i < 4 && !roof && kind(x + dx, y, z + dz) == SOLID && fits(x + dx, y + 1, z + dz)) {
                    visit(id, base, x + dx, y + 1, z + dz, 1.8f + tight(x + dx, y + 1, z + dz), to);
                }
            }
        }
        return null;
    }

    /** Các ô đứng được quanh điểm này, gần trước. */
    private List<int[]> feet(Vec3 p, int reach) {
        int x = (int) Math.floor(p.x), y = (int) Math.floor(p.y + 0.2), z = (int) Math.floor(p.z);
        List<int[]> out = new ArrayList<>();
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                for (int dy = 2; dy >= -4; dy--) {
                    if (stands(x + dx, y + dy, z + dz)) {
                        out.add(new int[] {x + dx, y + dy, z + dz, dx * dx + dz * dz + dy * dy * (dy > 0 ? 3 : 1)});
                    }
                }
            }
        }
        out.sort(java.util.Comparator.comparingInt(q -> q[3]));
        return out;
    }

    /** Ô đứng được gần nhất mà không bị vây kín, kẻo kẹt trong một góc chỉ vừa một người. */
    private int[] foot(Vec3 p, int reach) {
        List<int[]> feet = feet(p, reach);
        for (int i = 0; i < feet.size() && i < 40; i++) {
            int[] here = feet.get(i);
            if (search(here, (x, y, z) -> Math.abs(x - here[0]) + Math.abs(z - here[2]) > 6, null, 3, 400) != null) {
                return here;
            }
        }
        return feet.isEmpty() ? null : feet.get(0);
    }

    private int ground(int x, int z) {
        return Math.max(map.height(x, z), WorldMap.SEA_LEVEL - 1);
    }

    /** Ngoài trời và sát mặt đất: nóc tháp thì không tính, vì từ đó còn phải leo xuống. */
    private boolean outdoors(int x, int y, int z) {
        return y > ground(x, z) - 1 && BakedWorld.top(x, z) <= y && y - Math.max(ground(x, z), surface(x, z)) < 4;
    }

    /** Lối ra ngoài trời gần nhất từ một chỗ trong nhà hoặc dưới hầm. */
    private int[] exit(int[] start, int drop) {
        if (outdoors(start[0], start[1], start[2])) {
            return start;
        }
        List<int[]> path = search(start, this::outdoors, null, drop, 160_000);
        if (path == null) {
            lost = "loi ra " + reach(start);
        }
        return path == null ? null : path.get(path.size() - 1);
    }

    /** Vì sao lần tìm vừa rồi hỏng, chỉ để kiểm tra. */
    String lost = "";

    private String reach(int[] start) {
        int[] low = start.clone(), high = start.clone();
        for (int i = 0; i < count; i++) {
            int[] p = {BlockPos.getX(nodes[i]), BlockPos.getY(nodes[i]), BlockPos.getZ(nodes[i])};
            for (int k = 0; k < 3; k++) {
                low[k] = Math.min(low[k], p[k]);
                high[k] = Math.max(high[k], p[k]);
            }
        }
        return Arrays.toString(start) + " " + count + " o, " + Arrays.toString(low) + " " + Arrays.toString(high);
    }

    // ---- tìm đường xa trên lưới thô

    private int surface(int x, int z) {
        int land = map.height(x, z), top = BakedWorld.top(x, z);
        return top > land && (land < WorldMap.SEA_LEVEL || top <= land + 1) ? top : land;
    }

    /** Độ cao mặt đi được sau khi đi hết đoạn mà {@link #leg} vừa tính. */
    private int landed;

    /** Mặt nước coi như một mặt phẳng để bơi. */
    private int floor(int x, int z) {
        return Math.max(map.height(x, z), WorldMap.SEA_LEVEL - 2);
    }

    /**
     * Giá đi thẳng từ cột này sang cột kia, bắt đầu ở độ cao {@code before}. Mỗi cột có hai mặt để đứng: mặt đất và nóc công trình
     * (sàn cầu). Chọn mặt gần độ cao đang đi hơn, nên lên được cầu từ đầu cầu mà không nhảy lên từ gầm cầu.
     */
    private float leg(int x0, int z0, int x1, int z1, int before) {
        int n = Math.max(1, Math.max(Math.abs(x1 - x0), Math.abs(z1 - z0)));
        float sum = 0;
        for (int i = 1; i <= n; i++) {
            int x = x0 + Math.round((x1 - x0) * i / (float) n), z = z0 + Math.round((z1 - z0) * i / (float) n);
            int land = map.height(x, z), low = floor(x, z), top = BakedWorld.top(x, z), now = low;
            float step = 1;
            if (top > land && Math.abs(top - before) <= Math.abs(low - before)) {
                now = top;
            } else if (land < WorldMap.SEA_LEVEL - 1) {
                step += 5;
            } else if (top > land + 1) {
                step += blocked(x, land, z) ? 22 : 0.5f; // tường nhà, tường thành thì vòng; cổng, mái hiên thì đi dưới được
            } else if (top == land + 1) {
                if (kind(x, top, z) == RAIL) { // hàng rào, tường thấp
                    step += 14;
                } else if (kind(x, top, z) == SOLID) {
                    now = top;
                }
            }
            if (map.biomeIndex(x, z) == ROAD && step == 1) {
                step = 0.62f;
            }
            if (now - before > 1) {
                step += (now - before - 1) * 9 + (before == WorldMap.SEA_LEVEL - 2 ? 25 : 0); // từ dưới nước thì không với tới bờ cao
            } else if (before - now > 3) {
                step += (before - now - 3) * 7;
            } else {
                step += Math.abs(now - before) * 0.35f;
            }
            if (map.barrier(x, z)) {
                step += 30;
            }
            sum += step;
            before = now;
        }
        landed = before;
        return sum * (float) Math.hypot(x1 - x0, z1 - z0) / n;
    }

    private static final int ROAD = WorldMap.get().biomes().indexOf("vaeloria:road");

    /** Ngay trên mặt đất của cột này có khối chắn người không. */
    private boolean blocked(int x, int land, int z) {
        return !open(kind(x, land + 1, z)) && !(kind(x, land + 1, z) == SOLID && open(kind(x, land + 2, z)) && open(kind(x, land + 3, z))) || !open(kind(x, land + 2, z)) && !open(kind(x, land + 3, z));
    }

    private final Long2IntOpenHashMap middles = new Long2IntOpenHashMap();

    /** Cột đại diện cho một ô lưới thô: giữa ô, hoặc chỗ có sàn cầu nếu giữa ô là nước. Trả về chỉ số 0..15 trong ô. */
    private int spot(int cell) {
        int known = middles.getOrDefault((long) cell, -1);
        if (known >= 0) {
            return known;
        }
        int x = cell % GRID * CELL - WorldMap.HALF, z = cell / GRID * CELL - WorldMap.HALF, half = CELL / 2, best = half * CELL + half;
        if (map.height(x + half, z + half) < WorldMap.SEA_LEVEL - 1 && !BakedWorld.built(x + half, z + half)) {
            for (int i = 0, near = 99; i < CELL * CELL; i++) {
                int dx = i / CELL, dz = i % CELL, off = (dx - half) * (dx - half) + (dz - half) * (dz - half);
                if (off < near && BakedWorld.top(x + dx, z + dz) >= WorldMap.SEA_LEVEL - 1 && kind(x + dx, BakedWorld.top(x + dx, z + dz), z + dz) == SOLID) {
                    near = off;
                    best = i;
                }
            }
        }
        int mid = map.height(x + half, z + half);
        if (mid >= WorldMap.SEA_LEVEL - 1 && BakedWorld.top(x + half, z + half) > mid + 1 && blocked(x + half, mid, z + half)) { // giữa ô là tường: lấy cột trống gần nhất, có thể là lối cổng
            for (int i = 0, near = 99; i < CELL * CELL; i++) {
                int dx = i / CELL, dz = i % CELL, off = (dx - half) * (dx - half) + (dz - half) * (dz - half), land = map.height(x + dx, z + dz);
                if (off < near && Math.abs(land - mid) < 3 && !blocked(x + dx, land, z + dz)) {
                    near = off;
                    best = i;
                }
            }
        }
        middles.put((long) cell, best);
        return best;
    }

    private int spotX(int cell) {
        return cell % GRID * CELL - WorldMap.HALF + spot(cell) / CELL;
    }

    private int spotZ(int cell) {
        return cell / GRID * CELL - WorldMap.HALF + spot(cell) % CELL;
    }

    /** Các điểm giữa ô từ đầu tới cuối, hoặc null. Mỗi ô có hai nút: đi dưới đất và đi trên nóc công trình, ví dụ trên cầu. */
    private List<int[]> coarse(int[] a, int[] b) {
        int gx = cell(b[0]), gz = cell(b[2]), goal = gz * GRID + gx;
        float[] best = new float[GRID * GRID * 2];
        int[] back = new int[GRID * GRID * 2];
        short[] high = new short[GRID * GRID * 2];
        boolean[] closed = new boolean[GRID * GRID * 2];
        Arrays.fill(best, Float.MAX_VALUE);
        heaped = 0;
        int start = (cell(a[2]) * GRID + cell(a[0])) * 2;
        best[start] = 0;
        back[start] = -1;
        high[start] = (short) (a[1] - 1);
        push(start, 0);
        int spare = -1;
        while (heaped > 0) {
            int id = pop();
            if (closed[id]) {
                continue;
            }
            closed[id] = true;
            int here = id / 2, x = here % GRID, z = here / GRID;
            if (spare >= 0 && best[id] > best[spare] + 80) { // đã tới đích nhưng ở mặt khác, tìm thêm một quãng không thấy thì thôi
                break;
            }
            if (here == goal) {
                spare = spare < 0 ? id : spare;
                if (Math.abs(high[id] + 1 - b[1]) < 4) {
                    spare = id;
                    break;
                }
            }
            for (int[] side : SIDES) {
                int nx = x + side[0], nz = z + side[1], next = nz * GRID + nx;
                if (nx < 0 || nz < 0 || nx >= GRID || nz >= GRID || closed[next * 2] && closed[next * 2 + 1]) {
                    continue;
                }
                float now = best[id] + leg(spotX(here), spotZ(here), spotX(next), spotZ(next), high[id]);
                int to = next * 2 + (landed > floor(spotX(next), spotZ(next)) + 1 ? 1 : 0);
                if (!closed[to] && now < best[to]) {
                    best[to] = now;
                    back[to] = id;
                    high[to] = (short) landed;
                    push(to, now + (float) Math.hypot(nx - gx, nz - gz) * CELL * 0.68f);
                }
            }
        }
        if (spare < 0) {
            return null;
        }
        List<int[]> path = new ArrayList<>();
        for (int i = spare; i >= 0; i = back[i]) {
            path.add(new int[] {spotX(i / 2), high[i] + 1, spotZ(i / 2)});
        }
        java.util.Collections.reverse(path);
        path.set(0, a);
        path.set(path.size() - 1, b);
        return path;
    }

    private static int cell(int v) {
        return Math.max(0, Math.min(GRID - 1, (v + WorldMap.HALF) / CELL));
    }

    // ---- ghép lại

    /** {@code points} là x, y, z nối tiếp. {@code whole}: đường đã tới tận đích. {@code far} là đường thô để lần sau khỏi tìm lại. */
    record Route(double[] points, boolean whole, List<int[]> far) {}

    private List<int[]> near(int[] a, int[] b, int limit) {
        return search(a, (x, y, z) -> Math.abs(x - b[0]) + Math.abs(z - b[2]) <= 1 && Math.abs(y - b[1]) < 2, far(b), 3, limit);
    }

    /** @param known đường thô của lần trước tới cùng đích, hoặc null */
    Route find(Vec3 me, Vec3 to, List<int[]> known) {
        int[] a = foot(me, 2);
        if (a == null) {
            return null;
        }
        int[] b = known != null && me.distanceTo(to) >= 110 ? null : foot(to, 3);
        if (me.distanceTo(to) < 110 && b != null) {
            List<int[]> path = near(a, b, 70_000);
            if (path != null) {
                return new Route(smooth(path), true, null);
            }
        }
        List<int[]> far = known;
        int i = far == null ? -1 : nearest(far, a);
        if (i < 0 || distance(far.get(i), a) > 26) {
            b = b == null ? foot(to, 3) : b;
            int[] out = exit(a, 3), in = b == null ? null : exit(b, 1);
            if (out == null || in == null) {
                return null;
            }
            far = coarse(out, in);
            if (far == null) {
                return null;
            }
            i = nearest(far, a);
        }
        // Chọn một điểm phía trước, trong vùng đã hiện khối thật, rồi dò từng khối tới đó.
        for (int ahead : new int[] {12, 8, 16, 5}) {
            int j = Math.min(far.size() - 1, i + ahead);
            int[] p = far.get(j);
            while (level != null && j > i + 1 && chunk(p[0] >> 4, p[2] >> 4) == null) {
                p = far.get(--j);
            }
            if (j <= i && far.size() > 1) {
                continue;
            }
            Vec3 stop = far(p);
            List<int[]> path = search(a, (x, y, z) -> close(x, y, z, stop), stop, 3, 45_000);
            if (path != null) {
                return new Route(smooth(path), false, far);
            }
            lost = "toi " + Arrays.toString(p) + " tu " + reach(a);
        }
        return new Route(null, false, far);
    }

    private static Vec3 far(int[] p) {
        return new Vec3(p[0] + 0.5, p[1], p[2] + 0.5);
    }

    private static boolean close(int x, int y, int z, Vec3 to) {
        return Math.hypot(x + 0.5 - to.x, z + 0.5 - to.z) < 3.2 && Math.abs(y - to.y) < 6;
    }

    private static double distance(int[] p, int[] q) {
        return Math.hypot(p[0] - q[0], p[2] - q[2]);
    }

    private static int nearest(List<int[]> path, int[] p) {
        int best = 0;
        for (int i = 1; i < path.size(); i++) {
            if (distance(path.get(i), p) < distance(path.get(best), p)) {
                best = i;
            }
        }
        return best;
    }

    /** Bớt góc gãy, rồi đặt từng điểm lên đúng mặt đất. */
    private double[] smooth(List<int[]> path) {
        int n = path.size();
        double[] out = new double[n * 3];
        for (int i = 0; i < n; i++) {
            int[] p = path.get(i);
            double x = 0, z = 0, weight = 0;
            for (int j = Math.max(0, i - 2); j <= Math.min(n - 1, i + 2); j++) {
                double k = 3 - Math.abs(i - j);
                x += path.get(j)[0] * k;
                z += path.get(j)[2] * k;
                weight += k;
            }
            x = x / weight + 0.5;
            z = z / weight + 0.5;
            for (int j = Math.max(0, i - 1); j <= Math.min(n - 1, i + 1); j++) { // ngay trước và sau cửa thì đi đúng giữa, kẻo quệt cánh
                byte kind = kind(path.get(j)[0], path.get(j)[1], path.get(j)[2]);
                if (kind == DOOR_X || kind == DOOR_Z) {
                    x = p[0] + 0.5;
                    z = p[2] + 0.5;
                }
            }
            for (int j = 0; j < 4; j++) { // cắt góc mà vướng tường thì giữ đúng giữa ô
                if (!fits((int) Math.floor(x + (j % 2 == 0 ? 0.3 : -0.3)), p[1], (int) Math.floor(z + (j < 2 ? 0.3 : -0.3)))) {
                    x = p[0] + 0.5;
                    z = p[2] + 0.5;
                    break;
                }
            }
            out[i * 3] = x;
            out[i * 3 + 1] = p[1] + lift(p);
            out[i * 3 + 2] = z;
        }
        return out;
    }

    /** Khối dưới chân là bậc nửa khối thì hạ xuống nửa khối. */
    private double lift(int[] p) {
        LevelChunk chunk = chunk(p[0] >> 4, p[2] >> 4);
        if (chunk == null || kind(p[0], p[1], p[2]) != AIR) {
            return 0;
        }
        BlockPos below = new BlockPos(p[0], p[1] - 1, p[2]);
        VoxelShape shape = chunk.getBlockState(below).getCollisionShape(level, below);
        return shape.isEmpty() ? 0 : Math.min(0, shape.max(net.minecraft.core.Direction.Axis.Y) - 1);
    }
}
