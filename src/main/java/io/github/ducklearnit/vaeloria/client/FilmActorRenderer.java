package io.github.ducklearnit.vaeloria.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.ducklearnit.vaeloria.mob.MobKind;
import io.github.ducklearnit.vaeloria.npc.FilmActor;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Vẽ diễn viên và đạo cụ của cutscene. */
final class FilmActorRenderer extends EntityRenderer<FilmActor> {
    private final FilmModel wide = new FilmModel(false, 0);
    private final FilmModel slim = new FilmModel(true, 0);
    private final FilmModel armor = new FilmModel(false, 0.28f);
    private final Map<String, BeastModel> beasts = new HashMap<>();

    FilmActorRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0.45f;
    }

    @Override
    public ResourceLocation getTextureLocation(FilmActor actor) {
        return ((FilmRole) actor.role).skin;
    }

    @Override
    public boolean shouldRender(FilmActor actor, net.minecraft.client.renderer.culling.Frustum frustum, double x, double y, double z) {
        return actor.role instanceof FilmRole role && role.shown;
    }

    @Override
    public void render(FilmActor actor, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        FilmRole role = (FilmRole) actor.role;
        light = role.cast.glow() ? LightTexture.FULL_BRIGHT : light;
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180 - role.yaw));
        if (role.prop()) {
            thing(role, pose, buffers, light);
        } else if (role.beast != null) {
            beast(role, pose, buffers, light);
        } else {
            person(role, pose, buffers, light);
        }
        pose.popPose();
    }

    private void person(FilmRole role, PoseStack pose, MultiBufferSource buffers, int light) {
        float scale = role.scale();
        pose.scale(-scale, -scale, scale);
        pose.translate(0, -1.501, 0);
        FilmModel.root(pose, role.pose);
        FilmModel model = role.slim ? slim : wide;
        model.pose(role.pose);
        model.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(role.skin)), light, OverlayTexture.NO_OVERLAY);
        if (role.armor != null) {
            armor.pose(role.pose);
            armor.render(pose, buffers.getBuffer(RenderType.armorCutoutNoCull(role.armor)), light, OverlayTexture.NO_OVERLAY);
        }
        held(model, role.main, true, pose, buffers, light);
        held(model, role.off, false, pose, buffers, light);
    }

    private static void held(FilmModel model, ItemStack stack, boolean right, PoseStack pose, MultiBufferSource buffers, int light) {
        if (stack.isEmpty()) {
            return;
        }
        pose.pushPose();
        model.hand(pose, right);
        pose.mulPose(Axis.XP.rotationDegrees(-90));
        pose.mulPose(Axis.YP.rotationDegrees(180));
        pose.translate((right ? 1 : -1) / 16f, 0.125, -0.625);
        Minecraft mc = Minecraft.getInstance();
        mc.getItemRenderer().renderStatic(null, stack, right ? ItemDisplayContext.THIRD_PERSON_RIGHT_HAND : ItemDisplayContext.THIRD_PERSON_LEFT_HAND, !right, pose, buffers, mc.level, light, OverlayTexture.NO_OVERLAY, 0);
        pose.popPose();
    }

    /** Vật rời: pitch, roll, twist trong dáng là góc xoay. */
    private static void thing(FilmRole role, PoseStack pose, MultiBufferSource buffers, int light) {
        float[] p = role.pose;
        float scale = role.cast.scale() == 0 ? 1 : role.cast.scale();
        pose.translate(0, -p[FilmPose.DOWN] / 16f, 0);
        pose.mulPose(Axis.YP.rotationDegrees(p[FilmPose.TWIST]));
        pose.mulPose(Axis.XP.rotationDegrees(p[FilmPose.PITCH]));
        pose.mulPose(Axis.ZP.rotationDegrees(p[FilmPose.ROLL]));
        pose.scale(scale, scale, scale);
        Minecraft mc = Minecraft.getInstance();
        if (role.pieces != null) {
            for (FilmRole.Piece piece : role.pieces) {
                pose.pushPose();
                pose.translate(piece.x(), piece.y(), piece.z());
                mc.getBlockRenderer().renderSingleBlock(piece.state(), pose, buffers, light, OverlayTexture.NO_OVERLAY, net.minecraftforge.client.model.data.ModelData.EMPTY, null);
                pose.popPose();
            }
        } else if (role.item != null) {
            mc.getItemRenderer().renderStatic(null, role.item, ItemDisplayContext.FIXED, false, pose, buffers, mc.level, light, OverlayTexture.NO_OVERLAY, 0);
        } else {
            pose.translate(-0.5, 0, -0.5);
            mc.getBlockRenderer().renderSingleBlock(role.block, pose, buffers, light, OverlayTexture.NO_OVERLAY, net.minecraftforge.client.model.data.ModelData.EMPTY, null);
        }
    }

    private void beast(FilmRole role, PoseStack pose, MultiBufferSource buffers, int light) {
        MobKind kind = MobKind.valueOf(role.beast.toUpperCase(java.util.Locale.ROOT));
        BeastModel model = beasts.computeIfAbsent(kind.skin, skin -> new BeastModel(BeastModel.layer(skin).bakeRoot(), skin));
        float[] p = role.pose;
        pose.scale(-1, -1, 1);
        pose.translate(0, -1.501, 0);
        FilmModel.root(pose, p);
        for (String name : new String[] {"body", "head", "arm_r", "arm_l", "leg_fr", "leg_fl", "leg_br", "leg_bl"}) {
            model.part(name).resetPose();
        }
        turn(model.part("body"), p, FilmPose.LEAN);
        turn(model.part("head"), p, FilmPose.HX);
        turn(model.part("arm_r"), p, FilmPose.RA);
        turn(model.part("arm_l"), p, FilmPose.LA);
        turn(model.part("leg_fr"), p, FilmPose.RL);
        turn(model.part("leg_fl"), p, FilmPose.LL);
        ResourceLocation skin = io.github.ducklearnit.vaeloria.Vaeloria.id("textures/entity/mob/" + kind.skin + ".png");
        model.renderToBuffer(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(skin)), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
        if (kind == MobKind.GUARDIAN) {
            model.renderToBuffer(pose, buffers.getBuffer(RenderType.eyes(io.github.ducklearnit.vaeloria.Vaeloria.id("textures/entity/mob/" + kind.skin + "_glow.png"))), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
        }
    }

    private static void turn(ModelPart part, float[] p, int at) {
        part.xRot += p[at] * Mth.DEG_TO_RAD;
        part.yRot += p[at + 1] * Mth.DEG_TO_RAD;
        part.zRot += p[at + 2] * Mth.DEG_TO_RAD;
    }
}
