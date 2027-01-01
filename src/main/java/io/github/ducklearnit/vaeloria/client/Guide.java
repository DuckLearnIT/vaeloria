package io.github.ducklearnit.vaeloria.client;

import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.client.fx.Trail;
import io.github.ducklearnit.vaeloria.mob.RpgMob;
import io.github.ducklearnit.vaeloria.npc.NpcData;
import io.github.ducklearnit.vaeloria.rpg.RpgData;
import io.github.ducklearnit.vaeloria.story.Dialogues;
import io.github.ducklearnit.vaeloria.story.Flags;
import io.github.ducklearnit.vaeloria.story.Interacts;
import io.github.ducklearnit.vaeloria.story.Quests;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

/** Người dẫn đường: biết bước đang theo ở đâu, lúc nào nên hiện vệt sáng, và giữ kết quả tìm đường mới nhất. */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID, value = Dist.CLIENT)
final class Guide {
    private static final Logger LOGGER = com.mojang.logging.LogUtils.getLogger();
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(run -> {
        Thread thread = new Thread(run, "vaeloria-dan-duong");
        thread.setDaemon(true);
        thread.setPriority(Thread.MIN_PRIORITY + 1);
        return thread;
    });
    private static final boolean WATCH = Boolean.getBoolean("vaeloria.meter");
    private static final int STEP_SHOW = 260;
    private static final int ASK_SHOW = 500;

    /** Nơi người chơi tự chọn trên bản đồ, được dẫn tới trước nhiệm vụ. */
    record Detour(Vec3 at, String name) {}

    private static Goals.Goal goal;
    private static Detour detour;
    private static String step = "";
    private static Object world;
    /** Còn hiện vệt sáng bao nhiêu tick nữa. */
    private static int left;
    private static boolean asked;
    private static Walk.Route route;
    private static Vec3 routeTo;
    private static Vec3 routeFrom;
    private static double closest;
    private static CompletableFuture<Walk.Route> job;
    private static int wait;
    private static List<RpgMob> foes = List.of();

    private Guide() {}

    /** Đích của bước đang theo, không tính nơi tự chọn. */
    static Goals.Goal goal() {
        return goal;
    }

    static Detour detour() {
        return detour;
    }

    /** Các điểm của vệt đang có, để máy tự đi thử. */
    static double[] points() {
        return route == null ? null : route.points();
    }

    /** Đích mà vệt sáng, la bàn đang chỉ tới. */
    static Vec3 target() {
        return detour != null ? detour.at : goal == null ? null : goal.at();
    }

    /** Quái còn lại của bước đánh nhau, khi đã tới gần. */
    static List<RpgMob> foes() {
        return foes;
    }

    /** Dẫn tới một nơi chọn trên bản đồ; null là thôi. */
    static void to(Detour where) {
        detour = where;
        route = null;
        ask();
    }

    /** Người chơi hỏi đường. */
    static void ask() {
        left = ASK_SHOW;
        asked = true;
        closest = 1e9;
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (event.phase != TickEvent.Phase.END || player == null || mc.level == null || mc.isPaused()) {
            return;
        }
        if (world != mc.level) {
            world = mc.level;
            detour = null;
            route = null;
            job = null;
            step = "";
        }
        RpgData data = ClientState.DATA;
        if (player.tickCount % 4 == 0) {
            goal = Goals.of(data, data.tracked);
            spots(player, data);
        }
        String now = data.tracked + ":" + data.quests.getOrDefault(data.tracked, -1);
        if (!now.equals(step)) { // vừa sang bước mới hoặc đổi việc đang theo
            step = now;
            route = null;
            left = Math.max(left, STEP_SHOW);
            closest = 1e9;
            goal = Goals.of(data, data.tracked);
        }
        if (detour != null && Math.hypot(detour.at.x - player.getX(), detour.at.z - player.getZ()) < 5) {
            player.displayClientMessage(Component.literal("Đã tới " + detour.name + "."), true);
            detour = null;
            route = null;
        }
        trail(mc.level, player);
    }

    private static void trail(ClientLevel level, LocalPlayer player) {
        Vec3 to = target();
        if (job != null && job.isDone()) {
            Walk.Route found = job.getNow(null);
            job = null;
            if (found != null || routeTo.distanceToSqr(to == null ? routeTo : to) > 16) { // đang nhảy hay bơi thì giữ vệt cũ
                route = found;
            }
            wait = found == null || found.points() == null ? 60 : 24;
            if (asked && (found == null || found.points() == null)) {
                player.displayClientMessage(Component.literal(to == null ? "Bước này không cần đi đâu." : "Chưa tìm được lối đi bộ. Đích cách " + Goals.way(to) + "."), true);
            }
            asked = false;
        }
        left--;
        wait--;
        int mode = GuideConfig.trail();
        boolean show = to != null && mode != GuideConfig.NEVER && (mode == GuideConfig.ALWAYS || left > 0) && !Curtain.down && !player.isSpectator() && !QuestHud.fighting();
        if (show) {
            double far = to.distanceTo(player.position());
            if (far < closest - 5) { // đang đi theo thì vệt còn sáng, dừng lại một lúc mới tắt
                closest = far;
                left = Math.max(left, 200);
            }
            boolean stale = route == null || routeTo == null || routeTo.distanceToSqr(to) > 4 || routeFrom.distanceToSqr(player.position()) > 9;
            if (job == null && wait <= 0 && stale && far > 4) {
                Vec3 from = player.position();
                List<int[]> known = route != null && routeTo != null && routeTo.distanceToSqr(to) < 16 ? route.far() : null;
                routeTo = to;
                routeFrom = from;
                job = CompletableFuture.supplyAsync(() -> {
                    try {
                        long began = System.nanoTime();
                        Walk.Route found = new Walk(level).find(from, to, known);
                        if (WATCH) {
                            double[] q = found == null || found.points() == null ? new double[3] : found.points();
                            int i = Math.min(q.length / 3 - 1, 9) * 3;
                            LOGGER.info("DUONG {} ms, {} diem, toi noi {}, tho {}, huong {} {} {}", (System.nanoTime() - began) / 1_000_000, found == null || found.points() == null ? -1 : found.points().length / 3, found != null && found.whole(), found == null || found.far() == null ? -1 : found.far().size(), q[i], q[i + 1], q[i + 2]);
                        }
                        return found;
                    } catch (RuntimeException e) { // chunk vừa bị gỡ giữa chừng: lần sau tìm lại
                        LOGGER.debug("Tìm đường dở dang", e);
                        return null;
                    }
                }, WORKER);
            }
            show = far > 4;
        } else if (asked && to == null) {
            player.displayClientMessage(Component.literal("Bước này không cần đi đâu."), true);
            asked = false;
        }
        Quests.Quest quest = Quests.ALL.get(ClientState.DATA.tracked);
        Trail.path(show && route != null ? route.points() : null, detour != null ? 0x7CC8F0 : quest == null || quest.main() ? 0xFFC860 : 0x6FE0D8);
    }

    /** Vật nào đang được sáng lên, quái nào còn phải hạ. */
    private static void spots(LocalPlayer player, RpgData data) {
        List<Trail.Spot> out = new ArrayList<>();
        foes = List.of();
        if (!Curtain.down && !player.isSpectator()) {
            Vec3 me = player.position();
            if (GuideConfig.glow()) {
                var flags = Flags.world(player.level(), ClientState::world);
                for (Map.Entry<String, Interacts.Point> entry : Interacts.POINTS.entrySet()) {
                    Interacts.Point point = entry.getValue();
                    Vec3 at = point.spark() ? NpcData.position(point.at()) : null;
                    if (at != null && at.distanceToSqr(me) < 20 * 20 && !(point.once() && data.flags.contains("used:" + entry.getKey())) && Dialogues.holds(data, flags, point.when())
                            && !(point.act() != null && point.act().startsWith("doc:") && data.flags.contains(point.act().split(" ")[0]))) {
                        out.add(new Trail.Spot(at, false));
                    }
                }
                for (String id : data.quests.keySet()) {
                    Quests.Stage stage = Quests.stage(data, id);
                    Goals.Goal there = stage == null || !stage.type().equals("use") && !stage.type().equals("doc") ? null : Goals.of(data, id);
                    if (there != null && there.at().distanceToSqr(me) < 40 * 40) {
                        out.removeIf(spot -> spot.at().distanceToSqr(there.at()) < 1);
                        out.add(new Trail.Spot(there.at(), true));
                    }
                }
                for (Vec3 part : Goals.parts(data, data.tracked)) {
                    if (part.distanceToSqr(me) < 40 * 40) {
                        out.add(new Trail.Spot(part, true));
                    }
                }
            }
            if (goal != null && goal.kind() == Goals.Kind.FIGHT && goal.at().distanceToSqr(me) < 48 * 48) {
                Vec3 middle = goal.at();
                foes = player.level().getEntitiesOfClass(RpgMob.class, new net.minecraft.world.phys.AABB(middle, middle).inflate(34, 14, 34), RpgMob::isAlive);
            }
        }
        Trail.spots(out);
    }
}
