package io.github.ducklearnit.vaeloria.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.combat.Blade;
import io.github.ducklearnit.vaeloria.core.Cut;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Tay cầm kiếm: ai đang chém nhát nào, tới đâu, và vẽ tay kiếm ở góc nhìn thứ nhất. */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID, value = Dist.CLIENT)
public final class Swings {
    static final int TRUONG = 0;
    static final int LIEU = 1;
    static final int RUT = 2;
    static final int SONG = 3;
    static final int DAI = 4;

    /** Một tay đang diễn. */
    static final class Arm {
        Cut cut = Cut.THRUST;
        int began = -1000;
        int time = 1;
        int flags;
        Pose from = new Pose();

        float age(float partial) {
            return ticks + partial - began;
        }

        boolean busy(float partial) {
            return age(partial) < time;
        }
    }

    /** Cả người: hai tay, thế đỡ, tra vỏ, tích lực. */
    static final class Fighter {
        int style;
        final Arm[] arms = {new Arm(), new Arm()};
        int guardAt = -1000;
        Cut guard = Cut.THRUST;
        int sheathAt = -1;
        int chargeAt = -1;
        int seen;
        int castAt = -1000;
        int castHow;
        int drawAt = -1000;
        String art = "";
        int artAt = -1000;
    }

    /** Vị trí bàn tay, hướng lưỡi và hướng mép lưỡi, trong hệ x sang phải, y lên, z về phía sau lưng. */
    static final class Pose {
        final Vector3f hand = new Vector3f(0.46f, -0.5f, -0.86f);
        final Vector3f dir = new Vector3f(-0.3f, 0.86f, -0.42f);
        final Vector3f edge = new Vector3f(-0.6f, 0, -0.8f);

        Pose set(Pose o) {
            hand.set(o.hand);
            dir.set(o.dir);
            edge.set(o.edge);
            return this;
        }

        Pose toward(Pose o, float t) {
            hand.lerp(o.hand, t);
            dir.lerp(o.dir, t).normalize();
            edge.lerp(o.edge, t);
            return this;
        }

        Pose mirror() {
            hand.x = -hand.x;
            dir.x = -dir.x;
            edge.x = -edge.x;
            return this;
        }
    }

    private static final Map<Integer, Fighter> FIGHTERS = new HashMap<>();
    static int ticks;
    /** Chuỗi nhát đang nối của chính người chơi. */
    public static String typed = "";
    public static int typedAt = -1000;
    public static String art = "";
    public static long artAt;
    /** Chiêu vừa ra là kiếm lộ tự đặt. */
    public static boolean own;
    /** Nhát vừa rồi của mình xong lúc nào, để vẽ nhịp. */
    public static int beatAt = -1000;
    public static int beat = 12;
    public static boolean sheathed;

    private Swings() {}

    static void tick() {
        ticks++;
        Motion.tick();
        Draws.tick();
        Stands.tick();
        if (ticks % 100 == 0) {
            FIGHTERS.values().removeIf(f -> ticks - f.seen > 400);
        }
    }

    public static int now() {
        return ticks;
    }

    static Fighter of(Entity who) {
        return who == null ? null : FIGHTERS.get(who.getId());
    }

    private static Fighter need(int id) {
        return FIGHTERS.computeIfAbsent(id, i -> new Fighter());
    }

    public static void show(VaeloriaNetwork.Swing m) {
        Minecraft mc = Minecraft.getInstance();
        Entity who = mc.level == null ? null : mc.level.getEntity(m.entity());
        if (who == null) {
            return;
        }
        Fighter f = need(m.entity());
        if (m.hand() == 7) { // vừa vẽ xong một nét phép
            f.drawAt = f.seen = ticks;
            return;
        }
        f.style = m.style();
        f.seen = ticks;
        Cut cut = Cut.values()[m.cut()];
        boolean mine = who == mc.player;
        if (mine) {
            typed = m.typed();
            typedAt = ticks;
        }
        switch (m.hand()) {
            case 2 -> {
                if (ticks - f.guardAt > 8) {
                    f.guardAt = ticks;
                }
                f.guard = cut;
            }
            case 3 -> {
                f.sheathAt = ticks;
                sheathed |= mine;
            }
            case 4 -> {
                f.sheathAt = -1;
                sheathed &= !mine;
            }
            case 5 -> f.chargeAt = ticks;
            case 6 -> { }
            default -> {
                Arm arm = f.arms[m.hand() & 1];
                arm.from.set(pose(f, m.hand() & 1, 0, new Pose()));
                arm.cut = cut;
                arm.began = ticks;
                arm.time = Math.max(4, Math.min(30, m.time()));
                arm.flags = m.flags();
                f.sheathAt = -1;
                f.chargeAt = -1;
                if (mine) {
                    sheathed = false;
                    beatAt = ticks;
                    beat = m.time();
                }
                if (!m.art().isEmpty()) {
                    f.art = m.art();
                    f.artAt = ticks;
                    if (mine && ticks - artTick > 3) {
                        art = m.art();
                        own = (m.flags() & 64) != 0;
                        artAt = System.currentTimeMillis();
                    }
                    artTick = mine ? ticks : artTick;
                }
                Steel.swing(who, m);
            }
        }
    }

    /** Người này vừa tung phép. */
    static void cast(Entity who, int how) {
        Fighter f = need(who.getId());
        f.castAt = f.seen = ticks;
        f.castHow = how;
    }

    private static int artTick;

    /** Người chơi đã tra vỏ và đã ghì kiếm bao nhiêu tick, -1 là không. */
    public static int[] held() {
        Fighter f = of(Minecraft.getInstance().player);
        return f == null ? new int[] {-1, -1} : new int[] {f.sheathAt < 0 ? -1 : ticks - f.sheathAt, f.chargeAt < 0 ? -1 : ticks - f.chargeAt};
    }

    /** Độ sáng lưỡi kiếm của người chơi: đúng nhịp, tích lực, chờ rút. */
    static float shine(ItemStack stack) {
        Minecraft mc = Minecraft.getInstance();
        Fighter f = mc.player == null || mc.player.getMainHandItem() != stack ? null : of(mc.player);
        return f == null ? 0 : shine(f, mc.getFrameTime());
    }

    static float shine(Fighter f, float partial) {
        float glow = 0;
        for (Arm arm : f.arms) {
            if (arm.busy(partial)) {
                float t = arm.age(partial) / arm.time;
                glow = Math.max(glow, ((arm.flags & 1) != 0 ? 0.75f : 0) + ((arm.flags & 4) != 0 ? 0.9f : 0)) * (1 - t);
            }
        }
        if (f.chargeAt >= 0) {
            glow = Math.max(glow, Blade.level(ticks - f.chargeAt) * 0.33f);
        }
        return Math.min(1, glow);
    }

    // ---- tư thế

    private static void key(Pose p, float hx, float hy, float hz, float dx, float dy, float dz) {
        p.hand.set(hx, hy, hz);
        p.dir.set(dx, dy, dz).normalize();
    }

    private static Pose rest(int style, Pose p) {
        switch (style) {
            case LIEU -> key(p, 0.44f, -0.46f, -0.86f, -0.26f, 0.5f, -0.82f);
            case RUT -> key(p, 0.42f, -0.5f, -0.84f, -0.42f, 0.72f, -0.55f);
            case SONG -> key(p, 0.5f, -0.5f, -0.8f, -0.2f, 0.88f, -0.42f);
            case DAI -> key(p, 0.46f, -0.66f, -0.84f, -0.2f, 0.93f, -0.3f);
            default -> key(p, 0.48f, -0.5f, -0.86f, -0.28f, 0.84f, -0.46f);
        }
        p.edge.set(-0.7f, 0.1f, -0.7f);
        return p;
    }

    /** Ba mốc của mỗi nhát: vung lên, ngang mặt, hết đà. {@code t} từ 0 tới 1. */
    private static Pose sweep(Cut cut, float t, Pose p) {
        float[][] k = switch (cut) {
            case LEFT -> new float[][] {{0.66f, -0.16f, -0.5f, 0.86f, 0.46f, -0.12f}, {0.16f, -0.24f, -0.92f, 0.1f, 0.2f, -1}, {-0.44f, -0.34f, -0.62f, -0.96f, -0.06f, -0.24f}};
            case RIGHT -> new float[][] {{-0.3f, -0.18f, -0.58f, -0.9f, 0.42f, -0.12f}, {0.16f, -0.28f, -0.92f, -0.04f, 0.16f, -1}, {0.68f, -0.38f, -0.6f, 0.96f, -0.12f, -0.26f}};
            case DOWN -> new float[][] {{0.24f, 0.26f, -0.5f, 0.12f, 0.86f, 0.44f}, {0.2f, -0.1f, -0.88f, 0, 0.5f, -0.86f}, {0.14f, -0.62f, -0.74f, -0.08f, -0.42f, -0.9f}};
            case UP -> new float[][] {{0.34f, -0.72f, -0.56f, 0.2f, -0.55f, -0.8f}, {0.24f, -0.36f, -0.92f, 0.02f, 0.05f, -1}, {0.18f, 0.16f, -0.6f, -0.1f, 0.96f, -0.12f}};
            case THRUST -> new float[][] {{0.44f, -0.3f, -0.36f, -0.12f, 0.1f, -1}, {0.2f, -0.26f, -0.98f, -0.05f, 0.06f, -1}, {0.14f, -0.24f, -1.16f, -0.03f, 0.04f, -1}};
        };
        Pose q = new Pose();
        float s = t * 2;
        int i = s < 1 ? 0 : 1;
        key(p, k[i][0], k[i][1], k[i][2], k[i][3], k[i][4], k[i][5]);
        key(q, k[i + 1][0], k[i + 1][1], k[i + 1][2], k[i + 1][3], k[i + 1][4], k[i + 1][5]);
        p.toward(q, s - i);
        p.edge.set(cut == Cut.THRUST ? -1 : cut.x, cut == Cut.THRUST ? 0.2f : -cut.y, 0);
        return p;
    }

    private static float ease(float t) {
        return t * t * (3 - 2 * t);
    }

    static Pose pose(Fighter f, int hand, float partial, Pose p) {
        rest(f.style, p);
        float breath = Mth.sin((ticks + partial) * 0.07f + hand) * 0.006f;
        p.hand.y += breath;
        if (f.style == RUT && f.sheathAt >= 0) { // tay đặt trên chuôi, kiếm nằm trong vỏ bên hông trái
            Pose q = new Pose();
            float wait = Math.min(1, (ticks + partial - f.sheathAt) / Blade.PATIENCE);
            key(q, -0.1f + 0.05f * wait, -0.44f - 0.05f * wait, -0.74f + 0.06f * wait, -0.86f, -0.34f, 0.38f);
            q.edge.set(0.1f, 1, 0.4f);
            return p.toward(q, ease(Math.min(1, (ticks + partial - f.sheathAt) / 5)));
        }
        if (f.chargeAt >= 0) { // ghì kiếm ra sau vai, rung khi đủ nấc
            Pose q = new Pose();
            float held = ticks + partial - f.chargeAt;
            int level = Blade.level((int) held);
            float shake = level * 0.0035f;
            key(q, 0.68f + Mth.sin(held * 2.7f) * shake, -0.42f + Mth.cos(held * 3.1f) * shake, -0.8f, 0.3f, 0.9f, 0.3f);
            q.edge.set(0, 0.4f, -1);
            return p.toward(q, ease(Math.min(1, held / 8)));
        }
        float guard = ticks + partial - f.guardAt;
        if (guard < 10 && hand == 0) {
            Pose q = new Pose();
            switch (f.guard) {
                case LEFT -> key(q, -0.18f, -0.32f, -0.72f, -0.16f, 0.98f, -0.1f);
                case RIGHT -> key(q, 0.56f, -0.3f, -0.72f, 0.18f, 0.98f, -0.1f);
                case UP -> key(q, 0.5f, 0.06f, -0.74f, -0.98f, 0.14f, -0.1f);
                case DOWN -> key(q, 0.46f, -0.44f, -0.72f, -0.98f, -0.16f, -0.1f);
                default -> key(q, 0.34f, -0.4f, -0.7f, -0.66f, 0.74f, -0.1f);
            }
            q.edge.set(0, 0, -1);
            return p.toward(q, Math.min(1, guard / 1.6f) * (1 - ease(Mth.clamp((guard - 6) / 4, 0, 1))));
        }
        Arm arm = f.arms[hand];
        float age = arm.age(partial), t = age / arm.time;
        if (t >= 1) {
            return p;
        }
        boolean mirrored = hand == 1;
        Cut cut = mirrored ? arm.cut == Cut.LEFT ? Cut.RIGHT : arm.cut == Cut.RIGHT ? Cut.LEFT : arm.cut : arm.cut;
        float heavy = f.style == DAI ? 0.2f : 0.1f, strike = f.style == DAI ? 0.5f : 0.44f;
        if (t < heavy) {
            Pose q = sweep(cut, 0, new Pose());
            return p.set(arm.from).toward(q, ease(t / heavy));
        }
        if (t < strike) {
            float s = (t - heavy) / (strike - heavy);
            return sweep(cut, 1 - (1 - s) * (1 - s), p);
        }
        Pose q = new Pose().set(p);
        sweep(cut, 1, p);
        return p.toward(q, ease((t - strike) / (1 - strike)));
    }

    static void apply(PoseStack pose, Pose p) {
        pose.translate(p.hand.x, p.hand.y, p.hand.z);
        Vector3f y = new Vector3f(p.dir).normalize(), x = new Vector3f(p.edge);
        x.sub(new Vector3f(y).mul(x.dot(y)));
        if (x.lengthSquared() < 1e-5f) {
            x.set(1, 0, 0).sub(new Vector3f(y).mul(y.x));
        }
        x.normalize();
        Vector3f z = new Vector3f(x).cross(y);
        Matrix4f turn = new Matrix4f(x.x, x.y, x.z, 0, y.x, y.y, y.z, 0, z.x, z.y, z.z, 0, 0, 0, 0, 1);
        pose.mulPoseMatrix(turn);
        pose.last().normal().mul(new org.joml.Matrix3f(x.x, x.y, x.z, y.x, y.y, y.z, z.x, z.y, z.z));
    }

    /** Cánh tay của chính người chơi, nắm tay đặt ở {@code hand}, khuỷu hướng về vai. */
    static void arm(LocalPlayer player, PoseStack pose, MultiBufferSource buffers, int light, Vector3f hand, float sink, boolean left) {
        if (!(Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(player) instanceof net.minecraft.client.renderer.entity.player.PlayerRenderer renderer)) {
            return;
        }
        int s = left ? -1 : 1;
        Vector3f y = new Vector3f(hand).sub(0.62f * s, -1.05f, 0.25f).normalize(), x = new Vector3f(1, 0, 0);
        x.sub(new Vector3f(y).mul(x.dot(y))).normalize();
        Vector3f z = new Vector3f(x).cross(y);
        pose.pushPose();
        pose.translate(hand.x, hand.y + sink, hand.z);
        pose.mulPoseMatrix(new Matrix4f(x.x, x.y, x.z, 0, y.x, y.y, y.z, 0, z.x, z.y, z.z, 0, 0, 0, 0, 1));
        pose.last().normal().mul(new org.joml.Matrix3f(x.x, x.y, x.z, y.x, y.y, y.z, z.x, z.y, z.z));
        float thin = Swords.is(player.getMainHandItem()) && Blade.GREAT.equals(Blade.held(player)) ? 0.4f : 0.48f;
        pose.scale(thin, 0.8f, thin);
        pose.translate(s * 0.375, -0.68, 0);
        com.mojang.blaze3d.systems.RenderSystem.setShaderTexture(0, player.getSkinTextureLocation());
        if (left) {
            renderer.renderLeftHand(pose, buffers, light, player);
        } else {
            renderer.renderRightHand(pose, buffers, light, player);
        }
        pose.popPose();
    }

    @SubscribeEvent
    public static void onHand(RenderHandEvent event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !Swords.is(player.getMainHandItem())) {
            return;
        }
        ItemStack stack = player.getMainHandItem();
        int style = Blade.order(Blade.held(player));
        Fighter f = need(player.getId());
        f.style = style;
        f.seen = ticks;
        if (event.getHand() == InteractionHand.OFF_HAND) {
            if (style == SONG || style == DAI || style == RUT) { // hai tay đã bận
                event.setCanceled(true);
            }
            return;
        }
        event.setCanceled(true);
        float partial = event.getPartialTick(), sink = -0.6f * event.getEquipProgress();
        PoseStack pose = event.getPoseStack();
        MultiBufferSource buffers = event.getMultiBufferSource();
        float shine = shine(f, partial), size = style == DAI ? 0.66f : style == SONG ? 0.82f : 0.72f;
        for (int hand = 0; hand < (style == SONG ? 2 : 1); hand++) {
            Pose p = pose(f, hand, partial, new Pose());
            if (hand == 1) {
                p.mirror();
            }
            arm(player, pose, buffers, event.getPackedLight(), new Vector3f(p.dir).normalize().mul(-0.05f).add(p.hand), sink, hand == 1);
            if (style == DAI) { // tay trái nắm dưới chuôi
                Vector3f low = new Vector3f(p.dir).normalize().mul(-0.2f).add(p.hand);
                arm(player, pose, buffers, event.getPackedLight(), low, sink, true);
            }
            pose.pushPose();
            pose.translate(0, sink, 0);
            apply(pose, p);
            pose.scale(size, size, size);
            Swords.draw(stack, pose, buffers, event.getPackedLight(), shine, false);
            if (style == RUT && f.sheathAt >= 0 && ticks + partial - f.sheathAt > 3) {
                Swords.sheath(stack, pose, buffers, event.getPackedLight());
            }
            pose.popPose();
        }
        if (style == RUT && (f.sheathAt < 0 || ticks + partial - f.sheathAt <= 3)) { // vỏ kiếm ở hông trái
            Pose p = new Pose();
            key(p, -0.3f, -0.62f, -0.72f, -0.8f, -0.36f, 0.46f);
            p.edge.set(0.1f, 1, 0.4f);
            arm(player, pose, buffers, event.getPackedLight(), p.hand, sink, true);
            pose.pushPose();
            pose.translate(0, sink, 0);
            apply(pose, p);
            pose.scale(size, size, size);
            Swords.sheath(stack, pose, buffers, event.getPackedLight());
            pose.popPose();
        }
    }
}
