package io.github.ducklearnit.vaeloria.rules;

import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import io.github.ducklearnit.vaeloria.rpg.PlayerRpg;
import io.github.ducklearnit.vaeloria.rpg.RpgData;
import io.github.ducklearnit.vaeloria.story.WorldStory;
import io.github.ducklearnit.vaeloria.world.WorldMap;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Ranh giới giữa các vương quốc: cổng đèo chưa mở thì sương đưa người đi về lại chỗ cũ. */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID)
public final class Border {
    private static final Map<UUID, Vec3> SAFE = new HashMap<>();

    private Border() {}

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player) || player.tickCount % 10 != 5 || player.level().dimension() != Level.OVERWORLD
                || player.isCreative() || player.isSpectator()) {
            return;
        }
        WorldMap map = WorldMap.get();
        WorldMap.Region region = map.region(map.regionId(player.getBlockX(), player.getBlockZ()));
        String kingdom = region == null ? "" : region.kingdom();
        if (!kingdom.equals("kazenori") && !kingdom.equals("qasir") && !kingdom.equals("skjold")) {
            if (kingdom.equals("aurelia") && player.onGround()) {
                SAFE.put(player.getUUID(), player.position());
            }
            return;
        }
        if (kingdom.equals("kazenori") && WorldStory.get(player.serverLevel()).has("deo_suong")) {
            RpgData data = PlayerRpg.get(player);
            if (data.flags.add("toi_kazenori")) {
                VaeloriaNetwork.toast(player, Component.literal("Kazenori"), Component.literal("Bản này mới có núi rừng ở đây. Làng xóm và Hồi 3 sẽ có ở bản sau."));
                PlayerRpg.changed(player);
            }
            return;
        }
        Vec3 back = SAFE.get(player.getUUID());
        if (back != null) {
            player.stopRiding();
            player.teleportTo(back.x, back.y, back.z);
            player.displayClientMessage(Component.literal("Sương dày tới mức đi mãi vẫn về chỗ cũ. Cổng đèo chưa mở."), true);
        }
    }

    @SubscribeEvent
    public static void onLeave(PlayerEvent.PlayerLoggedOutEvent event) {
        SAFE.remove(event.getEntity().getUUID());
    }
}
