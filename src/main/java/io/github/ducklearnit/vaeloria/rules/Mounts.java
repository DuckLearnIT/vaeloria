package io.github.ducklearnit.vaeloria.rules;

import io.github.ducklearnit.vaeloria.combat.PlayerCombat;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import io.github.ducklearnit.vaeloria.npc.NpcData;
import io.github.ducklearnit.vaeloria.platform.EntityJoinLevelEvent;
import io.github.ducklearnit.vaeloria.platform.LivingHurtEvent;
import io.github.ducklearnit.vaeloria.platform.PlayerEvent;
import io.github.ducklearnit.vaeloria.platform.SubscribeEvent;
import io.github.ducklearnit.vaeloria.platform.TickEvent;
import io.github.ducklearnit.vaeloria.rpg.PlayerRpg;
import io.github.ducklearnit.vaeloria.story.RoadEvents;
import io.github.ducklearnit.vaeloria.story.WorldStory;
import io.github.ducklearnit.vaeloria.world.Continent;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.phys.Vec3;

/** Ngựa riêng của người chơi: phím V gọi tới, đi xa thì tự về. Không lưu xuống đĩa nên không bao giờ nhân đôi. */
public final class Mounts {
    public static final String FLAG = "horse";
    private static final String TAG = "vaeloria_mount";
    /** 0,2609 là 11 khối mỗi giây. */
    private static final double SPEED = 0.2609;
    private static final Map<UUID, Horse> OUT = new HashMap<>();
    private static final Map<UUID, Long> SENSE_NEXT = new HashMap<>();

    private Mounts() {}

    public static void unlock(ServerPlayer player) {
        if (PlayerRpg.get(player).flags.add(FLAG)) {
            VaeloriaNetwork.toast(player, Component.translatable("toast.vaeloria.horse"), Component.translatable("toast.vaeloria.horse.detail"));
            PlayerRpg.changed(player);
        }
        call(player);
    }

    public static void call(ServerPlayer player) {
        if (!PlayerRpg.get(player).flags.contains(FLAG)) {
            player.displayClientMessage(Component.translatable("rule.vaeloria.no_horse"), true);
            return;
        }
        if (player.isPassenger()) {
            return;
        }
        ServerLevel level = player.serverLevel();
        if (PlayerCombat.fighting(player) || !level.canSeeSky(player.blockPosition().above()) && level.getMaxLocalRawBrightness(player.blockPosition()) < 4) {
            player.displayClientMessage(Component.translatable("rule.vaeloria.horse_here"), true);
            return;
        }
        Vec3 at = spot(level, player);
        if (at == null) {
            player.displayClientMessage(Component.translatable("rule.vaeloria.horse_here"), true);
            return;
        }
        Horse horse = OUT.get(player.getUUID());
        if (horse == null || horse.isRemoved()) {
            horse = create(level, player);
            horse.moveTo(at.x, at.y, at.z, player.getYRot(), 0);
            level.addFreshEntity(horse);
            OUT.put(player.getUUID(), horse);
        } else {
            horse.teleportTo(at.x, at.y, at.z);
        }
        level.sendParticles(ParticleTypes.CLOUD, at.x, at.y + 0.6, at.z, 14, 0.6, 0.4, 0.6, 0.02);
        level.playSound(null, player.blockPosition(), SoundEvents.HORSE_AMBIENT, SoundSource.NEUTRAL, 0.8f, 1);
    }

    private static Horse create(ServerLevel level, ServerPlayer player) {
        Horse horse = new LanternHorse(io.github.ducklearnit.vaeloria.registry.ModEntities.HORSE.get(), level);
        CompoundTag look = new CompoundTag();
        horse.addAdditionalSaveData(look);
        look.putInt("Variant", 3 | 2 << 8); // lông hạt dẻ, chân và trán trắng
        horse.readAdditionalSaveData(look);
        horse.setAge(0);
        horse.setTamed(true);
        horse.setOwnerUUID(player.getUUID());
        horse.equipSaddle(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.SADDLE), null);
        horse.setCustomName(Component.literal("Ngựa Đèn"));
        horse.addTag(TAG);
        horse.setPersistenceRequired();
        horse.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(SPEED);
        horse.getAttribute(Attributes.JUMP_STRENGTH).setBaseValue(0.75);
        horse.getAttribute(Attributes.MAX_HEALTH).setBaseValue(60);
        horse.getAttribute(Attributes.STEP_HEIGHT).setBaseValue(1.25);
        horse.setHealth(60);
        return horse;
    }

    private static Vec3 spot(ServerLevel level, ServerPlayer player) {
        for (int i = 0; i < 24; i++) {
            double angle = Math.toRadians(player.getYRot() + 60 + i * 47), far = 2.2 + i * 0.12;
            BlockPos base = BlockPos.containing(player.getX() - Math.sin(angle) * far, player.getY(), player.getZ() + Math.cos(angle) * far);
            for (int dy = 2; dy >= -3; dy--) {
                BlockPos pos = base.offset(0, dy, 0);
                Vec3 at = Vec3.atBottomCenterOf(pos);
                if (level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), net.minecraft.core.Direction.UP) && level.getFluidState(pos).isEmpty()
                        && level.noCollision(EntityType.HORSE.getDimensions().makeBoundingBox(at))) {
                    return at;
                }
            }
        }
        return null;
    }

    private static void sendHome(UUID owner) {
        Horse horse = OUT.remove(owner);
        if (horse != null && !horse.isRemoved()) {
            horse.ejectPassengers();
            horse.discard();
        }
    }

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer player && player.tickCount % 40 == 0) {
            Horse horse = OUT.get(player.getUUID());
            if (horse != null && (horse.isRemoved() || horse.level() != player.level() || horse.distanceToSqr(player) > 64 * 64)) {
                sendHome(player.getUUID());
            } else if (horse != null && player.getVehicle() == horse) {
                sense(player, horse);
            }
        }
    }

    /** Ngựa Đèn khẽ dậm chân khi lại gần khe rò sương, bóng áo tro, Giếng Cổ hay cột đá trắng trước khi gỡ Mảnh Địa Mạch. */
    private static void sense(ServerPlayer player, Horse horse) {
        ServerLevel level = player.serverLevel();
        if (!Continent.is(level)) {
            return;
        }
        long now = level.getGameTime();
        if (now < SENSE_NEXT.getOrDefault(player.getUUID(), 0L)) {
            return;
        }
        boolean anomaly = RoadEvents.nearAnomaly(level, horse.blockPosition(), 26);
        if (!anomaly && !WorldStory.get(level).has("seal_1")) {
            for (String landmark : new String[] {"cot_trang", "gieng_co"}) {
                Vec3 at = NpcData.position(landmark);
                if (at != null && at.distanceToSqr(horse.position()) <= 24 * 24) {
                    anomaly = true;
                    break;
                }
            }
        }
        if (anomaly) {
            SENSE_NEXT.put(player.getUUID(), now + 900);
            level.sendParticles(ParticleTypes.END_ROD, horse.getX(), horse.getY() + 1.5, horse.getZ(), 8, 0.35, 0.35, 0.35, 0.02);
            level.playSound(null, horse.blockPosition(), SoundEvents.HORSE_BREATHE, SoundSource.NEUTRAL, 0.65f, 0.9f);
            player.displayClientMessage(Component.literal("Ngựa Đèn khẽ dậm chân, bờm nó sáng khác lạ."), true);
        }
    }

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        if (event.getEntity().getTags().contains(TAG)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        sendHome(event.getEntity().getUUID());
        SENSE_NEXT.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        sendHome(event.getEntity().getUUID());
    }

    /** Ngựa còn sót trong file lưu (ví dụ game tắt đột ngột) thì bỏ khi nạp lại. */
    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.loadedFromDisk() && event.getEntity().getTags().contains(TAG)) {
            event.setCanceled(true);
        }
    }
}
