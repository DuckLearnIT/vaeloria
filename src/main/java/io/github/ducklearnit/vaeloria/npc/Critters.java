package io.github.ducklearnit.vaeloria.npc;

import com.google.gson.reflect.TypeToken;
import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.story.Flags;
import io.github.ducklearnit.vaeloria.story.WorldStory;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Gia súc, chó mèo, cá: chỉ có mặt khi người chơi ở gần, đi xa thì cất đi, không bao giờ ghi xuống đĩa. */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID)
public final class Critters {
    private static final String TAG = "vaeloria_ambient";

    private record Herd(String at, String type, int count, int spread, String when, String nbt) {}

    private static final List<Herd> HERDS = NpcData.read("/data/vaeloria/story/critters.json", new TypeToken<ArrayList<Herd>>() {});
    private static final Map<Integer, List<Entity>> OUT = new HashMap<>();

    private Critters() {}

    @SubscribeEvent
    public static void onTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD || HERDS.isEmpty()) {
            return;
        }
        // Mỗi tick chỉ xét một bầy.
        int i = (int) (level.getGameTime() % Math.max(HERDS.size(), 40));
        if (i >= HERDS.size()) {
            return;
        }
        Herd herd = HERDS.get(i);
        Vec3 at = NpcData.position(herd.at);
        List<Entity> out = OUT.get(i);
        if (at == null) {
            return;
        }
        boolean wanted = Flags.holds(herd.when, Flags.world(level, WorldStory.get(level)::has));
        if (out != null) {
            if (!wanted || level.getNearestPlayer(at.x, at.y, at.z, 88, false) == null) {
                out.forEach(Entity::discard);
                OUT.remove(i);
            }
            return;
        }
        if (!wanted || level.getNearestPlayer(at.x, at.y, at.z, 56, false) == null || !level.isPositionEntityTicking(BlockPos.containing(at))) {
            return;
        }
        out = new ArrayList<>();
        for (int n = 0; n < herd.count; n++) {
            Entity entity = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.tryParse(herd.type)).create(level);
            if (entity == null) {
                break;
            }
            double a = level.random.nextDouble() * Math.PI * 2, r = Math.sqrt(level.random.nextDouble()) * herd.spread;
            double x = at.x + Math.cos(a) * r, z = at.z + Math.sin(a) * r, y = at.y;
            if (!(entity instanceof WaterAnimal) && herd.spread > 0) {
                int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(z));
                if (Math.abs(top - at.y) > 2.5) {
                    x = at.x;
                    z = at.z;
                } else {
                    y = top;
                }
            }
            if (herd.nbt != null) {
                try {
                    CompoundTag tag = entity.saveWithoutId(new CompoundTag());
                    entity.load(tag.merge(TagParser.parseTag(herd.nbt)));
                } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
                    throw new IllegalArgumentException(herd.nbt, e);
                }
            }
            entity.moveTo(x, y, z, level.random.nextFloat() * 360, 0);
            entity.addTag(TAG);
            entity.setInvulnerable(true);
            if (entity instanceof Mob mob) {
                mob.setPersistenceRequired();
                mob.restrictTo(BlockPos.containing(at), Math.max(2, herd.spread + 2));
                if (entity instanceof AgeableMob ageable && n % 4 == 3) {
                    ageable.setAge(-100000);
                }
            }
            level.addFreshEntity(entity);
            out.add(entity);
        }
        OUT.put(i, out);
    }

    /** Con nào lỡ ghi xuống đĩa thì bỏ khi nạp lại, bầy sẽ được đặt mới. */
    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.loadedFromDisk() && event.getEntity().getTags().contains(TAG)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onStop(ServerStoppedEvent event) {
        OUT.clear();
    }
}
