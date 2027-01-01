package io.github.ducklearnit.vaeloria.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import io.github.ducklearnit.vaeloria.npc.NpcData;
import io.github.ducklearnit.vaeloria.story.Flags;
import io.github.ducklearnit.vaeloria.story.Interacts;
import io.github.ducklearnit.vaeloria.world.WorldMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Phần nhìn của cốt truyện: phụ đề, lời nhắc chạm, đèn trời bay lên rồi rơi, sương Tĩnh Miên, rung màn hình. */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID, value = Dist.CLIENT)
final class Stage {
    private record Line(String who, String text, int ticks) {}

    private static final class SkyLantern {
        double x, y, z, drift, speed, sway, ground;
        int wait;
        double fall;
        float size, spin;
    }

    private static final List<Line> LINES = new ArrayList<>();
    private static final List<SkyLantern> LANTERNS = new ArrayList<>();
    private static int lineAge;
    private static Line title;
    private static int titleAge;
    private static int shake;
    private static int fadeAge = -1;
    private static int fadeLength;
    private static float mist;
    private static float mistOld;
    private static float dark;
    private static boolean falling;
    private static int fallAge;
    private static Interacts.Prompt prompt;
    private static Object world;

    private Stage() {}

    static void cue(VaeloriaNetwork.Cue cue) {
        if (Film.cue(cue)) {
            return;
        }
        switch (cue.kind()) {
            case "sub" -> LINES.add(new Line(cue.who(), cue.text(), cue.value()));
            case "title" -> {
                title = new Line(cue.who(), cue.text(), cue.value());
                titleAge = 0;
            }
            case "shake" -> shake = cue.value();
            case "fade" -> {
                fadeAge = 0;
                fadeLength = cue.value();
            }
            case "hush" -> {
                LINES.clear();
                lineAge = 0;
            }
            default -> { }
        }
    }

    static boolean prompting() {
        return prompt != null;
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (event.phase != TickEvent.Phase.END || player == null || mc.level == null) {
            return;
        }
        if (world != mc.level) {
            world = mc.level;
            LINES.clear();
            LANTERNS.clear();
            title = null;
            fadeAge = -1;
            lineAge = 0;
        }
        if (mc.isPaused()) {
            return;
        }
        if (!LINES.isEmpty() && ++lineAge > LINES.get(0).ticks) {
            LINES.remove(0);
            lineAge = 0;
        }
        titleAge++;
        shake = Math.max(0, shake - 1);
        if (fadeAge >= 0 && ++fadeAge > fadeLength) {
            fadeAge = -1;
        }
        prompt = mc.screen != null || player.isSpectator() || player.isPassenger() ? null
                : Interacts.aim(ClientState.DATA, Flags.world(mc.level, ClientState::world), player.getEyePosition(), player.getLookAngle());
        fog(mc, player);
        lanterns(player);
        motes(mc, player);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onUse(InputEvent.InteractionKeyMappingTriggered event) {
        if (event.isUseItem() && prompt != null) {
            event.setCanceled(true);
            event.setSwingHand(true);
            if (event.getHand() == net.minecraft.world.InteractionHand.MAIN_HAND) {
                VaeloriaNetwork.sendToServer(new VaeloriaNetwork.Request("touch", prompt.id()));
            }
        } else if (event.isUseItem()) {
            talkPastGrass(event);
        }
    }

    /** Người ngồi thấp sau bụi cỏ hay mép bàn vẫn bắt chuyện được nếu nhìn gần trúng họ. */
    private static void talkPastGrass(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null || mc.gameMode == null || mc.hitResult instanceof net.minecraft.world.phys.EntityHitResult) {
            return;
        }
        Vec3 eye = player.getEyePosition(), end = eye.add(player.getLookAngle().scale(4));
        io.github.ducklearnit.vaeloria.npc.NpcEntity near = null;
        double best = 4;
        for (var npc : mc.level.getEntitiesOfClass(io.github.ducklearnit.vaeloria.npc.NpcEntity.class, player.getBoundingBox().inflate(4))) {
            var hit = npc.getBoundingBox().inflate(0.35).clip(eye, end);
            if (hit.isPresent() && hit.get().distanceTo(eye) < best && player.hasLineOfSight(npc)) {
                near = npc;
                best = hit.get().distanceTo(eye);
            }
        }
        if (near != null) {
            event.setCanceled(true);
            event.setSwingHand(false);
            if (event.getHand() == net.minecraft.world.InteractionHand.MAIN_HAND) {
                mc.gameMode.interact(player, near, event.getHand());
            }
        }
    }

    // ---- sương ----

    private static void fog(Minecraft mc, LocalPlayer player) {
        float want = 0;
        dark = 0;
        Vec3 plaza = NpcData.position("lantern_tree"), well = NpcData.position("gieng_co"), forge = NpcData.position("lo_ren");
        if (plaza != null && ClientState.world("mist")) {
            double far = Math.hypot(player.getX() - plaza.x, player.getZ() - plaza.z);
            want = (float) Mth.clamp(1 - (far - 120) / 60, 0, 1);
            if (forge != null && forge.distanceTo(player.position()) < 5) {
                want *= 0.45f; // lửa lò đẩy sương lùi hai bước
            }
        } else if (well != null && ClientState.world("morning") && !ClientState.world("w1")) {
            double far = Math.hypot(player.getX() - well.x, player.getZ() - well.z);
            want = (float) Mth.clamp(1 - (far - 14) / 34, 0, 0.55);
        }
        Vec3 deep = NpcData.position("ham3");
        if (deep != null && player.getY() < 66 && Math.hypot(player.getX() - deep.x, player.getZ() - deep.z) < 75) {
            dark = 1;
            want = ClientState.world("w1") ? 0.12f : 0.4f;
        }
        if (Film.filming()) {
            want *= 0.45f; // trong cutscene đã có sương tự vẽ, màn sương của thế giới chỉ làm nền
        }
        mistOld = mist;
        mist += (want - mist) * (Film.filming() ? 0.2f : 0.025f);
    }

    private static float mist(double partial) {
        return Mth.lerp((float) partial, mistOld, mist);
    }

    @SubscribeEvent
    public static void onFog(ViewportEvent.RenderFog event) {
        float m = mist(event.getPartialTick());
        if (m > 0.01f && event.getType() == net.minecraft.world.level.material.FogType.NONE) {
            float t = (float) Math.sqrt(m);
            event.setFarPlaneDistance(Mth.lerp(t, event.getFarPlaneDistance(), 24));
            event.setNearPlaneDistance(Mth.lerp(t, event.getNearPlaneDistance(), 0.5f));
            event.setFogShape(com.mojang.blaze3d.shaders.FogShape.SPHERE);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onFogColor(ViewportEvent.ComputeFogColor event) {
        float m = Mth.clamp(mist(event.getPartialTick()) * 1.6f, 0, 1);
        if (m > 0.01f) {
            Minecraft mc = Minecraft.getInstance();
            float day = Mth.clamp(Mth.cos(mc.level.getTimeOfDay(1) * Mth.TWO_PI) * 2 + 0.5f, 0, 1);
            float light = dark > 0 ? 0.16f : (Film.filming() ? 0.2f : 0.34f) + 0.42f * day;
            event.setRed(Mth.lerp(m, event.getRed(), light * 0.92f));
            event.setGreen(Mth.lerp(m, event.getGreen(), light * 0.98f));
            event.setBlue(Mth.lerp(m, event.getBlue(), light * 1.06f));
        }
    }

    @SubscribeEvent
    public static void onCamera(ViewportEvent.ComputeCameraAngles event) {
        if (shake > 0) {
            float power = Math.min(1, shake / 30f) * 0.9f, t = (float) (shake - event.getPartialTick());
            event.setPitch(event.getPitch() + Mth.sin(t * 1.9f) * power);
            event.setRoll(event.getRoll() + Mth.sin(t * 1.3f) * power);
        }
    }

    /** Hạt nhỏ quanh người: vệt sương, tro, đom đóm chiều hội, mạch sáng dưới hầm. */
    private static void motes(Minecraft mc, LocalPlayer player) {
        var random = mc.level.random;
        if (mist > 0.25f && player.tickCount % 2 == 0 && !Film.filming()) {
            mc.level.addParticle(dark > 0 ? ParticleTypes.ASH : ParticleTypes.CLOUD, player.getX() + random.nextGaussian() * 9, player.getY() + random.nextDouble() * 3, player.getZ() + random.nextGaussian() * 9, 0.02, 0, 0.01);
        }
        Vec3 vein = NpcData.position("fx_vein");
        if (vein != null && vein.distanceToSqr(player.position()) < 40 * 40) {
            boolean clean = ClientState.world("w1");
            var dust = new DustParticleOptions(clean ? new Vector3f(0.45f, 0.9f, 0.95f) : new Vector3f(0.55f, 0.6f, 0.68f), 1.2f);
            for (int i = 0; i < 2; i++) {
                mc.level.addParticle(dust, vein.x + random.nextGaussian() * 1.4, vein.y + random.nextDouble() * 5, vein.z + random.nextGaussian() * 1.4, 0, clean ? 0.06 : 0.01, 0);
            }
        }
    }

    // ---- đèn trời ----

    private static void lanterns(LocalPlayer player) {
        boolean rise = ClientState.world("den_bay"), fall = ClientState.world("den_roi");
        if (!rise && !fall) {
            LANTERNS.clear();
            return;
        }
        Vec3 plaza = NpcData.position("lantern_tree");
        if (LANTERNS.isEmpty() && plaza != null) {
            Random random = new Random(402);
            for (int i = 0; i < 300; i++) {
                SkyLantern lantern = new SkyLantern();
                double a = random.nextDouble() * Math.PI * 2, r = i == 0 ? 0 : 3 + Math.sqrt(random.nextDouble()) * 62;
                lantern.x = plaza.x + Math.cos(a) * r;
                lantern.z = plaza.z + Math.sin(a) * r;
                lantern.ground = WorldMap.get().height((int) Math.floor(lantern.x), (int) Math.floor(lantern.z)) + 1;
                lantern.y = Math.max(lantern.ground, 65) + 1.6;
                lantern.wait = fall ? 0 : i == 0 ? 0 : 40 + (int) (Math.pow(random.nextDouble(), 0.8) * 200);
                lantern.speed = 0.045 + random.nextDouble() * 0.05;
                lantern.sway = random.nextDouble() * 6.28;
                lantern.drift = 0.006 + random.nextDouble() * 0.012;
                lantern.size = 0.32f + random.nextFloat() * 0.14f;
                if (fall) {
                    lantern.y += 20 + random.nextDouble() * 30;
                }
                LANTERNS.add(lantern);
            }
        }
        if (fall != falling) {
            falling = fall;
            fallAge = 0;
        }
        fallAge++;
        for (SkyLantern lantern : LANTERNS) {
            lantern.spin += 0.01f;
            if (!fall) {
                if (lantern.wait-- <= 0) {
                    lantern.y += lantern.speed;
                    lantern.x += lantern.drift + Math.sin(lantern.sway + lantern.y * 0.2) * 0.012;
                    lantern.z += Math.cos(lantern.sway + lantern.y * 0.17) * 0.012;
                }
            } else if (lantern.wait < 0 && fallAge > (lantern.sway * 9)) {
                double floor = lantern.ground + lantern.size * 0.5;
                if (lantern.y > floor) {
                    lantern.fall = Math.min(0.22, lantern.fall + 0.004);
                    lantern.y = Math.max(floor, lantern.y - lantern.fall);
                    lantern.x += Math.sin(lantern.sway + lantern.y * 0.5) * 0.03;
                    lantern.z += Math.cos(lantern.sway + lantern.y * 0.4) * 0.03;
                }
            }
        }
    }

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || LANTERNS.isEmpty()) {
            return;
        }
        Vec3 camera = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        BufferBuilder out = Tesselator.getInstance().getBuilder();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.enableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        out.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        float dim = 1 - 0.75f * mist;
        for (SkyLantern lantern : LANTERNS) {
            double dx = lantern.x - camera.x, dy = lantern.y - camera.y, dz = lantern.z - camera.z, far = dx * dx + dy * dy + dz * dz;
            if (lantern.wait > 0 || mist > 0.3f && far > 26 * 26 || far > 190 * 190) {
                continue;
            }
            boolean dead = falling && fallAge > lantern.sway * 9;
            float flick = 0.88f + 0.12f * Mth.sin((float) lantern.sway * 20 + lantern.spin * 30);
            pose.pushPose();
            pose.translate(dx, dy, dz);
            pose.mulPose(com.mojang.math.Axis.YP.rotation(lantern.spin + (float) lantern.sway));
            if (dead) {
                pose.mulPose(com.mojang.math.Axis.ZP.rotation(Mth.sin(lantern.spin * 5) * 0.5f));
            }
            Matrix4f m = pose.last().pose();
            float s = lantern.size, h = s * 1.5f, w = s * 0.78f;
            int top = dead ? 0xFF1A1716 : rgb(255 * flick, 176 * flick, 84 * flick, dim), low = dead ? 0xFF2A1A14 : rgb(255, 226 * flick, 150 * flick, dim);
            for (int i = 0; i < 4; i++) {
                float[] a = corner(i), b = corner(i + 1);
                quad(out, m, a[0] * w, 0, a[1] * w, b[0] * w, 0, b[1] * w, b[0] * s, h, b[1] * s, a[0] * s, h, a[1] * s, low, top);
            }
            int lid = dead ? 0xFF100E0E : rgb(226 * flick, 130 * flick, 60 * flick, dim);
            quad(out, m, -s, h, -s, s, h, -s, s, h, s, -s, h, s, lid, lid);
            if (!dead && far > 6 * 6) { // quầng sáng quanh đèn, luôn quay về mắt
                pose.popPose();
                pose.pushPose();
                pose.translate(dx, dy + h / 2, dz);
                pose.mulPose(Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation());
                Matrix4f g = pose.last().pose();
                for (int k = 1; k <= 3; k++) {
                    float r = s * (1.1f + k * 0.55f);
                    int glow = 0xFFB050 | (int) (26 * dim * flick) << 24;
                    quad(out, g, -r, -r, 0, r, -r, 0, r, r, 0, -r, r, 0, glow, glow);
                }
            }
            pose.popPose();
        }
        BufferUploader.drawWithShader(out.end());
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    private static float[] corner(int i) {
        return new float[] {(i & 3) == 0 || (i & 3) == 3 ? -1 : 1, (i & 3) < 2 ? -1 : 1};
    }

    private static int rgb(float r, float g, float b, float dim) {
        return 0xFF000000 | (int) (r * dim) << 16 | (int) (g * dim) << 8 | (int) (b * dim);
    }

    private static void quad(BufferBuilder out, Matrix4f m, float x0, float y0, float z0, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, int low, int top) {
        out.vertex(m, x0, y0, z0).color(low).endVertex();
        out.vertex(m, x1, y1, z1).color(low).endVertex();
        out.vertex(m, x2, y2, z2).color(top).endVertex();
        out.vertex(m, x3, y3, z3).color(top).endVertex();
    }

    // ---- lớp phủ ----

    /** Màn sương và màn tối của thế giới, nằm dưới khung phim. */
    static void filmUnder(GuiGraphics g, int width, int height, float partial) {
        if (mist > 0.02f && dark == 0) {
            g.fill(0, 0, width, height, (int) (30 * mist) << 24 | 0xAAB4C0);
        }
        if (fadeAge >= 0) {
            float t = (fadeAge + partial) / fadeLength;
            float alpha = Mth.clamp(Math.min(t * 4, (1 - t) * 3.2f), 0, 1);
            g.flush(); // chữ của giao diện phải nằm dưới màn đen
            g.fill(0, 0, width, height, (int) (alpha * 255) << 24);
        }
    }

    /** Lời thoại nằm gọn trong dải đen dưới, tên cảnh ở góc trái. */
    static void filmText(GuiGraphics g, Font font, int width, int height, int bar, float partial) {
        if (title != null && titleAge < title.ticks) {
            float t = Math.min((titleAge + partial) / 20f, (title.ticks - titleAge - partial) / 20f);
            int alpha = Mth.clamp((int) (t * 255), 5, 255) << 24, x = Math.round(width * 0.06f), y = height - bar - 46;
            g.fill(x - 8, y - 2, x - 7, y + 32, 0xE0B563 | alpha);
            g.drawString(font, title.who, x, y, 0xE0B563 | alpha);
            g.pose().pushPose();
            g.pose().translate(x, y + 13, 0);
            g.pose().scale(2, 2, 1);
            g.drawString(font, title.text, 0, 0, 0xF6EEDD | alpha);
            g.pose().popPose();
        }
        if (!LINES.isEmpty()) {
            Line line = LINES.get(0);
            int alpha = Mth.clamp((int) (Math.min((lineAge + partial) / 5f, (line.ticks - lineAge - partial) / 6f) * 255), 5, 255) << 24;
            List<FormattedCharSequence> rows = font.split(Component.literal(line.text), Math.min(440, width - 80));
            int head = line.who.isEmpty() ? 0 : 12, tall = head + rows.size() * 11, y = height - bar + Math.max(3, (bar - tall) / 2);
            if (head > 0) {
                Ui.centered(g, font, line.who, width / 2, y, 0xE0B563 | alpha);
            }
            for (int i = 0; i < rows.size(); i++) {
                g.drawString(font, rows.get(i), (width - font.width(rows.get(i))) / 2, y + head + i * 11, 0xF6EEDD | alpha);
            }
        }
    }

    static void render(GuiGraphics g, Font font, int width, int height, float partial) {
        if (mist > 0.02f && dark == 0) {
            g.fill(0, 0, width, height, (int) (46 * mist) << 24 | 0xAAB4C0);
        }
        if (fadeAge >= 0) {
            float t = (fadeAge + partial) / fadeLength;
            float alpha = Mth.clamp(Math.min(t * 4, (1 - t) * 3.2f), 0, 1);
            g.flush(); // chữ của giao diện phải nằm dưới màn đen
            g.fill(0, 0, width, height, (int) (alpha * 255) << 24);
        }
        if (title != null && titleAge < title.ticks) {
            float t = Math.min(titleAge / 20f, (title.ticks - titleAge) / 20f);
            int alpha = Mth.clamp((int) (t * 255), 5, 255) << 24;
            g.pose().pushPose();
            g.pose().translate(width / 2f, height * 0.3f, 0);
            g.pose().scale(2.2f, 2.2f, 1);
            g.drawString(font, title.text, -font.width(title.text) / 2, 0, 0xF2E3C0 | alpha);
            g.pose().popPose();
            Ui.centered(g, font, title.who, width / 2, (int) (height * 0.3f) - 14, 0xE0B563 | alpha);
        }
        if (!LINES.isEmpty()) {
            Line line = LINES.get(0);
            float t = Math.min(lineAge / 5f, (line.ticks - lineAge) / 6f);
            int alpha = Mth.clamp((int) (t * 255), 5, 255);
            List<FormattedCharSequence> rows = font.split(Component.literal(line.text), Math.min(330, width - 60));
            int wide = rows.stream().mapToInt(font::width).max().orElse(0), y = height - 74 - rows.size() * 11;
            int head = line.who.isEmpty() ? 0 : 12;
            g.fill(width / 2 - wide / 2 - 9, y - head - 5, width / 2 + wide / 2 + 9, y + rows.size() * 11 + 3, alpha * 150 / 255 << 24 | 0x0B0D12);
            if (head > 0) {
                Ui.centered(g, font, line.who, width / 2, y - head, 0xE0B563 | alpha << 24);
            }
            for (int i = 0; i < rows.size(); i++) {
                g.drawString(font, rows.get(i), width / 2 - font.width(rows.get(i)) / 2, y + i * 11, 0xF6EEDD | alpha << 24);
            }
        }
        if (prompt != null) {
            String text = prompt.text();
            int wide = Math.min(260, font.width(text)), x = width / 2 + 14, y = height / 2 + 10;
            text = font.plainSubstrByWidth(text, 260);
            g.fillGradient(x, y - 4, x + wide + 24, y + 12, 0xD0191C24, 0xD0101218);
            g.fill(x, y - 4, x + 1, y + 12, Ui.GOLD);
            // hình con chuột, nút phải sáng
            g.fill(x + 6, y - 1, x + 14, y + 9, 0xFFCFC6B2);
            g.fill(x + 7, y, x + 13, y + 8, 0xFF23262E);
            g.fill(x + 10, y, x + 13, y + 4, Ui.GOLD);
            g.drawString(font, text, x + 19, y, Ui.INK);
        }
    }
}
