package io.github.ducklearnit.vaeloria.client;

import io.github.ducklearnit.vaeloria.combat.PlayerArrow;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

final class PlayerArrowRenderer extends ArrowRenderer<PlayerArrow> {
    private static final ResourceLocation TEXTURE = ResourceLocation.parse("textures/entity/projectiles/arrow.png");

    PlayerArrowRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(PlayerArrow arrow) {
        return TEXTURE;
    }
}
