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
