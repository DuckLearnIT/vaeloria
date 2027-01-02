package io.github.ducklearnit.vaeloria.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.github.ducklearnit.vaeloria.block.WheelBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import org.joml.Matrix4f;

/** Guồng nước và cánh quạt gió quay thật, dựng từ các thanh gỗ. */
final class WheelRenderer implements BlockEntityRenderer<WheelBlock.Hub> {
    private static final int PADDLES = 14;

    WheelRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public int getViewDistance() {
        return 160;
    }

    @Override
    public boolean shouldRenderOffScreen(WheelBlock.Hub hub) {
        return true;
    }

    private static TextureAtlasSprite sprite(String id) {
        return Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(ResourceLocation.parse("block/" + id));
    }

    @Override
    public void render(WheelBlock.Hub hub, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        var state = hub.getBlockState();
        if (!(state.getBlock() instanceof WheelBlock block) || hub.getLevel() == null) {
            return;
        }
        long now = System.nanoTime();
        float dt = hub.lastNanos == 0 ? 0 : Math.min(0.2f, (now - hub.lastNanos) / 1e9f);
        hub.lastNanos = now;
        float want = state.getValue(WheelBlock.TURNING) && !Minecraft.getInstance().isPaused() ? block.water ? 26 : 19 : 0;
        hub.speed += (want - hub.speed) * Math.min(1, dt * 0.6f);
        hub.angle = (hub.angle + hub.speed * dt) % 360;
        if (hub.speed > 1) {
            Ambience.wheel(hub.getBlockPos().getCenter(), block.water, hub.speed);
        }
        int glow = LevelRenderer.getLightColor(hub.getLevel(), hub.getBlockPos().relative(state.getValue(WheelBlock.FACING)));
        VertexConsumer out = buffers.getBuffer(RenderType.cutoutMipped());
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(180 - state.getValue(WheelBlock.FACING).toYRot()));
        pose.mulPose(Axis.ZP.rotationDegrees(hub.angle));
        if (block.water) {
            pose.scale(1.32f, 1.32f, 1.15f);
            water(pose, out, glow);
        } else {
            wind(pose, out, glow);
        }
        pose.popPose();
        if (block.water && hub.speed > 5 && hub.getLevel().random.nextInt(5) == 0) {
            var pos = hub.getBlockPos();
            var random = hub.getLevel().random;
            hub.getLevel().addParticle(ParticleTypes.SPLASH, pos.getX() + 0.5 + random.nextDouble() * 2 - 1, pos.getY() - 2.6, pos.getZ() + 0.5 + random.nextDouble() * 2 - 1, 0, 0.1, 0);
        }
    }

    /** Bánh xe nằm trong mặt phẳng XY, dày theo Z. Bán kính 3,6. */
    private static void water(PoseStack pose, VertexConsumer out, int light) {
        TextureAtlasSprite dark = sprite("stripped_dark_oak_log"), plank = sprite("spruce_planks"), wet = sprite("dark_oak_planks"), iron = sprite("anvil");
        box(pose, out, iron, -0.28f, -0.28f, -1.0f, 0.28f, 0.28f, 1.0f, light);
        for (int side = -1; side <= 1; side += 2) {
            float z = side * 0.62f;
            for (int i = 0; i < PADDLES; i++) {
                pose.pushPose();
                pose.mulPose(Axis.ZP.rotationDegrees(i * 360f / PADDLES));
                box(pose, out, dark, -0.78f, 3.02f, z - 0.09f, 0.78f, 3.3f, z + 0.09f, light);
                if (i % 2 == 0) {
                    box(pose, out, dark, -0.1f, 0.2f, z - 0.08f, 0.1f, 3.1f, z + 0.08f, light);
                    box(pose, out, plank, -0.42f, 1.55f, z - 0.06f, 0.42f, 1.72f, z + 0.06f, light);
                }
                pose.popPose();
            }
        }
        for (int i = 0; i < PADDLES; i++) {
            pose.pushPose();
            pose.mulPose(Axis.ZP.rotationDegrees((i + 0.5f) * 360f / PADDLES));
            box(pose, out, wet, -0.06f, 2.65f, -0.72f, 0.06f, 3.72f, 0.72f, light);
            box(pose, out, plank, -0.06f, 2.65f, -0.56f, 0.5f, 2.75f, 0.56f, light);
            pose.popPose();
        }
    }

    /** Bốn cánh, mỗi cánh dài 7 khối, có khung gỗ và vải buồm nghiêng. */
    private static void wind(PoseStack pose, VertexConsumer out, int light) {
        TextureAtlasSprite dark = sprite("stripped_dark_oak_log"), spar = sprite("stripped_spruce_log"), cloth = sprite("white_wool"), band = sprite("red_wool");
        box(pose, out, dark, -0.42f, -0.42f, -0.55f, 0.42f, 0.42f, 0.5f, light);
        for (int i = 0; i < 4; i++) {
            pose.pushPose();
            pose.mulPose(Axis.ZP.rotationDegrees(i * 90 + 14));
            box(pose, out, dark, -0.13f, 0.3f, -0.2f, 0.13f, 7.2f, 0.02f, light);
            pose.mulPose(Axis.YP.rotationDegrees(11));
            for (int bar = 0; bar < 7; bar++) {
                float y = 1.5f + bar * 0.93f;
                box(pose, out, spar, 0, y, -0.12f, 1.75f, y + 0.09f, -0.03f, light);
            }
            box(pose, out, spar, 0.85f, 1.5f, -0.13f, 0.94f, 7.12f, -0.02f, light);
            box(pose, out, spar, 1.68f, 1.5f, -0.13f, 1.77f, 7.12f, -0.02f, light);
            for (int part = 0; part < 5; part++) {
                box(pose, out, part == 4 ? band : cloth, 0.12f, 1.56f + part * 1.1f, -0.2f, 1.7f, 2.66f + part * 1.1f, -0.15f, light);
            }
            pose.popPose();
        }
    }

    /** Hộp chữ nhật lát bằng ảnh khối, tự lặp ảnh mỗi 1 khối để vân gỗ không bị kéo giãn. */
    static void box(PoseStack pose, VertexConsumer out, TextureAtlasSprite sprite, float x0, float y0, float z0, float x1, float y1, float z1, int light) {
        Matrix4f m = pose.last().pose();
        PoseStack.Pose n = pose.last();
        for (float a = y0; a < y1 - 1e-4f; a += 1) {
            float b = Math.min(y1, a + 1), v0 = 0, v1 = (b - a) * 16;
            for (float s = x0; s < x1 - 1e-4f; s += 1) {
                float t = Math.min(x1, s + 1), u = (t - s) * 16;
                face(out, m, n, sprite, t, a, z0, s, a, z0, s, b, z0, t, b, z0, u, v1, 0, 0, -1, light);
                face(out, m, n, sprite, s, a, z1, t, a, z1, t, b, z1, s, b, z1, u, v1, 0, 0, 1, light);
            }
            for (float s = z0; s < z1 - 1e-4f; s += 1) {
                float t = Math.min(z1, s + 1), u = (t - s) * 16;
                face(out, m, n, sprite, x0, a, s, x0, a, t, x0, b, t, x0, b, s, u, v1, -1, 0, 0, light);
                face(out, m, n, sprite, x1, a, t, x1, a, s, x1, b, s, x1, b, t, u, v1, 1, 0, 0, light);
            }
        }
        for (float s = x0; s < x1 - 1e-4f; s += 1) {
            float t = Math.min(x1, s + 1);
            for (float c = z0; c < z1 - 1e-4f; c += 1) {
                float d = Math.min(z1, c + 1);
                face(out, m, n, sprite, s, y1, d, t, y1, d, t, y1, c, s, y1, c, (t - s) * 16, (d - c) * 16, 0, 1, 0, light);
                face(out, m, n, sprite, s, y0, c, t, y0, c, t, y0, d, s, y0, d, (t - s) * 16, (d - c) * 16, 0, -1, 0, light);
            }
        }
    }

    private static void face(VertexConsumer out, Matrix4f m, PoseStack.Pose n, TextureAtlasSprite sprite, float x0, float y0, float z0, float x1, float y1, float z1,
                             float x2, float y2, float z2, float x3, float y3, float z3, float u, float v, int nx, int ny, int nz, int light) {
        float u0 = sprite.getU(0), u1 = sprite.getU(u / 16), v0 = sprite.getV(0), v1 = sprite.getV(v / 16); // từ 1.20.2 getU tính theo phần, không theo điểm ảnh
        // Khối tự phát tối theo hướng mặt giống cách game đánh bóng khối.
        float shade = ny > 0 ? 1 : ny < 0 ? 0.55f : nz != 0 ? 0.82f : 0.66f;
        put(out, m, n, x0, y0, z0, u0, v1, shade, nx, ny, nz, light);
        put(out, m, n, x1, y1, z1, u1, v1, shade, nx, ny, nz, light);
        put(out, m, n, x2, y2, z2, u1, v0, shade, nx, ny, nz, light);
        put(out, m, n, x3, y3, z3, u0, v0, shade, nx, ny, nz, light);
    }

    private static void put(VertexConsumer out, Matrix4f m, PoseStack.Pose n, float x, float y, float z, float u, float v, float shade, int nx, int ny, int nz, int light) {
        out.addVertex(m, x, y, z).setColor(shade, shade, shade, 1).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light == 0 ? LightTexture.FULL_BRIGHT : light).setNormal(n, nx, ny, nz);
    }
}
