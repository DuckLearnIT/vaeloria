package io.github.ducklearnit.vaeloria.client;

import com.mojang.logging.LogUtils;
import io.github.ducklearnit.vaeloria.Vaeloria;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Đo độ mượt khi bật -Dvaeloria.meter=true: mỗi giây ghi số hình và số hạt vào log. */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID, value = Dist.CLIENT)
final class Meter {
    private static final boolean ON = Boolean.getBoolean("vaeloria.meter");
    private static long since;
    private static long last;
    private static long worst;
    private static int frames;

    private Meter() {}

    @SubscribeEvent
    public static void onFrame(TickEvent.RenderTickEvent event) {
        if (!ON || event.phase != TickEvent.Phase.END || Minecraft.getInstance().level == null) {
            return;
        }
        long now = System.nanoTime();
        worst = Math.max(worst, last == 0 ? 0 : now - last);
        last = now;
        frames++;
        if (now - since > 1_000_000_000L) {
            LogUtils.getLogger().info("METER hinh {} cham {} ms hat_goc {}", frames, worst / 1_000_000, Minecraft.getInstance().particleEngine.countParticles() + " manh_rieng " + io.github.ducklearnit.vaeloria.client.fx.Effects.motes() + " mat_ve " + io.github.ducklearnit.vaeloria.client.fx.Effects.quads());
            since = now;
            frames = 0;
            worst = 0;
        }
    }
}
