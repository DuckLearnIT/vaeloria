package io.github.ducklearnit.vaeloria.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.ducklearnit.vaeloria.client.fx.Shapes;
import io.github.ducklearnit.vaeloria.client.fx.Shots;
import io.github.ducklearnit.vaeloria.combat.SpellEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/** Phép đang bay. Lõi và đuôi sáng do {@link Shots} vẽ; đá ném thì có thêm khối đá xoay. */
final class SpellRenderer extends EntityRenderer<SpellEntity> {
    SpellRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(SpellEntity spell, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        if (spell.look().isEmpty()) {
            return;
        }
        boolean rock = spell.look().startsWith("prop:");
        Shots.draw(spell, spell.element(), spell.size(), partial, !rock);
        if (rock && (spell.tickCount > 2 || spell.distanceToSqr(entityRenderDispatcher.camera.getPosition()) > 7)) {
            float time = spell.tickCount + partial;
            pose.pushPose();
            pose.translate(0, 0.2, 0);
            pose.mulPose(Axis.YP.rotationDegrees(time * 11));
            pose.mulPose(Axis.XP.rotationDegrees(time * 17));
            Shapes.draw(spell.look().substring(5), spell.getId(), spell.size() * 0.62f, 1, time, pose, buffers, light);
            pose.popPose();
        }
    }

    @Override
    public ResourceLocation getTextureLocation(SpellEntity spell) {
        return Shapes.ROCK;
    }
}
