package io.github.ducklearnit.vaeloria.client;

import io.github.ducklearnit.vaeloria.mob.MobKind;
import io.github.ducklearnit.vaeloria.mob.RpgMob;
import io.github.ducklearnit.vaeloria.npc.NpcEntity;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

/** Người: NPC và quái dạng người. Tư thế đòn đánh lấy từ tiến độ đòn mà server gửi. */
final class PersonModel<T extends LivingEntity> extends PlayerModel<T> {
    PersonModel(ModelPart root, boolean slim) {
        super(root, slim);
    }

    @Override
    public void setupAnim(T entity, float limb, float limbAmount, float age, float headYaw, float headPitch) {
        for (ModelPart part : new ModelPart[] {head, body, rightArm, leftArm, rightLeg, leftLeg}) {
            part.resetPose();
        }
        super.setupAnim(entity, limb, limbAmount, age, headYaw, headPitch);
        if (entity instanceof NpcEntity npc) {
            npcPose(npc, age);
        } else if (entity instanceof RpgMob mob) {
            boolean sword = io.github.ducklearnit.vaeloria.client.fx.Swords.is(mob.getMainHandItem());
            if (!sword || mob.stunned()) {
                mobPose(mob, age);
            }
            if (sword) {
                io.github.ducklearnit.vaeloria.client.fx.Motion.apply(this, mob, limb, limbAmount, age, headYaw);
                return;
            }
        }
        hat.copyFrom(head);
        jacket.copyFrom(body);
        leftSleeve.copyFrom(leftArm);
        rightSleeve.copyFrom(rightArm);
        leftPants.copyFrom(leftLeg);
        rightPants.copyFrom(rightLeg);
    }

    private void npcPose(NpcEntity npc, float age) {
        String pose = npc.stance();
        float breath = Mth.sin(age * 0.07f) * 0.03f;
        switch (pose) {
            case "tinhmien", "tinhmien_giuong", "ngu" -> {
                head.xRot = 0.15f;
                head.yRot = pose.equals("ngu") ? 0.5f : 0.2f;
                rightArm.xRot = -0.9f + breath;
                rightArm.yRot = -0.5f;
                leftArm.xRot = -0.9f + breath;
                leftArm.yRot = 0.5f;
                rightLeg.xRot = 0.05f;
                leftLeg.xRot = -0.05f;
            }
            case "tinhmien_dung" -> { // ngủ đứng, lưng tựa cột
                head.xRot = 0.62f + breath;
                head.yRot = 0.1f;
                rightArm.xRot = 0.1f;
                rightArm.zRot = 0.12f;
                leftArm.xRot = -0.15f;
                leftArm.zRot = -0.1f;
                rightLeg.xRot = -0.2f;
                leftLeg.xRot = 0.06f;
            }
            case "guc" -> {
                head.xRot = 0.75f + breath;
                head.yRot = 0.25f;
                rightLeg.xRot = -1.5f;
                leftLeg.xRot = -1.4f;
                rightLeg.yRot = 0.25f;
                leftLeg.yRot = -0.15f;
                rightArm.xRot = -0.35f;
                leftArm.xRot = -0.25f;
            }
            case "quy" -> {
                rightLeg.xRot = 1.35f;
                leftLeg.xRot = -0.75f;
                rightLeg.y = 13;
                body.xRot = 0.18f;
                head.xRot = 0.35f + breath;
                rightArm.xRot = -0.75f;
                rightArm.yRot = -0.35f;
                leftArm.xRot = -0.85f;
                leftArm.yRot = 0.55f;
            }
            case "hammer", "chop" -> {
                rightArm.xRot = attackTime > 0 ? rightArm.xRot : -0.75f + breath;
                leftArm.xRot = -0.65f;
                leftArm.yRot = 0.25f;
                head.xRot = Math.max(head.xRot, 0.3f);
            }
            case "lantern" -> { // nâng đèn trước ngực
                rightArm.xRot = -1.45f + breath;
                rightArm.yRot = -0.22f;
                leftArm.xRot = -1.45f + breath;
                leftArm.yRot = 0.22f;
            }
            case "point" -> {
                rightArm.xRot = -1.55f;
                rightArm.yRot = 0.15f;
            }
            case "fish" -> {
                rightArm.xRot = -1.05f + breath * 2;
                leftArm.xRot = -0.8f;
                leftArm.yRot = 0.45f;
            }
            case "play_lute" -> {
                rightArm.xRot = -0.8f + Mth.sin(age * 0.5f) * 0.12f;
                rightArm.yRot = -0.55f;
                leftArm.xRot = -1.0f;
                leftArm.yRot = 0.6f;
                body.yRot = Mth.sin(age * 0.09f) * 0.07f;
            }
            case "folded" -> {
                rightArm.xRot = -0.95f + breath;
                leftArm.xRot = -0.95f + breath;
                rightArm.yRot = -0.75f;
                leftArm.yRot = 0.75f;
            }
            case "hips" -> {
                rightArm.zRot = 0.55f;
                rightArm.xRot = 0.35f;
                leftArm.zRot = -0.55f;
                leftArm.xRot = 0.35f;
            }
            case "read" -> {
                rightArm.xRot = -1.15f + breath;
                leftArm.xRot = -1.15f + breath;
                rightArm.yRot = -0.3f;
                leftArm.yRot = 0.3f;
                head.xRot = Math.max(head.xRot, 0.35f);
            }
            case "pray" -> {
                rightArm.xRot = -1.25f + breath;
                leftArm.xRot = -1.25f + breath;
                rightArm.yRot = -0.55f;
                leftArm.yRot = 0.55f;
                head.xRot = 0.3f;
            }
            case "work" -> {
                rightArm.xRot = -0.9f + Mth.sin(age * 0.22f) * 0.35f;
                leftArm.xRot = -0.9f - Mth.sin(age * 0.22f) * 0.25f;
            }
            case "sweep" -> { // quét sân qua lại
                float swing = Mth.sin(age * 0.2f);
                body.xRot = 0.14f;
                body.yRot = swing * 0.12f;
                head.xRot = Math.max(head.xRot, 0.28f);
                rightArm.xRot = -1.05f + swing * 0.2f;
                rightArm.yRot = -0.35f + swing * 0.28f;
                leftArm.xRot = -0.85f - swing * 0.12f;
                leftArm.yRot = 0.32f + swing * 0.25f;
            }
            case "carry" -> { // ôm kiện hàng, bao bột hay gánh nước
                body.xRot = -0.06f;
                rightArm.xRot = -1.15f + breath;
                leftArm.xRot = -1.15f + breath;
                rightArm.yRot = -0.38f;
                leftArm.yRot = 0.38f;
            }
            case "tend" -> { // cúi chăm luống, giặt đồ, nhào bột
                float bob = Mth.sin(age * 0.16f);
                body.xRot = 0.38f + bob * 0.06f;
                head.xRot = Math.max(head.xRot, 0.35f);
                rightArm.xRot = -1.05f + bob * 0.26f;
                leftArm.xRot = -0.98f - bob * 0.24f;
                rightArm.yRot = -0.18f;
                leftArm.yRot = 0.18f;
            }
            case "write" -> { // chép sổ, nghiền thuốc, dệt tỉ mỉ
                float scratch = Mth.sin(age * 0.38f) * 0.1f;
                head.xRot = Math.max(head.xRot, 0.42f);
                leftArm.xRot = -1.1f + breath;
                leftArm.yRot = 0.34f;
                rightArm.xRot = -1.12f + scratch;
                rightArm.yRot = -0.26f + Mth.cos(age * 0.27f) * 0.08f;
            }
            case "grind" -> { // mài dao, đẽo đá
                float slide = Mth.sin(age * 0.28f) * 0.28f;
                body.xRot = 0.18f;
                head.xRot = Math.max(head.xRot, 0.38f);
                rightArm.xRot = -1.0f + slide;
                rightArm.yRot = -0.22f;
                leftArm.xRot = -0.92f - slide * 0.3f;
                leftArm.yRot = 0.28f;
            }
            case "sit" -> {
                rightLeg.xRot = -1.45f;
                leftLeg.xRot = -1.45f;
                rightLeg.yRot = 0.2f;
                leftLeg.yRot = -0.2f;
                rightArm.xRot = -0.6f;
                leftArm.xRot = -0.6f;
            }
            case "guard" -> {
                rightArm.xRot = -0.35f;
                rightArm.zRot = 0.12f;
                leftArm.xRot = 0.05f + breath;
            }
            default -> { }
        }
        if (npc.chatting() && !npc.asleep() && !npc.inBed()) {
            head.xRot += Mth.sin(age * 0.18f) * 0.07f;
            rightArm.xRot = Math.min(rightArm.xRot, -0.7f) + Mth.sin(age * 0.24f) * 0.16f;
            rightArm.yRot = -0.15f;
        }
        if (npc.sheltering() && !npc.asleep() && !npc.inBed()) {
            leftArm.xRot = -2.25f + breath;
            leftArm.yRot = 0.35f;
            leftArm.zRot = 0.15f;
            head.xRot = Math.max(head.xRot, 0.25f);
        }
    }

    private void mobPose(RpgMob mob, float age) {
        if (mob.stunned()) {
            head.xRot = 0.7f + Mth.sin(age * 0.3f) * 0.08f;
            body.xRot = 0.35f;
            rightArm.xRot = 0.2f;
            leftArm.xRot = 0.2f;
            rightLeg.z = 3;
            leftLeg.z = 3;
            return;
        }
        MobKind.Move move = mob.move();
        if (mob.kind() == MobKind.TOMB_HUSK && move == null) {
            rightArm.xRot = -0.9f + Mth.sin(age * 0.1f) * 0.1f;
            leftArm.xRot = -0.6f - Mth.sin(age * 0.12f) * 0.1f;
            head.zRot = 0.15f;
        }
        if (move == null) {
            return;
        }
        float tick = Mth.lerp(age - mob.tickCount, mob.moveTickOld, mob.moveTick);
        float wind = Mth.clamp(tick / mob.windup(move), 0, 1);
        float hit = Mth.clamp((tick - mob.windup(move)) / 4f, 0, 1);
        float back = 1 - Mth.clamp((tick - mob.windup(move) - 8) / 10f, 0, 1);
        float ease = wind * wind * (3 - 2 * wind);
        boolean mirrored = mob.side() == io.github.ducklearnit.vaeloria.core.Cut.RIGHT, over = mob.side() == io.github.ducklearnit.vaeloria.core.Cut.UP;
        switch (move.shape()) {
            case ARC -> {
                if (move.parry() && !over) {
                    float side = mirrored ? -1 : 1;
                    body.yRot = side * (ease * 0.6f - hit * 1.3f) * back;
                    rightArm.xRot = -1.35f * ease * back;
                    rightArm.yRot = (side * (ease * 0.9f - hit * 2.1f)) * back;
                    leftArm.xRot = -0.5f * ease * back;
                    leftArm.yRot = body.yRot;
                } else {
                    rightArm.xRot = (-2.9f * ease + hit * 2.5f) * back;
                    leftArm.xRot = (move.parry() ? -0.6f * ease : -2.6f * ease + hit * 2.2f) * back;
                    rightArm.yRot = -0.3f * back;
                    leftArm.yRot = 0.4f * back;
                    body.xRot = (-0.2f * ease + hit * 0.6f) * back;
                }
            }
            case SHOT -> {
                if (mob.kind() == MobKind.DESERTER_ARCHER) {
                    rightArm.xRot = -1.55f + head.xRot;
                    rightArm.yRot = -0.1f + head.yRot;
                    leftArm.xRot = -1.55f + head.xRot;
                    leftArm.yRot = 0.5f * ease + head.yRot;
                } else {
                    rightArm.xRot = -1.9f * ease * back;
                    leftArm.xRot = -1.9f * ease * back;
                    rightArm.zRot = 0.5f * (1 - hit);
                    leftArm.zRot = -0.5f * (1 - hit);
                }
            }
            case CHARGE -> {
                body.xRot = 0.35f * ease * back;
                rightArm.xRot = (0.9f * ease - hit * 2.4f) * back;
                leftArm.xRot = 0.6f * ease * back;
            }
            case BURST -> {
                rightArm.xRot = (-3.0f * ease + hit * 2.3f) * back;
                leftArm.xRot = (-3.0f * ease + hit * 2.3f) * back;
                rightArm.zRot = 0.3f * (1 - hit);
                leftArm.zRot = -0.3f * (1 - hit);
                body.xRot = hit * 0.5f * back;
            }
        }
    }
}
