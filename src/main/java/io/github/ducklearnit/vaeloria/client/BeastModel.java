package io.github.ducklearnit.vaeloria.client;

import com.google.gson.reflect.TypeToken;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.ducklearnit.vaeloria.mob.MobKind;
import io.github.ducklearnit.vaeloria.mob.RpgMob;
import io.github.ducklearnit.vaeloria.npc.NpcData;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/** Thú và tượng đá. Hình khối đọc từ models.json do tools/art/beasts.py sinh cùng lúc với texture. */
final class BeastModel extends EntityModel<RpgMob> {
    record Cube(float x, float y, float z, float w, float h, float d, int u, int v, boolean mirror) {}

    record Part(String name, String parent, float[] pivot, float[] turn, List<Cube> cubes) {}

    record Shape(int width, int height, List<Part> parts) {}

    static final Map<String, Shape> SHAPES = NpcData.read("/assets/vaeloria/models.json", new TypeToken<LinkedHashMap<String, Shape>>() {});

    private final ModelPart root;
    private final Map<String, ModelPart> parts = new HashMap<>();
    private final ModelPart none = new ModelPart(List.of(), Map.of());

    BeastModel(ModelPart root, String shape) {
        this.root = root;
        for (Part part : SHAPES.get(shape).parts) {
            ModelPart parent = part.parent == null ? root : parts.get(part.parent);
            parts.put(part.name, parent.getChild(part.name));
        }
    }

    static LayerDefinition layer(String name) {
        Shape shape = SHAPES.get(name);
        MeshDefinition mesh = new MeshDefinition();
        Map<String, PartDefinition> built = new HashMap<>();
        for (Part part : shape.parts) {
            CubeListBuilder cubes = CubeListBuilder.create();
            for (Cube c : part.cubes) {
                cubes.texOffs(c.u, c.v).mirror(c.mirror).addBox(c.x, c.y, c.z, c.w, c.h, c.d);
            }
            PartDefinition parent = part.parent == null ? mesh.getRoot() : built.get(part.parent);
            built.put(part.name, parent.addOrReplaceChild(part.name, cubes, PartPose.offsetAndRotation(
                    part.pivot[0], part.pivot[1], part.pivot[2], part.turn[0], part.turn[1], part.turn[2])));
        }
        return LayerDefinition.create(mesh, shape.width, shape.height);
    }

    ModelPart part(String name) {
        return parts.getOrDefault(name, none);
    }

    @Override
    public void setupAnim(RpgMob mob, float limb, float amount, float age, float headYaw, float headPitch) {
        parts.values().forEach(ModelPart::resetPose);
        part("crystal").visible = mob.phase() < 2;
        boolean golem = mob.kind().look == MobKind.Look.GOLEM;
        ModelPart head = part("head"), body = part("body");
        head.yRot += headYaw * Mth.DEG_TO_RAD * (golem ? 0.5f : 0.8f);
        head.xRot += headPitch * Mth.DEG_TO_RAD * 0.5f;
        float swing = golem ? 0.8f : 1.3f, a = Mth.cos(limb * (golem ? 0.4f : 0.66f)) * swing * amount, b = -a;
        part("leg_fr").xRot += a;
        part("leg_bl").xRot += golem ? b : a;
        part("leg_fl").xRot += b;
        part("leg_br").xRot += golem ? a : b;
        for (int i = 0; i < 3; i++) {
            float lift = Mth.sin(limb * 1.1f + i * 2.1f) * amount;
            part("claw_r" + i).yRot += lift * 0.5f;
            part("claw_l" + i).yRot -= Mth.sin(limb * 1.1f + i * 2.1f + 3.1f) * amount * 0.5f;
            part("claw_r" + i).zRot += Math.max(0, lift) * 0.35f;
            part("claw_l" + i).zRot -= Math.max(0, -lift) * 0.35f;
        }
        float breath = Mth.sin(age * 0.08f) * 0.03f;
        body.xRot += breath;
        part("tail").yRot += Mth.sin(age * 0.15f) * 0.3f;
        for (int i = 1; i < 5; i++) { // thân đỉa uốn từng đốt, đốt sau trễ hơn đốt trước
            part("seg" + i).yRot += Mth.sin(age * 0.18f + limb * 0.7f - i * 0.9f) * (0.16f + 0.35f * amount);
            part("seg" + i).xRot += Mth.sin(limb * 0.9f - i * 1.1f) * 0.22f * amount;
        }
        float open = mob.phase() == 3 ? 1 : 0;
        part("plate_r").yRot += open * 1.35f;
        part("plate_l").yRot -= open * 1.35f;
        float beat = 1 + open * Mth.sin(age * 0.35f) * 0.12f;
        part("core").xScale = beat;
        part("core").yScale = beat;
        float throat = 1 + Mth.sin(age * 0.12f) * 0.08f;
        part("sac").xScale = throat;
        part("sac").yScale = throat;
        float flap = mob.move() != null && mob.move().shape() != MobKind.Shape.ARC ? Mth.sin(age * 0.9f) * 0.9f - 0.5f : Mth.sin(age * 0.07f) * 0.05f - 0.25f * amount;
        part("wing_r").zRot -= flap;
        part("wing_l").zRot += flap;
        part("arm_r").xRot += golem ? b * 0.7f + breath : 0;
        part("arm_l").xRot += golem ? a * 0.7f + breath : 0;
        if (mob.stunned()) {
            head.xRot += 0.6f + Mth.sin(age * 0.3f) * 0.1f;
            body.xRot += golem ? 0.35f : 0;
            part("arm_r").xRot += 0.2f;
            return;
        }
        MobKind.Move move = mob.move();
        if (move != null) {
            strike(mob, move, Mth.lerp(age - mob.tickCount, mob.moveTickOld, mob.moveTick), golem);
        }
    }

    private void strike(RpgMob mob, MobKind.Move move, float tick, boolean golem) {
        float wind = Mth.clamp(tick / mob.windup(move), 0, 1), ease = wind * wind * (3 - 2 * wind);
        float hit = Mth.clamp((tick - mob.windup(move)) / 4f, 0, 1), back = 1 - Mth.clamp((tick - mob.windup(move) - 8) / 10f, 0, 1);
        ModelPart head = part("head"), body = part("body"), right = part("arm_r"), left = part("arm_l");
        if (golem) {
            switch (move.shape()) {
                case ARC -> {
                    if (move.parry()) {
                        body.yRot += (ease * 0.7f - hit * 1.6f) * back;
                        right.xRot += -1.3f * ease * back;
                        right.zRot += (0.9f * ease - hit * 1.2f) * back;
                    } else {
                        right.xRot += (-2.8f * ease + hit * 2.3f) * back;
                        left.xRot += (-2.8f * ease + hit * 2.3f) * back;
                        body.xRot += (-0.25f * ease + hit * 0.7f) * back;
                    }
                }
                case BURST, WAVE -> {
                    right.xRot += (-3.0f * ease + hit * 2.7f) * back;
                    left.xRot += (-3.0f * ease + hit * 2.7f) * back;
                    body.xRot += (-0.3f * ease + hit * 0.9f) * back;
                }
                case SHOT, RAIN -> {
                    right.xRot += (-2.9f * ease + hit * 1.4f) * back;
                    left.xRot += (-2.9f * ease + hit * 1.4f) * back;
                    head.xRot -= 0.5f * ease * back;
                }
                case CHARGE -> {
                    body.xRot += 0.45f * ease * back;
                    right.xRot += 0.7f * ease * back;
                    left.xRot += 0.7f * ease * back;
                }
            }
            return;
        }
        switch (move.shape()) {
            case CHARGE -> {
                head.xRot += 0.75f * ease * back;
                part("leg_fr").xRot += Mth.sin(tick * 0.9f) * 0.5f * (1 - hit) * ease;
            }
            case BURST -> {
                body.xRot += (-0.55f * ease + hit * 0.6f) * back;
                head.xRot += (0.3f * ease) * back;
                part("leg_fr").xRot += -1.1f * ease * (1 - hit);
                part("leg_fl").xRot += -1.1f * ease * (1 - hit);
            }
            default -> {
                head.xRot += (-0.6f * ease + hit * 1.1f) * back;
                part("jaw").xRot += 0.6f * ease * (1 - hit);
                part("jaw_r").yRot += 0.6f * ease * (1 - hit);
                part("jaw_l").yRot -= 0.6f * ease * (1 - hit);
            }
        }
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, float red, float green, float blue, float alpha) {
        root.render(pose, buffer, light, overlay, red, green, blue, alpha);
    }
}
