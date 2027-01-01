package io.github.ducklearnit.vaeloria.city;

import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.mob.MobKind;
import io.github.ducklearnit.vaeloria.mob.RpgMob;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import io.github.ducklearnit.vaeloria.npc.NpcData;
import io.github.ducklearnit.vaeloria.registry.ModEntities;
import io.github.ducklearnit.vaeloria.rpg.PlayerRpg;
import io.github.ducklearnit.vaeloria.story.Quests;
import io.github.ducklearnit.vaeloria.story.Yard;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Đấu Trường Đá Trắng: bốn hạng giải có ba lượt, và một sân sinh tồn đánh tới khi gục. Thua ở đây không mất đồng. */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID)
final class Arena {
    private record Cup(String name, int level, int fee, int prize, int fame, int xp, String... waves) {}

    private static final Map<String, Cup> CUPS = Map.of(
            "1", new Cup("Giải Người Mới", 3, 10, 45, 4, 40, "boar*2", "deserter*2", "deserter*2 deserter_archer*1"),
            "2", new Cup("Giải Đồng", 6, 25, 110, 8, 90, "wolf*3", "cultist*2 deserter_archer*1", "stone_boar*1"),
            "3", new Cup("Giải Bạc", 9, 50, 210, 15, 160, "crawler*3", "cultist*3 deserter_archer*1", "thorn_stag*1"),
            "4", new Cup("Giải Vàng", 12, 90, 380, 28, 260, "tomb_husk*3", "reweaver*3 deserter_archer*1", "thorn_stag*1 reweaver*2"));
    private static final String[] WILD = {"boar", "deserter", "wolf", "cultist", "crawler", "tomb_husk", "reweaver"};
    private static final double EDGE = 17.5;
    private static final Map<UUID, Fight> FIGHTS = new HashMap<>();

    private static final class Fight {
        final Cup cup;
        int wave;
        int pause = 5;
        List<RpgMob> mobs = List.of();

        Fight(Cup cup) {
            this.cup = cup;
        }
    }

    private Arena() {}

    private static Vec3 center() {
        return NpcData.position("dau_truong");
    }

    private static void sound(ServerPlayer player, SoundEvent sound, float pitch) {
        player.level().playSound(null, player.blockPosition(), sound, SoundSource.PLAYERS, 1, pitch);
    }

    private static void title(ServerPlayer player, String text, String small) {
        VaeloriaNetwork.send(player, new VaeloriaNetwork.Cue("title", small, text, 50));
    }

    static void start(ServerPlayer player, String tier) {
        Cup cup = CUPS.get(tier); // null là sân sinh tồn
        if (FIGHTS.values().stream().anyMatch(f -> f.mobs.stream().anyMatch(RpgMob::isAlive))) {
            City.say(player, "Sân đang có người đấu. Đợi chút.");
            return;
        }
        if (cup != null && !City.pay(player, cup.fee)) {
            return;
        }
        Vec3 at = center();
        player.stopRiding();
        player.teleportTo(player.serverLevel(), at.x, at.y, at.z, player.getYRot(), 0);
        player.setHealth(player.getMaxHealth());
        FIGHTS.put(player.getUUID(), new Fight(cup));
        title(player, cup == null ? "Sân Sinh Tồn" : cup.name, "Ra khỏi sân là thua");
        sound(player, SoundEvents.RAID_HORN.value(), 1);
    }

    private static void spawn(ServerPlayer player, Fight fight) {
        Vec3 at = center();
        int level = fight.cup == null ? Math.min(40, 2 + fight.wave) : fight.cup.level;
        String line = fight.cup == null ? WILD[(fight.wave * 5) % WILD.length] + "*" + Math.min(5, 2 + fight.wave / 4) : fight.cup.waves[fight.wave];
        List<RpgMob> mobs = new ArrayList<>();
        for (String entry : line.split(" ")) {
            MobKind kind = MobKind.valueOf(entry.split("\\*")[0].toUpperCase(Locale.ROOT));
            for (int i = Integer.parseInt(entry.split("\\*")[1]); i > 0; i--) {
                double angle = player.getRandom().nextDouble() * Math.PI * 2;
                Vec3 place = at.add(Math.cos(angle) * 9, 0.1, Math.sin(angle) * 9);
                if (!player.level().noCollision(ModEntities.MOBS.get(kind).get().getAABB(place.x, place.y, place.z))) {
                    place = at.add(0, 0.1, -7 + i * 1.5);
                }
                RpgMob mob = new RpgMob(ModEntities.MOBS.get(kind).get(), player.serverLevel(), kind);
                mob.moveTo(place.x, place.y, place.z, (float) Math.toDegrees(angle) + 90, 0);
                mob.encounter = Yard.SPAR; // không rơi đồ, không tính kinh nghiệm; thưởng trả khi xong giải
                mob.setLevel(level);
                mob.restrictTo(BlockPos.containing(at), 16);
                mob.setTarget(player);
                player.serverLevel().addFreshEntity(mob);
                mobs.add(mob);
            }
        }
        fight.mobs = mobs;
        fight.wave++;
        title(player, "Lượt " + fight.wave, fight.cup == null ? "Cấp " + level : fight.wave + " trên " + fight.cup.waves.length);
        sound(player, SoundEvents.BELL_BLOCK, 0.8f);
    }

    private static void end(ServerPlayer player, Fight fight, boolean won) {
        FIGHTS.remove(player.getUUID());
        fight.mobs.forEach(RpgMob::discard);
        CityData.Person person = CityData.of(player);
        double[] out = NpcData.anchor("cua_dau");
        player.teleportTo(player.serverLevel(), out[0], out[1], out[2], (float) out[3], 0);
        player.setHealth(Math.max(player.getHealth(), player.getMaxHealth() * 0.5f));
        player.clearFire();
        if (fight.cup == null) {
            int beaten = Math.max(0, fight.wave - 1), best = person.get("sinhton");
            int copper = beaten * (6 + beaten), fame = Math.max(0, beaten - best);
            PlayerRpg.addCopper(player, person.get(CityData.today(player, "sinhton")) > 0 ? copper / 4 : copper);
            person.set(CityData.today(player, "sinhton"), 1);
            person.set("sinhton", Math.max(best, beaten));
            City.fame(player, fame * 2);
            City.toast(player, "Trụ được " + beaten + " lượt", beaten > best ? "Kỷ lục mới của bạn" : "Kỷ lục của bạn: " + best);
            Quests.event(player, "survive", "any", beaten);
            return;
        }
        if (!won) {
            City.toast(player, "Thua rồi", "Không mất đồng nào. Nghỉ rồi thử lại");
            sound(player, SoundEvents.VILLAGER_NO, 0.8f);
            return;
        }
        String today = CityData.today(player, "giai:" + fight.cup.name);
        boolean again = person.get(today) > 0;
        int prize = again ? fight.cup.fee + fight.cup.prize / 5 : fight.cup.fee + fight.cup.prize;
        person.set(today, 1);
        PlayerRpg.addCopper(player, prize);
        if (!again) {
            PlayerRpg.addXp(player, fight.cup.xp);
            City.fame(player, fight.cup.fame);
        }
        City.toast(player, "Thắng " + fight.cup.name, "Thưởng " + prize + " đồng");
        sound(player, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1);
        for (Map.Entry<String, Cup> entry : CUPS.entrySet()) {
            if (entry.getValue() == fight.cup) {
                PlayerRpg.get(player).flags.add("giai_" + entry.getKey());
                Quests.event(player, "cup", entry.getKey());
            }
        }
        PlayerRpg.changed(player);
    }

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player) || player.tickCount % 20 != 0) {
            return;
        }
        Fight fight = FIGHTS.get(player.getUUID());
        if (fight == null) {
            return;
        }
        Vec3 at = center();
        if (Math.hypot(player.getX() - at.x, player.getZ() - at.z) > EDGE || Math.abs(player.getY() - at.y) > 6) {
            end(player, fight, false);
            return;
        }
        if (fight.mobs.stream().anyMatch(RpgMob::isAlive)) {
            fight.mobs.stream().filter(m -> m.isAlive() && m.getTarget() == null).forEach(m -> m.setTarget(player));
            return;
        }
        if (!fight.mobs.isEmpty()) {
            fight.mobs = List.of();
            if (fight.cup != null && fight.wave >= fight.cup.waves.length) {
                end(player, fight, true);
                return;
            }
            fight.pause = 6;
            player.heal(player.getMaxHealth() * 0.2f);
        }
        if (--fight.pause <= 0) {
            spawn(player, fight);
        } else if (fight.pause <= 3) {
            City.say(player, String.valueOf(fight.pause));
        }
    }

    /** Gục trong sân thì được khiêng ra, không tính là chết. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && FIGHTS.containsKey(player.getUUID())) {
            event.setCanceled(true);
            player.setHealth(1);
            end(player, FIGHTS.get(player.getUUID()), false);
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        Fight fight = FIGHTS.remove(event.getEntity().getUUID());
        if (fight != null) {
            fight.mobs.forEach(RpgMob::discard);
        }
    }

    @SubscribeEvent
    public static void onStop(ServerStoppedEvent event) {
        FIGHTS.clear();
    }
}
