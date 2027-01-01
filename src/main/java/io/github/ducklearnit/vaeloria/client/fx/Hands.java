package io.github.ducklearnit.vaeloria.client.fx;

import static io.github.ducklearnit.vaeloria.client.fx.Bursts.mid;
import static io.github.ducklearnit.vaeloria.client.fx.Bursts.rnd;
import static io.github.ducklearnit.vaeloria.client.fx.Effects.add;
import static io.github.ducklearnit.vaeloria.client.fx.Effects.some;

import io.github.ducklearnit.vaeloria.client.ClientState;
import io.github.ducklearnit.vaeloria.core.Element;
import io.github.ducklearnit.vaeloria.magic.Spell;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Lúc tụ phép: ánh sáng bị hút về đầu trượng khi đang vẽ và khi đang giữ phép chờ phóng. */
public final class Hands {
    private static boolean pen;
    private static Element hue;
    /** Độ sáng của đầu trượng, 0 tới 1, tăng giảm từ từ. */
    private static float glow;
    private static float glowOld;

    private Hands() {}

    /** @param element hệ đang vẽ, null nếu chưa rõ */
    public static void drawing(boolean now, Element element) {
        pen = now;
        hue = element;
    }

    private static float[] at;

    /** Đầu nét đang ở đâu, tính từ giữa nét, từ -1 tới 1. */
    public static void pen(float x, float y) {
        at = new float[] {Mth.clamp(x, -1, 1), Mth.clamp(y, -1, 1)};
    }

    static float[] pen() {
        return pen ? at == null ? new float[2] : at : null;
    }

    public static float glow(float partial) {
        return Mth.lerp(partial, glowOld, glow);
    }

    static boolean firstPerson(Entity who) {
        Minecraft mc = Minecraft.getInstance();
        return who == mc.player && mc.options.getCameraType().isFirstPerson();
    }

    /** Chỗ đầu trượng trong thế giới. */
    static Vec3 tip(Entity who, float partial) {
        if (firstPerson(who)) {
            Vec3 look = who.getViewVector(partial), side = look.cross(new Vec3(0, 1, 0)).normalize(), up = side.cross(look);
            float[] at = pen() == null ? new float[2] : pen(); // đầu trượng đi theo nét
            return who.getEyePosition(partial).add(look.scale(0.95)).add(side.scale(0.5 + 0.2 * at[0])).add(up.scale(0.02 + 0.08 * at[1]));
        }
        float yaw = (who instanceof LivingEntity living ? Mth.lerp(partial, living.yBodyRotO, living.yBodyRot) : who.getYRot()) * Mth.DEG_TO_RAD;
        double sin = Mth.sin(yaw), cos = Mth.cos(yaw);
        return who.getPosition(partial).add(-cos * 0.56 - sin * 0.42, 2.0, -sin * 0.56 + cos * 0.42);
    }

    static void tick(LocalPlayer player) {
        glowOld = glow;
        if (player == null) {
            return;
        }
        Spell spell = Spell.ALL.get(ClientState.ready);
        boolean partly = !ClientState.glyphs.isEmpty();
        float want = spell != null ? 1 : pen ? 0.75f : partly ? 0.45f : 0;
        glow += (want - glow) * (want > glow ? 0.22f : 0.1f);
        if (want == 0) {
            return;
        }
        Element one = spell != null ? spell.element() : partly ? Element.of(ClientState.glyphs.get(0).id()) : hue == null ? Element.LIGHT : hue, two = spell == null ? null : spell.other();
        Vec3 tip = tip(player, 1);
        float far = firstPerson(player) ? 0.34f : 0.9f;
        for (int i = some(pen ? 1.4f : spell != null ? 0.7f : 0.25f); i > 0; i--) {
            Palette p = Palette.of(Shows.either(one, two));
            float a = rnd() * Mth.TWO_PI, h = mid(1), q = Mth.sqrt(1 - h * h) * far;
            Mote mote = new Mote(rnd() < 0.3f ? Sprite.GLINT : Sprite.EMBER, Mote.Law.GATHER, tip.x + Mth.cos(a) * q, tip.y + h * far, tip.z + Mth.sin(a) * q, mid(0.02f), mid(0.02f), mid(0.02f), 12 + Effects.RANDOM.nextInt(8), far * (0.06f + rnd() * 0.06f), p.main, p.hot)
                    .look(0.9f, 0, 0.8f).shape(0.3f, 1, false).around(tip.x, tip.y, tip.z);
            add(mote);
        }
    }

    /** Nét mà quái pháp sư đang vẽ: vòng phép sau lưng nét, nét sáng dần theo tay, đầu nét có đốm sáng. */
    public static void enemy(net.minecraft.world.phys.Vec3 at, Element element, float done, float time) {
        Brush b = Effects.brush();
        Palette p = Palette.of(element);
        double[] shape = io.github.ducklearnit.vaeloria.core.Glyph.valueOf(element.name()).shape();
        float size = (float) Math.min(1.5, 0.5 + b.distance(at.x, at.y, at.z) * 0.055), in = Mth.clamp(time / 5, 0, 1);
        b.circle(at.x, at.y, at.z, b.right, b.up, size * 1.5f, element, null, 0.55f * in, in, time * 2);
        double total = 0, drawn = 0;
        for (int i = 2; i < shape.length; i += 2) {
            total += Math.hypot(shape[i] - shape[i - 2], shape[i + 1] - shape[i - 1]);
        }
        b.solid = 0.7f;
        net.minecraft.world.phys.Vec3 tip = null;
        for (int i = 2; i < shape.length; i += 2) {
            double leg = Math.hypot(shape[i] - shape[i - 2], shape[i + 1] - shape[i - 1]), part = Math.min(1, (total * done - drawn) / Math.max(1e-6, leg));
            if (part <= 0) {
                break;
            }
            net.minecraft.world.phys.Vec3 from = on(b, at, shape[i - 2], shape[i - 1], size);
            tip = on(b, at, shape[i - 2] + (shape[i] - shape[i - 2]) * part, shape[i - 1] + (shape[i + 1] - shape[i - 1]) * part, size);
            b.beam(Brush.SOFT, from, tip, 0.2f * size, p.deep, 0.9f, 0, 0.2f, 0);
            b.beam(Brush.BEAM, from, tip, 0.11f * size, p.main, 1, 0, 0.2f, 0.9f);
            drawn += leg;
        }
        b.solid = 0;
        if (tip != null) {
            b.glow(tip.x, tip.y, tip.z, 0.4f * size, p.hot, 1);
        }
    }

    private static net.minecraft.world.phys.Vec3 on(Brush b, net.minecraft.world.phys.Vec3 at, double u, double v, float size) {
        return at.add((b.right.x * u - b.up.x * v) * size, (b.right.y * u - b.up.y * v) * size, (b.right.z * u - b.up.z * v) * size);
    }
}
