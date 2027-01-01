package io.github.ducklearnit.vaeloria.mob;

import java.util.EnumSet;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

/** Tiến tới đúng tầm rồi chọn một đòn hợp khoảng cách. Quái bắn xa giữ khoảng cách. */
final class FightGoal extends Goal {
    private final RpgMob mob;
    private int repath;
    private int strafe = 1;
    private int helpless;

    FightGoal(RpgMob mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = mob.getTarget();
        return target != null && target.isAlive() && (mob.isWithinRestriction() || !mob.hasRestriction() || target.blockPosition().closerThan(mob.getRestrictCenter(), mob.getRestrictRadius() + 6));
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void stop() {
        mob.getNavigation().stop();
    }

    @Override
    public void tick() {
        LivingEntity target = mob.getTarget();
        if (target != null && mob.onGround() && mob.kind().look == MobKind.Look.HUMAN) { // giữ một tầm tay, đứng sát mặt thì không ai chém được ai
            net.minecraft.world.phys.Vec3 gap = mob.position().subtract(target.position()).multiply(1, 0, 1);
            double near = gap.length(), want = 1.55 + mob.getBbWidth() / 2;
            if (near < want && near > 0.05 && (mob.move() == null || mob.move().shape() != MobKind.Shape.CHARGE)) {
                gap = gap.scale(0.14 * (want - near) / near);
                mob.push(gap.x, 0, gap.z);
            }
        }
        if (target == null || mob.move() != null || mob.stunned()) {
            return;
        }
        net.minecraft.world.phys.Vec3 refuge = mob.refuge();
        if (refuge != null) {
            if (--repath <= 0) {
                repath = 8;
                mob.getNavigation().moveTo(refuge.x, refuge.y, refuge.z, 1.3);
            }
            return;
        }
        mob.getLookControl().setLookAt(target, 30, 30);
        double distance = Math.max(0, mob.distanceTo(target) - mob.getBbWidth() / 2);
        boolean sees = mob.getSensing().hasLineOfSight(target);
        boolean shooter = mob.kind().moves.get(0).shape() == MobKind.Shape.SHOT;
        if (mob.ready() && sees && myTurn(target)) {
            List<MobKind.Move> fits = mob.kind().moves.stream().filter(move -> usable(move, distance, target)).toList();
            if (mob.kind() == MobKind.VAELEN && mob.sinceDrawn < 2) { // không vẽ hai lần sát nhau
                List<MobKind.Move> others = fits.stream().filter(move -> !mob.kind().draws(move)).toList();
                fits = others.isEmpty() && mob.tickCount - mob.lastDrawn > 160 ? fits : others; // người chơi lùi xa thì bước tới, không đứng vẽ mãi
            } else if (mob.kind() == MobKind.VAELEN && mob.sinceDrawn >= 4 && fits.stream().anyMatch(mob.kind()::draws)) {
                fits = fits.stream().filter(mob.kind()::draws).toList();
            }
            if (!fits.isEmpty()) {
                mob.startMove(fits.get(mob.getRandom().nextInt(fits.size())));
                return;
            }
        }
        if (--repath <= 0) {
            repath = 6 + mob.getRandom().nextInt(6);
            if (shooter && sees && distance < 5) {
                double dx = mob.getX() - target.getX(), dz = mob.getZ() - target.getZ(), l = Math.max(0.1, Math.hypot(dx, dz));
                mob.getNavigation().moveTo(mob.getX() + dx / l * 6, mob.getY(), mob.getZ() + dz / l * 6, 1.1);
            } else if (shooter && sees && distance < 11) {
                mob.getNavigation().stop();
            } else if (distance > 1.8 || !sees) {
                mob.getNavigation().moveTo(target, 1.15);
                net.minecraft.world.level.pathfinder.Path path = mob.getNavigation().getPath();
                helpless = mob.shotLately() && distance > 3 && (path == null || !path.canReach()) ? helpless + repath : 0;
                if (helpless > 50) { // bị bắn từ chỗ không lên được
                    helpless = 0;
                    mob.hide(target);
                }
            } else {
                mob.getNavigation().stop();
            }
            if (mob.getRandom().nextInt(6) == 0) {
                strafe = -strafe;
            }
        }
        if (!shooter && distance < 3 && sees && !mob.ready()) {
            mob.getNavigation().stop();
            mob.getMoveControl().strafe(distance < 1.6 ? -0.4f : 0, 0.35f * strafe);
        }
    }

    /** Cả nhóm thay phiên ra đòn để người chơi đọc kịp: cấp 1 đến 3 mỗi lúc một con, sau đó hai con. */
    private boolean myTurn(LivingEntity target) {
        if (mob.boss() || !(target instanceof net.minecraft.server.level.ServerPlayer player)) {
            return true;
        }
        int turns = io.github.ducklearnit.vaeloria.rpg.PlayerRpg.get(player).level <= 3 ? 1 : 2;
        return mob.level().getEntitiesOfClass(RpgMob.class, mob.getBoundingBox().inflate(18), other -> other != mob && other.move() != null && other.getTarget() == target).size() < turns;
    }

    private boolean usable(MobKind.Move move, double distance, LivingEntity target) {
        if (mob.kind() == MobKind.VAELEN && mob.phase() == 1 && !move.parry()) {
            return false;
        }
        if (mob.boss() && mob.phase() == 1 && (move.shape() == MobKind.Shape.BURST || move.shape() == MobKind.Shape.SHOT || move.shape() == MobKind.Shape.WAVE || move.shape() == MobKind.Shape.RAIN)) {
            return false;
        }
        if (mob.kind() == MobKind.GUARDIAN && mob.phase() < 3 && move.id().equals("dap_doi")) {
            return false;
        }
        return switch (move.shape()) {
            case WAVE -> distance < 12;
            case RAIN -> distance <= move.range() && mob.getRandom().nextInt(3) == 0;
            case ARC -> distance <= move.range() * 0.85;
            case BURST -> distance <= (mob.kind().draws(move) ? 13 : move.range() * 0.6);
            case SHOT -> distance <= move.range() && (distance > 4 || mob.kind().moves.size() == 1);
            case CHARGE -> distance > 3 && distance <= move.range() && Math.abs(target.getY() - mob.getY()) < 2;
        };
    }
}
