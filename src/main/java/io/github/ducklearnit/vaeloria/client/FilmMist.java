package io.github.ducklearnit.vaeloria.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.story.Films;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Sương trong cutscene: nhiều làn mỏng trôi chồng lên nhau. Vị trí tính thẳng từ giây của cảnh nên tua tới đâu cũng như nhau. */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID, value = Dist.CLIENT)
final class FilmMist {
    private static final ResourceLocation TEXTURE = Vaeloria.id("textures/fx/film_mist.png");

    private FilmMist() {}

    private static float hash(int seed) {
        int h = seed * 0x9E3779B9;
        h ^= h >>> 15;
        h *= 0x85EBCA6B;
        h ^= h >>> 13;
        return (h & 0xFFFFFF) / (float) 0x1000000;
    }

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent event) {
        List<Films.Mist> mists = Film.mists();
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || mists.isEmpty() || !Film.filming()) {
            return;
        }
        float t = Film.seconds(event.getPartialTick());
        Camera camera = event.getCamera();
        Vec3 eye = camera.getPosition();
        Vector3f left = camera.getLeftVector(), up = camera.getUpVector();
        float sky = Minecraft.getInstance().level.getSkyDarken(event.getPartialTick());
        BufferBuilder out = Tesselator.getInstance().getBuilder();
        out.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        Matrix4f m = event.getPoseStack().last().pose();
        int seed = 1;
        for (Films.Mist mist : mists) {
            seed += 1000;
            if (t < mist.from() || t > mist.to()) {
                continue;
            }
            float whole = Mth.clamp(Math.min((t - mist.from()) / 2f, (mist.to() - t) / 1f), 0, 1) * mist.alpha();
            float light = mist.color() < 0 ? 1 : 0.3f + 0.7f * sky; // màu âm: tự sáng
            int r = (int) ((mist.color() >> 16 & 255) * light), g = (int) ((mist.color() >> 8 & 255) * light), b = (int) ((mist.color() & 255) * light);
            for (int i = 0; i < mist.count(); i++) {
                int s = seed + i * 7;
                float u = part(hash(s) + mist.drift()[0] * t / mist.size()[0]), v = part(hash(s + 1) + mist.drift()[1] * t / mist.size()[1]), w = part(hash(s + 2) + mist.drift()[2] * t / mist.size()[2]);
                double x = mist.at()[0] + (u - 0.5) * mist.size()[0] - eye.x, y = mist.at()[1] + (v - 0.5) * mist.size()[1] + Mth.sin(t * 0.5f + i) * 0.15 - eye.y, z = mist.at()[2] + (w - 0.5) * mist.size()[2] - eye.z;
                double far = Math.sqrt(x * x + y * y + z * z);
                float edge = Mth.clamp(Math.min(Math.min(u, 1 - u), Math.min(w, 1 - w)) * 5, 0, 1);
                float size = 1.6f + hash(s + 3) * 2.6f;
                int alpha = (int) (255 * whole * edge * (0.45f + 0.55f * hash(s + 4)) * Mth.clamp((float) (far - 1.2) / 4, 0, 1));
                if (alpha < 3) {
                    continue;
                }
                float turn = hash(s + 5) * 6.28f + t * (hash(s + 6) - 0.5f) * 0.25f, c = Mth.cos(turn) * size, n = Mth.sin(turn) * size;
                float u0 = i % 4 / 4f;
                corner(out, m, x, y, z, left, up, -c + n, (-n - c) * 0.6f, u0, 1, r, g, b, alpha);
                corner(out, m, x, y, z, left, up, c + n, (n - c) * 0.6f, u0 + 0.25f, 1, r, g, b, alpha);
                corner(out, m, x, y, z, left, up, c - n, (n + c) * 0.6f, u0 + 0.25f, 0, r, g, b, alpha);
                corner(out, m, x, y, z, left, up, -c - n, (-n + c) * 0.6f, u0, 0, r, g, b, alpha);
            }
        }
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, TEXTURE);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        BufferUploader.drawWithShader(out.end());
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
    }

    private static float part(double x) {
        return (float) (x - Math.floor(x));
    }

    private static void corner(BufferBuilder out, Matrix4f m, double x, double y, double z, Vector3f left, Vector3f up, float a, float b, float u, float v, int red, int green, int blue, int alpha) {
        out.vertex(m, (float) x - left.x * a + up.x * b, (float) y - left.y * a + up.y * b, (float) z - left.z * a + up.z * b).uv(u, v).color(red, green, blue, alpha).endVertex();
    }
}
