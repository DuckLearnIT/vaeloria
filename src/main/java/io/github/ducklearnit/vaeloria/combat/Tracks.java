package io.github.ducklearnit.vaeloria.combat;

import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.mob.MobKind;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import io.github.ducklearnit.vaeloria.rpg.PlayerRpg;
import io.github.ducklearnit.vaeloria.rpg.RpgData;
import io.github.ducklearnit.vaeloria.story.Encounters;
import io.github.ducklearnit.vaeloria.story.Quests;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Dấu chân quanh ổ quái. Chỉ Cung Thủ, hoặc người đang được thợ săn nhờ tìm, mới nhìn ra. Mũi bàn chân luôn chỉ về phía con vật đang ở. */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID)
public final class Tracks {
    /** HOOF móng guốc, PAW chân có đệm, BOOT giày, SLIME vệt nhớt. */
    public enum Foot { HOOF, PAW, BOOT, SLIME }

    private static final double SEE = 90, STEP = 1.9;
    /** Chia đường thành ba khúc; đọc mỗi khúc tính một lần cho nhiệm vụ. */
    private static final int PARTS = 3;

    private record Trail(MobKind kind, int count, float[] points) {}

    private static final Map<String, Trail> MADE = new HashMap<>();
    private static final Map<UUID, Set<String>> SENT = new HashMap<>();
    private static final Map<UUID, Set<String>> READ = new HashMap<>();

    private Tracks() {}

    public static Foot foot(MobKind kind) {
        return switch (kind.look) {
            case BOAR, STAG -> Foot.HOOF;
            case WOLF, TOAD, HAWK -> Foot.PAW;
            case LEECH, CRAWLER -> Foot.SLIME;
            default -> Foot.BOOT;
        };
    }

    /** Đường từ xa dẫn vào ổ, mỗi bước hai số x và z. {@code via} là các điểm phải đi qua, không có thì tự uốn. */
    public static float[] path(String id, double x, double z, float[] via) {
        List<double[]> line = new ArrayList<>();
        if (via != null && via.length >= 4) {
            for (int i = 0; i < via.length; i += 2) {
                line.add(new double[] {via[i], via[i + 1]});
            }
            line.add(new double[] {x, z});
        } else {
            long seed = id.hashCode() * 2654435761L;
            double turn = (seed & 1023) / 1023.0 * Math.PI * 2, bend = ((seed >> 10 & 255) / 255.0 - 0.5) * 2.4;
            for (int i = 14; i >= 1; i--) {
                double r = 5 + i * 4, a = turn + bend * i / 14 + 0.16 * Math.sin(i * 1.3 + turn);
                line.add(new double[] {x + Math.cos(a) * r, z + Math.sin(a) * r});
            }
        }
        List<Float> out = new ArrayList<>();
        double left = 0;
        for (int i = 0; i + 1 < line.size(); i++) {
            double[] a = line.get(i), b = line.get(i + 1);
            double long_ = Math.hypot(b[0] - a[0], b[1] - a[1]);
            for (; left < long_; left += STEP) {
                double sway = 0.35 * Math.sin((out.size() + left) * 0.35);
                out.add((float) (a[0] + (b[0] - a[0]) * left / long_ + sway * (b[1] - a[1]) / long_));
                out.add((float) (a[1] + (b[1] - a[1]) * left / long_ - sway * (b[0] - a[0]) / long_));
            }
            left -= long_;
        }
        float[] points = new float[out.size()];
        for (int i = 0; i < points.length; i++) {
            points[i] = out.get(i);
        }
        return points;
    }

    private static Trail trail(String id, Encounters.Encounter encounter, Vec3 at) {
        return MADE.computeIfAbsent(id, k -> {
            String[] first = encounter.mobs().get(0).split("\\*");
            int count = 0;
            for (String mob : encounter.mobs()) {
                String[] parts = mob.split("\\*");
                count += parts.length > 1 ? Integer.parseInt(parts[1]) : 1;
            }
            return new Trail(MobKind.valueOf(first[0].toUpperCase(java.util.Locale.ROOT)), count, path(id, at.x, at.z, encounter.trail()));
        });
    }

    private static boolean sees(RpgData data, String id) {
        if (data.job.equals("cung_thu") || data.side.equals("cung_thu")) {
            return true;
        }
        for (String quest : data.quests.keySet()) {
            Quests.Stage stage = Quests.stage(data, quest);
            if (stage != null && (stage.type().equals("track") || stage.type().equals("clear")) && stage.target().equals(id)) {
                return true;
            }
        }
        return false;
    }

    private static double near(float[] points, double x, double z) {
        double best = Double.MAX_VALUE;
        for (int i = 0; i < points.length; i += 6) {
            best = Math.min(best, (points[i] - x) * (points[i] - x) + (points[i + 1] - z) * (points[i + 1] - z));
        }
        return Math.sqrt(best);
    }

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player) || player.tickCount % 30 != 11) {
            return;
        }
        Set<String> sent = SENT.computeIfAbsent(player.getUUID(), k -> new HashSet<>()), now = new HashSet<>();
        if (player.level().dimension() == Level.OVERWORLD) {
            RpgData data = PlayerRpg.get(player);
            Encounters.wild(player, SEE, (id, encounter, at) -> {
                if (sees(data, id)) {
                    Trail trail = trail(id, encounter, at);
                    if (near(trail.points, player.getX(), player.getZ()) < 48) {
                        now.add(id);
                        if (!sent.contains(id)) {
                            VaeloriaNetwork.send(player, new VaeloriaNetwork.Trail(id, (byte) trail.kind.ordinal(), trail.count, trail.points));
                        }
                    }
                }
            });
        }
        for (Iterator<String> it = sent.iterator(); it.hasNext();) {
            String id = it.next();
            if (!now.contains(id)) {
                VaeloriaNetwork.send(player, new VaeloriaNetwork.Trail(id, (byte) 0, 0, new float[0]));
                it.remove();
            }
        }
        sent.addAll(now);
    }

    /** Người chơi cúi nhìn kỹ một dấu chân. Máy khách chỉ báo có đọc; đọc dấu nào thì server tự xét theo chỗ đứng. */
    public static void read(ServerPlayer player) {
        for (String id : SENT.getOrDefault(player.getUUID(), Set.of())) {
            Trail trail = MADE.get(id);
            int best = -1;
            double far = 49;
            for (int i = 0; i < trail.points.length; i += 2) {
                double dx = trail.points[i] - player.getX(), dz = trail.points[i + 1] - player.getZ(), d = dx * dx + dz * dz;
                if (d < far) {
                    far = d;
                    best = i;
                }
            }
            if (best < 0) {
                continue;
            }
            int part = Math.min(PARTS - 1, best * PARTS / trail.points.length);
            if (READ.computeIfAbsent(player.getUUID(), k -> new HashSet<>()).add(id + ":" + part)) {
                Quests.event(player, "track", id);
                RpgData data = PlayerRpg.get(player);
                if (data.studies.putIfAbsent("foot:" + trail.kind.id(), 1) == null) {
                    PlayerRpg.changed(player);
                }
            }
        }
    }

    /** Làm lại bài thử thì đọc lại từ đầu. */
    public static void forget(ServerPlayer player, String id) {
        READ.getOrDefault(player.getUUID(), new HashSet<>()).removeIf(k -> k.startsWith(id + ":"));
    }

    @SubscribeEvent
    public static void onLeave(PlayerEvent.PlayerLoggedOutEvent event) {
        SENT.remove(event.getEntity().getUUID());
        READ.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onMove(PlayerEvent.PlayerChangedDimensionEvent event) {
        SENT.remove(event.getEntity().getUUID());
    }
}
