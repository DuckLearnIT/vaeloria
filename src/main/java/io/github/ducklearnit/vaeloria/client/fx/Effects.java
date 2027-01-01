package io.github.ducklearnit.vaeloria.client.fx;

import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.core.Element;
import io.github.ducklearnit.vaeloria.magic.Fx;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Sân khấu của mọi hiệu ứng phép: giữ các mảnh đang bay, các màn đang diễn, và vẽ tất cả trong một lần mỗi khung hình. */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID, value = Dist.CLIENT)
public final class Effects {
    static final RandomSource RANDOM = RandomSource.create();
    private static final Brush BRUSH = new Brush();
    private static final List<Mote> MOTES = new ArrayList<>();
    private static final List<Mote> SOLIDS = new ArrayList<>();
    private static final List<Live> LIVES = new ArrayList<>();
    private static float shake;
    private static float flash;
    private static int flashColor;
    private static Object world;

    private Effects() {}

    @Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    static final class Setup {
        private Setup() {}

        @SubscribeEvent
        public static void onShaders(RegisterShadersEvent event) throws IOException {
            event.registerShader(new ShaderInstance(event.getResourceProvider(), Vaeloria.id("fx"), com.mojang.blaze3d.vertex.DefaultVertexFormat.PARTICLE), done -> Brush.shader = done);
        }
    }

    // ---- mức hiệu ứng

    /** Phần mảnh bay giữ lại theo mức người chơi chọn. */
    static float density() {
        return switch (FxConfig.level()) {
            case 0 -> 0.3f;
            case 1 -> 0.65f;
            default -> 1;
        };
    }

    private static int cap() {
        return switch (FxConfig.level()) {
            case 0 -> 350;
            case 1 -> 900;
            default -> 1800;
        };
    }

    public static int motes() {
        return MOTES.size();
    }

    public static int quads() {
        return BRUSH.lastQuads;
    }

    static void add(Mote mote) {
        int n = MOTES.size(), cap = cap();
        if (n < cap && (n < cap * 0.7 || RANDOM.nextBoolean())) {
            MOTES.add(mote);
        }
    }

    static void add(Live live) {
        if (LIVES.size() < 160) {
            LIVES.add(live);
        }
    }

    /** Số mảnh thật sự thả ra khi muốn có {@code n} mảnh. */
    static int some(float n) {
        float k = n * density() * Auras.share();
        return (int) k + (RANDOM.nextFloat() < k - (int) k ? 1 : 0);
    }

    static void shake(Vec3 at, float power) {
        Minecraft mc = Minecraft.getInstance();
        if (FxConfig.shake() && mc.player != null) {
            shake = Math.min(1.6f, Math.max(shake, power * (float) Mth.clamp(1.2 - at.distanceTo(mc.player.position()) / 22, 0, 1)));
        }
    }

    static void flash(Vec3 at, int color, float power) {
        Minecraft mc = Minecraft.getInstance();
        if (FxConfig.flash() && mc.player != null) {
            float now = power * (float) Mth.clamp(1.2 - at.distanceTo(mc.player.position()) / 20, 0, 1);
            if (now > flash) {
                flash = now;
                flashColor = color;
            }
        }
    }

    /** Độ sáng còn lại của cú chớp, và màu của nó, cho lớp phủ trên màn hình. */
    public static int flashColor() {
        return (int) (Mth.clamp(flash, 0, 1) * 90) << 24 | flashColor;
    }

    // ---- nhận lệnh từ máy chủ

    private static Element element(byte id) {
        return id < 0 ? null : Element.values()[id];
    }

    public static void show(VaeloriaNetwork.Show show) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        Element one = element(show.one()), two = element(show.two());
        Entity entity = show.entity() < 0 ? null : mc.level.getEntity(show.entity());
        one = one == null ? Element.LIGHT : one;
        switch (Fx.Kind.values()[show.kind()]) {
            case BURST -> {
                Bursts.burst(one, show.at(), show.size(), 1);
                if (two != null) {
                    Bursts.burst(two, show.at(), show.size() * 0.85f, 0.6f);
                }
            }
            case HIT -> Bursts.hit(two == null || RANDOM.nextBoolean() ? one : two, show.at(), show.size());
            case LINE -> Shows.line(one, two, show.at(), show.to(), show.size());
            case FRONT -> Shows.front(one, two, show.at(), show.to().subtract(show.at()), show.size(), show.time());
            case STRIKE -> Shows.strike(one, two, show.at(), show.size());
            case CAST -> Shows.cast(one, two, entity, show.to().subtract(show.at()), show.size());
            case TRAIL -> Shows.trail(one, two, entity, show.time());
            case PUFF -> Bursts.puff(one, show.at(), show.size());
            case ERUPT -> Shows.erupt(one, two, show.at(), show.size());
            case FIZZLE -> Bursts.fizzle(one, show.at());
            case SPARK -> Steel.spark(show.at(), show.to().subtract(show.at()), show.size(), show.time());
            case GUARD -> Steel.guard(show.at(), show.size(), show.time() == 1);
            case STEP -> Steel.step(show.at(), show.to().subtract(show.at()));
            case QUAKE -> Steel.quake(show.at(), show.size());
            case CRESCENT -> Steel.crescent(show.at(), show.to(), show.time());
            case RIFT -> Steel.rift(show.at(), show.to(), show.time());
            case LINES -> Steel.lines(show.at(), show.size(), show.time(), show.to());
            case GHOST -> Steel.ghost(entity, show.at(), show.to().subtract(show.at()), show.time());
            case CLAW -> Steel.claw(entity, show.time(), show.size());
            case SHAFT -> Barbs.hit(show.at(), show.to().subtract(show.at()), show.size(), show.time() & 15, show.time() >> 4);
            case TETHER -> Barbs.tether(show.at(), show.to(), entity, show.two() < 0 && show.one() == Element.LIGHT.ordinal(), show.size(), show.time());
            case SMOKE -> Barbs.smoke(show.at(), show.size(), show.time());
            case SPLAT -> Barbs.splat(one, show.at(), show.size(), show.time());
            case CHIME -> Barbs.chime(show.at(), show.size());
            case BLAST -> Barbs.blast(show.at(), show.size());
            case SWALLOWS -> Barbs.swallows(entity, show.size(), show.time());
            case NET -> Barbs.net(show.at(), show.size(), show.time());
            case CLANG -> Irons.clang(one, show.one() >= 0, show.at(), show.to(), show.size(), show.time());
            case THUD -> Irons.thud(show.at(), show.to(), show.size());
            case FORGE -> Irons.forge(show.at(), show.size());
            case WALL -> Irons.wall(show.at(), show.to().subtract(show.at()), show.size(), show.time());
            case THROW -> Irons.fly(show.at(), show.to(), Math.round(show.size()), show.time(), entity);
            case SANDEYE -> Irons.sandeye(entity, show.at(), show.size(), show.time());
            case SWELL -> Irons.swell(show.at(), show.to().subtract(show.at()), show.size(), show.time() / 10f);
            case CLASH -> Shows.clash(one, two == null ? one : two, show.at(), show.size());
        }
    }

    // ---- nhịp

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || mc.isPaused()) {
            return;
        }
        if (mc.level != world) {
            world = mc.level;
            MOTES.clear();
            LIVES.clear();
        }
        if (mc.level == null) {
            return;
        }
        shake = shake < 0.02f ? 0 : shake * 0.82f;
        flash = flash < 0.03f ? 0 : flash * 0.62f;
        for (int i = LIVES.size() - 1; i >= 0; i--) {
            Live live = LIVES.get(i);
            if (++live.age >= live.life) {
                LIVES.remove(i);
            } else {
                live.tick();
            }
        }
        for (int i = MOTES.size() - 1; i >= 0; i--) {
            if (!MOTES.get(i).tick()) { // đổi chỗ với phần tử cuối cho nhanh
                int last = MOTES.size() - 1;
                MOTES.set(i, MOTES.get(last));
                MOTES.remove(last);
            }
        }
        Hands.tick(mc.player);
        Swings.tick();
    }

    private static java.util.function.Consumer<Vec3> ground = camera -> {};

    /** Thứ nằm bẹp trên mặt đất, vẽ trước mọi hiệu ứng khác. */
    public static void onGround(java.util.function.Consumer<Vec3> draw) {
        ground = draw;
    }

    /** Một dấu chân in trên đất; {@code lit} là đang được nhìn kỹ. */
    public static void footprint(io.github.ducklearnit.vaeloria.combat.Tracks.Foot foot, Vec3 at, float way, boolean right, float size, float alpha, float lit) {
        Sprite sprite = switch (foot) {
            case HOOF -> Sprite.HOOF;
            case PAW -> Sprite.PAW;
            case BOOT -> Sprite.BOOT;
            case SLIME -> Sprite.SLIME;
        };
        double c = Math.cos(way) * size, s = Math.sin(way) * size, side = right ? 1 : -1;
        BRUSH.plane(sprite, at.x, at.y, at.z, -s * side, 0, c * side, c, 0, s, lit > 0 ? 0x6A4E22 : 0x140D07, 0.9f * alpha, 0, 1, 0);
        if (lit > 0) {
            BRUSH.plane(Sprite.RING, at.x, at.y + 0.01, at.z, -s * 1.7, 0, c * 1.7, c * 1.7, 0, s * 1.7, 0xFFE0A0, 0.5f * lit, 0, 0, 0.2f);
        }
    }

    /** Bút của khung hình này, cho các bộ vẽ thực thể dùng trước khi khung hình khép lại. */
    public static Brush brush() {
        BRUSH.begin();
        return BRUSH;
    }

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            return;
        }
        float partial = event.getPartialTick();
        BRUSH.begin();
        ground.accept(event.getCamera().getPosition());
        for (Live live : LIVES) {
            live.draw(BRUSH, live.age + partial, Math.min(1, (live.age + partial) / live.life));
        }
        SOLIDS.clear();
        for (Mote mote : MOTES) {
            if (mote.solid > 0.5f) {
                SOLIDS.add(mote);
            } else {
                mote.draw(BRUSH, partial);
            }
        }
        SOLIDS.sort(java.util.Comparator.comparingDouble(m -> -BRUSH.distance(m.x, m.y, m.z))); // xa vẽ trước
        for (Mote mote : SOLIDS) {
            mote.draw(BRUSH, partial);
        }
        BRUSH.flush(event.getPoseStack());
    }

    @SubscribeEvent
    public static void onCamera(ViewportEvent.ComputeCameraAngles event) {
        if (shake > 0) {
            double now = System.nanoTime() / 1e9;
            event.setPitch(event.getPitch() + (float) Math.sin(now * 61) * shake * 0.55f);
            event.setYaw(event.getYaw() + (float) Math.sin(now * 47 + 1) * shake * 0.45f);
            event.setRoll(event.getRoll() + (float) Math.sin(now * 53 + 2) * shake * 0.7f);
        }
    }
}
