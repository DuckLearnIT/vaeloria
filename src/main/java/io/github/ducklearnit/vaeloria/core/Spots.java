package io.github.ducklearnit.vaeloria.core;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Từng phần thân của một loại quái, lấy đúng khối mà game vẽ ra, để biết mũi tên trúng chỗ nào. */
public final class Spots {
    /** GAP là khe giáp ở cổ, FORE là chân trước của thú bốn chân, CORE là lõi của tượng đá. */
    public enum Spot {
        BODY, HEAD, EYE, ARM, LEG, FORE, GAP, WING, CORE
    }

    /** {@code t} là trúng ở phần nào của đường bay, từ 0 tới 1. */
    public record Hit(Spot spot, double t, Vec3 at) {}

    /** Khối trong hệ của con quái: x sang tay phải nó, y lên, z ra trước mặt, đơn vị là khối. */
    private record Box(Spot spot, double x0, double y0, double z0, double x1, double y1, double z1) {}

    private record Cube(float x, float y, float z, float w, float h, float d) {}

    private record Part(String name, String parent, float[] pivot, float[] turn, List<Cube> cubes) {}

    private record Shape(List<Part> parts) {}

    private static final Map<String, Shape> SHAPES;
    private static final Map<String, Spots> MADE = new HashMap<>();

    static {
        try (Reader in = new InputStreamReader(Spots.class.getResourceAsStream("/assets/vaeloria/models.json"), StandardCharsets.UTF_8)) {
            SHAPES = new Gson().fromJson(in, new TypeToken<HashMap<String, Shape>>() {}.getType());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private final List<Box> boxes = new ArrayList<>();
    private final boolean human;

    private Spots(String body, float size) {
        Shape shape = SHAPES.get(body);
        human = shape == null;
        if (human) { // hình người của game: 32 điểm ảnh, tay phải nằm phía x âm
            cube(Spot.HEAD, -4, -8, -4, 8, 8, 8, size);
            cube(Spot.BODY, -4, 0, -2, 8, 12, 4, size);
            cube(Spot.ARM, -8, 0, -2, 4, 12, 4, size);
            cube(Spot.BODY, 4, 0, -2, 4, 12, 4, size);
            cube(Spot.LEG, -4, 12, -2, 8, 12, 4, size);
            return;
        }
        Map<String, float[]> origins = new HashMap<>();
        Map<String, Spot> names = new HashMap<>();
        for (Part part : shape.parts) {
            float[] from = part.parent == null ? new float[3] : origins.get(part.parent), at = {from[0] + part.pivot[0], from[1] + part.pivot[1], from[2] + part.pivot[2]};
            origins.put(part.name, at);
            Spot spot = name(part.name);
            spot = spot == null ? names.getOrDefault(part.parent, Spot.BODY) : spot;
            names.put(part.name, spot);
            if (part.name.startsWith("antler") || part.name.startsWith("horn") || part.name.startsWith("crest")) {
                continue;
            }
            for (Cube c : part.cubes) {
                cube(spot, at[0] + c.x, at[1] + c.y, at[2] + c.z, c.w, c.h, c.d, size);
            }
        }
    }

    private static Spot name(String part) {
        return part.startsWith("head") || part.startsWith("jaw") ? Spot.HEAD : part.startsWith("leg_f") ? Spot.FORE : part.startsWith("leg") || part.startsWith("claw") ? Spot.LEG
                : part.startsWith("wing") ? Spot.WING : part.startsWith("arm") ? Spot.ARM : part.equals("core") || part.equals("crystal") ? Spot.CORE : null;
    }

    private void cube(Spot spot, float x, float y, float z, float w, float h, float d, float size) {
        double k = size / 16;
        boxes.add(new Box(spot, -(x + w) * k, (24 - y - h) * k, -(z + d) * k, -x * k, (24 - y) * k, -z * k));
    }

    /** @param body tên hình trong models.json, tên khác là hình người */
    public static Spots of(String body, float size) {
        return MADE.computeIfAbsent(body + size, k -> new Spots(body, size));
    }

    private static Vec3 local(Vec3 p, Vec3 feet, double sin, double cos) {
        double dx = p.x - feet.x, dz = p.z - feet.z;
        return new Vec3(-dx * cos - dz * sin, p.y - feet.y, -dx * sin + dz * cos);
    }

    /**
     * Đường từ {@code from} tới {@code to} chạm phần thân nào trước.
     *
     * @param yaw hướng thân, tính bằng độ như của game
     * @param fat nới mỗi khối ra thêm chừng này
     * @return null nếu không chạm
     */
    public Hit hit(Vec3 feet, float yaw, Vec3 from, Vec3 to, double fat) {
        double sin = Math.sin(yaw * Mth.DEG_TO_RAD), cos = Math.cos(yaw * Mth.DEG_TO_RAD);
        Vec3 a = local(from, feet, sin, cos), b = local(to, feet, sin, cos);
        double[] o = {a.x, a.y, a.z}, v = {b.x - a.x, b.y - a.y, b.z - a.z};
        Box best = null;
        double first = 2;
        for (Box box : boxes) {
            double grow = box.spot == Spot.HEAD ? fat + 0.03 : fat, near = 0, far = 1;
            double[] lo = {box.x0 - grow, box.y0 - grow, box.z0 - grow}, hi = {box.x1 + grow, box.y1 + grow, box.z1 + grow};
            for (int i = 0; i < 3 && near <= far; i++) {
                if (Math.abs(v[i]) < 1e-9) {
                    near = o[i] < lo[i] || o[i] > hi[i] ? 2 : near;
                } else {
                    double s = (lo[i] - o[i]) / v[i], e = (hi[i] - o[i]) / v[i];
                    near = Math.max(near, Math.min(s, e));
                    far = Math.min(far, Math.max(s, e));
                }
            }
            if (near <= far && near < first) {
                first = near;
                best = box;
            }
        }
        if (best == null) {
            return null;
        }
        Vec3 at = a.add(b.subtract(a).scale(first));
        return new Hit(finer(best, at), first, from.add(to.subtract(from).scale(first)));
    }

    /** Con này có phần thân đó không. */
    public boolean has(Spot spot) {
        return boxes.stream().anyMatch(box -> box.spot == spot) || spot == Spot.EYE && human;
    }

    /** Chỗ yếu nhất nằm ở đâu trong thế giới: lõi, hoặc giữa đầu. */
    public Vec3 middle(Vec3 feet, float yaw) {
        Box best = null;
        for (Box box : boxes) {
            if (box.spot == Spot.CORE || box.spot == Spot.HEAD && (best == null || best.spot != Spot.CORE && size(box) > size(best))) {
                best = box;
            }
        }
        best = best == null ? boxes.get(0) : best;
        double x = (best.x0 + best.x1) / 2, y = (best.y0 + best.y1) / 2, z = (best.z0 + best.z1) / 2, sin = Math.sin(yaw * Mth.DEG_TO_RAD), cos = Math.cos(yaw * Mth.DEG_TO_RAD);
        return feet.add(-x * cos - z * sin, y, -x * sin + z * cos);
    }

    private static double size(Box b) {
        return (b.x1 - b.x0) * (b.y1 - b.y0) * (b.z1 - b.z0);
    }

    /** Mắt ở mặt trước của đầu, khe giáp ở sát cổ. */
    private Spot finer(Box box, Vec3 at) {
        double up = (at.y - box.y0) / (box.y1 - box.y0);
        if (box.spot == Spot.HEAD && at.z > box.z1 - (human ? 0.08 : 0.3 * (box.z1 - box.z0))) {
            return up > (human ? 0.4 : 0.5) && up < (human ? 0.66 : 0.85) ? Spot.EYE : Spot.HEAD;
        }
        if (box.spot == Spot.BODY && human && up > 0.88) {
            return Spot.GAP;
        }
        return box.spot;
    }
}
