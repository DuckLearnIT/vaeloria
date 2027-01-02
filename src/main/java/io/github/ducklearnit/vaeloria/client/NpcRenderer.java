package io.github.ducklearnit.vaeloria.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.npc.NpcData;
import io.github.ducklearnit.vaeloria.npc.NpcEntity;
import io.github.ducklearnit.vaeloria.story.Dialogues;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

final class NpcRenderer extends LivingEntityRenderer<NpcEntity, PersonModel<NpcEntity>> {
    private final PersonModel<NpcEntity> wide;
    private final PersonModel<NpcEntity> slim;

    NpcRenderer(EntityRendererProvider.Context context) {
        super(context, new PersonModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.45f);
        wide = model;
        slim = new PersonModel<>(context.bakeLayer(ModelLayers.PLAYER_SLIM), true);
        addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
    }

    @Override
    public ResourceLocation getTextureLocation(NpcEntity entity) {
        NpcData.Npc npc = entity.npc();
        return Vaeloria.id("textures/entity/npc/" + (npc == null ? "villager_a" : npc.skin()) + ".png");
    }

    @Override
    public void render(NpcEntity entity, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        NpcData.Npc npc = entity.npc();
        if (npc == null) {
            return;
        }
        model = npc.slim() ? slim : wide;
        super.render(entity, yaw, partial, pose, buffers, light);
        double distance = entityRenderDispatcher.distanceToSqr(entity);
        if (distance > 32 * 32 || Curtain.down) { // cutscene không có chữ trên đầu
            return;
        }
        gap = (float) Math.sqrt(distance);
        String stance = entity.stance();
        boolean lying = stance.startsWith("tinhmien_g") || stance.equals("tinhmien") || stance.equals("ngu");
        float top = lying ? 0.9f : entity.getBbHeight() * scale(npc) + (stance.equals("sit") || stance.equals("guc") || stance.equals("quy") ? -0.15f : 0.32f);
        if (!entity.bubble().isEmpty()) {
            bubble(pose, buffers, entity.bubble(), top + (distance < 14 * 14 ? 0.44f : 0));
        }
        int marker = entity.asleep() || entity.inBed() ? 0 : Dialogues.marker(ClientState.DATA, entity.npcId());
        if (distance < 14 * 14) {
            text(pose, buffers, npc.name(), top + 0.17f, 0.022f, entity.asleep() ? 0xFFA8B8D8 : 0xFFF2E3C0, 0x50000000);
            if (npc.title() != null) {
                text(pose, buffers, entity.asleep() ? "Đang Tĩnh Miên" : entity.inBed() ? "Đang ngủ" : npc.title(), top - 0.05f, 0.015f, 0xFFB9AE98, 0);
            }
        }
        boolean goal = GuideConfig.marks() && Guide.goal() != null && Guide.goal().who() == entity; // đã có dấu nhiệm vụ rồi
        if (marker > 0 && !goal && !Curtain.down && entity.bubble().isEmpty()) {
            float bob = Mth.sin((entity.tickCount + partial) * 0.12f) * 0.05f;
            text(pose, buffers, marker == 1 ? "!" : "?", top + 0.78f + bob, 0.06f, marker == 1 ? 0xFFFFC83D : 0xFF7FE0E8, 0);
        }
    }

    private static float scale(NpcData.Npc npc) {
        return (npc.scale() == 0 ? 1 : npc.scale()) * 0.9375f;
    }

    /** Chữ trên đầu thu nhỏ khi đứng sát, để không che kín màn hình. */
    private static float near() {
        return Mth.clamp(gap / 3.6f, 0.45f, 1);
    }

    private static float gap;

    private void bubble(PoseStack pose, MultiBufferSource buffers, String text, float y) {
        var lines = getFont().split(net.minecraft.network.chat.Component.literal(text), 150);
        pose.pushPose();
        pose.translate(0, y + lines.size() * 0.19f, 0);
        pose.mulPose(entityRenderDispatcher.cameraOrientation());
        float size = 0.019f * near();
        pose.scale(size, -size, -size); // từ 1.21 hướng camera xoay thêm nửa vòng quanh trục đứng
        Matrix4f matrix = pose.last().pose();
        for (int i = 0; i < lines.size(); i++) {
            getFont().drawInBatch(lines.get(i), -getFont().width(lines.get(i)) / 2f, i * 10, 0xFFFFFFFF, false, matrix, buffers, Font.DisplayMode.NORMAL, 0xB0101218, LightTexture.FULL_BRIGHT);
        }
        pose.popPose();
    }

    private void text(PoseStack pose, MultiBufferSource buffers, String text, float y, float size, int color, int back) {
        pose.pushPose();
        pose.translate(0, y, 0);
        pose.mulPose(entityRenderDispatcher.cameraOrientation());
        float shown = size * near();
        pose.scale(shown, -shown, -shown);
        Matrix4f matrix = pose.last().pose();
        Font font = getFont();
        font.drawInBatch(text, -font.width(text) / 2f, 0, color, false, matrix, buffers, Font.DisplayMode.NORMAL, back, LightTexture.FULL_BRIGHT);
        pose.popPose();
    }

    @Override
    protected void scale(NpcEntity entity, PoseStack pose, float partial) {
        float scale = scale(entity.npc());
        pose.scale(scale, scale, scale);
    }

    @Override
    protected void setupRotations(NpcEntity entity, PoseStack pose, float age, float yaw, float partial, float grown) {
        super.setupRotations(entity, pose, age, yaw, partial, grown);
        switch (entity.stance()) {
            case "tinhmien" -> {
                pose.translate(0, 0.14, -0.9);
                pose.mulPose(Axis.XP.rotationDegrees(90));
            }
            case "ngu", "tinhmien_giuong" -> { // điểm đặt là đầu giường, chân duỗi về phía trước mặt
                float size = scale(entity.npc());
                pose.translate(0, 0.7, 0.32 - 1.9 * size);
                pose.mulPose(Axis.XP.rotationDegrees(90));
            }
            case "sit" -> pose.translate(0, -0.55, 0);
            case "guc" -> pose.translate(0, -0.6, 0.1);
            case "quy" -> pose.translate(0, -0.34, 0);
            case "tinhmien_dung" -> {
                pose.translate(0, 0, 0.12);
                pose.mulPose(Axis.XP.rotationDegrees(-5));
            }
            default -> { }
        }
    }

    @Override
    protected boolean shouldShowName(NpcEntity entity) {
        return false;
    }
}
