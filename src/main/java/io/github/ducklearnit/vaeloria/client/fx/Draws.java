package io.github.ducklearnit.vaeloria.client.fx;

import static io.github.ducklearnit.vaeloria.client.fx.Frame.*;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.client.ClientState;
import io.github.ducklearnit.vaeloria.combat.Hunt;
import io.github.ducklearnit.vaeloria.combat.Shaft;
import io.github.ducklearnit.vaeloria.core.Breath;
import io.github.ducklearnit.vaeloria.core.Tip;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

/** Tay cung: ai đang kéo, bắn, ném, nạp hay đặt bẫy; dáng cả người, tay ở góc nhìn thứ nhất và vệt bay của tên. */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID, value = Dist.CLIENT)
public final class Draws {
    static final int LONG = 0;
    static final int SHORT = 1;
    static final int KNIFE = 2;
    static final int CROSS = 3;
    static final int SPEAR = 4;

    /** Một người đang dùng vũ khí của Cung Thủ. */
    static final class Archer {
        int drawAt = -1;
        float haste = 1;
        int shotAt = -1000;
        int shot;
        int kickAt = -1000;
        int callAt = -1000;
        int beatAt = -1000;
        boolean beat;
        int placeAt = -1000;
        int lastAt = -1000;
        /** Dây còn rung sau khi bắn. */
        float loosed;
    }

    private static final Map<Integer, Archer> ARCHERS = new HashMap<>();

    private Draws() {}

    static Archer of(Entity who) {
        return ARCHERS.computeIfAbsent(who.getId(), i -> new Archer());
    }

    /** Người chơi này tự kéo: diễn ngay, không chờ máy chủ. */
    public static void begin(Entity who, float haste) {
        Archer a = of(who);
        a.drawAt = a.lastAt = Swings.ticks;
        a.haste = haste;
    }

    public static void stop(Entity who) {
        of(who).drawAt = -1;
    }

    /** Đã giữ bao nhiêu tick, -1 là không kéo. */
    public static float held(Entity who, float partial) {
        Archer a = of(who);
        return a.drawAt < 0 ? -1 : Swings.ticks + partial - a.drawAt;
    }

    public static void show(VaeloriaNetwork.Aim m) {
        Minecraft mc = Minecraft.getInstance();
        Entity who = mc.level == null ? null : mc.level.getEntity(m.entity());
        if (who == null) {
            return;
        }
        Archer a = of(who);
        boolean mine = who == mc.player;
        a.lastAt = Swings.ticks;
        switch (m.what()) {
            case 0 -> {
                a.haste = m.value() / 100f;
                if (!mine) {
                    a.drawAt = Swings.ticks;
                }
            }
            case 1 -> {
                if (!mine) {
                    a.drawAt = -1;
                }
            }
            case 2 -> {
                a.shotAt = Swings.ticks;
                a.shot = m.value();
                if (!mine) {
                    a.drawAt = -1;
                }
            }
            case 3 -> {
                a.kickAt = Swings.ticks;
                a.drawAt = -1;
            }
            case 4 -> a.callAt = Swings.ticks;
            case 5 -> {
                a.beatAt = Swings.ticks;
                a.beat = m.value() == 1;
            }
            case 6 -> a.placeAt = Swings.ticks;
            default -> a.callAt = Swings.ticks;
        }
    }

    static void tick() {
        if (Swings.ticks % 200 == 7) {
            ARCHERS.values().removeIf(a -> Swings.ticks - a.lastAt > 600);
        }
    }

    private static String id(int style) {
        return switch (style) {
            case SHORT -> Hunt.SHORT;
            case SPEAR -> Hunt.TRAP;
            default -> Hunt.BOW;
        };
    }

    /** Dây căng được bao nhiêu phần, tính cả lúc còn đang rút tên khỏi ống. */
    static float pull(Archer a, int style, float partial) {
        if (a.drawAt < 0) {
            return 0;
        }
        Breath breath = Breath.of(id(style)).faster(a.haste);
        float t = (Swings.ticks + partial - a.drawAt) / breath.draw();
        return t < 0.22f ? 0 : ease((t - 0.22f) / 0.78f);
    }

    private static boolean nocked(Archer a, int style, float partial) {
        return a.drawAt >= 0 && (Swings.ticks + partial - a.drawAt) / Breath.of(id(style)).faster(a.haste).draw() > 0.16f;
    }

    private static float ease(float t) {
        t = Mth.clamp(t, 0, 1);
        return t * t * (3 - 2 * t);
    }

    private static Tip tip(Entity who) {
        return who == Minecraft.getInstance().player ? Tip.at(ClientState.quiver.pick()) : Tip.STEEL;
    }

    private static boolean own(Entity who) {
        return who == Minecraft.getInstance().player;
    }

    // ---- dáng cả người

    /** Xoay hai tay theo hướng nhìn lên xuống, quanh vai. */
    private static Frame aimed(Frame f, float pitch) {
        float p = Mth.clamp(-pitch, -75, 80) * Mth.DEG_TO_RAD, c = Mth.cos(p), s = Mth.sin(p);
        for (int at : new int[] {HAND_R, HAND_L}) {
            float y = f.v[at + 1] - 22, z = f.v[at + 2];
            f.v[at + 1] = 22 + y * c - z * s;
            f.v[at + 2] = z * c + y * s;
        }
        for (int at : new int[] {DIR_R, DIR_L, AXIS_R, AXIS_L}) {
            float y = f.v[at + 1], z = f.v[at + 2];
            f.v[at + 1] = y * c - z * s;
            f.v[at + 2] = z * c + y * s;
        }
        return f.add(PITCH, -p * 0.35f);
    }

    private static Frame axes(Frame f, float rx, float ry, float rz, float lx, float ly, float lz) {
        return f.put(AXIS_R, rx).put(AXIS_R + 1, ry).put(AXIS_R + 2, rz).put(AXIS_L, lx).put(AXIS_L + 1, ly).put(AXIS_L + 2, lz);
    }

    static Frame frame(LivingEntity who, int style, float partial, boolean sprint, float[] rate) {
        Archer a = of(who);
        float now = Swings.ticks + partial, shot = now - a.shotAt;
        boolean fight = now - a.lastAt < 80 || who.hurtTime > 0 || who.isPassenger();
        if (now - a.kickAt < 9) {
            rate[0] = 34;
            float t = (now - a.kickAt) / 9, out = t < 0.25f ? t / 0.25f : 1 - ease((t - 0.25f) / 0.75f);
            Frame f = new Frame().put(AIM, 1).hips(0.2f, 0, 2).legs(0.4f + 1.15f * out, 0.05f, -0.25f, 0.08f).torso(-0.4f * out, 0.25f, 0).right(7, 16, -3, 0, 0, -1).left(-9, 17, -5, -0.3f, 0.8f, -0.5f);
            return axes(f, -1, 0, 0, 0, 0, -1);
        }
        if (now - a.placeAt < 12) {
            rate[0] = 20;
            return axes(new Frame().put(AIM, 1).hips(0, 0, 1).legs(0.7f, 0.1f, -0.5f, 0.1f).torso(0.95f, 0, 0).right(3, 6, -11, 0.2f, 0.4f, -0.9f).left(-3, 6, -11, 0, 0, -1).put(NOD, -0.3f), -1, 0, 0, 0, 0, -1);
        }
        switch (style) {
            case LONG, SHORT -> {
                boolean small = style == SHORT;
                if (a.drawAt >= 0) {
                    float t = (now - a.drawAt) / Breath.of(id(style)).faster(a.haste).draw();
                    rate[0] = 26;
                    Frame f = small
                            ? new Frame().put(AIM, 1).hips(-0.55f, 0, 0).legs(0.3f, 0.14f, 0.05f, 0.16f).torso(0.1f, -0.85f, 0.05f).left(-3, 21, -15, 0.42f, 0.9f, 0)
                            : new Frame().put(AIM, 1).hips(-0.95f, 0, 0).legs(-0.05f, 0.24f, 0.05f, 0.22f).torso(0, -1.2f, 0).left(-1, 22.5f, -16, 0.1f, 1, 0);
                    float pull = pull(a, style, partial);
                    if (t < 0.18f) { // với tay ra sau vai lấy tên
                        f.right(6, 29, 6, 0, 0, -1);
                    } else {
                        f.right(Mth.lerp(pull, 0, 4.5f), Mth.lerp(pull, 21.5f, 24), Mth.lerp(pull, -12, -1), 0, 0, -1);
                    }
                    return aimed(axes(f, -1, 0, 0, 0, 0, -1), who.getViewXRot(partial));
                }
                if (shot < 8) { // tay phải bật ra sau
                    rate[0] = 30;
                    Frame f = new Frame().put(AIM, 1).hips(small ? -0.55f : -0.95f, 0, 0).legs(-0.05f, 0.22f, 0.05f, 0.2f).torso(0.02f, small ? -0.95f : -1.28f, 0).left(small ? -3 : -1, 22, -16, small ? 0.5f : 0.2f, 0.95f, -0.15f).right(9, 23.5f, 9, 0, 0, 1);
                    return aimed(axes(f, -1, 0, 0, 0, 0, -1), who.getViewXRot(partial));
                }
                if (fight && !sprint) {
                    Frame f = new Frame().put(AIM, 1).hips(-0.4f, 0, 0).legs(-0.2f, 0.14f, 0.24f, 0.14f).torso(0.08f, -0.5f, 0).left(-5.5f, 15.5f, -11, 0.5f, 0.84f, -0.1f).right(2.5f, 15, -9, 0, 0, -1);
                    return axes(f, -1, 0, 0, 0.1f, -0.3f, -0.95f);
                }
                Frame f = new Frame().torso(sprint ? 0.28f : 0.02f, 0, 0).left(-8.2f, 12.3f, sprint ? 3 : -1.5f, 0, 0.24f, -0.97f);
                return axes(f.put(DIR_R + 2, -1), -1, 0, 0, 0, -0.97f, -0.24f);
            }
            case KNIFE -> {
                if (now - a.callAt < 9) { // chìa hai tay đón dao
                    rate[0] = 26;
                    return axes(new Frame().put(AIM, 1).hips(0, 0, 0).legs(-0.15f, 0.12f, 0.2f, 0.12f).torso(0.02f, 0.25f, 0).right(4, 22, -12, 0, 0.7f, -0.7f).left(-9, 15, -6, -0.3f, 0.5f, -0.8f), -1, 0, 0, -1, 0, 0);
                }
                if (a.drawAt >= 0) {
                    rate[0] = 30;
                    boolean fan = now - a.drawAt > Hunt.FAN;
                    Frame f = new Frame().put(AIM, 1).hips(-0.35f, 0, 1).legs(-0.3f, 0.1f, 0.36f, 0.1f).torso(-0.04f, fan ? 0.9f : -0.8f, 0);
                    f = fan ? f.right(-7, 17, -5, -0.6f, 0.5f, -0.6f) : f.right(9, 28, 5, 0.1f, 0.75f, 0.6f);
                    return axes(f.left(-6, 20, -11, -0.3f, 0.7f, -0.6f), -1, 0, 0, -1, 0, 0);
                }
                if (shot < 7) {
                    rate[0] = 44;
                    Frame f = new Frame().put(AIM, 1).hips(0.35f, 0, -2).legs(0.45f, 0.08f, -0.4f, 0.08f).torso(0.26f, a.shot == 2 ? -0.7f : 0.7f, 0);
                    f = a.shot == 2 ? f.right(12, 20, -7, 0.8f, 0.1f, -0.5f) : f.right(-1, 18, -13, -0.1f, 0.1f, -1);
                    return axes(f.left(-10, 17, 4, 0, 0.4f, 0.9f), -1, 0, 0, -1, 0, 0);
                }
                Frame f = fight && !sprint ? new Frame().put(AIM, 1).hips(-0.2f, 0, 0).legs(-0.26f, 0.14f, 0.3f, 0.14f).torso(0.16f, -0.25f, 0).right(7, 17, -9, 0, 0.8f, -0.6f).left(-6, 15.5f, -10, -0.2f, 0.8f, -0.55f)
                        : new Frame().torso(sprint ? 0.34f : 0.02f, 0, 0).right(8, 12, sprint ? 5 : -1, 0, sprint ? -0.1f : -0.6f, sprint ? 1 : -0.8f).left(-8, 12, sprint ? 5 : -1, 0, sprint ? -0.1f : -0.6f, sprint ? 1 : -0.8f);
                return axes(f, -1, 0, 0, -1, 0, 0);
            }
            case CROSS -> {
                if (a.drawAt >= 0) { // chúc nỏ xuống, tay trái quay cần
                    rate[0] = 22;
                    float w = (now - a.drawAt) * 0.7f;
                    Frame f = new Frame().put(AIM, 1).hips(-0.2f, 0, 1).legs(-0.2f, 0.12f, 0.26f, 0.12f).torso(0.34f, -0.3f, 0).right(5.5f, 14, -7, 0.15f, 0.72f, -0.66f).left(-1 + Mth.sin(w), 13.5f + 2 * Mth.cos(w), -9 + 1.5f * Mth.sin(w), 0, 0, -1);
                    return axes(f.put(NOD, 0.1f), 0, -0.68f, -0.74f, 0, 0, -1);
                }
                if (fight && !sprint) {
                    float kick = shot < 6 ? 1 - shot / 6 : 0;
                    rate[0] = shot < 6 ? 40 : 16;
                    Frame f = new Frame().put(AIM, 1).hips(-0.45f, 0, kick).legs(-0.32f, 0.12f, 0.34f, 0.1f).torso(0.12f - 0.25f * kick, -0.5f, 0).right(4.5f, 20 + 2 * kick, -7 + 3 * kick, 0, 1, 0).left(0.5f, 19.5f + 2 * kick, -14 + 2 * kick, 0, 0, -1);
                    return aimed(axes(f, 0, 0.2f * kick, -1, 0, 0, -1), who.getViewXRot(partial));
                }
                Frame f = new Frame().torso(sprint ? 0.26f : 0.03f, -0.1f, 0).right(6, 14, -6, 0.25f, 0.9f, 0.2f).left(-4, 15, -9, 0, 0, -1);
                return axes(f, -0.65f, 0.3f, -0.7f, 0, 0, -1);
            }
            default -> {
                if (a.drawAt >= 0) {
                    float pull = pull(a, SPEAR, partial);
                    rate[0] = 24;
                    Frame f = new Frame().put(AIM, 1).hips(-0.5f, 0, 1 + pull).legs(-0.34f, 0.12f, 0.44f, 0.1f).torso(-0.06f - 0.1f * pull, -0.5f - 0.5f * pull, 0.06f).right(8.5f, 27 + pull, 1 + 5 * pull, -0.06f, 0.02f, -1).left(-4, 22, -14, 0, 0, -1);
                    return aimed(axes(f, -1, 0, 0, 0, 0, -1), who.getViewXRot(partial) * 0.8f);
                }
                if (shot < 8) {
                    rate[0] = 46;
                    return axes(new Frame().put(AIM, 1).hips(0.45f, 0, -3).legs(0.62f, 0.08f, -0.55f, 0.08f).torso(0.42f, 0.75f, 0).right(-1, 16, -14, 0, -0.1f, -1).left(-10, 17, 6, 0, 0, -1), -1, 0, 0, 0, 0, -1);
                }
                Frame f = fight && !sprint ? new Frame().put(AIM, 1).hips(-0.25f, 0, 0).legs(-0.28f, 0.1f, 0.3f, 0.1f).torso(0.1f, -0.3f, 0).right(7.5f, 15, -6, -0.1f, 0.35f, -0.93f).left(-3, 17, -11, 0, 0, -1)
                        : new Frame().torso(sprint ? 0.24f : 0, 0, 0).right(8.2f, 14, -5, 0.03f, sprint ? 0.4f : 1, sprint ? -0.9f : -0.06f);
                return axes(f, -1, 0, 0, 0, 0, -1);
            }
        }
    }

    // ---- đồ trên tay khi nhìn từ ngoài

    static void carried(LivingEntity who, Motion.Actor a, PoseStack pose, MultiBufferSource buffers, int light, float partial) {
        Archer f = of(who);
        ItemStack stack = a.held;
        int style = a.hunt;
        boolean mine = own(who);
        switch (style) {
            case LONG, SHORT -> {
                pose.pushPose();
                Arms.place(pose, a.hand[1], a.dir[1], a.edge[1], 0.86f);
                float since = Swings.ticks + partial - f.shotAt, pull = f.drawAt >= 0 ? pull(f, style, partial) : since < 5 ? 0.08f * Mth.sin(since * 4) * (1 - since / 5) : 0;
                Bows.bow(stack, pose, buffers, light, Math.max(0, pull), nocked(f, style, partial) ? tip(who) : null, 0);
                pose.popPose();
                if (f.drawAt >= 0 && !nocked(f, style, partial)) { // mũi tên vừa rút khỏi ống
                    pose.pushPose();
                    Arms.place(pose, a.hand[0], new Vector3f(0, -0.3f, -1), new Vector3f(1, 0, 0), 0.86f);
                    pose.translate(0, -0.2, 0);
                    Bows.arrow(tip(who), style == SHORT, pose, buffers, light);
                    pose.popPose();
                }
            }
            case KNIFE -> {
                int have = mine ? ClientState.quiver.knives() : Hunt.KNIVES;
                if (have > 0) {
                    pose.pushPose();
                    Arms.place(pose, a.hand[0], a.dir[0], a.edge[0], 0.86f);
                    pose.translate(0, 0.12, 0);
                    Bows.hand(f.drawAt >= 0 && Swings.ticks - f.drawAt > Hunt.FAN ? Math.min(3, have) : 1, pose, buffers, light);
                    pose.popPose();
                }
                if (have > 1) {
                    pose.pushPose();
                    Arms.place(pose, a.hand[1], a.dir[1], a.edge[1], 0.8f);
                    Bows.hand(Math.min(4, have - 1), pose, buffers, light);
                    pose.popPose();
                }
            }
            case CROSS -> {
                pose.pushPose();
                Arms.place(pose, a.hand[0], a.dir[0], a.edge[0], 0.92f);
                crossbow(who, f, pose, buffers, light, partial);
                pose.popPose();
            }
            default -> {
                if (Swings.ticks + partial - f.shotAt > 7) {
                    pose.pushPose();
                    Arms.place(pose, a.hand[0], a.dir[0], a.edge[0], 0.92f);
                    Bows.spear(pose, buffers, light);
                    pose.popPose();
                }
            }
        }
    }

    private static void crossbow(LivingEntity who, Archer f, PoseStack pose, MultiBufferSource buffers, int light, float partial) {
        boolean mine = own(who);
        float wound = mine ? wound(partial) : f.drawAt < 0 ? 0 : Math.min(1, (Swings.ticks + partial - f.drawAt) / Hunt.NOTCHES[2]);
        int notch = mine ? ClientState.quiver.notch() : 0;
        Bows.crossbow(wound, notch, mine && ClientState.quiver.twin(), tip(who), pose, buffers, light);
    }

    /** Dây nỏ của mình đã kéo được mấy phần; máy chủ giữ số thật, ở đây chỉ nối cho mượt. */
    public static float wound(float partial) {
        VaeloriaNetwork.Quiver q = ClientState.quiver;
        float extra = of(Minecraft.getInstance().player).drawAt >= 0 ? Math.min(3, (System.currentTimeMillis() - ClientState.quiverAt) / 50f) : 0;
        return Math.min(1, (q.wound() + extra) / Hunt.NOTCHES[2]);
    }

    // ---- góc nhìn thứ nhất

    private static Swings.Pose at(float hx, float hy, float hz, float dx, float dy, float dz, float ex, float ey, float ez) {
        Swings.Pose p = new Swings.Pose();
        p.hand.set(hx, hy, hz);
        p.dir.set(dx, dy, dz).normalize();
        p.edge.set(ex, ey, ez).normalize();
        return p;
    }

    private static float shown;
    private static long shownAt;

    /** Trượt dần giữa buông và ngắm cho khỏi giật. */
    private static float toward(float want) {
        long now = System.nanoTime();
        float passed = Mth.clamp((now - shownAt) / 1e9f, 0, 0.1f);
        shownAt = now;
        shown += (want - shown) * (1 - (float) Math.exp(-passed * 14));
        return shown;
    }

    @SubscribeEvent
    public static void onHand(RenderHandEvent event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !Bows.is(player.getMainHandItem())) {
            return;
        }
        event.setCanceled(true);
        if (event.getHand() == InteractionHand.OFF_HAND) {
            return;
        }
        ItemStack stack = player.getMainHandItem();
        int style = Bows.style(stack), light = event.getPackedLight();
        Archer f = of(player);
        float partial = event.getPartialTick(), sink = -0.6f * event.getEquipProgress(), now = Swings.ticks + partial, shot = now - f.shotAt;
        float breath = Mth.sin(now * 0.07f) * 0.006f;
        PoseStack pose = event.getPoseStack();
        MultiBufferSource buffers = event.getMultiBufferSource();
        pose.pushPose();
        pose.translate(0, sink + breath, 0);
        switch (style) {
            case LONG, SHORT -> {
                boolean small = style == SHORT;
                float pull = pull(f, style, partial), up = toward(f.drawAt >= 0 ? 1 : shot < 7 ? 0.8f : 0), size = small ? 0.66f : 0.6f;
                // cung nghiêng sang phải, tên chỉ vào tâm màn hình
                Swings.Pose low = at(-0.34f, -0.5f, -0.86f, 0.62f, 0.74f, -0.25f, 0.8f, -0.6f, 0), high = at(small ? -0.25f : -0.23f, -0.2f, -0.88f, 0.05f, 1, 0.02f, 1, 0, 0);
                Vector3f aim = new Vector3f(0, 0.01f, -6).sub(high.hand).normalize(), rest = new Vector3f(0.35f, -0.1f, -1).normalize();
                Swings.Pose p = low.toward(high, up);
                Vector3f way = rest.lerp(aim, up).normalize(), dir = new Vector3f(p.dir).sub(new Vector3f(way).mul(p.dir.dot(way))).normalize();
                p.dir.set(dir);
                p.edge.set(new Vector3f(way).cross(dir));
                float jolt = shot < 5 ? (1 - shot / 5) * 0.03f : 0;
                p.hand.add(0, jolt * 0.3f, -jolt);
                Swings.arm(player, pose, buffers, light, new Vector3f(p.hand).add(0, -0.06f, 0.03f), 0, true);
                pose.pushPose();
                Swings.apply(pose, p);
                pose.scale(size, size, size);
                float ring = shot < 6 ? 0.1f * Mth.sin(shot * 4) * (1 - shot / 6) : 0;
                boolean on = nocked(f, style, partial);
                Bows.bow(stack, pose, buffers, light, f.drawAt >= 0 ? pull : Math.max(0, ring), on ? tip(player) : null, 0);
                pose.popPose();
                if (f.drawAt >= 0) {
                    float far = Bows.nock(stack, pull) * size;
                    Vector3f nock = new Vector3f(way).mul(-far).add(p.hand).add(0.03f, -0.035f, 0.02f);
                    if (!on) {
                        nock.lerp(new Vector3f(0.55f, -0.75f, -0.5f), 0.8f);
                    }
                    Swings.arm(player, pose, buffers, light, nock, 0, false);
                } else if (shot < 8) { // tay vừa buông dây
                    float t = shot / 8;
                    Swings.arm(player, pose, buffers, light, new Vector3f(0.28f + 0.3f * t, -0.3f - 0.5f * t, -0.36f), 0, false);
                }
            }
            case KNIFE -> {
                int have = ClientState.quiver.knives();
                float call = now - f.callAt;
                float ready = toward(f.drawAt >= 0 ? 1 : 0);
                boolean fan = f.drawAt >= 0 && now - f.drawAt > Hunt.FAN;
                Swings.Pose r = at(0.46f, -0.42f, -0.8f, -0.2f, 0.8f, -0.5f, 1, 0.2f, 0).toward(fan ? at(-0.12f, -0.3f, -0.66f, -0.75f, 0.5f, -0.35f, 0.3f, 0.5f, 1) : at(0.62f, -0.06f, -0.7f, -0.1f, 0.9f, 0.35f, 1, 0, 0), ready);
                if (shot < 7) {
                    float t = shot / 7, s = t < 0.35f ? ease(t / 0.35f) : 1 - ease((t - 0.35f) / 0.65f);
                    r.toward(f.shot == 2 ? at(0.62f, -0.22f, -0.8f, 0.9f, 0.1f, -0.5f, 0, 1, 0) : at(0.1f, -0.2f, -1.05f, -0.05f, 0.1f, -1, 1, 0, 0), s);
                }
                if (call < 9) {
                    r.toward(at(0.22f, -0.16f, -0.85f, 0, 1, -0.3f, 1, 0, 0), Mth.sin(call / 9 * Mth.PI));
                }
                Swings.arm(player, pose, buffers, light, r.hand, 0, false);
                if (have > 0 && shot > 3) {
                    pose.pushPose();
                    Swings.apply(pose, r);
                    pose.scale(0.72f, 0.72f, 0.72f);
                    pose.translate(0, 0.12, 0);
                    Bows.hand(fan ? Math.min(3, have) : 1, pose, buffers, light);
                    pose.popPose();
                }
                if (have > 1) {
                    Swings.Pose l = at(-0.44f, -0.52f, -0.8f, 0.25f, 0.85f, -0.4f, 1, 0, 0.2f);
                    Swings.arm(player, pose, buffers, light, l.hand, 0, true);
                    pose.pushPose();
                    Swings.apply(pose, l);
                    pose.scale(0.6f, 0.6f, 0.6f);
                    Bows.hand(Math.min(4, have - 1), pose, buffers, light);
                    pose.popPose();
                }
            }
            case CROSS -> {
                float crank = toward(f.drawAt >= 0 ? 1 : 0), kick = shot < 7 ? (1 - shot / 7) * (1 - shot / 7) : 0;
                Vector3f hand = new Vector3f(0.22f, -0.34f, -0.5f).lerp(new Vector3f(0.2f, -0.36f, -0.66f), crank).add(0, 0.05f * kick, 0.14f * kick);
                Vector3f way = new Vector3f(0, 0.1f, -6).sub(hand).normalize().lerp(new Vector3f(-0.34f, -0.2f, -0.9f), crank * 0.9f).add(0, 0.25f * kick, 0).normalize(), dir = new Vector3f(0.1f * crank, 1, 0);
                dir.sub(new Vector3f(way).mul(dir.dot(way))).normalize();
                Swings.Pose p = new Swings.Pose();
                p.hand.set(hand);
                p.dir.set(dir);
                p.edge.set(new Vector3f(way).cross(dir));
                Swings.arm(player, pose, buffers, light, new Vector3f(hand).add(0.01f, -0.06f, 0.06f), 0, false);
                float w = f.drawAt >= 0 ? (now - f.drawAt) * 0.7f : 0;
                Vector3f left = new Vector3f(way).mul(0.34f * (1 - crank)).add(hand).add(-0.03f - 0.06f * crank + 0.04f * crank * Mth.sin(w), -0.05f + 0.07f * crank * Mth.cos(w), 0);
                Swings.arm(player, pose, buffers, light, left, 0, true);
                pose.pushPose();
                Swings.apply(pose, p);
                pose.scale(0.74f, 0.74f, 0.74f);
                crossbow(player, f, pose, buffers, light, partial);
                pose.popPose();
            }
            default -> {
                float pull = pull(f, SPEAR, partial), up = toward(f.drawAt >= 0 ? 1 : 0), put = now - f.placeAt;
                Swings.Pose p = at(0.46f, -0.42f, -0.8f, -0.12f, 0.9f, -0.42f, 1, 0, 0).toward(at(0.42f, 0.02f, -0.5f + 0.16f * pull, -0.07f, 0.01f, -1, 1, 0, 0), up);
                if (shot < 8) {
                    float t = shot / 8;
                    p.toward(at(0.2f, -0.2f, -1, -0.05f, 0, -1, 1, 0, 0), t < 0.3f ? t / 0.3f : 1 - ease((t - 0.3f) / 0.7f));
                }
                if (put < 12) {
                    p.hand.add(0, -0.35f * Mth.sin(put / 12 * Mth.PI), -0.1f);
                }
                Swings.arm(player, pose, buffers, light, p.hand, 0, false);
                if (shot > 9) {
                    pose.pushPose();
                    Swings.apply(pose, p);
                    pose.scale(0.72f, 0.72f, 0.72f);
                    Bows.spear(pose, buffers, light);
                    pose.popPose();
                }
            }
        }
        pose.popPose();
    }

    // ---- vệt bay

    private static final int TAIL = 9;

    private static final class Tail {
        final double[] p = new double[(TAIL + 1) * 3];
        int n;
        int quiet;
    }

    private static final Map<Entity, Tail> TAILS = new WeakHashMap<>();

    /** Mỗi tick ở phía người chơi, lúc mũi tên còn bay. */
    public static void trace(Shaft shaft) {
        Tail tail = TAILS.computeIfAbsent(shaft, s -> new Tail());
        if (tail.n == TAIL) {
            System.arraycopy(tail.p, 3, tail.p, 0, (TAIL - 1) * 3);
            tail.n--;
        }
        tail.p[tail.n * 3] = shaft.getX();
        tail.p[tail.n * 3 + 1] = shaft.getY();
        tail.p[tail.n * 3 + 2] = shaft.getZ();
        tail.n++;
        tail.quiet = 0;
        if (shaft.tickCount < 2) {
            return;
        }
        Vec3 v = shaft.getDeltaMovement();
        int glow = shaft.glow();
        if (shaft.look() == Shaft.Look.AMBER || shaft.look() == Shaft.Look.SUN || glow == 0xFF9030) {
            for (int i = Effects.some(shaft.look() == Shaft.Look.SUN ? 5 : 1.6f); i > 0; i--) {
                double t = Bursts.rnd();
                Bursts.ember(shaft.getX() - v.x * t, shaft.getY() - v.y * t, shaft.getZ() - v.z * t, Bursts.mid(0.03f), 0.01, Bursts.mid(0.03f), 14);
            }
        } else if (glow != 0 && Bursts.rnd() < 0.5f) {
            Bursts.glint(shaft.getX(), shaft.getY(), shaft.getZ(), 0, 0, 0, 0.1f, 9);
        }
    }

    /** Vẽ vệt sau mũi tên: trường cung dài và mảnh, đoản cung ngắn như gió, phi đao cong như cánh én, nỏ nặng màu hổ phách. */
    public static void trail(Shaft shaft, float partial) {
        Tail tail = TAILS.get(shaft);
        if (tail == null || tail.n < 1) {
            return;
        }
        float gone = shaft.flying() ? 0 : Mth.clamp((tail.quiet++) / 14f, 0, 1);
        if (gone >= 1) {
            TAILS.remove(shaft);
            return;
        }
        Brush b = Effects.brush();
        Vec3 at = shaft.pinned(partial)[0];
        int n = tail.n + 1;
        double[] q = tail.p;
        q[tail.n * 3] = at.x;
        q[tail.n * 3 + 1] = at.y;
        q[tail.n * 3 + 2] = at.z;
        int glow = shaft.glow(), skip;
        float off = 1 - gone;
        switch (shaft.look()) {
            case ARROW -> {
                float w = glow != 0 ? 0.085f : 0.05f;
                b.ribbon(Brush.SOFT, q, n, t -> w * (0.2f + 0.8f * t), glow != 0 ? glow : 0xDCE8F4, 0xFFFFFF, t -> t * (glow != 0 ? 0.85f : 0.5f) * off, 0, 0.1f, 0, 0, glow != 0 ? 0.8f : 0.3f);
                if (glow != 0) {
                    b.ribbon(Brush.BEAM, q, n, t -> 0.022f, 0xFFFFFF, 0xFFFFFF, t -> t * t * off, 0, 0.1f, 0, 0, 1);
                }
            }
            case SHORT -> {
                skip = Math.max(0, n - 5) * 3;
                double[] tailEnd = java.util.Arrays.copyOfRange(q, skip, n * 3);
                b.ribbon(Brush.GUST, tailEnd, tailEnd.length / 3, t -> 0.1f * (0.3f + 0.7f * t), 0xA8E8C8, 0xF0FFF4, t -> t * 0.7f * off, 0, 0.3f, 0, 0, 0.3f);
            }
            case KNIFE -> {
                skip = Math.max(0, n - 6) * 3;
                double[] tailEnd = java.util.Arrays.copyOfRange(q, skip, n * 3);
                int blue = glow != 0 ? glow : 0x8CD8EC;
                b.ribbon(Brush.SHINE, tailEnd, tailEnd.length / 3, t -> 0.13f * Mth.sin(Math.min(1, t * 1.15f) * 2.6f), blue, 0xFFFFFF, t -> t * 0.9f * off, 0, 0.2f, 0, 0.05f, 0.6f);
                if (shaft.flying()) {
                    Vec3 d = shaft.getDeltaMovement();
                    b.along(Sprite.CRESCENT0, at.x - d.x * 0.2, at.y - d.y * 0.2, at.z - d.z * 0.2, d.x, d.y, d.z, 0.34f, 0.3f, blue, 0.75f, 0, 0, 0.5f);
                }
            }
            case SPEAR -> b.ribbon(Brush.GUST, q, n, t -> 0.14f * t, 0xC8D8E4, 0xFFFFFF, t -> t * 0.5f * off, 0, 0.2f, 0, 0, 0.2f);
            case BOLT -> b.ribbon(Brush.SOFT, q, n, t -> 0.09f * t, 0xE8A860, 0xFFE8C0, t -> t * 0.6f * off, 0, 0.1f, 0, 0, 0.4f);
            default -> {
                boolean sun = shaft.look() == Shaft.Look.SUN;
                float w = sun ? 0.42f : 0.15f;
                b.ribbon(Brush.FLAME, q, n, t -> w * (0.25f + 0.75f * t), 0xE06018, 0xFFD070, t -> t * 0.95f * off, -shaft.tickCount * 0.05f, 0.25f, 0, 0.05f, 0.7f);
                float beat = shaft.flying() ? 1 : 0.75f + 0.5f * Mth.sin((shaft.tickCount + partial) * (0.6f + shaft.tickCount * 0.01f));
                b.glow(at.x, at.y, at.z, (sun ? 1.5f : 0.5f) * beat, 0xFFB040, 0.85f);
                b.face(Sprite.FLARE, at.x, at.y, at.z, (sun ? 1.1f : 0.3f) * beat, (sun ? 1.1f : 0.3f) * beat, shaft.tickCount * 0.1f, 0xFFE8B0, 0.9f, 0, 0, 1);
            }
        }
    }

    /** Hổ phách còn cháy khi đã cắm thì vẫn sáng, dù vệt đã tan. */
    public static void fused(Shaft shaft, float partial) {
        if (shaft.flying() || shaft.look() != Shaft.Look.AMBER && shaft.look() != Shaft.Look.SUN) {
            return;
        }
        Brush b = Effects.brush();
        Vec3 at = shaft.pinned(partial)[0];
        boolean sun = shaft.look() == Shaft.Look.SUN;
        float time = shaft.tickCount + partial, beat = 0.8f + 0.35f * Mth.sin(time * 0.9f);
        b.glow(at.x, at.y, at.z, (sun ? 1.9f : 0.55f) * beat, 0xFFA030, 0.8f);
        b.face(Sprite.SUN, at.x, at.y, at.z, (sun ? 1.2f : 0.28f) * beat, (sun ? 1.2f : 0.28f) * beat, time * 0.15f, 0xFFE0A0, 0.9f, 0, 0, 1);
    }
}
