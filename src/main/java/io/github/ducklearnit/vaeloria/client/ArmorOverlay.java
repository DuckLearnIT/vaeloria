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
            PlayerModel<AbstractClientPlayer> body = getParentModel(); // chép đúng dáng đang có, không tạo dáng lại
            ModelPart[] from = {body.head, body.hat, body.body, body.jacket, body.rightArm, body.rightSleeve, body.leftArm, body.leftSleeve, body.rightLeg, body.rightPants, body.leftLeg, body.leftPants};
            ModelPart[] to = {model.head, model.hat, model.body, model.jacket, model.rightArm, model.rightSleeve, model.leftArm, model.leftSleeve, model.rightLeg, model.rightPants, model.leftLeg, model.leftPants};
            for (int i = 0; i < from.length; i++) {
                to[i].copyFrom(from[i]);
            }
            model.young = body.young;
            renderColoredCutoutModel(model, Vaeloria.id("textures/entity/armor/" + armor.look() + ".png"), pose, buffers, light, player, 1, 1, 1);
        }
    }
}
