package io.github.ducklearnit.vaeloria.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import io.github.ducklearnit.vaeloria.Vaeloria;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.IdentityHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import org.lwjgl.opengl.GL11;

/**
 * Mặt đất nhìn từ trên xuống, mỗi khối một điểm ảnh, lấy màu từ chính khối quanh người chơi. Ảnh 256x256 cuộn vòng: đi tới đâu chỉ vẽ lại
 * khu mới tới đó. Chỗ chưa tải để trong suốt, bên dưới là tờ bản đồ vẽ sẵn.
 */
final class Terrain {
    static final ResourceLocation TEXTURE = Vaeloria.id("live/minimap");
    static final int SIZE = 256;
    private static final int SLOTS = SIZE / 16, REACH = 5, WIDE = REACH * 2 + 1;
    private static final int NEW_PER_TICK = 4;
    private static final long NONE = Long.MIN_VALUE;
    private static final long[] DRAWN = new long[SLOTS * SLOTS];
    /** Màu trung bình của mặt trên khối và số thứ tự màu nhuộm theo vùng (-1 là không nhuộm). */
    private static final Map<BlockState, int[]> COLORS = new IdentityHashMap<>();
    private static final RandomSource RANDOM = RandomSource.create(0);
    private static DynamicTexture texture;
    private static Level level;
    private static int ticked = -1, turn;

    private Terrain() {}

    static void reset() {
        COLORS.clear();
        Arrays.fill(DRAWN, NONE);
        level = null;
    }

    /** Mỗi tick vẽ vài khu còn thiếu và vẽ lại một khu cũ, để nhà mới dựng hay cây bị chặt cũng hiện ra. */
    static void update(Minecraft mc) {
        if (mc.level == null || mc.player == null || ticked == mc.player.tickCount && level == mc.level) {
            return;
        }
        ticked = mc.player.tickCount;
        if (texture == null) {
            texture = new DynamicTexture(SIZE, SIZE, true);
            mc.getTextureManager().register(TEXTURE, texture);
            texture.bind();
            GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_REPEAT);
            GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_REPEAT);
        }
        if (level != mc.level) {
            level = mc.level;
            Arrays.fill(DRAWN, NONE);
            texture.getPixels().fillRect(0, 0, SIZE, SIZE, 0);
            texture.upload();
        }
        ChunkPos at = mc.player.chunkPosition();
        int left = NEW_PER_TICK;
        for (int ring = 0; ring <= REACH; ring++) {
            for (int dx = -ring; dx <= ring; dx++) {
                for (int dz = -ring; dz <= ring; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) == ring) {
                        int cx = at.x + dx, cz = at.z + dz, slot = slot(cx, cz);
                        if (DRAWN[slot] != ChunkPos.asLong(cx, cz)) {
                            if (level.hasChunk(cx, cz)) {
                                if (left-- > 0) {
                                    paint(mc, cx, cz);
                                }
                            } else if (DRAWN[slot] != NONE) { // ô này còn giữ hình của nơi khác
                                texture.getPixels().fillRect((cx & SLOTS - 1) * 16, (cz & SLOTS - 1) * 16, 16, 16, 0);
                                send(cx, cz);
                                DRAWN[slot] = NONE;
                            }
                        }
                    }
                }
            }
        }
        if (left == NEW_PER_TICK) {
            turn = (turn + 1) % (WIDE * WIDE);
            int cx = at.x + turn % WIDE - REACH, cz = at.z + turn / WIDE - REACH;
            if (level.hasChunk(cx, cz)) {
                paint(mc, cx, cz);
            }
        }
    }

    private static int slot(int cx, int cz) {
        return (cz & SLOTS - 1) * SLOTS + (cx & SLOTS - 1);
    }

    private static void send(int cx, int cz) {
        int x = (cx & SLOTS - 1) * 16, y = (cz & SLOTS - 1) * 16;
        texture.bind();
        texture.getPixels().upload(0, x, y, x, y, 16, 16, false, false);
    }

    private static int height(int x, int z, int other) {
        return level.hasChunk(x >> 4, z >> 4) ? level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) : other;
    }

    private static void paint(Minecraft mc, int cx, int cz) {
        LevelChunk chunk = level.getChunk(cx, cz);
        NativeImage image = texture.getPixels();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int[] rgb = new int[3], under = new int[3];
        int floor = level.getMinBuildHeight();
        for (int i = 0; i < 256; i++) {
            int x = (cx << 4) + (i & 15), z = (cz << 4) + (i >> 4), y = chunk.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
            BlockState state = chunk.getBlockState(pos.set(x, y, z));
            BlockState flower = null;
            while (y > floor && (state.isAir() || state.getBlock() instanceof BushBlock && !(state.getBlock() instanceof CropBlock))) {
                if (state.is(BlockTags.FLOWERS)) {
                    flower = state;
                }
                state = chunk.getBlockState(pos.set(x, --y, z));
            }
            float shade;
            color(mc, state, pos, rgb);
            if (state.getFluidState().is(FluidTags.WATER)) {
                int tint = mc.getBlockColors().getColor(net.minecraft.world.level.block.Blocks.WATER.defaultBlockState(), level, pos, 0), deep = 0;
                BlockState bed = state;
                while (deep < 12 && y > floor && bed.getFluidState().is(FluidTags.WATER)) {
                    bed = chunk.getBlockState(pos.set(x, --y, z));
                    deep++;
                }
                color(mc, bed, pos, under);
                float clear = 0.5f * (1 - deep / 13f), dark = 1.05f - deep * 0.025f;
                for (int c = 0; c < 3; c++) {
                    rgb[c] = (int) (((tint >> 16 - c * 8 & 255) * (1 - clear) + under[c] * clear) * dark);
                }
                shade = 1;
            } else {
                if (flower != null) {
                    color(mc, flower, pos, under);
                    for (int c = 0; c < 3; c++) {
                        rgb[c] = (rgb[c] + under[c]) / 2;
                    }
                }
                // Nắng từ tây bắc: sườn hướng nắng sáng lên, chỗ thấp nép sau mái nhà hay tán cây có bóng đổ.
                int top = height(x, z, y + 1), west = height(x - 1, z, top), north = height(x, z - 1, top);
                shade = 1.08f + Mth.clamp((top * 2 - west - north) * 0.05f, -0.18f, 0.16f);
                if (height(x - 1, z - 1, top) - top >= 2 || height(x - 2, z - 2, top) - top >= 3) {
                    shade *= 0.74f;
                }
            }
            shade *= 0.98f + ((x * 31 ^ z * 17) & 3) * 0.013f;
            int packed = 0xFF000000;
            for (int c = 0; c < 3; c++) {
                packed |= Mth.clamp((int) (rgb[c] * shade), 0, 255) << c * 8; // NativeImage xếp ABGR
            }
            image.setPixelRGBA(x & SIZE - 1, z & SIZE - 1, packed);
        }
        send(cx, cz);
        DRAWN[slot(cx, cz)] = ChunkPos.asLong(cx, cz);
    }

    private static void color(Minecraft mc, BlockState state, BlockPos pos, int[] out) {
        int[] base = COLORS.computeIfAbsent(state, s -> average(mc, s, pos));
        int tint = base[1] < 0 ? -1 : mc.getBlockColors().getColor(state, level, pos, base[1]);
        for (int c = 0; c < 3; c++) {
            int part = base[0] >> 16 - c * 8 & 255;
            out[c] = tint == -1 ? part : part * (tint >> 16 - c * 8 & 255) / 255;
        }
    }

    private static int[] average(Minecraft mc, BlockState state, BlockPos pos) {
        int plain = state.getMapColor(level, pos).col;
        try {
            BakedModel model = mc.getBlockRenderer().getBlockModel(state);
            List<BakedQuad> quads = model.getQuads(state, Direction.UP, RANDOM);
            if (quads.isEmpty()) {
                quads = model.getQuads(state, null, RANDOM);
            }
            BakedQuad quad = quads.isEmpty() ? null : quads.get(0);
            SpriteContents sprite = (quad == null ? model.getParticleIcon() : quad.getSprite()).contents();
            long r = 0, g = 0, b = 0, n = 0;
            for (int x = 0; x < sprite.width(); x++) {
                for (int y = 0; y < sprite.height(); y++) {
                    int p = sprite.originalImage.getPixelRGBA(x, y);
                    if (p >>> 24 > 100) {
                        r += p & 255;
                        g += p >> 8 & 255;
                        b += p >> 16 & 255;
                        n++;
                    }
                }
            }
            return n == 0 ? new int[] {plain, -1} : new int[] {(int) (r / n) << 16 | (int) (g / n) << 8 | (int) (b / n), quad != null && quad.isTinted() ? quad.getTintIndex() : -1};
        } catch (RuntimeException e) { // mod khác giấu ảnh gốc hay có model lạ thì dùng màu bản đồ của game
            return new int[] {plain, -1};
        }
    }
}
