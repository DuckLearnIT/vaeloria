package io.github.ducklearnit.vaeloria.story;

import com.google.gson.reflect.TypeToken;
import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.combat.PlayerCombat;
import io.github.ducklearnit.vaeloria.npc.NpcData;
import io.github.ducklearnit.vaeloria.npc.NpcEntity;
import io.github.ducklearnit.vaeloria.registry.ModEntities;
import io.github.ducklearnit.vaeloria.rpg.PlayerRpg;
import io.github.ducklearnit.vaeloria.world.WorldMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Sự kiện ven đường ở Aurelia (bản thử): mỗi người tối đa 1 sự kiện gần mình, đi xa tự dọn, không ghi xuống đĩa.
 * Đọc dữ liệu từ {@code data/vaeloria/story/road_events.json}.
 */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID)
public final class RoadEvents {
    private static final long INITIAL_GRACE = 1800; // 90 giây đầu chưa bật để mở màn gọn gàng
    private static final long MIN_COOLDOWN = 4800;  // 4 phút
    private static final long MAX_COOLDOWN = 7200;  // 6 phút
    private static final long EVENT_TTL = 3600;     // tối đa 3 phút nếu không ai ghé
    private static final double DESPAWN_DIST_SQ = 68 * 68;

    private static final class Active {
        final RoadEventRules.EventDef def;
        final Vec3 at;
        final long expiresAt;
        NpcEntity actor;
        boolean rewarded;
        long fadeAt;

        Active(RoadEventRules.EventDef def, Vec3 at, long expiresAt, NpcEntity actor) {
            this.def = def;
            this.at = at;
            this.expiresAt = expiresAt;
            this.actor = actor;
        }
    }

    private static final RoadEventRules.Book BOOK =
            NpcData.read("/data/vaeloria/story/road_events.json", new TypeToken<RoadEventRules.Book>() {});
    private static final Map<UUID, Active> ACTIVE = new HashMap<>();
    private static final Map<UUID, Long> NEXT = new HashMap<>();

    private RoadEvents() {}

    @SubscribeEvent
    public static void onTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)
                || level.dimension() != Level.OVERWORLD || level.getGameTime() % 20 != 13) {
            return;
        }
        long now = level.getGameTime();
        for (ServerPlayer player : level.players()) {
            if (player.isSpectator()) {
                continue;
            }
            UUID id = player.getUUID();
            Active active = ACTIVE.get(id);
            if (active != null) {
                tickActive(level, player, id, active, now);
                continue;
            }
            long nextAllowed = NEXT.computeIfAbsent(id, k -> now + INITIAL_GRACE);
            trySpawn(level, player, id, now, nextAllowed);
        }
    }

    private static void tickActive(ServerLevel level, ServerPlayer player, UUID id, Active active, long now) {
        boolean actorLost = active.actor != null && (active.actor.isRemoved() || active.actor.level() != level);
        boolean far = player.position().distanceToSqr(active.at) > DESPAWN_DIST_SQ;
        boolean expired = now >= active.expiresAt || (active.fadeAt > 0 && now >= active.fadeAt);
        if (actorLost || far || expired) {
            if (active.fadeAt > 0 && active.actor != null && !active.actor.isRemoved()) {
                level.sendParticles(ParticleTypes.CLOUD, active.at.x, active.at.y + 1.0, active.at.z, 12, 0.4, 0.6, 0.4, 0.02);
            }
            clear(id);
            return;
        }
        switch (active.def.kind()) {
            case "anomaly" -> {
                if (active.def.anomaly()) {
                    level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, active.at.x, active.at.y + 0.15, active.at.z, 2, 0.6, 0.15, 0.6, 0.01);
                    if (level.random.nextInt(3) == 0) {
                        level.playSound(null, BlockPos.containing(active.at), SoundEvents.SOUL_ESCAPE, SoundSource.AMBIENT, 0.18f, 0.6f);
                    }
                } else {
                    level.sendParticles(ParticleTypes.HAPPY_VILLAGER, active.at.x, active.at.y + 0.25, active.at.z, 2, 0.6, 0.15, 0.6, 0.02);
                }
                if (!active.rewarded && player.position().distanceToSqr(active.at) < 4.5 * 4.5) {
                    grant(player, active, true);
                }
            }
            case "ambient" -> {
                level.sendParticles(ParticleTypes.END_ROD, active.at.x, active.at.y + 0.9, active.at.z, 2, 2.2, 0.6, 2.2, 0.008);
                if (!active.rewarded && player.position().distanceToSqr(active.at) < 6.0 * 6.0) {
                    active.rewarded = true;
                    String text = RoadEventRules.pickLine(active.def, Flags.world(level, WorldStory.get(level)::has));
                    if (!text.isEmpty()) {
                        player.displayClientMessage(Component.literal(text), true);
                    }
                }
            }
            case "actor" -> {
                if ("tho_san_bep_trai".equals(active.def.id())) {
                    level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, active.at.x + 1.0, active.at.y + 0.3, active.at.z, 1, 0.1, 0.1, 0.1, 0.02);
                } else if ("bong_ao_tro".equals(active.def.id())) {
                    level.sendParticles(ParticleTypes.SMOKE, active.at.x, active.at.y + 0.8, active.at.z, 1, 0.3, 0.5, 0.3, 0.01);
                }
            }
            default -> { }
        }
    }

    private static void trySpawn(ServerLevel level, ServerPlayer player, UUID id, long now, long nextAllowed) {
        WorldMap map = WorldMap.get();
        int px = player.getBlockX(), pz = player.getBlockZ();
        boolean inTown = map.townAt(px, pz, 28) != null;
        String region = map.regionId(px, pz);
        if (!RoadEventRules.canTrigger(inTown, PlayerCombat.fighting(player), false, now, nextAllowed, region, BOOK.events())) {
            return;
        }
        if (!level.canSeeSky(player.blockPosition().above())) {
            return;
        }
        var has = Flags.world(level, WorldStory.get(level)::has);
        RoadEventRules.EventDef def = RoadEventRules.pickEvent(BOOK.events(), region, has, level.random.nextDouble());
        if (def == null) {
            NEXT.put(id, now + 600);
            return;
        }
        Vec3 at = pickSpot(level, player, map);
        if (at == null) {
            NEXT.put(id, now + 400);
            return;
        }
        NpcEntity actor = null;
        if ("actor".equals(def.kind()) && def.actor() != null) {
            actor = new NpcEntity(ModEntities.NPC.get(), level);
            float face = (float) Math.toDegrees(Math.atan2(player.getZ() - at.z, player.getX() - at.x)) - 90;
            actor.setupRoadEvent(def.id(), new double[] {at.x, at.y, at.z, face}, def.actor().pose(), def.actor().hand());
            if (!level.addFreshEntity(actor)) {
                NEXT.put(id, now + 400);
                return;
            }
        }
        ACTIVE.put(id, new Active(def, at, now + EVENT_TTL, actor));
        NEXT.put(id, now + MIN_COOLDOWN + level.random.nextInt((int) (MAX_COOLDOWN - MIN_COOLDOWN)));
        // Thỉnh thoảng thêm tiếng chim vụt bay khi chạy ngoài đồng ban ngày
        if (!level.isRaining() && has.test("t:day") && player.isSprinting() && level.random.nextInt(3) == 0) {
            level.sendParticles(ParticleTypes.CLOUD, at.x, at.y + 1.5, at.z, 8, 1.4, 0.5, 1.4, 0.06);
            level.playSound(null, BlockPos.containing(at), SoundEvents.PARROT_FLY, SoundSource.AMBIENT, 0.25f, 0.9f);
        }
    }

    private static Vec3 pickSpot(ServerLevel level, ServerPlayer player, WorldMap map) {
        RandomSource random = level.random;
        float baseYaw = player.getYRot();
        for (int i = 0; i < 12; i++) {
            double angle = Math.toRadians(baseYaw + (random.nextDouble() - 0.5) * 90);
            double dist = 18 + random.nextDouble() * 8;
            int x = (int) Math.floor(player.getX() - Math.sin(angle) * dist);
            int z = (int) Math.floor(player.getZ() + Math.cos(angle) * dist);
            if (map.barrier(x, z) || map.townAt(x, z, 24) != null) {
                continue;
            }
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            if (Math.abs(y - player.getY()) > 6) {
                continue;
            }
            BlockPos pos = new BlockPos(x, y, z);
            if (!level.isPositionEntityTicking(pos) || !level.getFluidState(pos).isEmpty() || !level.getFluidState(pos.below()).isEmpty()) {
                continue;
            }
            if (!level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)) {
                continue;
            }
            return new Vec3(x + 0.5, y, z + 0.5);
        }
        return null;
    }

    /** Xử lý khi người chơi bấm chuột phải vào nhân vật sự kiện ven đường. */
    public static void interact(ServerPlayer player, NpcEntity npc) {
        String eventId = npc.npcId().startsWith("ev:") ? npc.npcId().substring(3) : "";
        Active found = null;
        for (Active active : ACTIVE.values()) {
            if (active.actor == npc || (active.def.id().equals(eventId) && active.at.distanceToSqr(npc.position()) < 4)) {
                found = active;
                break;
            }
        }
        if (found == null) {
            return;
        }
        grant(player, found, false);
    }

    private static void grant(ServerPlayer player, Active active, boolean actionBarOnly) {
        ServerLevel level = player.serverLevel();
        var has = Flags.world(level, WorldStory.get(level)::has);
        String line = RoadEventRules.pickLine(active.def, has);
        if (active.actor != null && !line.isEmpty()) {
            active.actor.say(line, 60 + line.length());
        }
        if (!line.isEmpty()) {
            if (actionBarOnly) {
                player.displayClientMessage(Component.literal(line), true);
            } else {
                String who = active.def.actor() == null ? "" : active.def.actor().name() + ": ";
                player.sendSystemMessage(Component.literal(who + line));
            }
        }
        if (active.rewarded) {
            return;
        }
        active.rewarded = true;
        RoadEventRules.Reward r = active.def.reward();
        if (r != null) {
            if (r.item() != null && !r.item().isBlank()) {
                Quests.give(player, r.item());
            }
            if (r.copper() > 0) {
                PlayerRpg.addCopper(player, r.copper());
            }
            if (r.xp() > 0) {
                PlayerRpg.addXp(player, r.xp());
            }
            if (r.healPercent() > 0) {
                player.heal(player.getMaxHealth() * (r.healPercent() / 100f));
            }
            if (r.buffSeconds() > 0) {
                PlayerCombat.state(player).boostUntil = Math.max(PlayerCombat.state(player).boostUntil, player.tickCount + r.buffSeconds() * 20);
                player.displayClientMessage(Component.literal("Thể lực hồi nhanh hơn trong " + r.buffSeconds() + " giây."), true);
            }
        }
        if (active.def.fadeAfterInteract()) {
            active.fadeAt = level.getGameTime() + 100;
        }
    }

    /** Kiểm tra có khe rò sương hoặc bóng áo tro gần vị trí này không (dùng cho Ngựa Đèn). */
    public static boolean nearAnomaly(ServerLevel level, BlockPos pos, double range) {
        double maxSq = range * range;
        for (Active active : ACTIVE.values()) {
            if (active.def.anomaly() && active.at.distanceToSqr(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5) <= maxSq) {
                return true;
            }
        }
        return false;
    }

    private static void clear(UUID id) {
        Active active = ACTIVE.remove(id);
        if (active != null && active.actor != null && !active.actor.isRemoved()) {
            active.actor.discard();
        }
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.loadedFromDisk() && event.getEntity().getTags().contains(NpcEntity.ROAD_EVENT_TAG)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        UUID id = event.getEntity().getUUID();
        clear(id);
        NEXT.remove(id);
    }

    @SubscribeEvent
    public static void onStop(ServerStoppedEvent event) {
        ACTIVE.clear();
        NEXT.clear();
    }
}
