package io.github.ducklearnit.vaeloria.client;

import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.client.fx.Effects;
import io.github.ducklearnit.vaeloria.combat.Hunt;
import io.github.ducklearnit.vaeloria.combat.Tracks;
import io.github.ducklearnit.vaeloria.mob.MobKind;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Dấu chân trên đất ở máy khách: đặt lên mặt đất, vẽ, và đọc khi người chơi nhìn kỹ. */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID, value = Dist.CLIENT)
final class Footprints {
    private static final double SIGHT = 26, CLOSE = 5.5;
    private static final String[] WAYS = {"nam", "tây nam", "tây", "tây bắc", "bắc", "đông bắc", "đông", "đông nam"};

    private static final class Trail {
        final MobKind kind;
        final int count;
        final float[] points;
        /** Mặt đất dưới từng dấu: NaN là chưa xét, vô cực là chỗ không in dấu được. */
        final double[] ground;

        Trail(MobKind kind, int count, float[] points) {
            this.kind = kind;
            this.count = count;
            this.points = points;
            ground = new double[points.length / 2];
            java.util.Arrays.fill(ground, Double.NaN);
        }
    }

    private static final Map<String, Trail> TRAILS = new HashMap<>();
    private static Trail looked;
    private static int index, held;
    private static float shown;

    private Footprints() {}

    static void trail(VaeloriaNetwork.Trail m) {
        if (m.points().length == 0) {
            TRAILS.remove(m.id());
        } else {
            TRAILS.put(m.id(), new Trail(MobKind.values()[m.kind()], m.count(), m.points()));
        }
    }

    private static double ground(Level level, float px, float pz) {
        int x = Mth.floor(px), z = Mth.floor(pz);
        if (!level.hasChunk(x >> 4, z >> 4)) {
            return Double.NaN;
        }
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) - 1, z); // máy khách chỉ có hai bản đồ độ cao, loại bỏ lá không có
        BlockState state = level.getBlockState(pos);
        for (int i = 0; i < 24 && (state.is(BlockTags.LEAVES) || state.isAir() || !state.blocksMotion()); i++) {
            state = level.getBlockState(pos.move(0, -1, 0));
        }
        if (!state.is(BlockTags.MINEABLE_WITH_SHOVEL)) {
            return Double.POSITIVE_INFINITY;
        }
        return pos.getY() + Math.max(0.1, state.getShape(level, pos).max(net.minecraft.core.Direction.Axis.Y)) + 0.012;
    }

    /** Hướng đi ở dấu thứ {@code i}, góc quanh trục đứng. */
    private static float way(Trail trail, int i) {
        int n = trail.ground.length, a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1);
        return (float) Math.atan2(trail.points[b * 2 + 1] - trail.points[a * 2 + 1], trail.points[b * 2] - trail.points[a * 2]);
    }

    private static Vec3 spot(Trail trail, int i) {
        float a = way(trail, i);
        double side = (i % 2 == 0 ? 1 : -1) * (trail.kind.width * 0.16 + 0.05);
        return new Vec3(trail.points[i * 2] - Math.sin(a) * side, trail.ground[i], trail.points[i * 2 + 1] + Math.cos(a) * side);
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (event.phase != TickEvent.Phase.END || player == null || mc.isPaused()) {
            return;
        }
        Vec3 eye = player.getEyePosition(), look = player.getLookAngle();
        Trail best = null;
        int which = 0;
        double score = 0.972;
        for (Trail trail : TRAILS.values()) {
            for (int i = 0; i < trail.ground.length; i++) {
                double dx = trail.points[i * 2] - eye.x, dz = trail.points[i * 2 + 1] - eye.z, flat = dx * dx + dz * dz;
                if (flat > SIGHT * SIGHT) {
                    continue;
                }
                if (Double.isNaN(trail.ground[i]) || (player.tickCount + i) % 100 == 0) {
                    trail.ground[i] = ground(mc.level, trail.points[i * 2], trail.points[i * 2 + 1]);
                }
                if (flat < CLOSE * CLOSE && Double.isFinite(trail.ground[i]) && mc.screen == null) {
                    Vec3 to = spot(trail, i).subtract(eye);
                    double now = to.normalize().dot(look);
                    if (now > score && Math.abs(to.y) < 4) {
                        score = now;
                        best = trail;
                        which = i;
                    }
                }
            }
        }
        if (best != null) {
            held = best == looked ? held + 1 : 0;
            looked = best;
            index = which;
            if (held == 10 || held > 10 && held % 20 == 0) {
                VaeloriaNetwork.sendToServer(new VaeloriaNetwork.Hunting((byte) Hunt.Act.TRACK.ordinal(), 0));
            }
        } else if (held > 0) {
            held = Math.max(0, Math.min(held, 14) - 2);
        }
        shown = Mth.approach(shown, held >= 6 && looked != null ? 1 : 0, 0.15f);
    }

    /** Vẽ các dấu quanh người chơi; gọi trước khi vẽ hiệu ứng. */
    static void draw(Vec3 camera) {
        for (Trail trail : TRAILS.values()) {
            int n = trail.ground.length;
            for (int i = 0; i < n; i++) {
                double dx = trail.points[i * 2] - camera.x, dz = trail.points[i * 2 + 1] - camera.z, flat = Math.sqrt(dx * dx + dz * dz);
                if (flat > SIGHT || !Double.isFinite(trail.ground[i])) {
                    continue;
                }
                float fresh = 0.68f + 0.32f * i / n, off = (float) Mth.clamp((SIGHT - flat) / 8, 0, 1);
                Vec3 at = spot(trail, i);
                boolean lit = trail == looked && i == index && shown > 0;
                Effects.footprint(Tracks.foot(trail.kind), at, way(trail, i), i % 2 == 0, 0.2f + 0.12f * trail.kind.width, fresh * off, lit ? shown : 0);
            }
        }
    }

    static void render(GuiGraphics g, Font font, LocalPlayer player, int width, int height) {
        if (shown <= 0.02f || looked == null || index >= looked.ground.length) {
            return;
        }
        int n = looked.ground.length, alpha = Mth.clamp((int) (shown * 255), 8, 255) << 24;
        double left = 0;
        for (int i = index; i + 1 < n; i++) {
            left += Math.hypot(looked.points[i * 2 + 2] - looked.points[i * 2], looked.points[i * 2 + 3] - looked.points[i * 2 + 1]);
        }
        double part = index / (double) n;
        String who = looked.kind.title + (looked.count > 1 ? ", " + looked.count + " con" : ", một con");
        if (Tracks.foot(looked.kind) == Tracks.Foot.BOOT) {
            who = looked.count > 1 ? looked.kind.title + ", " + looked.count + " người" : looked.kind.title + ", một người";
        }
        // góc 0 là đông, tăng về phía nam
        int toward = Math.floorMod(Math.round((float) Math.toDegrees(way(looked, index)) / 45) - 2, 8);
        String when = part < 0.34 ? "Dấu đã khô, qua từ sáng sớm" : part < 0.7 ? "Mép dấu còn ẩm, chưa lâu" : "Đất còn mềm, vừa mới qua";
        String where = "Đi về phía " + WAYS[toward] + ", cách chừng " + Math.max(10, Math.round(left / 10) * 10) + " bước";
        int x = width / 2, y = height / 2 + 30;
        g.drawCenteredString(font, who, x, y, 0xFFE9B8 | alpha);
        g.drawCenteredString(font, where, x, y + 11, 0xF0ECE0 | alpha);
        g.drawCenteredString(font, when, x, y + 22, 0xB8B4A8 | alpha);
    }

    @SubscribeEvent
    public static void onLeave(ClientPlayerNetworkEvent.LoggingOut event) {
        TRAILS.clear();
        looked = null;
        shown = held = 0;
    }
}
