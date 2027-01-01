package io.github.ducklearnit.vaeloria.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.ducklearnit.vaeloria.client.fx.Bows;
import io.github.ducklearnit.vaeloria.client.fx.Shapes;
import io.github.ducklearnit.vaeloria.combat.Snare;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Bẫy đặt dưới đất: trồi lên lúc đặt, sập xuống lúc trúng, chìm đi khi hết việc. */
final class SnareRenderer extends EntityRenderer<Snare> {
    SnareRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(Snare snare, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        float in = Mth.clamp((snare.tickCount + partial) / 6, 0.01f, 1), since = snare.since(partial), size = in * (since < 0 ? 1 : 1 - Mth.clamp((since - 38) / 10, 0, 0.99f));
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-snare.getYRot()));
        pose.scale(size, size, size);
        if (since >= 0 && since < 4) {
            pose.translate(0, 0.05 * Math.sin(since * 3), 0);
        }
        Bows.snare(snare, pose, buffers, light);
        pose.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(Snare entity) {
        return Shapes.ROCK;
    }
}
