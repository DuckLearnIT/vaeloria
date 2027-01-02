package io.github.ducklearnit.vaeloria.npc;

import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;

/** Một nhân vật có chỗ theo giờ và theo cốt truyện, tự đi bộ giữa các chỗ. Không lưu ra đĩa: {@link NpcManager} luôn đặt lại theo danh sách. */
public final class NpcEntity extends PathfinderMob {
    private static final EntityDataAccessor<String> ID = SynchedEntityData.defineId(NpcEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> STANCE = SynchedEntityData.defineId(NpcEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> BUBBLE = SynchedEntityData.defineId(NpcEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Boolean> SHELTER = SynchedEntityData.defineId(NpcEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> CHATTING = SynchedEntityData.defineId(NpcEntity.class, EntityDataSerializers.BOOLEAN);
    /** Các dáng của người trong Tĩnh Miên. */
    private static final Set<String> STILL = Set.of("tinhmien", "tinhmien_giuong", "tinhmien_dung", "guc");
    private static final Set<String> SHELTERABLE = Set.of("dao", "choi", "work", "sweep", "tend", "write", "read", "carry", "grind", "fish", "lantern", "play_lute", "folded");
    private static final double WALK = 0.5;
    public static final String ROAD_EVENT_TAG = "vaeloria_roadevent";

    private NpcData.Station station;
    private Vec3 home = Vec3.ZERO;
    private float homeYaw;
    private boolean walking;
    private int walkTicks;
    private int stuck;
    private int tries;
    private int bubbleTicks;
    private int roam;
    private int chatTicks;
    private Vec3 chatTarget;
    private Vec3 lastSpot = Vec3.ZERO;
    long greetedAt = -9999;

    public NpcEntity(EntityType<? extends NpcEntity> type, Level level) {
        super(type, level);
        setInvulnerable(true);
        setPersistenceRequired();
        getAttribute(Attributes.STEP_HEIGHT).setBaseValue(1);
        if (getNavigation() instanceof GroundPathNavigation ground) {
            ground.setCanOpenDoors(true);
            ground.setMaxVisitedNodesMultiplier(4);
        }
        setPathfindingMalus(PathType.WATER, 16);
        setPathfindingMalus(PathType.DANGER_FIRE, 16);
        setPathfindingMalus(PathType.DAMAGE_FIRE, -1);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new OpenDoorGoal(this, true));
    }

    void setup(String id) {
        entityData.set(ID, id);
        NpcData.Npc npc = NpcData.lookup(id);
        setCustomName(Component.literal(npc == null ? id : npc.name()));
    }

    /** Đặt NPC tạm cho sự kiện ven đường: không lưu đĩa và tự xóa khi người chơi đi xa. */
    public void setupRoadEvent(String eventId, double[] at, String pose, String hand) {
        String id = "ev:" + eventId;
        entityData.set(ID, id);
        NpcData.Npc npc = NpcData.lookup(id);
        setCustomName(Component.literal(npc == null ? eventId : npc.name()));
        addTag(ROAD_EVENT_TAG);
        station = new NpcData.Station(null, 0, 0, "", pose, hand);
        home = new Vec3(at[0], at[1], at[2]);
        homeYaw = (float) at[3];
        settle();
    }

    public boolean isRoadEvent() {
        return npcId().startsWith("ev:");
    }

    public boolean sheltering() {
        return entityData.get(SHELTER);
    }

    public boolean chatting() {
        return entityData.get(CHATTING);
    }

    /** Tạm dừng đi lại và quay mặt về phía người đang nói chuyện cặp. */
    public void faceChat(NpcEntity other, int ticks) {
        if (other == null || asleep() || inBed()) {
            return;
        }
        chatTarget = other.position();
        chatTicks = Math.max(chatTicks, ticks);
        entityData.set(CHATTING, true);
        if (roams(stance()) || walking) {
            getNavigation().stop();
        }
    }

    /** Ánh xạ dáng {@code work} chung sang đúng việc của từng người ở Aurelia. */
    public static String resolveWorkPose(String id, String rawPose) {
        if (!"work".equals(rawPose) || id == null) {
            return rawPose == null ? "" : rawPose;
        }
        return switch (id) {
            case "hilda" -> "sweep";
            case "dan_anh", "bram", "linh_c" -> "carry";
            case "dan_ruong", "dan_co", "berta", "dan_banh", "gaston", "linh_b" -> "tend";
            case "elara", "greta", "dan_det", "noor" -> "write";
            case "dan_da" -> "grind";
            default -> "work";
        };
    }

    NpcData.Station station() {
        return station;
    }

    /** Sang chỗ mới: đi bộ nếu có người ở gần nhìn thấy, không thì có mặt luôn. */
    void go(NpcData.Station next, double[] at, boolean watched) {
        station = next;
        home = new Vec3(at[0], at[1], at[2]);
        homeYaw = (float) at[3];
        tries = 0;
        if (!watched || STILL.contains(entityData.get(STANCE)) || position().distanceToSqr(home) < 0.6 || !path()) {
            settle();
        }
    }

    private boolean path() {
        entityData.set(STANCE, "");
        setNoGravity(false);
        Path path = getNavigation().createPath(home.x, home.y, home.z, 0);
        if (path == null || path.getNodeCount() < 2 && position().distanceToSqr(home) > 4) {
            return false;
        }
        walking = getNavigation().moveTo(path, WALK * ("chay".equals(station.pose()) ? 1.7 : 1));
        walkTicks = 0;
        stuck = 0;
        return walking;
    }

    private void settle() {
        walking = false;
        getNavigation().stop();
        setDeltaMovement(Vec3.ZERO);
        String pose = resolveWorkPose(npcId(), station.pose());
        boolean loose = !isRoadEvent() && roams(pose);
        setNoGravity(!loose);
        moveTo(home.x, home.y, home.z, homeYaw, 0);
        setYHeadRot(homeYaw);
        setYBodyRot(homeYaw);
        entityData.set(STANCE, pose);
        if (station.hand() == null || station.hand().isBlank()) {
            setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        } else {
            ResourceLocation key = ResourceLocation.tryParse(station.hand());
            setItemSlot(EquipmentSlot.MAINHAND, key == null ? ItemStack.EMPTY : new ItemStack(BuiltInRegistries.ITEM.get(key)));
        }
    }

    private static boolean roams(String pose) {
        return pose.equals("choi") || pose.equals("dao");
    }

    /** Kéo về đúng chỗ nếu bị xê dịch. */
    void hold() {
        if (!walking && !roams(stance()) && position().distanceToSqr(home) > 0.04) {
            moveTo(home.x, home.y, home.z, homeYaw, 0);
        }
    }

    public void say(String text, int ticks) {
        entityData.set(BUBBLE, text);
        bubbleTicks = ticks;
    }

    public String bubble() {
        return entityData.get(BUBBLE);
    }

    public String npcId() {
        return entityData.get(ID);
    }

    public NpcData.Npc npc() {
        return NpcData.lookup(npcId());
    }

    public String stance() {
        return entityData.get(STANCE);
    }

    /** Đang trong giấc Tĩnh Miên. */
    public boolean asleep() {
        return STILL.contains(stance());
    }

    public boolean inBed() {
        return stance().equals("ngu");
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ID, "");
        builder.define(STANCE, "");
        builder.define(BUBBLE, "");
        builder.define(SHELTER, false);
        builder.define(CHATTING, false);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide) {
            return;
        }
        if (bubbleTicks > 0 && --bubbleTicks == 0) {
            entityData.set(BUBBLE, "");
        }
        if (chatTicks > 0 && --chatTicks == 0) {
            chatTarget = null;
            entityData.set(CHATTING, false);
        }
        if (tickCount % 10 == 0) {
            boolean shelter = level().isRaining() && !asleep() && !inBed()
                    && SHELTERABLE.contains(stance()) && level().canSeeSky(blockPosition().above());
            if (shelter != entityData.get(SHELTER)) {
                entityData.set(SHELTER, shelter);
            }
        }
        if (asleep() || inBed() || station == null) {
            return;
        }
        if (chatTicks > 0 && chatTarget != null) {
            faceTarget(chatTarget);
            return;
        }
        if (walking) {
            walk();
            return;
        }
        if (!isRoadEvent() && roams(stance())) {
            roam();
            return;
        }
        stand();
    }

    private void faceTarget(Vec3 target) {
        getLookControl().setLookAt(target.x, target.y + 1.4, target.z, 25, 25);
        float yaw = (float) Math.toDegrees(Math.atan2(target.z - getZ(), target.x - getX())) - 90;
        setYBodyRot(Mth.approachDegrees(yBodyRot, yaw, 9));
        setYRot(yBodyRot);
    }

    private void walk() {
        walkTicks++;
        if (position().distanceToSqr(home) < 0.8) {
            settle();
            return;
        }
        if (walkTicks % 20 == 0) {
            stuck = position().distanceToSqr(lastSpot) < 0.09 ? stuck + 1 : 0;
            lastSpot = position();
        }
        if (getNavigation().isDone() || stuck > 3) {
            if (++tries > 4 || !path()) {
                settle();
            }
        }
    }

    /** Trẻ con chạy đuổi nhau, người lớn thả bộ quanh chỗ của mình. */
    private void roam() {
        boolean child = stance().equals("choi");
        if (--roam > 0 || !getNavigation().isDone() && roam > -160) {
            return;
        }
        roam = child ? 4 + random.nextInt(30) : 90 + random.nextInt(160);
        double r = child ? 7 : 6, a = random.nextDouble() * Math.PI * 2, d = Math.sqrt(random.nextDouble()) * r;
        Path path = getNavigation().createPath(home.x + Math.cos(a) * d, home.y, home.z + Math.sin(a) * d, 1);
        if (path != null && path.canReach() && path.getNodeCount() < 24) {
            getNavigation().moveTo(path, child ? 0.92 : 0.4);
        }
        if (position().distanceToSqr(home) > 400 || getY() < home.y - 6) {
            settle();
        }
    }

    private void stand() {
        String pose = stance();
        Player near = level().getNearestPlayer(this, 6);
        float target = homeYaw;
        if (near != null && !near.isSpectator()) {
            getLookControl().setLookAt(near, 12, 20);
            target = (float) Math.toDegrees(Math.atan2(near.getZ() - getZ(), near.getX() - getX())) - 90;
            if (pose.equals("sit") || pose.equals("quy") || pose.equals("work") && near.distanceToSqr(this) > 9) {
                target = homeYaw;
            }
        }
        setYBodyRot(Mth.approachDegrees(yBodyRot, target, 7));
        setYRot(yBodyRot);
        if (pose.equals("hammer") && tickCount % 34 == 0 && (near == null || near.distanceToSqr(this) > 12)) {
            swing(InteractionHand.MAIN_HAND, true);
            level().playSound(null, blockPosition(), SoundEvents.ANVIL_USE, SoundSource.NEUTRAL, 0.25f, 1.3f + random.nextFloat() * 0.2f);
        }
        if (pose.equals("chop") && tickCount % 26 == 0) {
            swing(InteractionHand.MAIN_HAND, true);
            level().playSound(null, blockPosition(), SoundEvents.WOOD_HIT, SoundSource.NEUTRAL, 0.7f, 0.8f + random.nextFloat() * 0.2f);
        }
        if (near != null && near.distanceToSqr(this) < 144) {
            if (pose.equals("sweep") && tickCount % 32 == 0) {
                level().playSound(null, blockPosition(), SoundEvents.GRASS_STEP, SoundSource.NEUTRAL, 0.16f, 0.9f + random.nextFloat() * 0.15f);
            } else if (pose.equals("tend") && tickCount % 48 == 0) {
                level().playSound(null, blockPosition(), SoundEvents.CROP_PLANTED, SoundSource.NEUTRAL, 0.14f, 1.0f + random.nextFloat() * 0.2f);
            } else if (pose.equals("write") && tickCount % 90 == 0) {
                level().playSound(null, blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.NEUTRAL, 0.16f, 0.95f + random.nextFloat() * 0.15f);
            } else if (pose.equals("grind") && tickCount % 44 == 0) {
                level().playSound(null, blockPosition(), SoundEvents.GRINDSTONE_USE, SoundSource.NEUTRAL, 0.12f, 1.1f + random.nextFloat() * 0.15f);
            }
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand == InteractionHand.MAIN_HAND && player instanceof ServerPlayer serverPlayer) {
            if (walking) {
                getNavigation().stop();
                walkTicks = 0;
                getLookControl().setLookAt(player, 90, 90);
            }
            if (isRoadEvent()) {
                io.github.ducklearnit.vaeloria.story.RoadEvents.interact(serverPlayer, this);
            } else {
                io.github.ducklearnit.vaeloria.story.Dialogues.open(serverPlayer, this);
            }
        }
        return hand == InteractionHand.MAIN_HAND ? InteractionResult.sidedSuccess(level().isClientSide) : InteractionResult.PASS;
    }

    @Override
    public Pose getPose() {
        return Pose.STANDING;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY) && super.hurt(source, amount);
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void pushEntities() {}

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    public boolean shouldShowName() {
        return false;
    }
}
