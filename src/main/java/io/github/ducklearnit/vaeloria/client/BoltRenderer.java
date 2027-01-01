package io.github.ducklearnit.vaeloria.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.ducklearnit.vaeloria.client.fx.Shapes;
import io.github.ducklearnit.vaeloria.client.fx.Shots;
import io.github.ducklearnit.vaeloria.mob.BoltEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/** Đạn của quái: phép thì mang dáng của hệ, tên thì là một vệt mảnh. */
final class BoltRenderer extends EntityRenderer<BoltEntity> {
    BoltRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(BoltEntity bolt, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        if (bolt.element() == null) {
            Shots.arrow(bolt, partial);
        } else {
            Shots.draw(bolt, bolt.element(), 0.75f, partial, true);
        }
    }

    @Override
    public ResourceLocation getTextureLocation(BoltEntity entity) {
        return Shapes.ROCK;
    }
}
