package io.github.ducklearnit.vaeloria.client;

import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.item.RpgArmor;
import io.github.ducklearnit.vaeloria.npc.FilmActor;
import io.github.ducklearnit.vaeloria.story.Films;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Một vai: ở giây nào thì đứng đâu, nhìn đâu, dáng gì. Mọi thứ tính thẳng từ giây của cảnh nên tua tới đâu cũng đúng. */
final class FilmRole {
    private static final float BLEND = 0.38f;
    final Films.Cast cast;
    final FilmActor actor;
    final ResourceLocation skin;
    final ResourceLocation armor;
    final boolean slim;
    /** Khác null là vật, không phải người. */
    final ItemStack item;
    final BlockState block;
    final String beast;
    /** Mảng khối chuyển động liền nhau: cánh cổng, sàn mở. */
    final List<Piece> pieces;
    final float[] pose = new float[FilmPose.SIZE];
    private final float[] other = new float[FilmPose.SIZE];
    Vec3 at = Vec3.ZERO;
    float yaw;
    boolean shown;
    ItemStack main = ItemStack.EMPTY;
    ItemStack off = ItemStack.EMPTY;
    float age;
    float walked;
    float speed;
    int step;

    record Piece(double x, double y, double z, BlockState state) {}

    private static Piece piece(String line) {
        String[] p = line.split(" ");
        try {
            return new Piece(Double.parseDouble(p[0]), Double.parseDouble(p[1]), Double.parseDouble(p[2]),
                    net.minecraft.commands.arguments.blocks.BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), p[3], false).blockState());
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException wrong) {
            throw new IllegalArgumentException(line, wrong);
        }
    }

    FilmRole(Films.Cast cast, FilmActor actor, LocalPlayer player) {
        this.cast = cast;
        this.actor = actor;
        String look = cast.look();
        String kind = look.contains(":") ? look.substring(0, look.indexOf(':')) : look, arg = look.substring(look.indexOf(':') + 1);
        item = kind.equals("item") ? new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.tryParse(arg))) : null;
        block = kind.equals("block") ? BuiltInRegistries.BLOCK.get(ResourceLocation.tryParse(arg)).defaultBlockState() : null;
        pieces = cast.blocks() == null ? null : cast.blocks().stream().map(FilmRole::piece).toList();
        beast = kind.equals("mob") ? arg : null;
        if (kind.equals("hero")) {
            skin = player.getSkin().texture();
            slim = player.getSkin().model() == net.minecraft.client.resources.PlayerSkin.Model.SLIM;
            armor = player.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof RpgArmor worn ? Vaeloria.id("textures/entity/armor/" + worn.look() + ".png") : null;
        } else {
            skin = kind.equals("npc") ? Vaeloria.id("textures/entity/npc/" + arg + ".png") : Vaeloria.id("textures/fx/film_mist.png");
            slim = cast.slim();
            armor = null;
        }
    }

    boolean prop() {
        return item != null || block != null || pieces != null;
    }

    float scale() {
        return (cast.scale() == 0 ? 1 : cast.scale()) * 0.9375f;
    }

    private static ItemStack held(String id) {
        if (id == null || id.isEmpty()) {
            return ItemStack.EMPTY;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        return id.equals("main") ? player == null ? ItemStack.EMPTY : player.getMainHandItem() : new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.tryParse(id)));
    }

    /** Lấy đà và dừng bước trong một phần ba giây, giữa đường đi đều. */
    private static float glide(float t, float length, boolean start, boolean stop) {
        float k = t / length, soft = Math.min(0.45f, 0.35f / length);
        if (start && k < soft) {
            return k * k / (2 * soft) / (1 - (start ? soft / 2 : 0) - (stop ? soft / 2 : 0));
        }
        float full = 1 - (start ? soft / 2 : 0) - (stop ? soft / 2 : 0);
        if (stop && k > 1 - soft) {
            float left = 1 - k;
            return 1 - left * left / (2 * soft) / full;
        }
        return (k - (start ? soft / 2 : 0)) / full;
    }

    private static Vec3 point(double[] a) {
        return new Vec3(a[0], a[1], a[2]);
    }

    private static boolean moves(List<Films.Key> keys, int i) {
        return i >= 0 && i + 1 < keys.size() && !keys.get(i + 1).cut() && point(keys.get(i).at()).distanceToSqr(point(keys.get(i + 1).at())) > 0.01;
    }

    private static float heading(Vec3 from, Vec3 to) {
        return (float) Math.toDegrees(Math.atan2(to.z - from.z, to.x - from.x)) - 90;
    }

    private static float facing(List<Films.Key> keys, int i) {
        Films.Key key = keys.get(i);
        if (key.yaw() != null) {
            return key.yaw();
        }
        if (moves(keys, i)) {
            return heading(point(key.at()), point(keys.get(i + 1).at()));
        }
        return i == 0 ? 0 : facing(keys, i - 1);
    }

    void place(float t, Map<String, FilmRole> roles) {
        List<Films.Key> keys = cast.keys();
        int i = 0;
        while (i + 1 < keys.size() && keys.get(i + 1).t() <= t) {
            i++;
        }
        Films.Key key = keys.get(i);
        shown = t >= keys.get(0).t() && !key.hide();
        float since = Math.max(0, t - key.t());
        age = t;
        main = held(key.hand());
        off = held(key.off());
        // ---- chỗ đứng
        float walked = 0, speed = 0; // trong lúc tính
        for (int k = 0; k < i; k++) {
            walked += moves(keys, k) ? (float) point(keys.get(k).at()).distanceTo(point(keys.get(k + 1).at())) : 0;
        }
        Vec3 from = point(key.at());
        at = from;
        if (moves(keys, i)) {
            Vec3 to = point(keys.get(i + 1).at());
            float length = keys.get(i + 1).t() - key.t();
            boolean start = !moves(keys, i - 1), stop = !moves(keys, i + 1);
            float k = glide(since, length, start, stop), ahead = glide(Math.min(length, since + 0.05f), length, start, stop);
            float far = (float) from.distanceTo(to);
            at = from.lerp(to, k);
            walked += far * k;
            speed = far * Math.max(0, ahead - k) / 0.05f;
            if (!prop()) {
                at = ground(at);
            }
        }
        this.walked = walked;
        this.speed = speed;
        // ---- hướng người
        float turn = Mth.clamp(since / 0.4f, 0, 1);
        yaw = i == 0 || key.cut() ? facing(keys, i) : Mth.rotLerp(turn * turn * (3 - 2 * turn), facing(keys, i - 1), facing(keys, i));
        // ---- dáng
        FilmPose now = FilmPose.get(key.pose());
        int first = i;
        while (first > 0 && java.util.Objects.equals(keys.get(first - 1).pose(), key.pose())) {
            first--; // giữ nguyên dáng qua nhiều mốc thì không diễn lại từ đầu
        }
        float in = t - keys.get(first).t();
        now.sample(in, pose);
        float armsFree = now.arms ? 0 : 1, legsFree = now.legs ? 0 : 1;
        if (first > 0 && in < BLEND && !keys.get(first).cut()) {
            FilmPose before = FilmPose.get(keys.get(first - 1).pose());
            before.sample(99, other);
            float k = in / BLEND;
            k = k * k * (3 - 2 * k);
            for (int j = 0; j < pose.length; j++) {
                pose[j] = Mth.lerp(k, other[j], pose[j]);
            }
            armsFree = Mth.lerp(k, before.arms ? 0 : 1, armsFree);
            legsFree = Mth.lerp(k, before.legs ? 0 : 1, legsFree);
        }
        if (prop()) {
            return;
        }
        gait(walked / scale(), speed / scale(), armsFree, legsFree);
        breathe(t);
        // ---- mắt nhìn
        float blend = Mth.clamp(since / 0.5f, 0, 1);
        blend = blend * blend * (3 - 2 * blend);
        float[] a = i == 0 || key.cut() ? gaze(key, roles) : gaze(keys.get(i - 1), roles), b = gaze(key, roles);
        pose[FilmPose.HY] += Mth.lerp(blend, a[0], b[0]);
        pose[FilmPose.HX] += Mth.lerp(blend, a[1], b[1]);
    }

    private float[] gaze(Films.Key key, Map<String, FilmRole> roles) {
        Vec3 to = key.look() != null ? point(key.look()) : null;
        if (key.who() != null && roles.get(key.who()) != null) {
            FilmRole role = roles.get(key.who());
            to = role.at.add(0, role.item != null ? 0 : 1.6 * role.scale() - role.pose[FilmPose.DOWN] / 16f, 0);
        }
        if (to == null) {
            return new float[2];
        }
        Vec3 eye = at.add(0, 1.62 * scale() - pose[FilmPose.DOWN] / 16f, 0), d = to.subtract(eye);
        float side = Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(d.z, d.x)) - 90 - yaw);
        return new float[] {Mth.clamp(side, -68, 68), Mth.clamp((float) -Math.toDegrees(Math.atan2(d.y, Math.hypot(d.x, d.z))) - pose[FilmPose.LEAN], -36, 45)};
    }

    /** Bước đi: hông, gối, tay vung ngược bên, người nhún theo nhịp. */
    private void gait(float walked, float speed, float armsFree, float legsFree) {
        float go = Mth.clamp(speed / 1.2f, 0, 1), run = Mth.clamp((speed - 2.6f) / 2.2f, 0, 1);
        if (go < 0.01f) {
            return;
        }
        float phase = walked / Mth.lerp(run, 1.45f, 2.3f) * Mth.TWO_PI, s = Mth.sin(phase), c = Mth.cos(phase);
        float hip = Mth.lerp(run, 27, 46) * go, knee = Mth.lerp(run, 34, 78) * go, arm = Mth.lerp(run, 22, 48) * go;
        pose[FilmPose.RL] += legsFree * (-s * hip - 4 * go);
        pose[FilmPose.LL] += legsFree * (s * hip - 4 * go);
        pose[FilmPose.RK] += legsFree * (Math.max(0, c) * knee + 5 * go);
        pose[FilmPose.LK] += legsFree * (Math.max(0, -c) * knee + 5 * go);
        pose[FilmPose.RA] += armsFree * s * arm;
        pose[FilmPose.LA] += armsFree * -s * arm;
        pose[FilmPose.RE] += armsFree * Mth.lerp(run, 12, 70) * go;
        pose[FilmPose.LE] += armsFree * Mth.lerp(run, 12, 70) * go;
        pose[FilmPose.TWIST] += s * Mth.lerp(run, 4, 8) * go;
        pose[FilmPose.LEAN] += Mth.lerp(run, 3, 14) * go;
        pose[FilmPose.DOWN] += legsFree * Math.abs(c) * 0.5f * go;
    }

    private void breathe(float t) {
        float b = Mth.sin(t * 1.7f + actor.getId());
        pose[FilmPose.LEAN] += b * 0.7f;
        pose[FilmPose.HX] -= b * 0.5f;
        pose[FilmPose.RA + 2] += 1.5f + b * 0.9f;
        pose[FilmPose.LA + 2] -= 1.5f + b * 0.9f;
    }

    /** Chân chạm đất: bậc thềm và dốc không làm người trôi lơ lửng. */
    private Vec3 ground(Vec3 at) {
        HitResult hit = actor.level().clip(new ClipContext(at.add(0, 1.1, 0), at.add(0, -1.4, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, actor));
        return hit.getType() == HitResult.Type.MISS ? at : new Vec3(at.x, hit.getLocation().y, at.z);
    }
}
