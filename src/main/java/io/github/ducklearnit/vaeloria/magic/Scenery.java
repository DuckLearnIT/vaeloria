package io.github.ducklearnit.vaeloria.magic;

import io.github.ducklearnit.vaeloria.block.BurntPlantBlock;
import io.github.ducklearnit.vaeloria.block.SpellIceBlock;
import io.github.ducklearnit.vaeloria.combat.Strike;
import io.github.ducklearnit.vaeloria.core.Element;
import io.github.ducklearnit.vaeloria.mob.RpgMob;
import io.github.ducklearnit.vaeloria.registry.ModBlocks;
import io.github.ducklearnit.vaeloria.rules.WorldRules;
import io.github.ducklearnit.vaeloria.story.Travel;
import io.github.ducklearnit.vaeloria.world.Continent;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Cảnh vật ăn theo phép: lửa đốt cỏ rồi lan, băng làm đông mặt nước. Khối nào đổi cũng tự trở lại, và không đổi gì trong làng, công trình hay địa danh. */
public final class Scenery {
    private static final int MAX = 7;

    private Scenery() {}

    /** Được đổi tạm khối ở đây không. */
    public static boolean free(ServerLevel level, BlockPos pos) {
        if (level.dimension() != Level.OVERWORLD) {
            return false;
        }
        if (!Continent.is(level)) {
            return true;
        }
        if (WorldRules.locked(pos)) {
            return false;
        }
        Vec3 at = Vec3.atCenterOf(pos);
        return Travel.LANDMARKS.values().stream().noneMatch(mark -> mark.contains(at));
    }

    static void touch(Weave w, Vec3 at, double radius) {
        boolean fire = w.element == Element.FIRE || w.spell.other() == Element.FIRE, ice = w.element == Element.ICE || w.spell.other() == Element.ICE;
        if (ice) {
            freeze(w.level(), at, radius);
        }
        if (ice || w.element == Element.WATER || w.spell.other() == Element.WATER) {
            douse(w.level(), at, radius);
        } else if (fire) {
            burn(w.level(), at, radius);
        }
    }

    /** Lửa chạm đất: cỏ trong nửa trong của vùng nổ bén lửa rồi tự lan. */
    private static void burn(ServerLevel level, Vec3 at, double radius) {
        int r = (int) Math.ceil(Math.min(MAX, radius) * 0.6);
        BlockPos middle = BlockPos.containing(at);
        for (BlockPos pos : BlockPos.betweenClosed(middle.offset(-r, -2, -r), middle.offset(r, 2, r))) {
            if (pos.distSqr(middle) <= r * r + 2) {
                light(level, pos, 3);
            }
        }
    }

    private static boolean light(ServerLevel level, BlockPos pos, int reach) {
        BlockState state = level.getBlockState(pos);
        int plant = BurntPlantBlock.plant(state);
        if (plant < 0 || state.hasProperty(DoublePlantBlock.HALF) && state.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.UPPER || level.isRainingAt(pos.above()) || !free(level, pos)) {
            return false;
        }
        ((BurntPlantBlock) ModBlocks.BURNT_PLANT.get()).light(level, pos.immutable(), plant, Math.max(0, reach));
        return true;
    }

    /** Đốm lửa thật ở chỗ sét đánh. Không lan, không đốt khối nào, vài giây là tắt. */
    static void ignite(ServerLevel level, Vec3 at) {
        BlockPos middle = BlockPos.containing(at);
        int lit = 0;
        for (BlockPos pos : BlockPos.betweenClosed(middle.offset(-1, -1, -1), middle.offset(1, 1, 1))) {
            if (lit < 5 && level.getBlockState(pos).isAir() && level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), net.minecraft.core.Direction.UP) && !level.isRainingAt(pos) && free(level, pos)
                    && (pos.equals(middle) || level.random.nextFloat() < 0.5f)) {
                level.setBlock(pos, ModBlocks.SPELL_FIRE.get().defaultBlockState(), 2);
                lit++;
            }
        }
    }

    public static void spread(ServerLevel level, BlockPos from, int reach) {
        if (reach < 0) {
            return;
        }
        for (BlockPos pos : BlockPos.betweenClosed(from.offset(-1, -1, -1), from.offset(1, 1, 1))) {
            if (level.random.nextFloat() < 0.7f) {
                light(level, pos, reach);
            }
        }
    }

    private static void douse(ServerLevel level, Vec3 at, double radius) {
        int r = (int) Math.ceil(Math.min(MAX, radius));
        BlockPos middle = BlockPos.containing(at);
        for (BlockPos pos : BlockPos.betweenClosed(middle.offset(-r, -2, -r), middle.offset(r, 2, r))) {
            BlockState state = level.getBlockState(pos);
            if (BurntPlantBlock.burning(state)) {
                ((BurntPlantBlock) state.getBlock()).douse(state, level, pos.immutable());
            }
        }
    }

    public static void chill(ServerLevel level, Vec3 at) {
        freeze(level, at, 1.6);
    }

    /** Mặt nước đứng trong vùng đông lại. {@code at} có thể nằm dưới đáy sông. */
    static void freeze(ServerLevel level, Vec3 at, double radius) {
        double r = Math.min(MAX, radius);
        int reach = (int) Math.ceil(r), cx = BlockPos.containing(at).getX(), cz = BlockPos.containing(at).getZ(), cy = BlockPos.containing(at).getY();
        for (int x = cx - reach; x <= cx + reach; x++) {
            for (int z = cz - reach; z <= cz + reach; z++) {
                if (Math.hypot(x - cx, z - cz) > r + 0.3) {
                    continue;
                }
                BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, cy - 2, z);
                for (int i = 0; i < 12; i++, pos.move(0, 1, 0)) {
                    if (level.getBlockState(pos) == Blocks.WATER.defaultBlockState() && level.getBlockState(pos.above()).isAir()) {
                        // Chừa chỗ cho người đang bơi để không nhốt ai dưới băng.
                        if (free(level, pos) && level.getEntitiesOfClass(Player.class, new AABB(pos).inflate(0.6, 1.5, 0.6), p -> p.getY() < pos.getY() + 0.9).isEmpty()) {
                            SpellIceBlock.put(level, pos.immutable(), ModBlocks.SPELL_ICE.get());
                        }
                        break;
                    }
                }
            }
        }
    }

    /** Quái đứng trong cỏ cháy thì bỏng nhẹ, tính cho pháp sư gần nhất. */
    public static void scorch(ServerLevel level, RpgMob mob) {
        if (level.getNearestPlayer(mob, 28) instanceof ServerPlayer player && mob.isAlive()) {
            Strike.of(0.1f).element(Element.FIRE).poise(0).van(0).hit(player, mob, 0);
        }
    }
}
