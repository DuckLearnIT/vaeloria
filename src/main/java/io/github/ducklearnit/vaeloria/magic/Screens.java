package io.github.ducklearnit.vaeloria.magic;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/** Các bức chắn của phép và những lớp áo gạt đạn: đạn của quái hỏi ở đây trước khi bay tiếp. */
public final class Screens {
    public enum Act { STOP, REFLECT }

    /** Bức chắn thẳng đứng dài {@code 2 * half}, tâm {@code at}, chạy dọc theo {@code along}. */
    private record Wall(ServerPlayer owner, ServerLevel level, Vec3 at, Vec3 along, double half, double tall, long until, Act act, boolean boost, int split) {
        boolean crossed(Vec3 from, Vec3 to) {
            Vec3 normal = new Vec3(-along.z, 0, along.x);
            double a = from.subtract(at).dot(normal), b = to.subtract(at).dot(normal);
            if (a * b > 0 || a == b) {
                return false;
            }
            Vec3 hit = from.add(to.subtract(from).scale(a / (a - b))).subtract(at);
            return Math.abs(hit.dot(along)) <= half && hit.y >= -0.3 && hit.y <= tall;
        }
    }

    private static final List<Wall> WALLS = new ArrayList<>();

    private Screens() {}

    static void wall(ServerPlayer owner, Vec3 at, Vec3 along, double half, double tall, int ticks, Act act, boolean boost, int split) {
        ServerLevel level = owner.serverLevel();
        WALLS.removeIf(w -> w.until < level.getGameTime() || w.level != level);
        WALLS.add(new Wall(owner, level, at, along, half, tall, level.getGameTime() + ticks, act, boost, split));
    }

    /** @return null nếu đạn của quái được bay tiếp */
    public static Act enemyShot(ServerLevel level, Vec3 from, Vec3 to) {
        Vec3 beyond = to.add(to.subtract(from).normalize()); // mặt gương dày nửa khối, đạn chạm mặt trước khi tới giữa
        for (Wall wall : WALLS) {
            if (wall.level == level && wall.act != null && wall.until >= level.getGameTime() && wall.crossed(from, wall.act == Act.REFLECT ? beyond : to)) {
                return wall.act;
            }
        }
        if (PropEntity.stops(level, from, to)) {
            return Act.STOP;
        }
        for (ServerPlayer player : level.players()) {
            if (Magic.deflects(player) && player.getBoundingBox().inflate(1.2).clip(from, to).isPresent()) {
                return Act.STOP;
            }
        }
        return null;
    }

    /** Đạn của người chơi bay qua Tường Gió thì mạnh thêm. */
    public static boolean boosts(ServerLevel level, Vec3 from, Vec3 to) {
        return WALLS.stream().anyMatch(w -> w.boost && w.level == level && w.until >= level.getGameTime() && w.crossed(from, to));
    }

    /** Lăng Kính: số tia tách ra, 1 là không có gì trên đường. */
    static int split(ServerLevel level, Vec3 from, Vec3 to) {
        return WALLS.stream().filter(w -> w.split > 1 && w.level == level && w.until >= level.getGameTime() && w.crossed(from, to)).mapToInt(Wall::split).findFirst().orElse(1);
    }

    static void clear() {
        WALLS.clear();
    }
}
