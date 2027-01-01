package io.github.ducklearnit.vaeloria.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.ducklearnit.vaeloria.client.fx.Auras;
import io.github.ducklearnit.vaeloria.client.fx.Shapes;
import io.github.ducklearnit.vaeloria.magic.PropEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Hình khối tạm của phép: trồi lên khi hiện, lún xuống khi hết giờ. Vòng phép thì giao cho {@link Auras}. */
final class PropRenderer extends EntityRenderer<PropEntity> {
    PropRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(PropEntity entity, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        if (entity.rune() != null) {
            Auras.draw(entity, partial);
            return;
        }
        if (entity.prop() == null) {
            return;
        }
        float time = entity.tickCount + partial;
        boolean falling = entity.getDeltaMovement().y < 0;
        float in = Mth.clamp(time / PropEntity.RISE, 0, 1), up = falling ? 1 : Math.min(1 - (1 - in) * (1 - in) * (1 - in), Mth.clamp((entity.life() - time) / PropEntity.SINK, 0, 1));
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(entity.prop().solid() ? -entity.getYRot() : entity.getYRot()));
        if (falling) {
            pose.mulPose(Axis.XP.rotationDegrees(time * 9));
        }
        Shapes.draw(entity.name(), entity.getId(), entity.size(), up, time, pose, buffers, light);
        Shapes.glow(entity, up, time, partial);
        pose.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(PropEntity entity) {
        return Shapes.ROCK;
    }
}
