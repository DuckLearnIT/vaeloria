package io.github.ducklearnit.vaeloria.client;

import com.mojang.logging.LogUtils;
import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.npc.NpcData;
import io.github.ducklearnit.vaeloria.story.Quests;
import java.util.List;
import net.minecraft.commands.Commands;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

/**
 * Máy kiểm vệt dẫn đường, chỉ có khi mở game với -Dvaeloria.meter=true. Lệnh /kiemduong đi thử bằng máy từ bước này sang bước kế của mọi
 * nhiệm vụ trên bản đồ vẽ sẵn, ghi vào log bước nào không tới được, phải bơi hay phải nhảy xuống cao.
 */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID, value = Dist.CLIENT)
final class RouteCheck {
    private static final Logger LOGGER = LogUtils.getLogger();

    private RouteCheck() {}

    @SubscribeEvent
    public static void onCommands(RegisterClientCommandsEvent event) {
        if (Boolean.getBoolean("vaeloria.meter")) {
            event.getDispatcher().register(Commands.literal("kiemduong").executes(context -> {
                Thread thread = new Thread(RouteCheck::run, "vaeloria-kiem-duong");
                thread.setDaemon(true);
                thread.start();
                return 1;
            }));
            event.getDispatcher().register(Commands.literal("diduong").executes(context -> {
                walking = true;
                still = tries = 0;
                return 1;
            }));
        }
    }

    private static boolean walking;
    private static int still;
    private static int tries;
    private static Vec3 last = Vec3.ZERO;

    /** Tự bước theo vệt dẫn đường bằng phím đi của game, để biết vệt có đi được thật không. Bắt đầu bằng lệnh /diduong. */
    private static void walk(net.minecraft.client.Minecraft mc, net.minecraft.client.player.LocalPlayer player) {
        var keys = mc.options;
        Vec3 to = Guide.target();
        boolean there = to == null || to.distanceTo(player.position()) < 3.2 || mc.screen != null && !(mc.screen instanceof net.minecraft.client.gui.screens.ChatScreen);
        if (player.tickCount % 20 == 0) {
            Guide.ask();
            boolean stuck = Math.hypot(last.x - player.getX(), last.z - player.getZ()) < 0.6;
            last = player.position();
            still = stuck ? still + 1 : 0;
            if (still >= 6) {
                StringBuilder way = new StringBuilder();
                for (int i = 0; Guide.points() != null && i < Math.min(24, Guide.points().length); i++) {
                    way.append(Math.round(Guide.points()[i] * 10) / 10.0).append(i % 3 == 2 ? " ; " : " ");
                }
                LOGGER.info("DI ket {} toi {}", last, to);
                LOGGER.info("VET {}", way);
                still = 0;
                tries++;
            }
        }
        double[] p = Guide.points();
        if (there || tries >= 2) {
            LOGGER.info("DI {} {}", there ? "toi" : "thoi", player.position());
            walking = false;
            p = null;
            if (to != null) {
                player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, to.add(0, Guide.goal() != null && Guide.goal().who() != null ? 1.4 : 0.6, 0));
            }
        }
        keys.keyUp.setDown(p != null);
        keys.keySprint.setDown(p != null);
        if (p == null) {
            keys.keyJump.setDown(false);
            return;
        }
        int near = 0;
        double best = 1e9;
        for (int i = 0; i < p.length; i += 3) {
            double d = new Vec3(p[i], p[i + 1], p[i + 2]).distanceToSqr(player.position());
            if (d < best) {
                best = d;
                near = i;
            }
        }
        int next = Math.min(p.length - 3, near + (player.horizontalCollision || still > 0 || player.isInWater() ? 3 : 6));
        if (still == 3) { // vướng thì về giữa ô đang đứng trước đã
            next = near;
        }
        next = Math.min(p.length - 3, next);
        double dx = p[next] - player.getX(), dz = p[next + 2] - player.getZ();
        player.setYRot((float) Math.toDegrees(Math.atan2(dz, dx)) - 90);
        player.setXRot(20);
        keys.keyJump.setDown(player.isInWater() || p[next + 1] > player.getY() + (player.onClimbable() ? 0.1 : 0.6) || player.horizontalCollision);
        Use.Act act = Use.act();
        if (act != null && (act.verb().equals("Mở cửa") || act.verb().equals("Mở cổng")) && player.tickCount % 8 == 0) {
            act.run().run();
        }
    }

    private static String shown = "";

    /** Ghi nhãn phím thao tác và màn hình đang mở mỗi khi đổi, để script chơi thử đọc được mà không phải nhìn ảnh. */
    @SubscribeEvent
    public static void onTick(net.minecraftforge.event.TickEvent.ClientTickEvent event) {
        var mc = net.minecraft.client.Minecraft.getInstance();
        if (event.phase != net.minecraftforge.event.TickEvent.Phase.END || mc.player == null || !Boolean.getBoolean("vaeloria.meter")) {
            return;
        }
        Use.Act act = Use.act();
        String now = mc.screen != null ? "MAN " + mc.screen.getClass().getSimpleName() : "NHAN " + (act == null ? "-" : act.verb() + " " + act.name()) + (mc.player.isPassenger() ? " (dang ngoi)" : "");
        now += " | " + ClientState.DATA.tracked + ":" + ClientState.DATA.quests.get(ClientState.DATA.tracked);
        if (walking) {
            walk(mc, mc.player);
        }
        if (!now.equals(shown)) {
            shown = now;
            LOGGER.info(now);
        }
    }

    private static Vec3 place(Quests.Stage stage) {
        Vec3 at = NpcData.position(stage.at() != null ? stage.at() : stage.target());
        if (at == null && NpcData.NPCS.containsKey(stage.target())) {
            List<NpcData.Station> day = NpcData.NPCS.get(stage.target()).stations();
            at = NpcData.position(day.get(day.size() - 1).at());
        }
        return at;
    }

    private static void run() {
        Vec3 from = NpcData.position("start");
        int good = 0, bad = 0;
        long most = 0;
        for (var entry : Quests.ALL.entrySet()) {
            for (int i = 0; i < entry.getValue().stages().size(); i++) {
                Vec3 to = place(entry.getValue().stages().get(i));
                if (to == null || to.distanceTo(from) < 3) {
                    continue;
                }
                Vec3 at = from;
                int steps = 0, wet = 0, drops = 0;
                boolean whole = false;
                String swim = "";
                List<int[]> far = null;
                double walked = 0;
                Vec3 stuck = null;
                while (!whole && steps++ < 120) {
                    long began = System.nanoTime();
                    Walk walk = new Walk(null);
                    Walk.Route route = walk.find(at, to, far);
                    long took = (System.nanoTime() - began) / 1_000_000;
                    most = Math.max(most, took);
                    if (took > 500) {
                        LOGGER.info("KIEM cham {} ms: {} -> {}", took, at, to);
                    }
                    if (route == null || route.points() == null) {
                        stuck = at;
                        LOGGER.info("KIEM lac: {}", walk.lost);
                        break;
                    }
                    int[] rough = walk.rough(route);
                    wet += rough[0];
                    swim += walk.lost;
                    drops += rough[1];
                    double[] p = route.points();
                    walked += p.length / 3.0;
                    at = new Vec3(p[p.length - 3], p[p.length - 2], p[p.length - 1]);
                    whole = route.whole();
                    far = route.far();
                }
                LOGGER.info("KIEM {} {}:{} thang {} di {} nuoc {} roi {} lan {}{}{}", whole ? "toi" : "HONG", entry.getKey(), i, (int) from.distanceTo(to), (int) walked, wet, drops, steps, swim, stuck == null ? "" : " ket " + stuck);
                if (whole) {
                    good++;
                } else {
                    bad++;
                }
                from = to;
            }
        }
        LOGGER.info("KIEM XONG: {} toi, {} hong, lau nhat {} ms", good, bad, most);
    }
}
