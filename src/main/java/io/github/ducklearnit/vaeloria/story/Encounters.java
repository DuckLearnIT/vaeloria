package io.github.ducklearnit.vaeloria.story;

import com.google.gson.reflect.TypeToken;
import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.core.Balance;
import io.github.ducklearnit.vaeloria.mob.MobKind;
import io.github.ducklearnit.vaeloria.mob.RpgMob;
import io.github.ducklearnit.vaeloria.npc.NpcData;
import io.github.ducklearnit.vaeloria.registry.ModEntities;
import io.github.ducklearnit.vaeloria.rpg.PlayerRpg;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Các nhóm quái đặt sẵn. Nhóm chỉ hiện khi có người tới gần, dọn sạch thì nghỉ vài ngày rồi trở lại. */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID)
public final class Encounters {
    private static final long DAY = 24000;

    /**
     * {@code mobs} viết dạng "deserter*3". {@code days} là số ngày nghỉ, 0 là một lần rồi thôi.
     * {@code when} và {@code flag}: điều kiện xuất hiện và cờ thế giới bật khi dọn sạch.
     * {@code trail}: đường dấu chân dẫn vào ổ, từng cặp x và z.
     */
    public record Encounter(String at, float spread, int level, List<String> mobs, int days, String when, String flag, float near, String quest, float[] trail) {
        /** Nhóm của bài thử nghề: chỉ hiện khi có người ở gần đang làm đúng bước đó, làm lại bao nhiêu lần cũng được. */
        boolean wanted(ServerLevel level, Vec3 at, double range) {
            return quest == null || level.players().stream().anyMatch(p -> p.isAlive() && p.position().distanceToSqr(at) < range * range && Dialogues.holds(p, quest));
        }
    }

    private static final Map<String, Encounter> FIXED = NpcData.read("/data/vaeloria/story/encounters.json", new TypeToken<LinkedHashMap<String, Encounter>>() {});
    private static final Map<String, List<RpgMob>> ALIVE = new HashMap<>();

    private Encounters() {}

    @SubscribeEvent
    public static void onTick(TickEvent.LevelTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.level instanceof ServerLevel level && level.dimension() == Level.OVERWORLD && level.getGameTime() % 20 == 7) {
            FIXED.forEach((id, encounter) -> {
                Vec3 at = NpcData.position(encounter.at);
                if (at != null) {
                    update(level, id, encounter, at);
                }
            });
        }
    }

    /** Giữ một nhóm quái ở {@code at}; gọi đều đặn mỗi giây. */
    public static void update(ServerLevel level, String id, Encounter encounter, Vec3 at) {
        double near = encounter.near > 0 ? encounter.near : 38;
        boolean player = level.players().stream().anyMatch(p -> !p.isSpectator() && p.position().distanceToSqr(at) < near * near);
        List<RpgMob> mobs = ALIVE.get(id);
        if (mobs != null) {
            boolean dead = mobs.stream().noneMatch(LivingEntity::isAlive);
            boolean gone = level.players().stream().noneMatch(p -> p.position().distanceToSqr(at) < (near + 40) * (near + 40));
            if (dead || gone || !encounter.wanted(level, at, near + 40) || !Flags.holds(encounter.when, Flags.world(level, WorldStory.get(level)::has))) {
                mobs.forEach(RpgMob::discard);
                ALIVE.remove(id);
            }
            return;
        }
        WorldStory story = WorldStory.get(level);
        boolean resting = encounter.quest == null && (story.has("cleared:" + id) || story.waiting("enc:" + id, level.getGameTime()));
        if (!player || !level.isPositionEntityTicking(BlockPos.containing(at)) || resting || !encounter.wanted(level, at, near) || !Flags.holds(encounter.when, Flags.world(level, story::has))) {
            return;
        }
        List<RpgMob> spawned = new ArrayList<>();
        RandomSource random = level.random;
        for (String entry : encounter.mobs) {
            String[] parts = entry.split("\\*");
            MobKind kind = MobKind.valueOf(parts[0].toUpperCase(java.util.Locale.ROOT));
            for (int i = parts.length > 1 ? Integer.parseInt(parts[1]) : 1; i > 0; i--) {
                RpgMob mob = new RpgMob(ModEntities.MOBS.get(kind).get(), level, kind);
                boolean center = kind.rank != Balance.Rank.NORMAL;
                Vec3 place = center ? at : spot(level, at, encounter.spread > 0 ? encounter.spread : 6, mob, random);
                mob.moveTo(place.x, place.y, place.z, random.nextFloat() * 360, 0);
                mob.encounter = id;
                mob.setLevel(encounter.level);
                mob.restrictTo(BlockPos.containing(at), (int) Math.max(18, encounter.spread * 2.4f));
                level.addFreshEntity(mob);
                spawned.add(mob);
            }
        }
        ALIVE.put(id, spawned);
    }

    public interface Lair {
        void at(String id, Encounter encounter, Vec3 at);
    }

    /** Các ổ ngoài trời quanh người chơi mà lúc này đang có quái, hoặc sẽ có khi tới gần. */
    public static void wild(ServerPlayer player, double range, Lair each) {
        ServerLevel level = player.serverLevel();
        WorldStory story = WorldStory.get(level);
        FIXED.forEach((id, encounter) -> {
            Vec3 at = NpcData.position(encounter.at);
            double far = encounter.trail == null ? range : range + 90;
            if (at == null || at.distanceToSqr(player.position()) > far * far || encounter.quest == null && (story.has("cleared:" + id) || story.waiting("enc:" + id, level.getGameTime()))
                    || encounter.quest != null && !Dialogues.holds(player, encounter.quest) || !Flags.holds(encounter.when, Flags.world(level, story::has))
                    || at.y + 6 < io.github.ducklearnit.vaeloria.world.WorldMap.get().height((int) at.x, (int) at.z)) {
                return;
            }
            each.at(id, encounter, at);
        });
    }

    private static Vec3 spot(ServerLevel level, Vec3 at, float spread, RpgMob mob, RandomSource random) {
        for (int tries = 0; tries < 24; tries++) {
            double a = random.nextDouble() * Math.PI * 2, r = Math.sqrt(random.nextDouble()) * spread;
            BlockPos.MutableBlockPos pos = BlockPos.containing(at.x + Math.cos(a) * r, at.y + 3, at.z + Math.sin(a) * r).mutable();
            for (int down = 0; down < 7; down++, pos.move(0, -1, 0)) {
                if (level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), net.minecraft.core.Direction.UP)
                        && level.noCollision(mob.getType().getAABB(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5))) {
                    return Vec3.atBottomCenterOf(pos);
                }
            }
        }
        return at;
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof RpgMob mob) || !(mob.level() instanceof ServerLevel level)) {
            return;
        }
        if (Yard.SPAR.equals(mob.encounter)) { // đấu tập, không tính
            return;
        }
        if (event.getSource().getEntity() instanceof ServerPlayer player) {
            Loot.drop(player, mob);
            Quests.event(player, "kill", mob.kind().id());
            PlayerRpg.addXp(player, Balance.mobXp(mob.level_(), mob.kind().rank));
        }
        cleared(level, mob);
    }

    /** Con vật được cứu chứ không bị hạ: nhóm coi như đã dọn xong, còn nó thì tự bỏ đi. */
    public static void spared(ServerLevel level, RpgMob mob) {
        cleared(level, mob);
        mob.encounter = "";
    }

    private static void cleared(ServerLevel level, RpgMob mob) {
        List<RpgMob> group = ALIVE.get(mob.encounter);
        if (group == null || group.stream().anyMatch(other -> other != mob && other.isAlive())) {
            return;
        }
        WorldStory story = WorldStory.get(level);
        Encounter encounter = FIXED.get(mob.encounter);
        int days = encounter == null ? 3 : encounter.days;
        if (encounter != null && encounter.quest != null) {
            ALIVE.remove(mob.encounter);
        } else if (days == 0) {
            story.set("cleared:" + mob.encounter, true);
        } else {
            story.wait("enc:" + mob.encounter, level.getGameTime() + days * DAY);
        }
        if (encounter != null && encounter.flag != null) {
            story.set(encounter.flag, true);
        }
        if (mob.kind() == MobKind.VAELEN) { // không ai chết ở đây: ông khuỵu xuống, phần còn lại do NPC cùng tên diễn
            mob.discard();
            io.github.ducklearnit.vaeloria.npc.NpcManager.refresh(level);
        }
        level.players().stream().filter(p -> p.distanceToSqr(mob) < 60 * 60).forEach(p -> {
            Quests.event(p, "clear", mob.encounter);
            PlayerRpg.changed(p);
        });
    }

    public static void forget(ServerLevel level, String id) {
        WorldStory story = WorldStory.get(level);
        story.set("cleared:" + id, false);
        story.wait("enc:" + id, 0);
    }

    @SubscribeEvent
    public static void onStop(ServerStoppedEvent event) {
        ALIVE.clear();
    }
}
