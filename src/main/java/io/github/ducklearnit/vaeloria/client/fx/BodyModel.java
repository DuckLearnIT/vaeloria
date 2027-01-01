package io.github.ducklearnit.vaeloria.client.fx;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;

/** Model người chơi có thêm động tác của các nghề, áp sau cùng. */
public final class BodyModel extends PlayerModel<AbstractClientPlayer> {
    public BodyModel(ModelPart root, boolean slim) {
        super(root, slim);
    }

    @Override
    public void setupAnim(AbstractClientPlayer player, float limb, float amount, float age, float headYaw, float headPitch) {
        for (ModelPart part : new ModelPart[] {head, body, rightArm, leftArm, rightLeg, leftLeg}) {
            part.resetPose();
        }
        super.setupAnim(player, limb, amount, age, headYaw, headPitch);
        if (age != 0) { // 0 là lúc game chỉ vẽ cánh tay ở góc nhìn thứ nhất
            Motion.apply(this, player, limb, amount, age, headYaw);
        }
    }
}
