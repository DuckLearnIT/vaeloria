package io.github.ducklearnit.vaeloria.client.fx;

import static io.github.ducklearnit.vaeloria.client.fx.Frame.*;

import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.combat.Blade;
import io.github.ducklearnit.vaeloria.core.Cut;
import io.github.ducklearnit.vaeloria.item.RpgWeaponBase;
import io.github.ducklearnit.vaeloria.item.StaffItem;
import io.github.ducklearnit.vaeloria.mob.MobKind;
import io.github.ducklearnit.vaeloria.mob.RpgMob;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Động tác cả người của các nghề, nhìn từ ngoài: thế đứng, lấy đà, xoay hông và vai, ra đòn, theo đà, về thế.
 *
 * <p>Chạy sau cùng, khi game đã tạo dáng đi đứng xong, rồi trộn đè lên. Mỗi người có một dáng đang giữ, luôn trượt dần tới dáng muốn có nên không bao giờ giật.
 * Lưỡi kiếm không đi theo cổ tay cứng của game: {@link Arms} vẽ nó đúng hướng mà dáng này yêu cầu.
 */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID, value = Dist.CLIENT)
public final class Motion {
    /** Một người đang diễn. */
    static final class Actor {
        final Frame now = new Frame();
        long at;
        int seen;
        float fight;
        // chỗ bàn tay và hướng lưỡi, trong hệ của model (y xuống dưới, đơn vị điểm ảnh)
        final Vector3f[] hand = {new Vector3f(), new Vector3f()};
        final Vector3f[] dir = {new Vector3f(), new Vector3f()};
        final Vector3f[] edge = {new Vector3f(), new Vector3f()};
        final Vector3f hip = new Vector3f();
        final Quaternionf hipTurn = new Quaternionf();
        ItemStack held = ItemStack.EMPTY;
        int style = -1;
        boolean staff;
        /** Loại vũ khí Cung Thủ, -1 là không cầm. */
        int hunt = -1;
        /** Loại vũ khí Tiên Phong, -1 là không cầm. */
        int hold = -1;
    }

    private static final Map<Integer, Actor> ACTORS = new HashMap<>();
    /** Người đang được vẽ với động tác của mod, null nếu không phải. */
    static Actor live;

    private Motion() {}

    @SubscribeEvent
    public static void onDrawn(RenderLivingEvent.Post<?, ?> event) {
        live = null;
    }

    /** Dáng của mod đang giữ phần nào của người này không. */
    static boolean busy(LivingEntity who) {
        Actor a = ACTORS.get(who.getId());
        if (a == null || Swings.ticks - a.seen > 2) {
            return false;
        }
        float[] v = a.now.v;
        return Math.max(Math.max(v[W_TORSO], v[W_LEGS]), Math.max(v[W_R], v[W_L])) > 0.01f;
    }

    static void tick() {
        if (Swings.ticks % 200 == 0) {
            ACTORS.values().removeIf(a -> Swings.ticks - a.seen > 200);
        }
    }

    private static float ease(float t) {
        t = Mth.clamp(t, 0, 1);
        return t * t * (3 - 2 * t);
    }

    // ---- các thế đứng

    private static Frame stance(int style) {
        Frame f = new Frame().put(AIM, 1).axis(-1, 0, 0);
        return switch (style) {
            case Swings.LIEU -> f.hips(0.75f, 0, 0).legs(0.42f, 0.02f, -0.38f, 0.1f).torso(0.06f, 0.95f, 0.02f).right(2.5f, 18, -12, -0.12f, 0.22f, -1).left(-4, 25, 11, 0, 0, -1);
            case Swings.RUT -> f.hips(-0.2f, 0, 0).legs(0.3f, 0.08f, -0.34f, 0.1f).torso(0.14f, -0.15f, 0).right(4.5f, 15, -8.5f, -0.25f, 0.72f, -0.62f).both();
            case Swings.SONG -> f.hips(-0.15f, 0, 0).legs(-0.28f, 0.16f, 0.32f, 0.16f).torso(0.24f, -0.18f, 0).right(8.5f, 15.5f, -8, -0.5f, 0.6f, -0.65f).left(-7, 17.5f, -9, 0.55f, 0.55f, -0.65f);
            case Swings.DAI -> f.hips(-0.35f, 0, 0).legs(-0.34f, 0.14f, 0.34f, 0.12f).torso(0.1f, -0.4f, 0.04f).right(6.5f, 19, -6, 0.28f, 0.72f, 0.62f).both();
            default -> f.hips(-0.25f, 0, 0).legs(-0.3f, 0.1f, 0.3f, 0.08f).torso(0.1f, -0.25f, 0).right(3.5f, 15.5f, -9, -0.12f, 0.78f, -0.6f).both();
        };
    }

    /** Không đánh nhau: kiếm buông xuôi, vác vai hay nằm trong vỏ. */
    private static Frame carry(int style, float run) {
        Frame f = new Frame().axis(-1, 0, 0);
        switch (style) {
            case Swings.LIEU -> f.torso(0, -0.04f, 0).right(8, 12, -3, -0.05f, -0.42f, -0.9f);
            case Swings.RUT -> f.torso(0.02f, 0, 0).put(SHEATH, 1).right(7, 12.2f, 0, 0, -0.5f, -0.9f).put(W_R, 0).left(-7.5f, 12.5f, -2.5f, 0, 0, -1);
            case Swings.SONG -> f.torso(0.03f, 0, 0).right(8.5f, 12, -2, 0.12f, -0.5f, -0.86f).left(-8.5f, 12, -2, -0.12f, -0.5f, -0.86f);
            case Swings.DAI -> f.torso(0.06f, -0.12f, -0.03f).right(6, 16.5f, -7.5f, 0.16f, 0.62f, 0.76f);
            default -> f.torso(0.01f, -0.05f, 0).right(7.8f, 12, -2, 0.06f, -0.45f, -0.9f);
        }
        if (run > 0 && style != Swings.RUT && style != Swings.DAI) { // chạy: kiếm kéo ra sau
            Frame r = f.copy().torso(0.3f, -0.2f, 0).right(9.5f, 14, 5, 0.25f, -0.12f, 0.95f);
            if (style == Swings.SONG) {
                r.torso(0.36f, 0, 0).left(-9.5f, 14, 5, -0.25f, -0.12f, 0.95f);
            }
            f.toward(r, run);
        }
        return f;
    }

    // ---- nhát chém

    /** Ba mốc của mỗi nhát: lấy đà, chạm, hết đà. {@code t} từ 0 tới 1. */
    static Frame sweep(Cut cut, float t, int style) {
        Frame a = new Frame().put(AIM, 1), b = new Frame().put(AIM, 1), c = new Frame().put(AIM, 1);
        switch (cut) {
            case LEFT -> {
                a.hips(-0.5f, 0, 1).legs(-0.42f, 0.12f, 0.4f, 0.08f).torso(0.02f, -0.95f, 0.1f).right(12, 23, 2, 0.75f, 0.5f, 0.55f).axis(0, 1, 0);
                b.hips(0.05f, 0, -1).legs(-0.2f, 0.12f, 0.36f, 0.08f).torso(0.2f, 0.05f, 0).right(4, 20, -12, 0.15f, 0.05f, -1).axis(0, 1, 0);
                c.hips(0.45f, 0, -2).legs(0.3f, 0.1f, -0.3f, 0.1f).torso(0.26f, 0.85f, -0.1f).right(-7, 16.5f, -7, -0.92f, -0.15f, 0.35f).axis(0, 1, 0);
            }
            case RIGHT -> {
                a.hips(0.45f, 0, 1).legs(0.34f, 0.1f, -0.38f, 0.1f).torso(0.04f, 0.85f, -0.08f).right(-6, 23, -6, -0.8f, 0.45f, 0.5f).axis(0, -1, 0);
                b.hips(0, 0, -1).legs(0.28f, 0.1f, -0.25f, 0.1f).torso(0.2f, 0, 0).right(5, 20, -12, -0.1f, 0.05f, -1).axis(0, -1, 0);
                c.hips(-0.5f, 0, -2).legs(-0.32f, 0.12f, 0.36f, 0.1f).torso(0.2f, -0.8f, 0.12f).right(13, 16, -1, 0.9f, -0.15f, 0.45f).axis(0, -1, 0);
            }
            case DOWN -> {
                a.hips(-0.25f, 0, 2).legs(-0.15f, 0.08f, 0.3f, 0.06f).torso(-0.24f, -0.3f, 0).right(4.5f, 33, 1, 0.05f, 0.5f, 0.86f).axis(-1, 0, 0);
                b.hips(0, 0, -1).legs(0.3f, 0.1f, -0.15f, 0.06f).torso(0.18f, 0, 0).right(3, 25, -10, 0, 0.5f, -0.86f).axis(-1, 0, 0);
                c.hips(0.2f, 0, -3).legs(0.52f, 0.1f, -0.42f, 0.08f).torso(0.55f, 0.2f, 0).right(1, 11, -9, -0.08f, -0.5f, -0.86f).axis(-1, 0, 0);
            }
            case UP -> {
                a.hips(-0.35f, 0, 0).legs(0.4f, 0.12f, -0.36f, 0.1f).torso(0.42f, -0.5f, 0.1f).right(9, 11, 0, 0.3f, -0.6f, 0.74f).axis(1, 0, 0);
                b.hips(0, 0, -1).legs(0.3f, 0.1f, -0.25f, 0.1f).torso(0.14f, 0, 0).right(5, 17, -12, 0, -0.1f, -1).axis(1, 0, 0);
                c.hips(0.25f, 0, 0).legs(-0.2f, 0.08f, 0.2f, 0.08f).torso(-0.2f, 0.4f, -0.05f).right(2, 32, -5, -0.15f, 0.92f, 0.3f).axis(1, 0, 0);
            }
            case THRUST -> {
                a.hips(-0.4f, 0, 2).legs(-0.2f, 0.08f, 0.34f, 0.06f).torso(0, -0.85f, 0).right(9, 18, 6, -0.12f, 0.04f, -1).axis(-1, 0, 0);
                b.hips(0.2f, 0, -2).legs(0.5f, 0.06f, -0.4f, 0.06f).torso(0.2f, 0.2f, 0).right(5, 20, -12, -0.04f, 0.02f, -1).axis(-1, 0, 0);
                c.hips(0.5f, 0, -4).legs(0.68f, 0.06f, -0.62f, 0.06f).torso(0.3f, 0.75f, 0).right(1.5f, 20.5f, -14, 0, 0, -1).axis(-1, 0, 0);
            }
        }
        for (Frame f : new Frame[] {a, b, c}) {
            if (style == Swings.SONG || style == Swings.LIEU) { // tay kia ra sau giữ thăng bằng
                f.left(-10, 18, 5, -0.4f, -0.1f, 0.9f);
            } else {
                f.both();
            }
            if (style == Swings.DAI) { // kiếm nặng kéo cả người theo
                for (int i : new int[] {PITCH, YAW, ROLL, HIP_YAW, HIP_Z}) {
                    f.v[i] *= 1.2f;
                }
            }
        }
        float s = t * 2;
        return s < 1 ? a.toward(b, s) : b.toward(c, s - 1);
    }

    private static Frame guard(Cut side, int style) {
        Frame f = new Frame().put(AIM, 1).hips(-0.1f, 0, 1).legs(-0.4f, 0.14f, 0.34f, 0.12f).torso(0.12f, 0, 0).axis(-1, 0, 0);
        switch (side) {
            case LEFT -> f.torso(0.1f, 0.5f, 0.06f).right(-4, 18, -9, -0.14f, 1, -0.1f);
            case RIGHT -> f.torso(0.1f, -0.45f, -0.06f).right(9, 18, -9, 0.14f, 1, -0.1f);
            case UP -> f.torso(-0.04f, -0.1f, 0).right(7, 30, -7, -1, 0.14f, -0.05f);
            case DOWN -> f.torso(0.3f, -0.1f, 0).right(7, 12, -10, -1, -0.12f, -0.05f);
            default -> f.right(5, 17, -10, -0.66f, 0.74f, -0.1f);
        }
        return style == Swings.SONG ? f.left(-5, 20, -9, 0.6f, 0.75f, -0.1f) : style == Swings.LIEU ? f.left(-8, 24, 8, 0, 0, -1) : f.both();
    }

    /** Khom người, tay đặt trên chuôi, kiếm trong vỏ bên hông trái. */
    private static Frame ready(float wait) {
        return new Frame().put(AIM, 1).hips(0.35f, 0, 0).legs(0.5f, 0.1f, -0.46f, 0.12f).torso(0.34f + 0.1f * wait, 0.4f + 0.12f * wait, -0.05f).axis(-1, 0, 0)
                .right(-3.5f, 13.5f - wait, -8.5f, -0.3f, -0.3f, 0.9f).left(-7, 12.5f, -4, 0, 0, -1).put(SHEATH, 1).put(NOD, -0.2f);
    }

    private static Frame charge(float held) {
        int level = Blade.level((int) held);
        float shake = level * 0.18f;
        return new Frame().put(AIM, 1).hips(-0.55f, 0, 1.5f).legs(-0.5f, 0.16f, 0.44f, 0.12f).torso(0.02f, -0.95f, 0.14f).axis(-1, 0, 0)
                .right(9 + Mth.sin(held * 2.7f) * shake, 23 + Mth.cos(held * 3.1f) * shake, 2, 0.3f, 0.72f, 0.66f).both();
    }

    // ---- trượng và phép

    private static Frame staff(boolean fight, float run) {
        Frame f = new Frame().axis(-1, 0, 0);
        if (fight) {
            return f.put(AIM, 1).hips(-0.2f, 0, 0).legs(-0.26f, 0.08f, 0.26f, 0.08f).torso(0.06f, -0.22f, 0).right(8, 17, -8, -0.08f, 0.94f, -0.34f).left(-7.5f, 15, -7, 0, 0, -1);
        }
        f.torso(0, 0, 0).right(8.2f, 16, -6, 0.03f, 1, -0.04f);
        return run > 0 ? f.toward(f.copy().torso(0.26f, 0, 0).right(8.5f, 13, -1, 0, 0.35f, -0.94f), run) : f;
    }

    /** Đầu trượng đi theo nét đang vẽ. {@code x}, {@code y} từ -1 tới 1. */
    private static Frame draw(float x, float y) {
        return new Frame().put(AIM, 1).hips(0.15f, 0, 0).legs(0.28f, 0.08f, -0.24f, 0.08f).torso(0.1f - 0.06f * y, 0.3f - 0.22f * x, 0.05f * x).axis(-1, 0, 0)
                .right(5 + 4 * x, 21 + 4 * y, -11, 0.55f * x, 0.5f + 0.35f * y, -0.8f).left(-8, 19 - 2 * y, -6, 0, 0, -1);
    }

    /** Tung phép: 0 phóng thẳng, 1 nện xuống, 2 quét ngang, 3 giơ cao. */
    private static Frame cast(int how, float t) {
        Frame a = new Frame().put(AIM, 1).axis(-1, 0, 0), b = a.copy();
        switch (how) {
            case 1 -> {
                a.hips(-0.1f, 0, 1).legs(-0.2f, 0.1f, 0.24f, 0.1f).torso(-0.26f, -0.1f, 0).right(5, 33, -2, 0.05f, 0.9f, 0.4f).both();
                b.hips(0.1f, 0, -2).legs(0.46f, 0.12f, -0.4f, 0.12f).torso(0.42f, 0.1f, 0).right(4, 15, -11, 0, 0.62f, -0.78f).both();
            }
            case 2 -> {
                a.hips(-0.35f, 0, 0).legs(-0.3f, 0.12f, 0.3f, 0.1f).torso(0.04f, -0.8f, 0.08f).right(12, 21, 2, 0.5f, 0.75f, 0.3f).left(-7, 20, -9, 0, 0, -1);
                b.hips(0.35f, 0, -1).legs(0.3f, 0.12f, -0.3f, 0.1f).torso(0.18f, 0.7f, -0.06f).right(-3, 20, -11, -0.6f, 0.45f, -0.66f).left(-11, 19, 3, 0, 0, -1);
            }
            case 3 -> {
                a.hips(0, 0, 0).legs(0.1f, 0.08f, -0.1f, 0.08f).torso(0.16f, 0, 0).right(6, 15, -9, 0, 1, -0.1f).left(-6, 14, -8, 0, 0, -1);
                b.hips(0, 0, 0).legs(0.16f, 0.12f, -0.16f, 0.12f).torso(-0.14f, 0, 0).right(6, 32, -4, 0, 1, -0.05f).left(-10, 30, -3, 0, 0, -1);
            }
            default -> {
                a.hips(-0.35f, 0, 1.5f).legs(-0.24f, 0.08f, 0.3f, 0.08f).torso(-0.02f, -0.7f, 0.04f).right(10, 20, 4, 0.05f, 0.85f, -0.3f).left(-5, 20, -11, 0, 0, -1);
                b.hips(0.3f, 0, -2.5f).legs(0.5f, 0.06f, -0.44f, 0.06f).torso(0.26f, 0.55f, 0).right(3, 21, -13, 0, 0.3f, -0.95f).left(-10, 17, 4, 0, 0, -1);
            }
        }
        return t < 0.22f ? a : a.toward(b, ease((t - 0.22f) / 0.2f));
    }

    // ---- ghép

    private static boolean still(LivingEntity who) {
        return who.isSleeping() || who.isFallFlying() || who.isVisuallySwimming() || who.getPose() == Pose.DYING || who.isAutoSpinAttack();
    }

    /** @return dáng muốn có, null nếu để game tự lo; {@code rate[0]} là tốc độ trượt tới dáng đó */
    private static Frame player(LivingEntity who, Actor a, float partial, float amount, float[] rate) {
        Swings.Fighter f = Swings.of(who);
        float now = Swings.ticks + partial;
        boolean sprint = who.isSprinting() && amount > 0.5f;
        float last = f == null ? -1000 : Math.max(Math.max(f.arms[0].began, f.arms[1].began), Math.max(Math.max(f.guardAt, f.castAt), f.drawAt));
        boolean fight = now - last < 70 || who.hurtTime > 0;
        if (a.style >= 0) {
            if (f != null && f.style == a.style) {
                if (f.style == Swings.RUT && f.sheathAt >= 0) {
                    rate[0] = 16;
                    return ready(Math.min(1, (now - f.sheathAt) / Blade.PATIENCE));
                }
                if (f.chargeAt >= 0) {
                    return charge(now - f.chargeAt);
                }
                if (now - f.guardAt < 7) {
                    rate[0] = 34;
                    return guard(f.guard, a.style);
                }
                Swings.Arm arm = f.arms[0].began >= f.arms[1].began ? f.arms[0] : f.arms[1];
                float t = arm.age(partial) / arm.time, heavy = a.style == Swings.DAI ? 0.24f : 0.16f, strike = a.style == Swings.DAI ? 0.5f : 0.44f;
                if (t < 0.72f) {
                    boolean left = arm == f.arms[1];
                    Cut cut = left ? arm.cut == Cut.LEFT ? Cut.RIGHT : arm.cut == Cut.RIGHT ? Cut.LEFT : arm.cut : arm.cut;
                    float s = Mth.clamp((t - heavy) / (strike - heavy), 0, 1);
                    rate[0] = t < heavy ? 30 : 48;
                    Frame g = sweep(cut, 1 - (1 - s) * (1 - s), a.style);
                    return left ? g.mirror() : g;
                }
            }
            if (who.isPassenger()) {
                fight = true;
            }
            return fight && !sprint ? stance(a.style) : carry(a.style, sprint ? 1 : 0);
        }
        if (a.hunt >= 0) {
            return Draws.frame(who, a.hunt, partial, sprint, rate);
        }
        if (a.hold >= 0) {
            return Stands.frame(who, a.hold, partial, sprint, rate);
        }
        if (f != null && now - f.castAt < 14) {
            rate[0] = 30;
            return cast(f.castHow, (now - f.castAt) / 14);
        }
        float[] pen = who == net.minecraft.client.Minecraft.getInstance().player ? Hands.pen() : null;
        if (pen != null) {
            rate[0] = 26;
            return draw(pen[0], pen[1]);
        }
        if (f != null && now - f.drawAt < 12) { // người khác vẽ: không thấy nét, chỉ thấy tay đưa một vòng
            float t = (now - f.drawAt) / 12 * Mth.TWO_PI;
            rate[0] = 22;
            return draw(Mth.sin(t) * 0.8f, Mth.cos(t) * 0.7f);
        }
        if (a.staff) {
            return staff(fight && !sprint, sprint ? 1 : 0);
        }
        return null;
    }

    private static Frame mob(RpgMob mob, Actor a, float partial, float[] rate) {
        MobKind.Move move = mob.move();
        if (mob.stunned() || a.style < 0) {
            return null;
        }
        if (move == null) {
            return stance(a.style);
        }
        float tick = Mth.lerp(partial, mob.moveTickOld, mob.moveTick), wind = mob.windup(move), after = tick - wind;
        if (after > 9) {
            return stance(a.style);
        }
        float s = Mth.clamp(after / 3.5f, 0, 1);
        s = 1 - (1 - s) * (1 - s);
        rate[0] = after > -1 ? 46 : 14;
        switch (move.shape()) {
            case ARC -> {
                boolean wide = move.id().startsWith("quet");
                Cut cut = wide ? Cut.LEFT : !move.parry() ? Cut.DOWN : mob.side();
                // đòn trái của người thì từ phía tay trái của nó tới, tức là bên phải người chơi
                Frame g = sweep(cut, s, a.style);
                if (a.style == Swings.SONG && move.id().endsWith("_2")) {
                    g.set(sweep(cut == Cut.LEFT ? Cut.RIGHT : cut == Cut.RIGHT ? Cut.LEFT : cut, s, a.style)).mirror();
                } else if (a.style == Swings.SONG && !move.parry()) { // hai đao cùng bổ
                    Frame o = g.copy().mirror();
                    for (int i = HAND_L; i < NOD; i++) {
                        g.v[i] = o.v[i];
                    }
                }
                return g;
            }
            case CHARGE -> {
                return sweep(Cut.THRUST, s, a.style);
            }
            case BURST, WAVE, RAIN -> {
                if (mob.kind().draws(move) && after < 0) { // tay trái vẽ nét băng, kiếm hạ thấp
                    float t = tick * 0.16f;
                    return stance(a.style).torso(0.02f, 0.4f, 0).right(9, 13, 0, 0.2f, -0.55f, -0.8f).left(-4 + 5 * Mth.sin(t), 23 + 4 * Mth.cos(t * 1.7f), -11, 0, 0, -1);
                }
                return sweep(Cut.DOWN, s, a.style);
            }
            default -> {
                return cast(0, 0.22f + 0.2f * s);
            }
        }
    }

    /**
     * Tạo dáng cho model, gọi sau khi game đã tạo dáng xong.
     *
     * @param headYaw đầu quay khỏi thân bao nhiêu độ
     */
    public static void apply(PlayerModel<?> model, LivingEntity who, float limb, float amount, float age, float headYaw) {
        live = null;
        ItemStack held = who.getMainHandItem();
        int style = Swords.is(held) ? Blade.order(((RpgWeaponBase) held.getItem()).styleId()) : -1;
        boolean staff = held.getItem() instanceof StaffItem;
        Actor a = ACTORS.computeIfAbsent(who.getId(), i -> new Actor());
        if (who instanceof RpgMob && !who.getOffhandItem().isEmpty() && style >= 0) {
            style = Swings.SONG;
        }
        a.style = style;
        a.staff = staff;
        a.hunt = Bows.style(held);
        a.hold = Bulks.style(held);
        a.held = held;
        a.seen = Swings.ticks;
        float partial = age - who.tickCount;
        float[] rate = {11};
        Frame want = still(who) ? null : who instanceof RpgMob mob ? mob(mob, a, partial, rate) : player(who, a, partial, amount, rate);
        long nanos = System.nanoTime();
        float passed = Mth.clamp((nanos - a.at) / 1e9f, 0, 0.2f);
        boolean fresh = a.at == 0 || nanos - a.at > 1_000_000_000L;
        a.at = nanos;
        if (want == null) { // trả dần về dáng của game
            want = a.now.copy().put(AIM, 0).put(W_LEGS, 0).put(W_TORSO, 0).put(W_R, style >= 0 || staff || a.hunt >= 0 || a.hold >= 0 ? a.now.v[W_R] : 0).put(W_L, 0).put(SHEATH, 0).put(NOD, 0);
            if (still(who)) {
                want.put(W_R, 0);
            }
        } else {
            alive(want, who, a, limb, amount, age, partial);
        }
        if (fresh) {
            a.now.set(want);
        } else {
            a.now.toward(want, 1 - (float) Math.exp(-passed * rate[0]));
        }
        pose(model, a, who, headYaw);
        if (style >= 0 || staff || a.hunt >= 0 || a.hold >= 0) {
            live = a;
        }
    }

    /** Hơi thở, bước chân, ngả theo đà và khựng khi trúng đòn. */
    private static void alive(Frame f, LivingEntity who, Actor a, float limb, float amount, float age, float partial) {
        float breath = Mth.sin(age * 0.085f), go = Mth.clamp(amount * 1.6f, 0, 1);
        f.add(PITCH, breath * 0.018f).add(HAND_R + 1, breath * 0.22f).add(HAND_L + 1, breath * 0.22f);
        f.v[W_LEGS] *= 1 - go; // đang đi thì chân của game bước
        if (who.isCrouching() || who.isPassenger()) {
            f.v[W_LEGS] = 0;
        }
        if (who.isPassenger()) {
            f.v[HIP_Z] = f.v[HIP_X] = 0;
        }
        float stride = Mth.cos(limb * 0.6662f) * amount;
        f.add(YAW, -stride * 0.14f).add(HAND_R + 2, stride * 2.4f * (1 - f.v[GRIP])).add(HAND_L + 2, -stride * 2.4f).add(PITCH, go * 0.05f).add(HAND_R + 1, Math.abs(stride) * 0.5f);
        // thân ngả theo hướng đang lao tới, rõ nhất lúc né
        double dx = who.getX() - who.xOld, dz = who.getZ() - who.zOld;
        if (who instanceof Player) {
            float yaw = Mth.lerp(partial, who.yBodyRotO, who.yBodyRot) * Mth.DEG_TO_RAD, sin = Mth.sin(yaw), cos = Mth.cos(yaw);
            float ahead = (float) (-dx * sin + dz * cos), side = (float) (-dx * cos - dz * sin);
            float over = Math.max(0, Mth.sqrt(ahead * ahead + side * side) - 0.16f), all = Math.max(0.01f, Mth.sqrt(ahead * ahead + side * side));
            f.add(PITCH, Mth.clamp(ahead / all * over * 1.5f, -0.4f, 0.5f)).add(ROLL, Mth.clamp(side / all * over * 1.6f, -0.45f, 0.45f));
        }
        if (who.hurtTime > 0 && who.hurtDuration > 0) {
            float jolt = Mth.sin((who.hurtTime - partial) / who.hurtDuration * Mth.PI) * 0.2f;
            f.add(PITCH, -jolt).add(ROLL, jolt * 0.5f).add(NOD, jolt * 0.6f);
        }
    }

    // ---- tính khớp

    private static Vector3f model(Vector3f h) { // từ hệ của dáng sang hệ của model
        return h.set(-h.x, 24 - h.y, h.z);
    }

    private static Vector3f turn(Vector3f h) {
        return h.set(-h.x, -h.y, h.z);
    }

    private static Quaternionf model(Quaternionf q) {
        return q.set(-q.x, -q.y, q.z, q.w);
    }

    private static void blend(ModelPart part, Vector3f at, Quaternionf q, float w) {
        if (w <= 0.001f) {
            return;
        }
        Quaternionf old = new Quaternionf().rotationZYX(part.zRot, part.yRot, part.xRot);
        old.slerp(q, Math.min(1, w));
        // tự tính góc: hàm sẵn của JOML 1.10.5 cho góc x sai khi người xoay quá 90 độ
        old.normalize();
        part.xRot = (float) Math.atan2(old.y * old.z + old.w * old.x, 0.5 - old.x * old.x - old.y * old.y);
        part.yRot = (float) Math.asin(Mth.clamp(2 * (old.w * old.y - old.x * old.z), -1, 1));
        part.zRot = (float) Math.atan2(old.x * old.y + old.w * old.z, 0.5 - old.y * old.y - old.z * old.z);
        part.x = Mth.lerp(w, part.x, at.x);
        part.y = Mth.lerp(w, part.y, at.y);
        part.z = Mth.lerp(w, part.z, at.z);
    }

    private static void pose(PlayerModel<?> m, Actor a, LivingEntity who, float headYaw) {
        float[] v = a.now.v;
        float wt = v[W_TORSO], wl = v[W_LEGS];
        boolean low = who.isCrouching();
        Quaternionf root = new Quaternionf().rotationY(-headYaw * Mth.DEG_TO_RAD * v[AIM]);
        float drop = 12 * (1 - Math.max(Mth.cos(v[LEG_R]) * Mth.cos(v[OUT_R]), Mth.cos(v[LEG_L]) * Mth.cos(v[OUT_L]))) * wl;
        Vector3f shift = root.transform(new Vector3f(v[HIP_X], 0, v[HIP_Z]).mul(wl)).add(0, -drop, 0);
        Vector3f waist = new Vector3f(0, low ? 10.5f : 12, low ? 4.5f : 0).add(shift);
        Quaternionf torso = new Quaternionf(root).rotateX(-v[PITCH] - (low ? 0.45f : 0)).rotateZ(-v[ROLL]).rotateY(v[YAW]), hips = new Quaternionf(root).rotateY(v[HIP_YAW]);
        Vector3f neck = torso.transform(new Vector3f(0, 12, 0)).add(waist);
        // thân và đầu
        blend(m.body, model(new Vector3f(neck)), model(new Quaternionf(torso)), wt);
        Vector3f top = model(new Vector3f(neck));
        m.head.x = Mth.lerp(wt, m.head.x, top.x);
        m.head.y = Mth.lerp(wt, m.head.y, top.y);
        m.head.z = Mth.lerp(wt, m.head.z, top.z);
        m.head.xRot += v[NOD];
        m.head.zRot += v[ROLL] * 0.35f * wt;
        // chân
        for (int i = 0; i < 2; i++) {
            int s = i == 0 ? 1 : -1;
            Vector3f at = hips.transform(new Vector3f(1.9f * s, 0, 0)).add(new Vector3f(0, 12, 0).add(shift));
            Quaternionf q = new Quaternionf(hips).rotateZ(s * v[i == 0 ? OUT_R : OUT_L]).rotateX(v[i == 0 ? LEG_R : LEG_L]);
            blend(i == 0 ? m.rightLeg : m.leftLeg, model(at), model(q), wl);
        }
        // tay, tính cả khi thân mới ngả được một phần
        for (int i = 0; i < 2; i++) {
            int s = i == 0 ? 1 : -1;
            ModelPart arm = i == 0 ? m.rightArm : m.leftArm;
            float w = v[i == 0 ? W_R : W_L];
            Vector3f shoulder = torso.transform(new Vector3f(5 * s, 10, 0)).add(waist);
            if (w < 1) { // tay buông theo vai
                Vector3f p = model(new Vector3f(shoulder));
                arm.x = Mth.lerp(wt, arm.x, p.x);
                arm.y = Mth.lerp(wt, arm.y, p.y);
                arm.z = Mth.lerp(wt, arm.z, p.z);
            }
            int h = i == 0 ? HAND_R : HAND_L;
            Vector3f to = root.transform(new Vector3f(v[h], v[h + 1], v[h + 2])).add(shift);
            if (low) {
                to.add(0, -3, 0);
            }
            if (i == 1 && v[GRIP] > 0) {
                Vector3f hilt = turn(new Vector3f(a.dir[0])).mul(-3.4f).add(model(new Vector3f(a.hand[0])));
                to.lerp(hilt, v[GRIP]);
            }
            Vector3f way = to.sub(shoulder);
            if (way.lengthSquared() < 1e-3f) {
                way.set(0, -1, 0);
            }
            way.normalize();
            Vector3f hang = torso.transform(new Vector3f(0, -1, 0));
            Quaternionf q = new Quaternionf().rotationTo(hang, way).mul(torso);
            blend(arm, model(new Vector3f(shoulder)), model(q), w);
            // bàn tay thật sự nằm đâu sau khi trộn
            Quaternionf real = new Quaternionf().rotationZYX(arm.zRot, arm.yRot, arm.xRot);
            a.hand[i].set(-s, 9.5f, -0.5f);
            real.transform(a.hand[i]).add(arm.x, arm.y, arm.z);
            int d = i == 0 ? DIR_R : DIR_L, x = i == 0 ? AXIS_R : AXIS_L;
            Vector3f dir = root.transform(new Vector3f(v[d], v[d + 1], v[d + 2]));
            if (dir.lengthSquared() < 1e-4f) {
                dir.set(0, 0, -1);
            }
            dir.normalize();
            Vector3f edge = root.transform(new Vector3f(v[x], v[x + 1], v[x + 2])).cross(dir);
            if (edge.lengthSquared() < 1e-3f) {
                edge.set(1, 0, 0).sub(new Vector3f(dir).mul(dir.x));
            }
            a.dir[i].set(turn(dir));
            a.edge[i].set(turn(edge.normalize()));
        }
        // hông trái, chỗ đeo vỏ kiếm
        a.hip.set(model(hips.transform(new Vector3f(-4.6f, 0.5f, -1)).add(new Vector3f(0, 12, low ? 4 : 0).add(shift))));
        a.hipTurn.set(hips);
        m.hat.copyFrom(m.head);
        m.jacket.copyFrom(m.body);
        m.leftSleeve.copyFrom(m.leftArm);
        m.rightSleeve.copyFrom(m.rightArm);
        m.leftPants.copyFrom(m.leftLeg);
        m.rightPants.copyFrom(m.rightLeg);
    }
}
