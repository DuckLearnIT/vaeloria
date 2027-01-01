package io.github.ducklearnit.vaeloria.client.fx;

import static io.github.ducklearnit.vaeloria.client.fx.Frame.*;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.client.ClientState;
import io.github.ducklearnit.vaeloria.combat.Bulwark;
import io.github.ducklearnit.vaeloria.combat.Bulwark.Show;
import io.github.ducklearnit.vaeloria.core.Cut;
import io.github.ducklearnit.vaeloria.core.Art;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

/** Ai đang thủ, nện, tóm hay quay xích; dáng cả người, hai tay ở góc nhìn thứ nhất, và chùy đung đưa trên dây xích. */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID, value = Dist.CLIENT)
public final class Stands {
    static final int HAMMER = 0;
    static final int TOWER = 1;
    static final int FIST = 2;
    static final int FLAIL = 3;
    static final int AXE = 4;

    /** Một người đang dùng vũ khí của Tiên Phong. */
    public static final class Keeper {
        boolean guard;
        int guardAt = -1000;
        /** Phím đi lúc thủ; của người khác thì lấy từ cú đỡ gần nhất. */
        public int lean;
        public boolean rooted;
        /** Việc gần nhất của tay: nhát đánh, húc, gầm... */
        Show what = Show.DROP;
        int value;
        int at = -1000;
        int joltAt = -1000;
        int brokenAt = -1000;
        int chargeAt = -1;
        int spinAt = -1;
        int turn = 1;
        boolean fire;
        /** Giáo hay rìu đang ở ngoài; {@code backAt} là lúc về tới tay. */
        boolean gone;
        int backAt = -1;
        boolean grab;
        int lastAt = -1000;
        public float load;
        final Vector3f way = new Vector3f(0, -1, 0);
        long wayAt;
        float far = 0.42f;
    }

    private static final Map<Integer, Keeper> KEEPERS = new HashMap<>();

    private Stands() {}

    public static Keeper of(Entity who) {
        return KEEPERS.computeIfAbsent(who.getId(), i -> new Keeper());
    }

    static float now(float partial) {
        return Swings.ticks + partial;
    }

    /** Chính mình giơ thủ hay hạ xuống: diễn ngay. */
    public static void guard(Entity who, boolean up) {
        Keeper k = of(who);
        if (up && !k.guard) {
            k.guardAt = Swings.ticks;
        }
        k.guard = up;
        k.lastAt = Swings.ticks;
    }

    /** Chính mình đang giữ chuột trái để gồng. */
    public static void charge(Entity who, boolean on) {
        Keeper k = of(who);
        k.chargeAt = on ? k.chargeAt < 0 ? Swings.ticks : k.chargeAt : -1;
    }

    /** Đang quay xích bao lâu rồi, -1 là không quay. */
    public static float spinning(Entity who, float partial) {
        Keeper k = of(who);
        return k.spinAt < 0 ? -1 : now(partial) - k.spinAt;
    }

    public static boolean empty(Entity who) {
        return of(who).gone;
    }

    public static void show(VaeloriaNetwork.Stand m) {
        Minecraft mc = Minecraft.getInstance();
        Entity who = mc.level == null ? null : mc.level.getEntity(m.entity());
        if (who == null) {
            return;
        }
        Keeper k = of(who);
        boolean mine = who == mc.player;
        Show what = Show.values()[Mth.clamp(m.what(), 0, Show.values().length - 1)];
        int tick = Swings.ticks;
        if (what == Show.LOAD) {
            k.load = m.value() / 10f;
            return;
        }
        if (what == Show.ROOT) {
            k.rooted = m.value() == 1;
            return;
        }
        k.lastAt = tick;
        switch (what) {
            case GUARD -> {
                if (!mine) { // của mình thì đã diễn ngay lúc bấm
                    guard(who, true);
                }
            }
            case DROP -> {
                k.grab = false;
                if (!mine || tick - k.guardAt > 6) { // mình vừa giơ lại thì đây là tin cũ
                    k.guard = false;
                }
            }
            case JOLT -> {
                k.joltAt = tick;
                if (!mine) {
                    k.lean = m.value();
                }
            }
            case BROKEN -> {
                k.brokenAt = tick;
                k.guard = false;
            }
            case SPIN -> {
                if (k.spinAt < 0 || m.value() == 3) {
                    k.spinAt = tick;
                    Irons.whirl(who, m.value() == 3 ? 30 : 0);
                }
                k.fire = Math.abs(m.value()) == 2;
                k.turn = m.value() == 3 ? 1 : Integer.signum(m.value());
            }
            case STOP -> {
                k.spinAt = -1;
                k.fire = false;
            }
            case ART -> {
                if (mine) {
                    List<String> all = new ArrayList<>(Art.ALL.keySet());
                    if (m.value() >= 0 && m.value() < all.size()) {
                        ClientState.lastArt = all.get(m.value());
                        ClientState.artAt = System.currentTimeMillis();
                    }
                }
            }
            default -> {
                k.what = what;
                k.value = m.value();
                k.at = tick;
                k.chargeAt = -1;
                k.grab = what == Show.GRAB;
                if (what == Show.THROW) {
                    k.gone = true;
                    k.backAt = style(who) == FLAIL ? tick + m.value() : -1;
                } else if (what == Show.CATCH) {
                    k.backAt = tick + m.value();
                }
                int style = style(who);
                if (style >= 0) {
                    Irons.blow(who, style, what, m.value(), k.load);
                }
            }
        }
    }

    private static int style(Entity who) {
        return who instanceof LivingEntity living ? Bulks.style(living.getMainHandItem()) : -1;
    }

    static void tick() {
        for (Keeper k : KEEPERS.values()) {
            if (k.gone && (k.backAt >= 0 && Swings.ticks >= k.backAt || k.backAt < 0 && Swings.ticks - k.at > 250)) {
                k.gone = false;
                k.backAt = -1;
            }
        }
        if (Swings.ticks % 200 == 11) {
            KEEPERS.values().removeIf(k -> Swings.ticks - k.lastAt > 800);
        }
    }

    static int load(LivingEntity who, int style) {
        Keeper k = of(who);
        if (style == AXE) { // rìu đỏ dần khi máu cạn
            return Math.round(5 * Mth.clamp(1 - who.getHealth() / Math.max(1, who.getMaxHealth()), 0, 1));
        }
        return k.fire ? 5 : Mth.clamp((int) k.load, 0, 5);
    }

    private static float ease(float t) {
        t = Mth.clamp(t, 0, 1);
        return t * t * (3 - 2 * t);
    }

    // ---- dáng cả người

    private static Frame right(Frame f, float ax, float ay, float az) {
        return f.put(AXIS_R, ax).put(AXIS_R + 1, ay).put(AXIS_R + 2, az);
    }

    /** Khiên ở tay trái: chỗ tay, hướng lên của khiên, và hướng mặt khiên nhìn. */
    private static Frame shield(Frame f, float x, float y, float z, float ux, float uy, float uz, float fx, float fy, float fz) {
        return f.left(x, y, z, ux, uy, uz).put(AXIS_L, fx).put(AXIS_L + 1, fy).put(AXIS_L + 2, fz);
    }

    private static Frame rested(Frame f, int style) {
        return style == TOWER ? shield(f, -7.5f, 15.5f, -5, 0.05f, 0.98f, -0.1f, -0.6f, 0, -0.8f) : shield(f, -7.5f, 16, -6, 0.1f, 0.96f, -0.15f, -0.5f, 0.05f, -0.86f);
    }

    /** Hai nắm đấm: cẳng tay luôn duỗi từ vai tới nắm, mu bàn tay quay ra ngoài và lên trên. */
    private static Frame fists(Frame f) {
        float yaw = f.v[W_TORSO] > 0 ? f.v[YAW] : 0, c = Mth.cos(yaw), s = Mth.sin(yaw);
        for (int i = 0; i < 2; i++) {
            int side = i == 0 ? 1 : -1, hand = i == 0 ? HAND_R : HAND_L, dir = i == 0 ? DIR_R : DIR_L, axis = i == 0 ? AXIS_R : AXIS_L;
            Vector3f way = new Vector3f(f.v[hand] - 5.5f * side * c, f.v[hand + 1] - 19.5f, f.v[hand + 2] + 5.5f * side * s);
            way.y = Math.max(way.y, -9); // khuỷu hơi gập
            way.normalize();
            Vector3f up = new Vector3f(side * 0.7f, 0.7f, 0.1f);
            up.sub(new Vector3f(way).mul(up.dot(way))).normalize();
            Vector3f turn = new Vector3f(way).cross(up);
            f.v[dir] = way.x;
            f.v[dir + 1] = way.y;
            f.v[dir + 2] = way.z;
            f.v[axis] = turn.x;
            f.v[axis + 1] = turn.y;
            f.v[axis + 2] = turn.z;
        }
        return f;
    }

    /** Thế thủ theo phím đi đang giữ. */
    private static Frame guarding(LivingEntity who, int style, Keeper k, float jolt, float pitch) {
        int lean = k.lean, side = lean == Bulwark.LEFT ? -1 : lean == Bulwark.RIGHT ? 1 : 0;
        boolean ahead = lean == Bulwark.AHEAD, back = lean == Bulwark.BACK;
        float z = (ahead ? -3.5f : back ? 2.5f : 0) + jolt * 3, tip = (ahead ? 0.32f : back ? -0.14f : 0.16f) - jolt * 0.16f, yaw = 0.35f * side;
        Frame f = new Frame().put(AIM, 1).hips(-0.25f + 0.2f * side, 0, (ahead ? -2 : back ? 2 : 0) + jolt * 2).legs(ahead ? -0.55f : -0.36f, 0.16f, ahead ? 0.55f : 0.38f, 0.16f).torso(tip, -0.35f - yaw, 0.05f * side);
        return switch (style) {
            case HAMMER -> shield(right(f.right(9.5f, 21, 3, 0.25f, 0.85f, 0.45f), -1, 0, 0), -2 + side * 3, 18, -12 + z, 0.1f * side, 0.98f, 0.12f, side * 0.55f, 0.05f, -1);
            case TOWER -> {
                if (pitch < -35) { // giơ khiên làm mái che
                    yield shield(right(f.torso(-0.1f, -0.1f, 0).right(8, 16, -6, 0.1f, 0.9f, -0.4f), -1, 0, 0), -2, 33, -6, 0, 0.35f, -0.94f, 0, 0.94f, 0.35f);
                }
                yield shield(right(f.right(7.5f, 24.5f, -3 + jolt * 2, -0.12f, -0.08f, -1), -1, 0, 0), -2 + side * 3, 15.5f, -11.5f + z, 0.05f * side, 1, ahead ? -0.14f : 0.05f, side * 0.5f, 0, -1);
            }
            case FIST -> fists(back ? f.right(3, 21, -7 + jolt * 3, 0, 1, 0).left(-3, 22, -7 + jolt * 3, 0, 1, 0) : f.right(3.5f + 2 * side, ahead ? 20 : 23, -10.5f + z, 0, 1, 0).left(-3 + 2 * side, ahead ? 20.5f : 24, -11.5f + z, 0, 1, 0));
            case FLAIL -> shield(right(f.right(7.5f, 22 + side * 2, -10 + z, 1, 0.25f + side * 0.3f, 0), 0, 1, 0), -7.5f, 21 - side * 2, -10 + z, 0, 1, 0, 0, 0, -1);
            default -> right(f.right(7, 18 + side * 2, -9 + z, -0.85f, 0.5f - side * 0.4f, -0.05f), -0.2f, 0, -1).left(-5, 22 - side * 2, -9 + z, 0, 0, -1);
        };
    }

    private static Cut cut(int style, int value) {
        return switch (style) {
            case TOWER -> Cut.THRUST;
            case FLAIL -> value % 2 == 0 ? Cut.RIGHT : Cut.LEFT;
            case AXE -> value % 3 == 1 ? Cut.LEFT : value % 3 == 2 ? Cut.RIGHT : Cut.DOWN;
            default -> value % 3 == 1 ? Cut.LEFT : value % 3 == 2 ? Cut.RIGHT : Cut.DOWN;
        };
    }

    /** Nhát đánh: {@code t} tính bằng tick, chạm ở tick thứ ba hay thứ tư. */
    private static Frame swing(int style, Cut cut, float t, float hit, float[] rate) {
        float s = Mth.clamp((t - hit * 0.45f) / (hit * 0.75f), 0, 1);
        rate[0] = t < hit * 0.45f ? 34 : 50;
        Frame f = Motion.sweep(cut, 1 - (1 - s) * (1 - s), style == AXE ? Swings.DAI : Swings.TRUONG);
        if (style == HAMMER || style == TOWER) {
            f.put(GRIP, 0);
            rested(f, style);
            f.add(YAW, 0);
        } else if (style == FLAIL) {
            f.left(-9, 17, 2, 0, 0.5f, 0.8f);
        }
        return f;
    }

    /** Cú đấm: thẳng trái, thẳng phải, móc, rồi thúc lên. */
    private static Frame punch(int place, float t, float[] rate) {
        boolean left = place % 2 == 1;
        float s = Mth.clamp((t - 0.4f) / 1.2f, 0, 1), back = ease((t - 3.5f) / 3);
        rate[0] = 52;
        Frame f = new Frame().put(AIM, 1).hips(0.5f, 0, -1.5f * s).legs(0.42f, 0.1f, -0.42f, 0.1f);
        if (place % 4 == 0) { // thúc lên
            f.torso(0.3f - 0.5f * s, 0.2f + 0.5f * s, 0).right(3.5f, Mth.lerp(s, 12, 29), Mth.lerp(s, -5, -11), 0, 1, 0).left(-5, 20, -7, 0, 1, 0);
        } else if (place % 4 == 3) { // móc ngang
            f.torso(0.16f, 0.95f * s - 0.3f, 0).right(Mth.lerp(s, 13, -2), 21, Mth.lerp(s, -3, -12), 0, 1, 0).left(-5, 21, -6, 0, 1, 0);
        } else {
            f.torso(0.18f, 0.75f * s, 0).right(Mth.lerp(s, 6, 1), 21.5f, Mth.lerp(s, -3, -15), 0, 0, -1).left(-5, 21, -5, 0, 1, 0);
        }
        f.toward(f.copy().right(5, 20, -8, 0, 1, 0), back);
        return fists(left ? f.mirror() : f);
    }

    static Frame frame(LivingEntity who, int style, float partial, boolean sprint, float[] rate) {
        Keeper k = of(who);
        float now = now(partial), t = now - k.at, jolt = now - k.joltAt < 6 ? 1 - (now - k.joltAt) / 6 : 0;
        boolean fight = now - k.lastAt < 80 || who.hurtTime > 0;
        if (now - k.brokenAt < 40) { // thế thủ vỡ: loạng choạng
            float w = Mth.sin((now - k.brokenAt) * 0.35f) * (1 - (now - k.brokenAt) / 40);
            rate[0] = 20;
            Frame f = new Frame().put(AIM, 1).hips(0.1f, w, 3).legs(0.3f, 0.2f, -0.2f, 0.22f).torso(-0.3f, 0.15f * w, 0.16f * w).put(NOD, 0.35f);
            f.right(11, 13, 2, 0.5f, -0.6f, -0.5f).left(-11, 13, 1, -0.3f, 0.6f, -0.6f);
            right(f, -1, 0, 0);
            return style == FIST ? fists(f) : f.put(AXIS_L, -0.9f).put(AXIS_L + 1, 0.3f).put(AXIS_L + 2, -0.4f);
        }
        if (k.grab) { // giữ con quái trước ngực
            rate[0] = 24;
            return fists(new Frame().put(AIM, 1).hips(0, 0, 1).legs(0.3f, 0.2f, -0.3f, 0.2f).torso(0.08f, 0, 0).right(5, 21.5f, -12, 0, 0, -1).left(-5, 21.5f, -12, 0, 0, -1));
        }
        if (k.spinAt >= 0) {
            rate[0] = 20;
            float w = (now - k.spinAt) * 0.9f * k.turn;
            return right(new Frame().put(AIM, 1).hips(-0.15f, 0, 0).legs(-0.28f, 0.16f, 0.32f, 0.16f).torso(0.04f, -0.2f + 0.14f * Mth.sin(w), 0.06f * Mth.cos(w)).right(7 + Mth.cos(w), 32, -3 + Mth.sin(w), 0.2f * Mth.cos(w), 1, 0.2f * Mth.sin(w)), -1, 0, 0).left(-8, 18, -7, 0, 0.5f, -0.8f);
        }
        switch (k.what) {
            case SWING -> {
                if (t < 9) {
                    return style == FIST ? punch(k.value, t, rate) : swing(style, cut(style, k.value), t, 3, rate);
                }
            }
            case HEAVY -> {
                if (t < 14) {
                    if (style == FIST) {
                        return punch(3, t * 0.7f, rate);
                    }
                    return swing(style, style == TOWER ? Cut.THRUST : style == FLAIL ? Cut.LEFT : Cut.DOWN, t, 4, rate);
                }
            }
            case SWEEP -> {
                if (t < 12) {
                    Frame f = style == FIST ? swing(FLAIL, Cut.LEFT, t, 3, rate) : swing(style, Cut.LEFT, t, 3, rate);
                    if (style == TOWER) { // cán giáo quét thấp
                        f.add(HAND_R + 1, -6).add(PITCH, 0.3f);
                    }
                    return style == FIST ? fists(f.left(-10, 19, 3, 0, 1, 0)) : f;
                }
            }
            case BASH -> {
                float long_ = k.value == 1 ? 10 : k.value == 2 ? 8 : 7;
                if (t < long_) {
                    rate[0] = 46;
                    float s = ease(t / 2.2f);
                    Frame f = new Frame().put(AIM, 1).hips(0.35f, 0, -3 * s).legs(0.6f, 0.1f, -0.55f, 0.1f).torso(0.3f * s + 0.08f, 0.65f * s, 0);
                    if (style == FIST) {
                        return fists(f.right(1, 19, -14, 0, 0, -1).left(-5, 19, -12, 0, 0, -1));
                    }
                    if (style == TOWER && k.value == 0) {
                        return swing(TOWER, Cut.THRUST, t, 2.4f, rate);
                    }
                    return shield(right(f.right(10, 16, 4, 0.3f, 0.5f, 0.8f), -1, 0, 0), 0, 18.5f, -11 - 5 * s, 0, 1, -0.05f, 0.12f, 0.05f, -1);
                }
            }
            case SLAM -> {
                if (t < 12) {
                    if (k.value == 0) { // còn đang rơi thì giữ vũ khí trên đầu
                        t = who.onGround() ? Math.max(t, 4) : Math.min(t, 1.4f);
                    }
                    if (style == FIST) {
                        float s = Mth.clamp((t - 1) / 2.4f, 0, 1);
                        rate[0] = 46;
                        return fists(new Frame().put(AIM, 1).hips(0, 0, -2 * s).legs(0.5f * s, 0.18f, -0.4f * s, 0.18f).torso(-0.25f + 0.9f * s, 0, 0).right(3, Mth.lerp(s, 33, 8), Mth.lerp(s, 0, -11), 0, 0, -1).left(-3, Mth.lerp(s, 33, 8), Mth.lerp(s, 0, -11), 0, 0, -1));
                    }
                    if (style == TOWER) { // dộng chân khiên xuống đất
                        float s = ease((t - 1.5f) / 2);
                        rate[0] = 40;
                        return shield(right(new Frame().put(AIM, 1).hips(0, 0, -1).legs(-0.4f, 0.14f, 0.4f, 0.14f).torso(0.3f * s, 0, 0).right(8, 20, -3, 0.1f, 0.95f, -0.2f), -1, 0, 0), -1, Mth.lerp(s, 27, 13), -12, 0, 1, 0, 0, 0, -1);
                    }
                    return swing(style, Cut.DOWN, t, 4, rate);
                }
            }
            case TOSS -> {
                if (t < 9) {
                    float s = ease(t / 3);
                    rate[0] = 44;
                    return fists(new Frame().put(AIM, 1).hips(0.2f, 0, -3 * s).legs(0.6f * s, 0.1f, -0.5f * s, 0.1f).torso(0.45f * s - 0.1f, 0, 0).right(4, Mth.lerp(s, 27, 20), Mth.lerp(s, -5, -16), 0, 0, -1).left(-4, Mth.lerp(s, 27, 20), Mth.lerp(s, -5, -16), 0, 0, -1));
                }
            }
            case THROW -> {
                if (t < 9) {
                    rate[0] = 46;
                    Frame f = new Frame().put(AIM, 1).hips(0.45f, 0, -3).legs(0.62f, 0.08f, -0.55f, 0.08f).torso(0.4f, 0.7f, 0).right(0, 19, -14, 0, 0.1f, -1);
                    return style == TOWER ? shield(right(f, -1, 0, 0), -9, 16, 0, 0, 1, 0, -0.9f, 0, -0.4f) : right(f.left(-10, 17, 5, 0, 0, -1), -1, 0, 0);
                }
            }
            case CATCH -> {
                if (k.gone || t < 10) { // giơ tay đón
                    rate[0] = 26;
                    Frame f = right(new Frame().put(AIM, 1).hips(-0.1f, 0, 0).legs(-0.2f, 0.14f, 0.3f, 0.14f).torso(0.04f, 0.2f, 0).right(5, 24, -12, 0.1f, 1, 0), -1, 0, 0);
                    return style == TOWER ? rested(f, TOWER) : f.left(-8, 16, -4, 0, 0, -1);
                }
            }
            case ROAR -> {
                if (t < 16) {
                    rate[0] = 22;
                    if (style == HAMMER || style == TOWER) { // gõ vũ khí vào khiên
                        float w = Mth.abs(Mth.sin(t * 0.75f));
                        return shield(right(new Frame().put(AIM, 1).hips(0, 0, 0).legs(-0.2f, 0.2f, 0.2f, 0.2f).torso(-0.14f, 0, 0).put(NOD, -0.25f).right(6 - 2 * w, 20, -11, -0.7f, 0.7f, -0.2f), 0, 0, -1), -5, 18, -10, 0, 1, 0, 0.2f, 0, -1);
                    }
                    Frame f = new Frame().put(AIM, 1).hips(0, 0, 0).legs(-0.24f, 0.24f, 0.24f, 0.24f).torso(-0.26f, 0, 0).put(NOD, -0.45f).right(12.5f, 15, -2, 0.5f, 0.6f, -0.4f).left(-12.5f, 15, -2, -0.5f, 0.6f, -0.4f);
                    return style == FIST ? fists(f) : right(f, -1, 0, 0);
                }
            }
            default -> { }
        }
        if (k.guard) {
            rate[0] = jolt > 0 ? 44 : 26;
            return guarding(who, style, k, jolt, who.getViewXRot(partial));
        }
        float held = k.chargeAt < 0 ? 0 : now - k.chargeAt;
        if (held > 6 && (style == HAMMER || style == TOWER || style == AXE)) { // gồng
            float s = ease((held - 6) / 8), shake = held > 14 ? 0.2f : 0;
            rate[0] = 18;
            Frame f = new Frame().put(AIM, 1).hips(-0.5f, 0, 1.5f).legs(-0.5f, 0.16f, 0.46f, 0.12f).torso(-0.14f * s, -0.7f, 0.1f);
            float x = Mth.sin(held * 2.7f) * shake;
            return switch (style) {
                case TOWER -> rested(right(f.right(9, 26, 5, -0.06f, 0.02f, -1), -1, 0, 0), TOWER);
                case HAMMER -> rested(right(f.right(8 + x, 28, 3, 0.2f, 0.8f, 0.55f), -1, 0, 0), HAMMER);
                default -> right(f.right(6 + x, 30, 2, 0.15f, 0.55f, 0.82f).both(), -1, 0, 0);
            };
        }
        return idle(style, fight && !sprint, sprint);
    }

    private static Frame idle(int style, boolean fight, boolean sprint) {
        Frame f = new Frame();
        if (fight) {
            f.put(AIM, 1).hips(-0.3f, 0, 0).legs(-0.3f, 0.15f, 0.34f, 0.14f).torso(0.13f, -0.3f, 0);
            return switch (style) {
                case HAMMER -> rested(right(f.right(8, 16.5f, -6, 0.1f, 0.85f, -0.5f), -1, 0, 0), HAMMER);
                case TOWER -> rested(right(f.right(8, 17, -4, -0.05f, 0.25f, -0.96f), -1, 0, 0), TOWER);
                case FIST -> fists(f.right(5.5f, 18, -8.5f, 0, 1, 0).left(-4.5f, 19.5f, -9.5f, 0, 1, 0));
                case FLAIL -> right(f.right(8, 18, -7, 0.1f, 0.9f, -0.4f), -1, 0, 0).left(-7.5f, 16, -6, 0, 0.5f, -0.8f);
                default -> right(f.right(7, 13.5f, -6.5f, -0.35f, 0.9f, -0.25f).both(), -1, 0, 0);
            };
        }
        f.torso(sprint ? 0.28f : 0.03f, -0.04f, 0);
        return switch (style) {
            case HAMMER -> shield(right(f.right(8, 12, sprint ? 3 : -1.5f, 0.05f, sprint ? -0.1f : -0.3f, sprint ? 1 : -0.95f), -1, 0, 0), -8.3f, 14.5f, sprint ? -3 : -1, 0, 0.98f, -0.1f, -1, 0.05f, sprint ? -0.4f : -0.15f);
            case TOWER -> shield(right(f.right(8.2f, 14, -4, 0.03f, sprint ? 0.55f : 1, sprint ? -0.8f : -0.06f), -1, 0, 0), -8.3f, 15, sprint ? -3 : -1, 0, 1, -0.08f, -1, 0.02f, sprint ? -0.4f : -0.15f);
            case FIST -> fists(f.right(7.2f, 12, sprint ? -3 : -1.2f, 0, -1, 0).left(-7.2f, 12, sprint ? -3 : -1.2f, 0, -1, 0));
            case FLAIL -> right(f.right(7.5f, 15, -4.5f, 0.15f, 0.8f, -0.5f), -1, 0, 0);
            default -> right(f.right(6.5f, 16.5f, -6.5f, 0.2f, 0.66f, 0.72f), -1, 0, 0);
        };
    }

    // ---- chùy trên dây xích

    /**
     * Hướng dây xích lúc này.
     *
     * @param handle hướng của cán, {@code up} hướng lên trời, cùng một hệ
     */
    private static Vector3f chain(Keeper k, Vector3f handle, Vector3f up, float partial) {
        float now = now(partial), t = now - k.at, want = 0.42f;
        Vector3f way = new Vector3f(up).mul(-1);
        if (k.spinAt >= 0) {
            float age = now - k.spinAt, w = age * (0.55f + 0.3f * Math.min(1, age / 20)) * k.turn;
            Vector3f a = Math.abs(up.x) > 0.9f ? new Vector3f(0, 0, 1) : new Vector3f(1, 0, 0), b = new Vector3f(a).cross(up);
            way = a.mul(Mth.cos(w)).add(b.mul(Mth.sin(w))).add(new Vector3f(up).mul(-0.12f));
            k.way.set(way).normalize();
            k.far = 0.5f + 0.9f * Math.min(1, age / 46);
            k.wayAt = System.nanoTime();
            return k.way;
        }
        boolean blow = (k.what == Show.SWING || k.what == Show.HEAVY || k.what == Show.SLAM || k.what == Show.SWEEP) && t < 10;
        if (blow) {
            way.lerp(new Vector3f(handle).add(new Vector3f(up).mul(t > 4 ? -0.5f : 0.1f)), Mth.clamp(1.3f - Math.abs(t - 3.5f) * 0.18f, 0, 1));
            want = 0.5f + (k.what == Show.HEAVY ? 0.5f * Math.max(0, 1 - Math.abs(t - 4) / 4) : 0);
        } else if (k.guard) { // xích căng ngang giữa hai tay
            way.set(handle).mul(-1).add(new Vector3f(up).mul(-0.25f));
            want = 0.66f;
        } else {
            way.add(Mth.sin(now * 0.11f) * 0.08f, 0, Mth.cos(now * 0.09f) * 0.08f);
        }
        long nano = System.nanoTime();
        float passed = Mth.clamp((nano - k.wayAt) / 1e9f, 0, 0.1f), go = 1 - (float) Math.exp(-passed * (blow ? 26 : 9));
        k.wayAt = nano;
        k.way.lerp(way.normalize(), go);
        if (k.way.lengthSquared() < 1e-3f) {
            k.way.set(way);
        }
        k.way.normalize();
        k.far += (want - k.far) * go;
        return k.way;
    }

    /** Đổi một hướng sang hệ của món đồ có trục y là {@code dir}, trục x là {@code edge}. */
    private static Vector3f local(Vector3f way, Vector3f dir, Vector3f edge) {
        Vector3f y = new Vector3f(dir).normalize(), x = new Vector3f(edge);
        x.sub(new Vector3f(y).mul(x.dot(y)));
        if (x.lengthSquared() < 1e-5f) {
            x.set(1, 0, 0).sub(new Vector3f(y).mul(y.x));
        }
        x.normalize();
        return new Vector3f(way.dot(x), way.dot(y), way.dot(new Vector3f(x).cross(y)));
    }

    // ---- đồ trên tay khi nhìn từ ngoài

    static void carried(LivingEntity who, Motion.Actor a, PoseStack pose, MultiBufferSource buffers, int light, float partial) {
        Keeper k = of(who);
        ItemStack stack = a.held;
        int style = a.hold, load = load(who, style);
        pose.pushPose();
        Arms.place(pose, a.hand[0], a.dir[0], a.edge[0], style == TOWER ? 0.95f : style == FIST ? 0.92f : 0.9f);
        switch (style) {
            case HAMMER -> Bulks.hammer(stack, load, pose, buffers, light);
            case TOWER -> {
                if (!k.gone) {
                    Bulks.spear(stack, load, pose, buffers, light);
                }
            }
            case FIST -> Bulks.fist(stack, load, false, pose, buffers, light);
            case FLAIL -> {
                Vector3f way = chain(k, a.dir[0], new Vector3f(0, -1, 0), partial);
                Bulks.flail(stack, load, local(way, a.dir[0], a.edge[0]), k.far * (k.spinAt >= 0 ? 1.7f : 1), k.gone, pose, buffers, light);
            }
            default -> {
                if (!k.gone) {
                    Bulks.axe(stack, load, pose, buffers, light);
                }
            }
        }
        pose.popPose();
        if (style == HAMMER || style == TOWER || style == FIST) {
            pose.pushPose();
            Arms.place(pose, a.hand[1], a.dir[1], a.edge[1], style == FIST ? 0.92f : style == TOWER ? 0.98f : 0.95f);
            if (style == FIST) {
                Bulks.fist(stack, load, true, pose, buffers, light);
            } else {
                Bulks.shield(stack, k.guard ? load : Math.min(load, 2), pose, buffers, light);
            }
            pose.popPose();
        }
    }

    // ---- góc nhìn thứ nhất

    private static Swings.Pose at(float hx, float hy, float hz, float dx, float dy, float dz, float ex, float ey, float ez) {
        Swings.Pose p = new Swings.Pose();
        p.hand.set(hx, hy, hz);
        p.dir.set(dx, dy, dz).normalize();
        p.edge.set(ex, ey, ez).normalize();
        return p;
    }

    private static Swings.Pose heldRight;
    private static Swings.Pose heldLeft;
    private static long heldAt;
    private static int heldStyle = -1;

    /** Vung từ chỗ này qua chỗ kia rồi về; {@code hit} là tick chạm. */
    private static Swings.Pose through(Swings.Pose a, Swings.Pose b, Swings.Pose c, float t, float hit) {
        float s = Mth.clamp(t / hit, 0, 1);
        return t < hit ? a.toward(b, s * s) : b.toward(c, ease((t - hit) / 2.5f));
    }

    private static Swings.Pose strikeRight(Cut cut, float t, float hit, boolean big) {
        return switch (cut) {
            case LEFT -> through(at(0.85f, 0.05f, -0.6f, 0.6f, 0.8f, 0.1f, -0.8f, 0.2f, -0.5f), at(0.2f, -0.12f, -1.0f, 0.05f, 0.45f, -0.9f, -1, 0, 0), at(-0.5f, -0.35f, -0.8f, -0.9f, 0.1f, -0.4f, -0.5f, -0.3f, 0.8f), t, hit);
            case RIGHT -> through(at(-0.35f, 0.02f, -0.7f, -0.75f, 0.65f, 0.1f, 0.8f, 0.2f, -0.5f), at(0.22f, -0.15f, -1.0f, 0, 0.45f, -0.9f, 1, 0, 0), at(0.85f, -0.35f, -0.7f, 0.85f, 0.2f, -0.3f, 0.5f, -0.3f, 0.8f), t, hit);
            case THRUST -> through(at(0.5f, -0.3f, -0.42f, -0.08f, 0.05f, -1, 1, 0, 0), at(0.24f, -0.2f, -1.15f, -0.05f, 0.05f, -1, 1, 0, 0), at(0.36f, -0.26f, -0.8f, -0.06f, 0.05f, -1, 1, 0, 0), t, hit);
            default -> through(at(0.34f, 0.3f, -0.55f, 0.1f, 0.75f, 0.65f, 0, 0.6f, -0.75f), at(0.2f, -0.14f, -0.95f, -0.04f, 0.3f, -0.95f, 0, -0.95f, -0.3f), at(0.14f, big ? -0.62f : -0.5f, -0.85f, -0.06f, -0.3f, -0.95f, 0, -0.95f, 0.3f), t, hit);
        };
    }

    private static Swings.Pose restRight(int style, boolean guard, int lean, float held) {
        int side = lean == Bulwark.LEFT ? -1 : lean == Bulwark.RIGHT ? 1 : 0;
        boolean wind = held > 6;
        return switch (style) {
            case HAMMER -> wind ? at(0.42f, 0.12f, -0.62f, 0.15f, 0.85f, 0.5f, 0, 0.5f, -0.85f) : guard ? at(0.58f, -0.3f, -0.72f, 0.2f, 0.95f, 0.15f, 0, 0.1f, -1) : at(0.5f, -0.46f, -0.82f, -0.08f, 0.88f, -0.45f, -0.1f, -0.45f, -0.88f);
            case TOWER -> wind ? at(0.46f, -0.02f, -0.3f, -0.07f, 0.02f, -1, 1, 0, 0) : guard ? at(0.42f, -0.14f, -0.5f, -0.09f, 0, -1, 1, 0, 0) : at(0.46f, -0.34f, -0.62f, -0.16f, 0.3f, -0.94f, 1, 0, 0);
            case FIST -> guard ? at(0.2f + 0.1f * side, -0.22f, -0.66f, -0.3f, 0.93f, -0.2f, 0.3f, 0.2f, 0.9f) : at(0.44f, -0.4f, -0.78f, -0.25f, 0.45f, -0.85f, 0.5f, 0.85f, 0.3f);
            case FLAIL -> guard ? at(0.4f, -0.3f + 0.08f * side, -0.82f, 0.94f, 0.3f, -0.1f, 0, 0, -1) : at(0.5f, -0.4f, -0.84f, 0, 0.93f, -0.35f, 0, -0.35f, -0.93f);
            default -> wind ? at(0.36f, 0.16f, -0.6f, 0.1f, 0.7f, 0.7f, 0, 0.7f, -0.7f) : guard ? at(0.3f, -0.34f, -0.72f, -0.72f, 0.68f - 0.3f * side, -0.1f, -0.6f, -0.6f, -0.5f) : at(0.48f, -0.52f, -0.84f, -0.32f, 0.9f, -0.3f, -0.3f, -0.35f, -0.9f);
        };
    }

    /** Khiên phía trái: trục y là hướng lên của khiên, trục x là mép phải. */
    private static Swings.Pose restLeft(int style, boolean guard, int lean, float pitch) {
        int side = lean == Bulwark.LEFT ? -1 : lean == Bulwark.RIGHT ? 1 : 0;
        float push = lean == Bulwark.AHEAD ? -0.16f : lean == Bulwark.BACK ? 0.14f : 0;
        return switch (style) {
            case HAMMER -> guard ? at(-0.2f + 0.16f * side, -0.44f, -0.88f + push, 0.06f * side, 1, 0.1f, 1, 0, 0.3f * side) : at(-0.56f, -0.55f, -0.92f, 0.1f, 0.95f, -0.15f, 0.85f, 0, -0.5f);
            case TOWER -> guard ? pitch < -35 ? at(-0.1f, 0.24f, -0.8f, 0, 0.5f, 0.85f, 1, 0, 0) : at(-0.22f + 0.16f * side, -0.6f, -0.94f + push, 0.05f * side, 1, 0.05f, 1, 0, 0.3f * side) : at(-0.66f, -0.66f, -1.0f, 0.08f, 1, -0.1f, 0.8f, 0, -0.6f);
            case FIST -> guard ? at(-0.2f + 0.1f * side, -0.18f, -0.72f, 0.3f, 0.93f, -0.2f, -0.3f, 0.2f, 0.9f) : at(-0.42f, -0.36f, -0.84f, 0.25f, 0.45f, -0.85f, -0.5f, 0.85f, 0.3f);
            default -> at(-0.36f, -0.38f, -0.8f, 0, 1, 0, 1, 0, 0);
        };
    }

    @SubscribeEvent
    public static void onHand(RenderHandEvent event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !Bulks.is(player.getMainHandItem())) {
            heldStyle = -1;
            return;
        }
        event.setCanceled(true);
        if (event.getHand() == InteractionHand.OFF_HAND || Minecraft.getInstance().getCameraEntity() != player) {
            return;
        }
        ItemStack stack = player.getMainHandItem();
        int style = Bulks.style(stack), light = event.getPackedLight(), load = load(player, style);
        Keeper k = of(player);
        float partial = event.getPartialTick(), now = now(partial), t = now - k.at, held = k.chargeAt < 0 ? 0 : now - k.chargeAt, jolt = now - k.joltAt < 7 ? 1 - (now - k.joltAt) / 7 : 0;
        Swings.Pose r = restRight(style, k.guard, k.lean, held), l = restLeft(style, k.guard, k.lean, player.getViewXRot(partial));
        float rate = k.guard ? 26 : 14;
        boolean snap = false;
        if (now - k.brokenAt < 40) {
            r.hand.add(0.16f, -0.24f, 0.1f);
            l.hand.add(-0.2f, -0.28f, 0.1f);
        } else if (k.grab) {
            r = at(0.28f, -0.26f, -0.95f, -0.1f, 0.15f, -1, 0.7f, 0.7f, 0);
            l = at(-0.28f, -0.26f, -0.95f, 0.1f, 0.15f, -1, -0.7f, 0.7f, 0);
        } else if (k.spinAt >= 0) {
            float w = (now - k.spinAt) * 0.8f * k.turn;
            r = at(0.44f + 0.03f * Mth.cos(w), -0.12f, -0.84f + 0.03f * Mth.sin(w), 0.15f * Mth.cos(w), 1, 0.15f * Mth.sin(w) - 0.1f, 1, 0, 0);
        } else {
            switch (k.what) {
                case SWING, HEAVY, SWEEP -> {
                    float hit = k.what == Show.HEAVY ? 4 : 3, end = k.what == Show.HEAVY ? 12 : 8;
                    if (t < end) {
                        snap = true;
                        if (style == FIST) {
                            int place = k.what == Show.SWING ? k.value % 4 : 3;
                            float s = Mth.clamp(t / 1.6f, 0, 1), back = ease((t - 2.5f) / 4);
                            boolean left = place == 1;
                            Swings.Pose out = place == 0 ? at(0.12f, 0.06f, -0.95f, -0.05f, 0.75f, -0.6f, 0, 0.6f, 0.75f) : place == 3 ? at(-0.02f, -0.1f, -1.02f, -0.75f, 0.1f, -0.65f, 0.2f, 0.9f, 0.1f) : at(0.08f, -0.1f, -1.25f, -0.06f, 0.05f, -1, 0.6f, 0.8f, 0);
                            if (left) {
                                out.hand.x = -out.hand.x;
                                out.dir.x = -out.dir.x;
                                out.edge.x = -out.edge.x;
                                l = restLeft(FIST, false, 0, 0).toward(out, s * (1 - back));
                            } else {
                                r = restRight(FIST, false, 0, 0).toward(out, s * (1 - back));
                            }
                        } else {
                            r = strikeRight(k.what == Show.SWEEP ? Cut.LEFT : k.what == Show.HEAVY && style != TOWER && style != FLAIL ? Cut.DOWN : cut(style, k.value), t, hit, k.what == Show.HEAVY);
                            r.toward(restRight(style, k.guard, k.lean, 0), ease((t - hit - 2.5f) / (end - hit - 2.5f)));
                        }
                    }
                }
                case BASH -> {
                    if (t < 8) {
                        float s = Mth.sin(Mth.clamp(t / 8, 0, 1) * Mth.PI);
                        snap = true;
                        if (style == TOWER && k.value == 0) {
                            r = strikeRight(Cut.THRUST, t, 2.2f, false);
                        } else if (style == FIST) {
                            r.toward(at(0.16f, -0.16f, -1.1f, 0, 0.1f, -1, 0.7f, 0.7f, 0), s);
                            l.toward(at(-0.16f, -0.16f, -1.1f, 0, 0.1f, -1, -0.7f, 0.7f, 0), s);
                        } else {
                            l = restLeft(style, true, 0, 0);
                            l.hand.add(0.08f * s, 0.06f * s, -0.36f * s);
                        }
                    }
                }
                case SLAM -> {
                    if (t < 12) {
                        float s = k.value == 0 ? player.onGround() ? Math.max(t, 4) : Math.min(t, 1) : t;
                        snap = true;
                        if (style == FIST) {
                            float q = ease((s - 1) / 2.5f);
                            r = at(0.16f, Mth.lerp(q, 0.25f, -0.5f), -0.8f, -0.1f, Mth.lerp(q, 0.8f, -0.5f), -0.8f, 0.6f, 0.8f, 0);
                            l = at(-0.16f, Mth.lerp(q, 0.25f, -0.5f), -0.8f, 0.1f, Mth.lerp(q, 0.8f, -0.5f), -0.8f, -0.6f, 0.8f, 0);
                        } else if (style == TOWER) {
                            l = restLeft(TOWER, true, 0, 0);
                            l.hand.y += 0.4f * (1 - ease((s - 1) / 2.5f));
                        } else {
                            r = strikeRight(Cut.DOWN, s, 4, true);
                        }
                    }
                }
                case TOSS -> {
                    if (t < 8) {
                        float s = Mth.sin(Mth.clamp(t / 8, 0, 1) * Mth.PI);
                        r.toward(at(0.2f, -0.08f, -1.2f, 0, 0.2f, -1, 0.7f, 0.7f, 0), s);
                        l.toward(at(-0.2f, -0.08f, -1.2f, 0, 0.2f, -1, -0.7f, 0.7f, 0), s);
                        snap = true;
                    }
                }
                case THROW -> {
                    if (t < 8) {
                        r = at(0.16f, -0.16f, -1.05f, -0.05f, 0, -1, 1, 0, 0).toward(r, ease(t / 8));
                        snap = true;
                    }
                }
                case CATCH -> {
                    if (k.gone) {
                        r = at(0.3f, -0.1f, -0.85f, 0, 1, -0.2f, 1, 0, 0);
                    }
                }
                case ROAR -> {
                    if (t < 14) {
                        float s = Mth.sin(t / 14 * Mth.PI);
                        r.hand.add(0.14f * s, 0.2f * s, 0);
                        l.hand.add(-0.14f * s, 0.2f * s, 0);
                    }
                }
                default -> { }
            }
        }
        long nano = System.nanoTime();
        float passed = Mth.clamp((nano - heldAt) / 1e9f, 0, 0.1f), go = heldStyle != style || snap ? 1 : 1 - (float) Math.exp(-passed * rate);
        heldAt = nano;
        if (heldStyle != style || heldRight == null) {
            heldRight = r;
            heldLeft = l;
            heldStyle = style;
        } else {
            heldRight.toward(r, snap ? 1 - (float) Math.exp(-passed * 60) : go);
            heldLeft.toward(l, snap ? 1 - (float) Math.exp(-passed * 60) : go);
        }
        PoseStack pose = event.getPoseStack();
        MultiBufferSource buffers = event.getMultiBufferSource();
        float sink = -0.6f * event.getEquipProgress(), breath = Mth.sin(now * 0.07f) * 0.006f;
        pose.pushPose();
        pose.translate(0, sink + breath - jolt * 0.03f, jolt * 0.14f);
        draw(player, k, stack, style, load, pose, buffers, light, partial);
        pose.popPose();
    }

    private static void draw(LocalPlayer player, Keeper k, ItemStack stack, int style, int load, PoseStack pose, MultiBufferSource buffers, int light, float partial) {
        Swings.Pose r = heldRight, l = heldLeft;
        float size = switch (style) {
            case HAMMER -> 0.72f;
            case TOWER -> 0.78f;
            case FIST -> 0.72f;
            case FLAIL -> 0.72f;
            default -> 0.74f;
        };
        Swings.arm(player, pose, buffers, light, style == FIST ? new Vector3f(r.dir).normalize().mul(-0.22f).add(r.hand) : r.hand, 0, false);
        pose.pushPose();
        Swings.apply(pose, r);
        pose.scale(size, size, size);
        switch (style) {
            case HAMMER -> Bulks.hammer(stack, load, pose, buffers, light);
            case TOWER -> {
                if (!k.gone) {
                    Bulks.spear(stack, load, pose, buffers, light);
                }
            }
            case FIST -> Bulks.fist(stack, load, false, pose, buffers, light);
            case FLAIL -> Bulks.flail(stack, load, local(chain(k, r.dir, new Vector3f(0, 1, 0), partial), r.dir, r.edge), k.far * (k.spinAt >= 0 ? 1.25f : 1), k.gone, pose, buffers, light);
            default -> {
                if (!k.gone) {
                    Bulks.axe(stack, load, pose, buffers, light);
                }
            }
        }
        pose.popPose();
        switch (style) {
            case HAMMER, TOWER -> {
                Swings.arm(player, pose, buffers, light, new Vector3f(l.hand).add(0, 0, 0.1f), 0, true);
                pose.pushPose();
                Swings.apply(pose, l);
                float wide = style == TOWER ? 0.72f : 0.74f;
                pose.scale(wide, wide, wide);
                Bulks.shield(stack, load, pose, buffers, light);
                pose.popPose();
            }
            case FIST -> {
                Swings.arm(player, pose, buffers, light, new Vector3f(l.dir).normalize().mul(-0.22f).add(l.hand), 0, true);
                pose.pushPose();
                Swings.apply(pose, l);
                pose.scale(size, size, size);
                Bulks.fist(stack, load, true, pose, buffers, light);
                pose.popPose();
            }
            case FLAIL -> {
                if (k.guard) {
                    Swings.arm(player, pose, buffers, light, l.hand, 0, true);
                }
            }
            default -> Swings.arm(player, pose, buffers, light, new Vector3f(r.dir).normalize().mul(-0.3f).add(r.hand), 0, true);
        }
    }
}
