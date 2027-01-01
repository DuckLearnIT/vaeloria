package io.github.ducklearnit.vaeloria.story;

import com.google.gson.reflect.TypeToken;
import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.npc.NpcData;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

/** Vùng khí độc: đứng trong đó thì mất máu dần, thắp chậu dầu gần đó là khí cháy hết. */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID)
public final class Hazards {
    /** {@code size}: nửa chiều dài, chiều cao, nửa chiều rộng tính từ điểm {@code at}. {@code when}: cờ để khí còn đó. */
    public record Zone(String at, List<Double> size, String when, String warn) {
        boolean contains(Vec3 center, Vec3 pos) {
            return Math.abs(pos.x - center.x) < size.get(0) && Math.abs(pos.z - center.z) < size.get(2) && pos.y > center.y - 2 && pos.y < center.y + size.get(1);
        }
    }

    private static final List<Zone> ZONES = NpcData.read("/data/vaeloria/story/hazards.json", new TypeToken<List<Zone>>() {});
    private static final DustParticleOptions HAZE = new DustParticleOptions(new Vector3f(0.55f, 0.62f, 0.34f), 2.6f);

    private Hazards() {}

    @SubscribeEvent
    public static void onTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD || level.getGameTime() % 5 != 0) {
            return;
        }
        Predicate<String> flags = Flags.world(level, WorldStory.get(level)::has);
        for (Zone zone : ZONES) {
            Vec3 at = NpcData.position(zone.at);
            if (level.players().stream().noneMatch(p -> p.position().distanceToSqr(at) < 40 * 40) || !Flags.holds(zone.when, flags)) {
                continue;
            }
            level.sendParticles(HAZE, at.x, at.y + zone.size.get(1) * 0.35, at.z, (int) (zone.size.get(0) * zone.size.get(2) / 3), zone.size.get(0) * 0.5, zone.size.get(1) * 0.22, zone.size.get(2) * 0.5, 0);
            level.sendParticles(ParticleTypes.MYCELIUM, at.x, at.y + 1, at.z, 12, zone.size.get(0) * 0.5, 1, zone.size.get(2) * 0.5, 0);
            if (level.getGameTime() % 20 != 0) {
                continue;
            }
            for (ServerPlayer player : level.players()) {
                if (!player.isCreative() && !player.isSpectator() && player.isAlive() && zone.contains(at, player.position())) {
                    player.invulnerableTime = 0;
                    player.hurt(level.damageSources().magic(), 0.7f);
                    player.displayClientMessage(Component.literal(zone.warn), true);
                    level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_BREATH, SoundSource.PLAYERS, 0.6f, 0.6f);
                }
            }
        }
    }
}
