package io.github.ducklearnit.vaeloria.mob;

import io.github.ducklearnit.vaeloria.combat.PlayerCombat;
import io.github.ducklearnit.vaeloria.core.Balance;
import io.github.ducklearnit.vaeloria.core.Cut;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Quái của mod. Mọi đòn đều có đoạn báo trước, trạng thái đòn gửi về máy khách để diễn hoạt ảnh. */
public class RpgMob extends Monster {
    private static final EntityDataAccessor<Integer> LEVEL = SynchedEntityData.defineId(RpgMob.class, EntityDataSerializers.INT);
    /** Số thứ tự đòn đang ra cộng 1, 0 là không ra đòn. */
    private static final EntityDataAccessor<Integer> MOVE = SynchedEntityData.defineId(RpgMob.class, EntityDataSerializers.INT);
    /** Nét quái đang vẽ: 0 là không vẽ, còn lại là số thứ tự hệ cộng một. */
    private static final EntityDataAccessor<Integer> DRAWN = SynchedEntityData.defineId(RpgMob.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SIDE = SynchedEntityData.defineId(RpgMob.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> OPEN = SynchedEntityData.defineId(RpgMob.class, EntityDataSerializers.INT);
    private int brokenUntil;
    /** Số đòn từ lần Vaelen vẽ phép gần nhất. */
    int sinceDrawn;
    int lastDrawn = -999;
    private static final EntityDataAccessor<Integer> STUN = SynchedEntityData.defineId(RpgMob.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(RpgMob.class, EntityDataSerializers.INT);
    public static final int CHARGE_TICKS = 12;

    private static final int CHIPS = 2;
    private final MobKind kind;
    /** Đếm từ lúc bắt đầu đòn, chạy ở cả hai phía. */
    public int moveTick;
    public int moveTickOld;
    private int cooldown = 20;
    private float poise;
    private Vec3 chargeDir = Vec3.ZERO;
    private final Set<UUID> struck = new HashSet<>();
    /** Nhóm quái sinh ra con này, để dọn và tính hạ cả nhóm. */
    public String encounter = "";
    /** Máy đo thả con này lúc nào, 0 là không đo. */
    public long benchAt;
    private int lostTicks;
    private Player taunter;
    private int tauntUntil;
    private final Woes woes = new Woes(this);
    /** Chỗ đá sắp rơi, đánh dấu bằng vòng trên sàn. */
    private final List<Vec3> marks = new java.util.ArrayList<>();

    public RpgMob(EntityType<? extends RpgMob> type, Level level, MobKind kind) {
        super(type, level);
        this.kind = kind;
        xpReward = 0;
        getAttribute(Attributes.STEP_HEIGHT).setBaseValue(1.1);
        if (kind.hand != null) {
            String id = kind.hand.contains(":") ? kind.hand : "minecraft:" + kind.hand;
            setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.tryParse(id))));
            setDropChance(EquipmentSlot.MAINHAND, 0);
            if (kind == MobKind.RORIK) { // tên ông là Hai Đao
                setItemSlot(EquipmentSlot.OFFHAND, getMainHandItem().copy());
                setDropChance(EquipmentSlot.OFFHAND, 0);
            }
        }
    }

    /** Bỏ hết ý định, đứng yên cho máy đo đánh. */
    public void numb() {
        goalSelector.removeAllGoals(goal -> true);
        targetSelector.removeAllGoals(goal -> true);
    }

    public static AttributeSupplier.Builder attributes(MobKind kind) {
        return createMonsterAttributes().add(Attributes.MOVEMENT_SPEED, kind.speed).add(Attributes.FOLLOW_RANGE, kind.rank == Balance.Rank.NORMAL ? 20 : 34)
                .add(Attributes.KNOCKBACK_RESISTANCE, kind.rank == Balance.Rank.NORMAL ? 0.2 : 1).add(Attributes.ATTACK_DAMAGE, 1);
    }

    public MobKind kind() {
        return kind;
    }

    public int level_() {
        return entityData.get(LEVEL);
    }

    public void setLevel(int level) {
        entityData.set(LEVEL, level);
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(Math.min(1024, Balance.mobHealth(level, kind.rank)));
        setHealth(getMaxHealth());
    }

    /** Máu thật có thể vượt trần 1024 của game, phần dư đổi thành giảm sát thương. */
    public double toughness() {
        return Math.max(1, Balance.mobHealth(level_(), kind.rank) / 1024);
    }

    public double attackValue() {
        return Balance.mobAttack(level_(), kind.rank);
    }

    public MobKind.Move move() {
        int index = entityData.get(MOVE);
        return index == 0 ? null : kind.moves.get(index - 1);
    }

    public boolean stunned() {
        return entityData.get(STUN) > 0;
    }

    public int phase() {
        return entityData.get(PHASE);
    }

    /** Từng phần thân, để tên bay tới biết trúng chỗ nào. */
    public io.github.ducklearnit.vaeloria.core.Spots spots() {
        return kind.look == MobKind.Look.HUMAN ? io.github.ducklearnit.vaeloria.core.Spots.of("human", kind.height / 1.9f * 0.96f) : io.github.ducklearnit.vaeloria.core.Spots.of(kind.skin, 1);
    }

    private final java.util.Map<io.github.ducklearnit.vaeloria.core.Spots.Spot, Integer> numb = new java.util.EnumMap<>(io.github.ducklearnit.vaeloria.core.Spots.Spot.class);

    /** Chỗ này vừa bị bắn hay chưa; rồi thì lần này chỉ đau chứ không có tác dụng thêm. */
    public boolean fresh(io.github.ducklearnit.vaeloria.core.Spots.Spot spot) {
        if (tickCount < numb.getOrDefault(spot, 0)) {
            return false;
        }
        numb.put(spot, tickCount + (boss() ? 220 : 130));
        return true;
    }

    // ---- rơi vũ khí, bỏ chạy

    private net.minecraft.world.entity.item.ItemEntity dropped;
    private int chips, leaveAt;
    private ItemStack lost = ItemStack.EMPTY;
    private int droppedAt;
    private Vec3 refuge;
    private int refugeUntil;
    /** Đang nấp nên khó trúng cho đau. */
    private boolean hiding;
    private int shotAt = -1000;
    int trapped;

    /** Trúng tay cầm vũ khí: vũ khí văng ra, phải chạy lại nhặt. Boss thì chỉ chậm đòn kế. */
    public void disarm(Vec3 way) {
        if (boss() || getMainHandItem().isEmpty() || dropped != null) {
            cooldown = Math.max(cooldown, 24);
            return;
        }
        cancelMove();
        lost = getMainHandItem().copy();
        setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        dropped = new net.minecraft.world.entity.item.ItemEntity(level(), getX(), getY() + getBbHeight() * 0.6, getZ(), lost.copy());
        dropped.setNeverPickUp();
        dropped.setDeltaMovement(way.x * 0.22 + (random.nextDouble() - 0.5) * 0.15, 0.24, way.z * 0.22 + (random.nextDouble() - 0.5) * 0.15);
        level().addFreshEntity(dropped);
        droppedAt = tickCount;
    }

    public boolean unarmed() {
        return dropped != null;
    }

    private void fetch() {
        int since = tickCount - droppedAt;
        if (since > 130 || dropped.isRemoved() || since > 14 && distanceToSqr(dropped) < 2.4) {
            dropped.discard();
            dropped = null;
            setItemSlot(EquipmentSlot.MAINHAND, lost);
            setDropChance(EquipmentSlot.MAINHAND, 0);
            cooldown = Math.max(cooldown, 8);
            playSound(SoundEvents.ARMOR_EQUIP_IRON.value(), 0.8f, 1.2f);
        }
    }

    /** Chạy tới một chỗ trong một lúc, không đánh ai. */
    public void flee(Vec3 to, int ticks) {
        refuge = to;
        refugeUntil = tickCount + ticks;
        cancelMove();
    }

    Vec3 refuge() {
        return tickCount < refugeUntil ? refuge : dropped != null && tickCount - droppedAt > 10 ? dropped.position() : null;
    }

    /** Bị bắn mà không với tới người bắn thì nấp, không đứng chịu trận. */
    void hide(LivingEntity from) {
        Vec3 away = net.minecraft.world.entity.ai.util.DefaultRandomPos.getPosAway(this, 14, 6, from.position());
        if (away != null) {
            flee(away, 90);
            hiding = true;
        }
    }

    public boolean hiding() {
        return hiding && tickCount < refugeUntil;
    }

    /** Trúng tinh thể trên sừng: hai phát thì vỡ, con vật tỉnh ra và chạy về rừng. */
    public void chip(net.minecraft.server.level.ServerPlayer player) {
        if (leaveAt > 0) {
            return;
        }
        Vec3 top = position().add(facing().scale(0.9)).add(0, 2.4, 0);
        io.github.ducklearnit.vaeloria.magic.Fx.at((ServerLevel) level(), io.github.ducklearnit.vaeloria.magic.Fx.Kind.BURST, io.github.ducklearnit.vaeloria.core.Element.ICE, null, top, 0.9 + 0.7 * chips);
        playSound(SoundEvents.AMETHYST_CLUSTER_BREAK, 1.6f, 0.8f + 0.2f * chips);
        if (++chips < CHIPS) {
            stun(20);
            return;
        }
        leaveAt = tickCount + 160;
        setInvulnerable(true);
        taunter = null;
        setTarget(null);
        entityData.set(PHASE, 2); // máy khách thôi vẽ tinh thể
        Vec3 away = net.minecraft.world.entity.ai.util.DefaultRandomPos.getPosAway(this, 24, 8, player.position());
        flee(away == null ? position().add(position().subtract(player.position()).normalize().scale(20)) : away, 400);
        io.github.ducklearnit.vaeloria.rpg.PlayerRpg.get(player).flags.add("huou_tha");
        io.github.ducklearnit.vaeloria.story.Encounters.spared((ServerLevel) level(), this);
    }

    /** Đã được tha, đang chạy đi: không đánh ai, không ai đánh được. */
    public boolean leaving() {
        return leaveAt > 0;
    }

    public void shot() {
        shotAt = tickCount;
    }

    boolean shotLately() {
        return tickCount - shotAt < 90;
    }

    @Override
    public void remove(RemovalReason reason) {
        if (dropped != null) {
            dropped.discard();
        }
        super.remove(reason);
    }

    public boolean boss() {
        return kind.rank == Balance.Rank.BOSS;
    }

    public float poiseFraction() {
        return poise / kind.poise;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(LEVEL, 1);
        builder.define(MOVE, 0);
        builder.define(STUN, 0);
        builder.define(DRAWN, 0);
        builder.define(SIDE, 0);
        builder.define(OPEN, 0);
        builder.define(PHASE, 1);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new FightGoal(this));
        goalSelector.addGoal(5, new MoveTowardsRestrictionGoal(this, 1));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.6));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    /** Bị khiêu khích: chỉ nhìn thấy người này trong một lúc. */
    public void taunt(Player player, int ticks) {
        taunter = null;
        setTarget(player);
        taunter = player;
        tauntUntil = tickCount + ticks;
    }

    @Override
    public void setTarget(LivingEntity target) {
        if (taunter != null && tickCount < tauntUntil && taunter.isAlive() && target != taunter) {
            return;
        }
        if (target != null && woes != null && woes.lost() && distanceToSqr(target) > 9) {
            target = null;
        }
        super.setTarget(target);
    }

    public Woes woes() {
        return woes;
    }

    public void cancelMove() {
        entityData.set(MOVE, 0);
    }

    void stun(int ticks) {
        cancelMove();
        entityData.set(STUN, Math.max(entityData.get(STUN), ticks));
    }

    boolean ready() {
        if (woes.frozen()) {
            return false;
        }
        return move() == null && !stunned() && cooldown <= 0 && dropped == null && refuge() == null;
    }

    /** Hệ của nét đang vẽ dở, null nếu không vẽ. */
    public io.github.ducklearnit.vaeloria.core.Element drawing() {
        MobKind.Move move = move();
        int index = entityData.get(DRAWN);
        return move == null || index == 0 || !kind.draws(move) || moveTick >= windup(move) ? null : io.github.ducklearnit.vaeloria.core.Element.values()[index - 1];
    }

    /** Nét bị khắc nên phép tan: quái thường choáng, boss chỉ khựng và hụt thế. */
    public void unravel() {
        cancelMove();
        if (boss()) {
            addPoise(kind.poise * 0.25f);
            cooldown = Math.max(cooldown, 30);
        } else {
            stun(50);
        }
    }

    /** Đang lấy đà, tới lúc đòn ra. */
    public boolean winding() {
        MobKind.Move move = move();
        return move != null && moveTick <= windup(move) + (move.shape() == MobKind.Shape.CHARGE ? CHARGE_TICKS : 0);
    }

    void startMove(MobKind.Move move) {
        entityData.set(MOVE, kind.moves.indexOf(move) + 1);
        moveTick = 0;
        // Người áo tro và Vaelen theo Băng, Người Dệt Lại thì dệt cả ba sắc thái gốc.
        entityData.set(DRAWN, !kind.draws(move) ? 0 : 1 + (kind.element() == null ? random.nextInt(3) : kind.element().ordinal()));
        if (kind.draws(move)) {
            io.github.ducklearnit.vaeloria.magic.Counter.warn(this);
        }
        entityData.set(SIDE, raise(move).ordinal());
        if (Boolean.getBoolean("vaeloria.meter")) { // cho máy đo bằng chuột thật đọc
            com.mojang.logging.LogUtils.getLogger().info("MOVE {} {} giai_doan {} ben {} lay_da {} do {}", kind, move.id(), phase(), side(), windup(move), move.parry());
        }
        sinceDrawn = kind.draws(move) ? 0 : sinceDrawn + 1;
        lastDrawn = kind.draws(move) ? tickCount : lastDrawn;
        if (kind == MobKind.VAELEN && kind.draws(move) && getTarget() != null) { // lùi ra lấy khoảng trống rồi mới vẽ
            Vec3 away = position().subtract(getTarget().position()).multiply(1, 0, 1);
            if (away.length() < 5) {
                away = away.normalize().scale(0.85);
                setDeltaMovement(away.x, 0.28, away.z);
                hurtMarked = true;
            }
        }
        struck.clear();
        marks.clear();
        getNavigation().stop();
        if (move.shape() == MobKind.Shape.BURST) {
            ring(move.range(), windup(move));
        }
        if (move.shape() == MobKind.Shape.RAIN && getTarget() != null) {
            for (int i = 0; i < move.shots() + 2 * phase(); i++) {
                double a = random.nextDouble() * Math.PI * 2, r = i == 0 ? 0 : 1.5 + random.nextDouble() * 7;
                marks.add(new Vec3(getTarget().getX() + Math.cos(a) * r, getY(), getTarget().getZ() + Math.sin(a) * r));
                io.github.ducklearnit.vaeloria.magic.PropEntity.rune((ServerLevel) level(), io.github.ducklearnit.vaeloria.core.Element.EARTH, null, "threat", marks.get(i), 1.7, 2, false, windup(move) + i * 2 + 6, 0);
            }
        }
        playSound(move.parry() ? SoundEvents.TRIDENT_HIT : SoundEvents.WARDEN_TENDRIL_CLICKS, 0.7f, move.parry() ? 1.8f : 0.6f);
    }

    /** Thời gian báo trước ngắn dần khi boss đổi giai đoạn. */
    public int windup(MobKind.Move move) {
        return kind.draws(move) ? move.windup() : Math.max(9, Math.round(move.windup() * (1 - 0.12f * (phase() - 1)))); // nét phép thì lúc nào cũng phải vẽ trọn
    }

    /** Bên mà con quái giơ vũ khí lên, nhìn từ phía người đối diện. Đỡ thì vẩy chuột sang bên đó. */
    private Cut raise(MobKind.Move move) {
        return switch (move.shape()) {
            case ARC -> !move.parry() ? Cut.UP : kind.look == MobKind.Look.HUMAN && random.nextInt(4) == 0 ? Cut.UP : random.nextBoolean() ? Cut.LEFT : Cut.RIGHT;
            case CHARGE, SHOT -> Cut.THRUST;
            default -> Cut.UP;
        };
    }

    /** Bên đang giơ vũ khí của đòn hiện tại. */
    public Cut side() {
        return Cut.values()[entityData.get(SIDE)];
    }

    /** Những nhát đang trúng chỗ hở, mỗi nhát một bit. Giơ tay thì hở đầu, đòn vừa hết thì hở bên vừa vung trong nửa giây. */
    private int gaps(MobKind.Move move) {
        if (tickCount < brokenUntil) {
            return 31;
        }
        if (move == null) {
            return 0;
        }
        int windup = windup(move), past = moveTick - windup - (move.shape() == MobKind.Shape.CHARGE ? CHARGE_TICKS : 0);
        if (past < 0) {
            return side() == Cut.UP && move.shape() == MobKind.Shape.ARC ? Cut.DOWN.bit() : 0;
        }
        if (past > 12) {
            return 0;
        }
        return switch (move.shape()) {
            case ARC -> side() == Cut.UP ? Cut.UP.bit() : side().bit();
            case CHARGE -> Cut.LEFT.bit() | Cut.RIGHT.bit();
            case SHOT -> Cut.DOWN.bit();
            default -> Cut.THRUST.bit();
        };
    }

    public int open() {
        return entityData.get(OPEN);
    }

    /** Thế bị phá: bên nào cũng hở trong một lúc. */
    public void breakOpen(int ticks) {
        brokenUntil = tickCount + ticks;
    }

    /** Đòn đang lấy đà thì hỏng. Boss không hỏng đòn. */
    public boolean foil() {
        if (boss() || move() == null || moveTick >= windup(move())) {
            return false;
        }
        cancelMove();
        cooldown = Math.max(cooldown, 20);
        return true;
    }

    private int length(MobKind.Move move) {
        return windup(move) + (move.shape() == MobKind.Shape.CHARGE ? CHARGE_TICKS : 0) + move.recover();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        moveTickOld = moveTick;
        MobKind.Move move = move();
        if (move != null) {
            moveTick++;
        }
        if (level().isClientSide) {
            return;
        }
        if (leaveAt > 0) {
            setTarget(null);
            if (tickCount > leaveAt) {
                discard();
            } else if (refuge != null && tickCount % 10 == 0) {
                getNavigation().moveTo(refuge.x, refuge.y, refuge.z, 1.5);
            }
            return;
        }
        if (stunned()) {
            entityData.set(STUN, entityData.get(STUN) - 1);
            getNavigation().stop();
        }
        poise = Math.max(0, poise - (tickCount % 20 == 0 ? kind.poise * 0.03f : 0));
        cooldown--;
        woes.tick();
        if (dropped != null) {
            fetch();
        }
        int open = gaps(move);
        if (open != entityData.get(OPEN)) {
            entityData.set(OPEN, open);
        }
        if (kind == MobKind.VAELEN && phase() > 1 && tickCount % 6 == 0) {
            Vec3 look = facing();
            io.github.ducklearnit.vaeloria.magic.Fx.at((ServerLevel) level(), io.github.ducklearnit.vaeloria.magic.Fx.Kind.PUFF, io.github.ducklearnit.vaeloria.core.Element.ICE, null, position().add(look.x * 0.7, 1.1, look.z * 0.7), 1.2);
        }
        if (move != null) {
            runMove(move);
        }
        if (boss()) {
            tickBoss();
        }
    }

    private void runMove(MobKind.Move move) {
        int windup = windup(move);
        LivingEntity target = getTarget();
        if (moveTick < windup) {
            if (target != null && moveTick < windup - 4) {
                face(target.position(), 18);
            }
        } else if (moveTick == windup) {
            strike(move, target);
        } else if (move.shape() == MobKind.Shape.CHARGE && moveTick <= windup + CHARGE_TICKS && !woes.rooted()) {
            double speed = move.range() / CHARGE_TICKS * 1.15;
            setDeltaMovement(chargeDir.x * speed, getDeltaMovement().y, chargeDir.z * speed);
            hitAround(move, 0.8 + getBbWidth() / 2, 0.1);
        }
        if (moveTick > windup && move.shape() == MobKind.Shape.WAVE) {
            wave(move, moveTick - windup);
        }
        if (move.shape() == MobKind.Shape.RAIN) {
            rain(move, moveTick - windup);
        }
        if (moveTick >= length(move)) {
            entityData.set(MOVE, 0);
            cooldown = boss() ? 10 - phase() * 2 : 16 + random.nextInt(16);
        }
    }

    /** Vòng chấn động chạy dọc sàn: nhảy đúng lúc hoặc né xuyên qua là thoát. */
    private void wave(MobKind.Move move, int tick) {
        double radius = 1.5 + tick * 0.62;
        if (radius > move.range()) {
            return;
        }
        ServerLevel server = (ServerLevel) level();
        BlockState ground = level().getBlockState(getOnPos());
        int dots = (int) (radius * 7);
        for (int i = 0; i < dots; i++) {
            double a = i * Math.PI * 2 / dots;
            server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), getX() + Math.cos(a) * radius, getY() + 0.15, getZ() + Math.sin(a) * radius, 2, 0.1, 0.25, 0.1, 0.05);
        }
        for (Player player : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(radius + 1, 1, radius + 1))) {
            double d = Math.hypot(player.getX() - getX(), player.getZ() - getZ());
            if (Math.abs(d - radius) < 0.75 && player.getY() < getY() + 0.6) {
                strikePlayer(player, move, this);
            }
        }
    }

    private void rain(MobKind.Move move, int tick) {
        ServerLevel server = (ServerLevel) level();
        for (int i = 0; i < marks.size(); i++) {
            Vec3 at = marks.get(i);
            int fall = tick - i * 2;
            if (fall > -9 && fall < 0) {
                server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.CALCITE.defaultBlockState()), at.x, at.y - fall * 1.1, at.z, 14, 0.4, 0.4, 0.4, 0);
            } else if (fall == 0) {
                server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.CALCITE.defaultBlockState()), at.x, at.y + 0.3, at.z, 20, 0.9, 0.3, 0.9, 0.2);
                io.github.ducklearnit.vaeloria.magic.Fx.at(server, io.github.ducklearnit.vaeloria.magic.Fx.Kind.BURST, io.github.ducklearnit.vaeloria.core.Element.EARTH, null, at, 2);
                level().playSound(null, at.x, at.y, at.z, SoundEvents.DEEPSLATE_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 1.3f, 0.6f);
                for (Player player : level().getEntitiesOfClass(Player.class, new net.minecraft.world.phys.AABB(at, at).inflate(1.7, 2.5, 1.7))) {
                    if (Math.hypot(player.getX() - at.x, player.getZ() - at.z) < 1.8) {
                        strikePlayer(player, move, this);
                    }
                }
            }
        }
    }

    private void face(Vec3 at, float step) {
        float yaw = (float) Math.toDegrees(Math.atan2(at.z - getZ(), at.x - getX())) - 90;
        setYRot(Mth.approachDegrees(getYRot(), yaw, step));
        yBodyRot = getYRot();
        yHeadRot = getYRot();
    }

    /** Phía người chơi gắn vào đây: quái chết thì tan thành sương chứ không nổ khói của game. */
    public static java.util.function.Consumer<RpgMob> fade = mob -> {};

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 60) {
            fade.accept(this);
        } else {
            super.handleEntityEvent(id);
        }
    }

    public Vec3 facing() {
        double yaw = Math.toRadians(getYRot());
        return new Vec3(-Math.sin(yaw), 0, Math.cos(yaw));
    }

    private void strike(MobKind.Move move, LivingEntity target) {
        ServerLevel server = (ServerLevel) level();
        Vec3 look = facing();
        switch (move.shape()) {
            case ARC -> {
                playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1, move.parry() ? 0.9f : 0.6f);
                io.github.ducklearnit.vaeloria.magic.Fx.send(server, io.github.ducklearnit.vaeloria.magic.Fx.Kind.CLAW, null, null, position(), position(), move.range(), side().ordinal() + (move.parry() ? 0 : 8), this);
                setDeltaMovement(getDeltaMovement().add(look.x * 0.28, 0, look.z * 0.28));
                hitAround(move, move.range(), 0.35);
            }
            case BURST -> {
                playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.8f, 0.7f);
                if (kind.draws(move) && target != null && distanceTo(target) > move.range()) { // đứng ngoài vòng thì thương băng bay tới
                    for (int i = -1; i < 2; i++) {
                        BoltEntity.shoot(this, target, move, i * 9);
                    }
                }
                BlockState ground = level().getBlockState(getOnPos());
                for (int i = 0; i < 48; i++) {
                    double a = i * Math.PI / 24, r = move.range() * (0.35 + 0.65 * random.nextDouble());
                    server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), getX() + Math.cos(a) * r, getY() + 0.2, getZ() + Math.sin(a) * r, 3, 0.2, 0.3, 0.2, 0.1);
                }
                hitAround(move, move.range(), -1);
            }
            case SHOT -> {
                if (target != null) {
                    face(target.position(), 90);
                    playSound(kind == MobKind.DESERTER_ARCHER ? SoundEvents.ARROW_SHOOT : SoundEvents.ILLUSIONER_CAST_SPELL, 1, 1.2f);
                    for (int i = 0; i < move.shots(); i++) {
                        BoltEntity.shoot(this, target, move, (i - (move.shots() - 1) / 2.0) * 11);
                    }
                }
            }
            case WAVE -> {
                playSound(SoundEvents.GENERIC_EXPLODE.value(), 1.2f, 0.5f);
                hitAround(move, 1.6, -1);
            }
            case RAIN -> playSound(SoundEvents.RAVAGER_ROAR, 1, 0.5f);
            case CHARGE -> {
                chargeDir = look;
                playSound(SoundEvents.RAVAGER_ROAR, 0.35f, kind.look == MobKind.Look.GOLEM ? 0.7f : 1.6f);
            }
        }
    }

    /** Vòng báo trước chỗ sắp nổ: càng gần lúc nổ càng sáng. */
    private void ring(double radius, int windup) {
        io.github.ducklearnit.vaeloria.magic.PropEntity.rune((ServerLevel) level(), kind == MobKind.VAELEN ? io.github.ducklearnit.vaeloria.core.Element.ICE : io.github.ducklearnit.vaeloria.core.Element.FIRE, null, "threat", position(), radius, 2, false, windup + 8, 0);
    }

    private void hitAround(MobKind.Move move, double range, double cone) {
        List<Player> players = level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(range + 1, 2, range + 1));
        for (Player player : players) {
            Vec3 to = player.position().subtract(position()).multiply(1, 0, 1);
            if (to.length() > range + 0.5 + (move.shape() == MobKind.Shape.CHARGE ? 0 : getBbWidth() / 2) || cone > -1 && to.lengthSqr() > 0.6 && to.normalize().dot(facing()) < cone) {
                continue;
            }
            if (move.shape() == MobKind.Shape.BURST && player.getY() > getY() + 1.6) {
                continue;
            }
            strikePlayer(player, move, this);
        }
    }

    /** Một đòn chỉ trúng mỗi người một lần. */
    void strikePlayer(Player player, MobKind.Move move, net.minecraft.world.entity.Entity direct) {
        if (direct == this && !struck.add(player.getUUID())) {
            return;
        }
        if (woes.dazed() && random.nextBoolean()) { // lơ mơ nên đánh trượt
            return;
        }
        player.invulnerableTime = 0;
        MobHit.current = new MobHit(this, move);
        try {
            boolean struckNow = player.hurt(damageSources().mobProjectile(direct, this), 1);
            if (struckNow && kind == MobKind.VAELEN && phase() > 1) { // Buốt: chậm ba phần mười trong ba giây
                player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
                player.setTicksFrozen(Math.max(player.getTicksFrozen(), 100));
            }
            if (struckNow && kind == MobKind.MUD_TOAD && move.shape() == MobKind.Shape.SHOT) { // bùn nhiễm Héo Mạch bám chân
                player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
            }
            if (struckNow && move.power() > 1.2f) {
                Vec3 push = player.position().subtract(position()).multiply(1, 0, 1).normalize();
                player.push(push.x * 0.6, 0.25, push.z * 0.6);
                player.hurtMarked = true;
            }
        } finally {
            MobHit.current = null;
        }
    }

    /** Đòn đang được tính, để phần sát thương đọc hệ số và luật đỡ. */
    public record MobHit(RpgMob mob, MobKind.Move move) {
        public static MobHit current;
    }

    public void addPoise(float amount) {
        if (stunned()) {
            return;
        }
        poise += amount;
        if (poise >= kind.poise) {
            poise = 0;
            entityData.set(MOVE, 0);
            entityData.set(STUN, boss() ? 60 : 50);
            playSound(SoundEvents.SHIELD_BREAK, 1, 0.8f);
            io.github.ducklearnit.vaeloria.magic.Fx.at((ServerLevel) level(), io.github.ducklearnit.vaeloria.magic.Fx.Kind.HIT, io.github.ducklearnit.vaeloria.core.Element.LIGHT, null, position().add(0, getBbHeight() * 0.9, 0), 1.6);
        }
    }

    /** Bị đỡ đúng nhịp thì đòn hỏng ngay. */
    public void parriedBy(Player player) {
        addPoise(kind.poise * (boss() ? 0.22f : 0.55f));
        if (!stunned() && !boss()) {
            entityData.set(MOVE, 0);
            cooldown = 26;
            Vec3 away = position().subtract(player.position()).multiply(1, 0, 1).normalize();
            setDeltaMovement(away.x * 0.5, 0.15, away.z * 0.5);
        }
    }

    private void tickBoss() {
        float left = getHealth() / getMaxHealth();
        int phase = left <= 0.35f && kind == MobKind.GUARDIAN ? 3 : left <= 0.7f ? 2 : 1;
        if (phase > phase()) {
            entityData.set(PHASE, phase);
            entityData.set(MOVE, 0);
            cooldown = kind == MobKind.VAELEN ? 60 : 25;
            io.github.ducklearnit.vaeloria.story.Director.phase((ServerLevel) level(), kind, phase);
            playSound(SoundEvents.WITHER_SPAWN, 0.5f, 1.4f);
            io.github.ducklearnit.vaeloria.magic.Fx.at((ServerLevel) level(), io.github.ducklearnit.vaeloria.magic.Fx.Kind.BURST, kind == MobKind.VAELEN ? io.github.ducklearnit.vaeloria.core.Element.ICE : io.github.ducklearnit.vaeloria.core.Element.LIGHT, null, position(), 3);
        }
        boolean anyone = level().getNearestPlayer(this, 40) != null && getTarget() != null && getTarget().isAlive();
        lostTicks = anyone ? 0 : lostTicks + 1;
        if (lostTicks > 100 && getHealth() < getMaxHealth()) {
            setHealth(getMaxHealth());
            entityData.set(PHASE, 1);
            BlockPos home = getRestrictCenter();
            if (hasRestriction()) {
                moveTo(home.getX() + 0.5, home.getY(), home.getZ() + 0.5, getYRot(), 0);
            }
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.getEntity() instanceof Player player) {
            PlayerCombat.state(player).fightUntil = player.tickCount + 160;
        }
        return super.hurt(source, amount);
    }

    @Override
    public Component getName() {
        return Component.literal(kind.title);
    }

    @Override
    protected boolean isSunBurnTick() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return encounter.isEmpty() && kind.rank == Balance.Rank.NORMAL;
    }

    /** Quái theo nhóm không lưu đĩa: nhóm sẽ tự sinh lại nếu chưa bị dọn. */
    @Override
    public boolean shouldBeSaved() {
        return encounter.isEmpty() && super.shouldBeSaved();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("rpgLevel", level_());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("rpgLevel")) {
            float health = getHealth();
            setLevel(Math.max(1, tag.getInt("rpgLevel")));
            setHealth(health);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return switch (kind.look) {
            case HUMAN -> kind == MobKind.TOMB_HUSK ? SoundEvents.SKELETON_AMBIENT : null;
            case BOAR -> SoundEvents.HOGLIN_AMBIENT;
            case CRAWLER -> SoundEvents.SPIDER_AMBIENT;
            case LEECH -> SoundEvents.SLIME_SQUISH_SMALL;
            case TOAD -> SoundEvents.FROG_AMBIENT;
            case HAWK -> SoundEvents.PARROT_AMBIENT;
            case STAG -> SoundEvents.HORSE_BREATHE;
            case WOLF -> SoundEvents.WOLF_GROWL;
            case GOLEM -> null;
        };
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return switch (kind.look) {
            case HUMAN -> kind == MobKind.TOMB_HUSK ? SoundEvents.SKELETON_HURT : SoundEvents.PILLAGER_HURT;
            case BOAR -> SoundEvents.HOGLIN_HURT;
            case CRAWLER -> SoundEvents.SPIDER_HURT;
            case LEECH -> SoundEvents.SLIME_HURT_SMALL;
            case TOAD -> SoundEvents.FROG_HURT;
            case HAWK -> SoundEvents.PARROT_HURT;
            case STAG -> SoundEvents.HORSE_HURT;
            case WOLF -> SoundEvents.WOLF_HURT;
            case GOLEM -> SoundEvents.IRON_GOLEM_HURT;
        };
    }

    @Override
    protected SoundEvent getDeathSound() {
        return switch (kind.look) {
            case HUMAN -> kind == MobKind.TOMB_HUSK ? SoundEvents.SKELETON_DEATH : SoundEvents.PILLAGER_DEATH;
            case BOAR -> SoundEvents.HOGLIN_DEATH;
            case CRAWLER -> SoundEvents.SPIDER_DEATH;
            case LEECH -> SoundEvents.SLIME_DEATH_SMALL;
            case TOAD -> SoundEvents.FROG_DEATH;
            case HAWK -> SoundEvents.PARROT_DEATH;
            case STAG -> SoundEvents.HORSE_DEATH;
            case WOLF -> SoundEvents.WOLF_DEATH;
            case GOLEM -> SoundEvents.IRON_GOLEM_DEATH;
        };
    }
}
