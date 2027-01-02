package io.github.ducklearnit.vaeloria.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.ducklearnit.vaeloria.client.fx.Bows;
import io.github.ducklearnit.vaeloria.client.fx.Draws;
import io.github.ducklearnit.vaeloria.client.fx.Shapes;
import io.github.ducklearnit.vaeloria.combat.Shaft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Tên, dao, mũi nỏ và lao: khối thật bay xoay nhẹ, cắm lại đúng góc, vệt sau lưng theo từng loại. */
final class ShaftRenderer extends EntityRenderer<Shaft> {
    ShaftRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(Shaft shaft, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        Vec3[] pin = shaft.pinned(partial);
        Vec3 off = pin[0].subtract(shaft.getPosition(partial));
        pose.pushPose();
        pose.translate(off.x, off.y, off.z);
        pose.mulPose(new Quaternionf().rotationTo(new Vector3f(0, 1, 0), pin[1].toVector3f()));
        if (shaft.flying()) {
            float time = shaft.tickCount + partial;
            pose.mulPose(com.mojang.math.Axis.YP.rotation(time * (shaft.look() == Shaft.Look.KNIFE ? 0.2f : 0.9f)));
        }
        if (shaft.flying() && shaft.tickCount < 2) { // vừa rời tay thì đừng che mắt
            pose.scale(0.7f, 0.7f, 0.7f);
        }
        Bows.flying(shaft, pose, buffers, light);
        pose.popPose();
        Draws.trail(shaft, partial);
        Draws.fused(shaft, partial);
    }

    @Override
    public ResourceLocation getTextureLocation(Shaft entity) {
        return Shapes.ROCK;
    }
}
