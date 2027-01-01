package io.github.ducklearnit.vaeloria.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.item.RpgArmor;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.EquipmentSlot;

/** Vẽ bộ giáp RPG như một lớp áo phủ hơi phồng ra ngoài skin. */
final class ArmorOverlay extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private final PlayerModel<AbstractClientPlayer> model;

    ArmorOverlay(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent, ModelPart root) {
        super(parent);
        model = new PlayerModel<>(root, false);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, float limb, float amount, float partial, float age, float yaw, float pitch) {
        if (player.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof RpgArmor armor && !player.isInvisible()) {
            coloredCutoutModelCopyLayerRender(getParentModel(), model, Vaeloria.id("textures/entity/armor/" + armor.look() + ".png"), pose, buffers, light, player, limb, amount, age, yaw, pitch, partial, 1, 1, 1);
        }
    }
}
