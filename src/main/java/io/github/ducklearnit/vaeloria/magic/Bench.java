package io.github.ducklearnit.vaeloria.magic;

import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.core.Balance;
import io.github.ducklearnit.vaeloria.combat.Damage;
import io.github.ducklearnit.vaeloria.mob.MobKind;
import io.github.ducklearnit.vaeloria.mob.RpgMob;
import io.github.ducklearnit.vaeloria.combat.SpellEntity;
import io.github.ducklearnit.vaeloria.registry.ModEntities;
import io.github.ducklearnit.vaeloria.rpg.PlayerRpg;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Đo phép bằng lệnh /rpgdebug: bắn từng phép vào bia sống, và cho máy tự đánh để so với kiếm. Kết quả ghi vào nhật ký game. */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID)
public final class Bench {
    private interface Job {
        boolean tick();
    }

    /** Số nhịp máy đo dành cho việc vẽ một nét. */
    public static int draw = 15;
    /** Đánh như người: thấy quái lấy đà thì lùi ra né, phản ứng chậm vài nhịp, ngắm rồi mới phóng. */
    public static boolean human;
    private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();
    private static final Deque<Job> JOBS = new ArrayDeque<>();
    private static final int SPEED = 24;
    private static final java.lang.reflect.Method TICK = net.minecraftforge.fml.util.ObfuscationReflectionHelper.findMethod(net.minecraft.server.MinecraftServer.class, "m_5705_", java.util.function.BooleanSupplier.class);
    private static boolean inside;
    private static long clock;
    private static double worst;

    private Bench() {}

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent event) {
        if (JOBS.isEmpty()) {
            return;
        }
        if (event.phase == TickEvent.Phase.START) {
            clock = System.nanoTime();
            return;
        }
        worst = Math.max(worst, (System.nanoTime() - clock) / 1e6);
        if (!JOBS.peek().tick()) {
            JOBS.poll();
            if (JOBS.isEmpty()) {
                LOG.info("BENCH xong");
            }
        }
        if (!inside) { // chạy gấp nhiều nhịp trong một nhịp để đo cho nhanh
            inside = true;
            try {
                for (int i = 1; i < SPEED && !JOBS.isEmpty(); i++) {
                    TICK.invoke(event.getServer(), (java.util.function.BooleanSupplier) () -> true);
                }
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            } finally {
                inside = false;
            }
        }
    }

    public static void stop() {
        JOBS.clear();
    }

    private static RpgMob spawn(ServerLevel level, MobKind kind, int rank, Vec3 at, boolean idle) {
        RpgMob mob = ModEntities.MOBS.get(kind).get().create(level);
        mob.setLevel(rank);
        mob.setPos(at);
        mob.setPersistenceRequired();
        if (idle) {
            mob.goalSelector.removeAllGoals(g -> true);
            mob.targetSelector.removeAllGoals(g -> true);
            mob.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1);
        }
        level.addFreshEntity(mob);
        return mob;
    }

    /** Thả quái ngang cấp trước mặt để đánh bằng tay, ghi lại hạ hết bao lâu. */
    public static void wild(ServerPlayer player, MobKind kind, int count) {
        for (int i = 0; i < Math.max(1, count); i++) {
            spawn(player.serverLevel(), kind, PlayerRpg.get(player).level, player.position().add((i - (count - 1) / 2.0) * 2, 0, 10), false).getPersistentData().putLong("vaeloria_bench", player.level().getGameTime());
        }
    }

    public static void still(ServerPlayer player, MobKind kind, int count) {
        for (int i = 0; i < count; i++) {
            RpgMob mob = spawn(player.serverLevel(), kind, PlayerRpg.get(player).level, player.position().add((i - (count - 1) / 2.0) * 1.4, 0, 2.8), true);
            mob.setYRot(180);
            mob.setYHeadRot(180);
            mob.setYBodyRot(180);
        }
    }

    @SubscribeEvent
    public static void onDeath(net.minecraftforge.event.entity.living.LivingDeathEvent event) {
        if (!JOBS.isEmpty() && event.getEntity() instanceof ServerPlayer player) { // đang đo thì người không chết, máu mất đã được cộng riêng
            player.setHealth(1);
            event.setCanceled(true);
            return;
        }
        long since = event.getEntity().getPersistentData().getLong("vaeloria_bench");
        if (since > 0) {
            LOG.info(String.format(Locale.ROOT, "TAY %s %.1f", event.getEntity().getType().toShortString(), (event.getEntity().level().getGameTime() - since) / 20f));
        }
    }

    private static void sweep(ServerLevel level, Vec3 at) {
        AABB box = new AABB(at, at).inflate(40);
        level.getEntitiesOfClass(RpgMob.class, box).forEach(net.minecraft.world.entity.Entity::discard);
        level.getEntitiesOfClass(PropEntity.class, box).forEach(net.minecraft.world.entity.Entity::discard);
        level.getEntitiesOfClass(SpellEntity.class, box).forEach(net.minecraft.world.entity.Entity::discard);
    }

    private static boolean held(RpgMob mob) {
        return mob.stunned() || mob.woes().rooted() || mob.isNoGravity();
    }

    /** Bắn một phép vào nhóm bốn con đứng yên: con giữa cách {@code far} khối, ba con sát quanh nó. */
    public static void cast(ServerPlayer player, String id, MobKind kind, float accuracy, double far) {
        ServerLevel level = player.serverLevel();
        Vec3 home = ground(player);
        JOBS.add(new Job() {
            private final List<RpgMob> mobs = new ArrayList<>();
            private final double[] hurt = new double[4];
            private double unit;
            private int tick;
            private int last;
            private int held;
            private int most;

            @Override
            public boolean tick() {
                if (tick == 0) {
                    sweep(level, home);
                    Ops.clear();
                    Screens.clear();
                    Magic.state(player).armor = null;
                    Magic.state(player).stones = 0;
                    player.removeAllEffects();
                    player.teleportTo(level, home.x, home.y, home.z, 0, (float) Math.toDegrees(Math.atan2(0.9, far)));
                    player.setDeltaMovement(Vec3.ZERO);
                    Vec3 at = home.add(0, 0, far);
                    boolean alone = kind.rank != Balance.Rank.NORMAL;
                    for (Vec3 off : alone ? new Vec3[] {Vec3.ZERO} : new Vec3[] {Vec3.ZERO, new Vec3(1.5, 0, 0.3), new Vec3(-1.5, 0, 0.3), new Vec3(0, 0, 1.7)}) {
                        mobs.add(spawn(level, kind, PlayerRpg.get(player).level, at.add(off), true));
                    }
                    unit = Balance.damage(Damage.playerAttack(player), Balance.mobDefense(PlayerRpg.get(player).level));
                    worst = 0;
                }
                if (tick == 10) {
                    Magic.test(player, id, accuracy);
                    last = tick;
                }
                for (int i = 0; i < mobs.size(); i++) {
                    RpgMob mob = mobs.get(i);
                    double lost = (mob.getMaxHealth() - mob.getHealth()) * mob.toughness();
                    if (lost > 0) {
                        hurt[i] += lost;
                        last = tick;
                        mob.setHealth(mob.getMaxHealth());
                    }
                }
                held += held(mobs.get(0)) ? 1 : 0;
                if (tick % 5 == 0) {
                    most = Math.max(most, level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new AABB(home, home).inflate(24), e -> e instanceof PropEntity || e instanceof SpellEntity).size());
                }
                if (tick > 20 && tick % 9 == 0 && Magic.state(player).stones > 0) {
                    Magic.release(player);
                }
                if (++tick < 46 || tick < last + 45 && tick < 480 || Ops.load() > 0 && tick < 200) {
                    return true;
                }
                double all = (hurt[0] + hurt[1] + hurt[2] + hurt[3]) / unit;
                LOG.info(String.format(Locale.ROOT, "BENCH %s %s %.2f %.2f %d %d %d %.1f", id, kind.name(), hurt[0] / unit, all, held, last - 10, most, worst));
                sweep(level, home);
                return false;
            }
        });
    }

    /** Đo từng chiêu kiếm: chém liên tục vào bia đứng yên 12 giây, tính sát thương mỗi giây theo đơn vị một nhát thường. {@code count} bia đứng cụm. */
    public static void arts(ServerPlayer player, String plan, MobKind kind, int count) {
        ServerLevel level = player.serverLevel();
        Vec3 home = ground(player);
        JOBS.add(new Job() {
            private final io.github.ducklearnit.vaeloria.combat.Fencer fencer = new io.github.ducklearnit.vaeloria.combat.Fencer(plan, false);
            private final List<RpgMob> mobs = new ArrayList<>();
            private final double[] hurt = new double[8];
            private double unit;
            private int tick;
            private final io.github.ducklearnit.vaeloria.combat.Marksman marks = io.github.ducklearnit.vaeloria.combat.Hunt.held(player) == null ? null : new io.github.ducklearnit.vaeloria.combat.Marksman(plan, false);
            /** Cung thì bia đứng xa hơn; Đá Lui và tuyệt kỹ quanh người thì vẫn đứng sát. */
            private final io.github.ducklearnit.vaeloria.combat.Guarder keeper = io.github.ducklearnit.vaeloria.combat.Bulwark.held(player) == null ? null : new io.github.ducklearnit.vaeloria.combat.Guarder(plan, false);
            private final double far = marks == null || plan.equals("chieu:da_lui") || plan.equals("tuyet") && !io.github.ducklearnit.vaeloria.combat.Hunt.CROSS.equals(io.github.ducklearnit.vaeloria.combat.Hunt.held(player)) ? 2.6 : 7;

            @Override
            public boolean tick() {
                if (tick == 0) {
                    sweep(level, home);
                    player.removeAllEffects();
                    for (int i = 0; i < count; i++) {
                        double a = i * Math.PI * 2 / Math.max(1, count - 1);
                        mobs.add(spawn(level, kind, PlayerRpg.get(player).level, home.add(i == 0 ? 0 : Math.cos(a) * 1.5, 0, far + (i == 0 ? 0 : Math.abs(Math.sin(a)) * 1.2)), true));
                    }
                    unit = Balance.damage(Damage.playerAttack(player), Balance.mobDefense(PlayerRpg.get(player).level));
                }
                io.github.ducklearnit.vaeloria.combat.Fencer.rested(player);
                for (int i = 0; i < mobs.size(); i++) {
                    RpgMob mob = mobs.get(i);
                    hurt[i] += (mob.getMaxHealth() - mob.getHealth()) * mob.toughness();
                    mob.setHealth(mob.getMaxHealth());
                }
                RpgMob near = mobs.get(0);
                if (tick % 20 == 0) { // chiêu hất, đẩy thì đặt bia về chỗ cũ
                    for (int i = 0; i < mobs.size(); i++) {
                        double a = i * Math.PI * 2 / Math.max(1, count - 1);
                        mobs.get(i).teleportTo(home.x + (i == 0 ? 0 : Math.cos(a) * 1.5), home.y, home.z + far + (i == 0 ? 0 : Math.abs(Math.sin(a)) * 1.2));
                    }
                }
                player.teleportTo(level, home.x, home.y, home.z, 0, 8);
                if (plan.equals("tuyet")) { // một lần tuyệt kỹ, tính tổng
                    if (tick == 6) {
                        PlayerRpg.get(player).van = 100;
                        if (keeper != null) {
                            io.github.ducklearnit.vaeloria.combat.Bulwark.full(player);
                            io.github.ducklearnit.vaeloria.combat.Bulwark.ultimate(player);
                        } else if (marks != null) {
                            io.github.ducklearnit.vaeloria.combat.Hunt.ultimate(player);
                        } else {
                            io.github.ducklearnit.vaeloria.combat.Blade.ultimate(player, null);
                        }
                    }
                    if (marks != null && tick > 7 && io.github.ducklearnit.vaeloria.combat.Hunt.strung(io.github.ducklearnit.vaeloria.combat.Hunt.held(player)) && !io.github.ducklearnit.vaeloria.combat.Hunt.CROSS.equals(io.github.ducklearnit.vaeloria.combat.Hunt.held(player)) && tick < 130) {
                        marks.tick(player, near);
                    }
                    if (keeper != null && tick > 14 && tick < 130 && !io.github.ducklearnit.vaeloria.combat.Bulwark.HAMMER.equals(io.github.ducklearnit.vaeloria.combat.Bulwark.held(player)) && !io.github.ducklearnit.vaeloria.combat.Bulwark.TOWER.equals(io.github.ducklearnit.vaeloria.combat.Bulwark.held(player))) {
                        keeper.tick(player, near);
                    }
                } else if (tick > 5 && keeper != null) {
                    keeper.tick(player, near);
                } else if (tick > 5 && marks != null) {
                    marks.tick(player, near);
                } else if (tick > 5) {
                    fencer.tick(player, near, true);
                }
                if (++tick < 246) {
                    return true;
                }
                double all = 0;
                for (double h : hurt) {
                    all += h;
                }
                double per = plan.equals("tuyet") ? 1 : 12;
                LOG.info(String.format(Locale.ROOT, "CHIEU %s x%d mot %.2f tong %.2f chem %d chieu %d", plan, count, hurt[0] / unit / per, all / unit / per, keeper != null ? keeper.blows : marks != null ? marks.shots : fencer.cuts, fencer.arts));
                sweep(level, home);
                return false;
            }
        });
    }

    /** Bốn trận cho mỗi lối đánh: một quái thường, ba quái thường, một tinh anh, một boss. Lối đánh ghi tên hệ thì dùng bảy phép đơn hệ của hệ đó. */
    public static void mix(ServerPlayer player, String plans, int draw, float accuracy) {
        for (String plan : plans.split(";")) {
            String spells = plan;
            for (io.github.ducklearnit.vaeloria.core.Element element : io.github.ducklearnit.vaeloria.core.Element.values()) {
                if (element.id().equals(plan)) {
                    spells = String.join(",", java.util.stream.Stream.of("guard", "fall", "swirl", "rise", "bind", "spread", "bolt")
                            .map(shape -> Spell.find(List.of(io.github.ducklearnit.vaeloria.core.Glyph.valueOf(element.name())), io.github.ducklearnit.vaeloria.core.Glyph.valueOf(shape.toUpperCase(Locale.ROOT)))).toList());
                }
            }
            duel(player, plan, spells, MobKind.DESERTER, 1, draw, accuracy);
            duel(player, plan, spells, MobKind.DESERTER, 3, draw, accuracy);
            duel(player, plan, spells, MobKind.RORIK, 1, draw, accuracy);
            duel(player, plan, spells, MobKind.VAELEN, 1, draw, accuracy);
        }
    }

    private static Vec3 base = Vec3.ZERO;

    /** Gốc của sân. Đang có trận chạy thì người chơi đang lùi, lấy chỗ đó làm gốc thì các trận sau trôi dần ra mép. */
    private static Vec3 ground(ServerPlayer player) {
        base = JOBS.isEmpty() ? player.position() : base;
        return base;
    }

    /**
     * Máy tự đánh tới khi hạ hết quái. {@code plan} là "kiem" hoặc danh sách phép theo thứ tự ưu tiên, cách nhau bằng dấu phẩy.
     * {@code draw} là số tick để vẽ xong một nét.
     */
    public static void duel(ServerPlayer player, String name, String plan, MobKind kind, int count, int draw, float accuracy) {
        ServerLevel level = player.serverLevel();
        Vec3 home = ground(player);
        JOBS.add(new Job() {
            private final List<RpgMob> mobs = new ArrayList<>();
            private int tick;
            private int ready;
            private String next;
            private double lost;
            private int casts;
            private float start;
            private MobKind.Move dodged;
            private final io.github.ducklearnit.vaeloria.combat.Marksman marks = io.github.ducklearnit.vaeloria.combat.Hunt.held(player) == null ? null : new io.github.ducklearnit.vaeloria.combat.Marksman(plan, human);
            private final io.github.ducklearnit.vaeloria.combat.Guarder keeper = io.github.ducklearnit.vaeloria.combat.Bulwark.held(player) == null ? null : new io.github.ducklearnit.vaeloria.combat.Guarder(plan, human);
            private final boolean sword = marks == null && keeper == null && plan.matches("(kiem|bam|chieu:.*)-?");
            private final io.github.ducklearnit.vaeloria.combat.Fencer fencer = sword ? new io.github.ducklearnit.vaeloria.combat.Fencer(plan, human) : null;
            private final double away = 8;
            private final int rank = PlayerRpg.get(player).level;

            @Override
            public boolean tick() {
                Magic.State state = Magic.state(player);
                if (tick == 0) {
                    sweep(level, home);
                    Ops.clear();
                    Screens.clear();
                    state.armor = null;
                    state.stones = 0;
                    state.cool.clear();
                    state.ready = null;
                    state.mana = 999;
                    state.castAt = player.tickCount - 200; // ngoài trận thì mạch luôn tụ đầy
                    player.removeAllEffects();
                    player.setHealth(player.getMaxHealth());
                    player.teleportTo(level, home.x, home.y, home.z, 0, 5);
                    for (int i = 0; i < count; i++) {
                        mobs.add(spawn(level, kind, PlayerRpg.get(player).level, home.add((i - (count - 1) / 2.0) * 2, 0, away), false));
                    }
                    mobs.forEach(m -> m.setTarget(player));
                    ready = 10;
                }
                tick++;
                if (player.getHealth() < player.getMaxHealth()) {
                    lost += player.getMaxHealth() - player.getHealth();
                    player.setHealth(player.getMaxHealth());
                }
                PlayerRpg.get(player).level = rank;
                state.still = 0;
                if (player.getMainHandItem().getItem() instanceof io.github.ducklearnit.vaeloria.item.StaffItem) {
                    io.github.ducklearnit.vaeloria.item.StaffItem.mend(player.getMainHandItem(), 1);
                }
                mobs.removeIf(m -> !m.isAlive());
                if (mobs.isEmpty() || tick > 3600) {
                    LOG.info(String.format(Locale.ROOT, (human ? "DUELN" : "DUEL") + " %s %s x%d cap%d %.1fs mau%.0f%% phep%d mana%.0f", name, kind.name(), count, PlayerRpg.get(player).level, tick / 20.0,
                            lost / player.getMaxHealth() * 100, casts, state.mana));
                    sweep(level, home);
                    player.teleportTo(level, home.x, home.y, home.z, 0, 5);
                    return false;
                }
                RpgMob near = mobs.stream().min(Comparator.comparingDouble(m -> m.distanceToSqr(player))).get();
                Vec3 to = near.position().add(0, near.getBbHeight() * 0.55, 0).subtract(player.getEyePosition());
                float yaw = (float) Math.toDegrees(Math.atan2(to.z, to.x)) - 90, pitch = (float) -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance()));
                boolean danger = human && near.winding() && near.distanceTo(player) < near.move().range() + 1.5;
                if (sword && player.position().distanceTo(home) > 22) { // kéo cả trận về chỗ cũ
                    Vec3 shift = home.subtract(player.position());
                    mobs.forEach(m -> m.teleportTo(m.getX() + shift.x, home.y, m.getZ() + shift.z));
                    player.teleportTo(level, home.x, home.y, home.z, yaw, pitch);
                }
                if (sword && fencer.guard(player, near)) {
                    if (!danger || near.move().parry() && fencer.parrying()) {
                        player.teleportTo(level, player.getX(), home.y, player.getZ(), yaw, pitch);
                        return true;
                    }
                    Vec3 step = to.multiply(-1, 0, -1).normalize().scale(0.2);
                    player.teleportTo(level, player.getX() + step.x, home.y, player.getZ() + step.z, yaw, pitch);
                    ready = Math.max(ready, tick + 3);
                    return true;
                }
                if (keeper != null) {
                    if (player.position().distanceTo(home) > 22) {
                        Vec3 shift = home.subtract(player.position());
                        mobs.forEach(m -> m.teleportTo(m.getX() + shift.x, home.y, m.getZ() + shift.z));
                        player.teleportTo(level, home.x, home.y, home.z, yaw, pitch);
                    }
                    int go = tick < ready ? 0 : keeper.tick(player, near);
                    double gap = near.distanceTo(player) - near.getBbWidth() / 2, by = go < 0 ? -0.2 : go > 0 && gap > 1.7 ? 0.22 : 0;
                    Vec3 step = to.multiply(1, 0, 1).normalize().scale(by);
                    player.teleportTo(level, player.getX() + step.x, home.y, player.getZ() + step.z, yaw, pitch);
                    casts = keeper.blows;
                    return true;
                }
                if (marks != null) {
                    if (player.position().distanceTo(home) > 22) {
                        Vec3 shift = home.subtract(player.position());
                        mobs.forEach(m -> m.teleportTo(m.getX() + shift.x, home.y, m.getZ() + shift.z));
                        player.teleportTo(level, home.x, home.y, home.z, yaw, pitch);
                    }
                    double gap = near.distanceTo(player), back = danger ? 0.24 : gap < 7 ? 0.11 : 0;
                    Vec3 step = to.multiply(-1, 0, -1).normalize().scale(back);
                    player.teleportTo(level, player.getX() + step.x, home.y, player.getZ() + step.z, yaw, pitch);
                    if (tick >= ready) {
                        marks.tick(player, near);
                        casts = marks.shots;
                    }
                    return true;
                }
                if (!sword && danger && near.move() != dodged) {
                    ready += 12;
                }
                dodged = near.move();
                if (sword && near.distanceTo(player) > 2.6 + near.getBbWidth() / 2 && player.position().distanceTo(home) < 24) { // đi bộ đuổi theo
                    Vec3 step = to.multiply(1, 0, 1).normalize().scale(0.22);
                    player.teleportTo(level, player.getX() + step.x, home.y, player.getZ() + step.z, yaw, pitch);
                }
                if (sword) {
                    if (tick >= ready) {
                        player.teleportTo(level, player.getX(), home.y, player.getZ(), yaw, pitch);
                        fencer.tick(player, near, near.distanceTo(player) < 3 + near.getBbWidth() / 2);
                        casts = fencer.cuts;
                    }
                    return true;
                }
                boolean back = player.position().distanceTo(home) > 25;
                if (tick < ready) {
                    return true;
                }
                player.teleportTo(level, back ? home.x : player.getX(), back ? home.y : player.getY(), back ? home.z : player.getZ(), yaw, pitch);
                if (next == null) {
                    next = pick(state, near);
                    if (next == null) { // hết mana thì chờ, không trả bằng máu
                        return true;
                    }
                    ready = tick + draw * (1 + Spell.ALL.get(next).elements().size()) + (human ? 3 : 0);
                    return true;
                }
                Magic.prepare(player, next, accuracy, 1);
                Magic.release(player);
                state.holding = true;
                casts++;
                ready = tick + 5 + (Spell.ALL.get(next).run().matches("breath|beam") ? 40 : 0);
                next = null;
                return true;
            }

            private String pick(Magic.State state, RpgMob near) {
                String[] spells = plan.split(",");
                for (String id : spells) {
                    Spell spell = Spell.ALL.get(id);
                    if (spell == null) {
                        continue;
                    }
                    boolean guard = spell.shape().equals("guard") && Magic.wearing(state, player);
                    if (!guard && state.cool.getOrDefault(id, 0) <= player.tickCount + draw * 2 && state.mana >= Magic.cost(PlayerRpg.get(player), id, 1, false)) {
                        return id;
                    }
                }
                return null;
            }
        });
    }
}
