package io.github.ducklearnit.vaeloria.magic;

import io.github.ducklearnit.vaeloria.core.Element;
import io.github.ducklearnit.vaeloria.npc.NpcData;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Nơi đang đứng làm phép mạnh lên hay yếu đi, tối đa một phần tám. */
public final class Affinity {
    private static final float GOOD = 1.12f;
    private static final float BAD = 0.9f;
    /** Chỗ Vân Mạch nổi gần mặt đất: hồi mana nhanh gấp đôi. */
    private static final List<String> VEINS = List.of("doi_bia_reu", "gieng_co", "dinh_huong", "shrine", "shrine_dongvang", "shrine_benlieu", "shrine_bachthanh");

    private Affinity() {}

    public static boolean vein(ServerPlayer player) {
        if (!io.github.ducklearnit.vaeloria.world.Continent.is(player.level())) {
            return false;
        }
        for (String name : VEINS) {
            Vec3 at = NpcData.position(name);
            if (at != null && at.distanceToSqr(player.position()) < 14 * 14) {
                return true;
            }
        }
        return false;
    }

    public static float of(ServerPlayer player, Element element) {
        ServerLevel level = player.serverLevel();
        BlockPos pos = player.blockPosition();
        Biome biome = level.getBiome(pos).value();
        boolean sky = level.canSeeSky(pos.above()), day = level.isDay(), rain = level.isRaining() && sky;
        boolean cold = biome.coldEnoughToSnow(pos), hot = biome.getBaseTemperature() > 1.4f;
        return switch (element) {
            case FIRE -> rain || player.isInWater() ? BAD : hot || near(level, pos, 4, s -> s.is(BlockTags.CAMPFIRES) || s.is(Blocks.FURNACE) || s.is(Blocks.BLAST_FURNACE) || s.is(Blocks.LAVA)) ? GOOD : 1;
            case ICE -> hot ? BAD : cold || !day && sky ? GOOD : 1;
            case WIND -> !sky ? BAD : pos.getY() > 95 ? GOOD : 1;
            case WATER -> hot ? BAD : rain || near(level, pos, 5, s -> s.getFluidState().is(FluidTags.WATER)) ? GOOD : 1;
            case EARTH -> !player.onGround() ? BAD : near(level, pos, 3, s -> s.is(BlockTags.BASE_STONE_OVERWORLD)) ? GOOD : 1;
            case WOOD -> cold || hot ? BAD : near(level, pos, 6, s -> s.is(BlockTags.LOGS) || s.is(BlockTags.LEAVES)) ? GOOD : 1;
            case THUNDER -> level.isThundering() && sky ? GOOD : hot ? BAD : 1;
            case LIGHT -> day && sky || level.getMaxLocalRawBrightness(pos) > 11 ? GOOD : level.getMaxLocalRawBrightness(pos) < 4 ? BAD : 1;
        };
    }

    private static boolean near(ServerLevel level, BlockPos pos, int r, java.util.function.Predicate<BlockState> test) {
        return BlockPos.betweenClosedStream(pos.offset(-r, -2, -r), pos.offset(r, 3, r)).anyMatch(p -> test.test(level.getBlockState(p)));
    }
}
