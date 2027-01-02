package io.github.ducklearnit.vaeloria.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.rules.LanternHorse;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HorseModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;

final class LanternHorseRenderer extends MobRenderer<LanternHorse, HorseModel<LanternHorse>> {
    LanternHorseRenderer(EntityRendererProvider.Context context) {
        super(context, new HorseModel<>(context.bakeLayer(ModelLayers.HORSE)), 0.75f);
        RenderType glow = RenderType.eyes(Vaeloria.id("textures/entity/lantern_horse_glow.png"));
        addLayer(new EyesLayer<>(this) {
            @Override
            public RenderType renderType() {
                return glow;
            }
        });
        addLayer(new RenderLayer<>(this) {
            @Override
            public void render(PoseStack pose, MultiBufferSource buffers, int light, LanternHorse horse, float limb, float amount, float partial, float age, float headYaw, float headPitch) {
                pose.pushPose(); // đèn đồng treo bên yên
                pose.translate(0.42, 0.42, 0.28);
                pose.mulPose(Axis.XP.rotationDegrees(180 + (float) Math.sin(limb * 0.6662f) * amount * 14));
                pose.scale(0.62f, 0.62f, 0.62f);
                pose.translate(-0.5, -0.75, -0.5);
                Minecraft.getInstance().getBlockRenderer().renderSingleBlock(Blocks.LANTERN.defaultBlockState(), pose, buffers, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
                pose.popPose();
            }
        });
    }

    @Override
    protected void scale(LanternHorse horse, PoseStack pose, float partial) {
        pose.scale(1.1f, 1.1f, 1.1f);
    }

    @Override
    public ResourceLocation getTextureLocation(LanternHorse horse) {
        return ResourceLocation.parse("textures/entity/horse/horse_chestnut.png");
    }
}
