package io.github.ducklearnit.vaeloria.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.core.Balance;
import io.github.ducklearnit.vaeloria.mob.MobKind;
import io.github.ducklearnit.vaeloria.mob.RpgMob;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

/** Vẽ quái, thanh máu trên đầu và vầng sáng báo đòn: trắng đỡ được, đỏ phải né. */
final class MobRenderer<M extends EntityModel<RpgMob>> extends LivingEntityRenderer<RpgMob, M> {
    private final float size;
    private final ResourceLocation texture;

    MobRenderer(EntityRendererProvider.Context context, M model, MobKind kind, float size) {
        super(context, model, kind.width * 0.6f);
        this.size = size;
        if (kind == MobKind.GUARDIAN || kind == MobKind.SICK_STAG) {
            addLayer(new Glow<>(this, Vaeloria.id("textures/entity/mob/" + kind.skin + "_glow.png")));
        }
        texture = Vaeloria.id("textures/entity/" + (kind.look == MobKind.Look.HUMAN ? "npc/" : "mob/") + kind.skin + ".png");
    }

    /** Khe mặt, chữ cổ, lõi ngực và tinh thể sáng cả trong bóng tối. */
    private static final class Glow<M extends EntityModel<RpgMob>> extends net.minecraft.client.renderer.entity.layers.RenderLayer<RpgMob, M> {
        private final RenderType type;

        Glow(net.minecraft.client.renderer.entity.RenderLayerParent<RpgMob, M> parent, ResourceLocation texture) {
            super(parent);
            type = RenderType.eyes(texture);
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, RpgMob mob, float limb, float amount, float partial, float age, float yaw, float pitch) {
            getParentModel().renderToBuffer(pose, buffers.getBuffer(type), LightTexture.FULL_BRIGHT, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY);
        }
    }

    static MobRenderer<PersonModel<RpgMob>> person(EntityRendererProvider.Context context, MobKind kind) {
        MobRenderer<PersonModel<RpgMob>> renderer = new MobRenderer<>(context, new PersonModel<>(context.bakeLayer(ModelLayers.PLAYER), false), kind, kind.height / 1.9f * 0.96f);
        renderer.addLayer(new ItemInHandLayer<>(renderer, context.getItemInHandRenderer()));
        renderer.addLayer(new io.github.ducklearnit.vaeloria.client.fx.Arms<>(renderer));
        return renderer;
    }

    @Override
    public ResourceLocation getTextureLocation(RpgMob entity) {
        return texture;
    }

    @Override
    protected void scale(RpgMob entity, PoseStack pose, float partial) {
        pose.scale(size, size, size);
    }

    @Override
    protected float getWhiteOverlayProgress(RpgMob mob, float partial) {
        MobKind.Move move = mob.move();
        int left = move == null ? -1 : mob.windup(move) - mob.moveTick;
        return left >= 0 && left < 7 && move.parry() ? 0.75f * (1 - Math.abs(left - 3.5f) / 3.5f) : 0;
    }

    @Override
    public void render(RpgMob mob, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        MobKind.Move move = mob.move();
        boolean red = move != null && !move.parry() && mob.moveTick < mob.windup(move) && mob.moveTick / 3 % 2 == 0;
        int hurt = mob.hurtTime;
        if (red) {
            mob.hurtTime = Math.max(hurt, 1); // lớp phủ đỏ có sẵn của game dùng làm viền báo phải né
        }
        super.render(mob, yaw, partial, pose, buffers, light);
        mob.hurtTime = hurt;
        glyph(mob, partial);
        if (Curtain.down || mob.boss() || !mob.isAlive() || entityRenderDispatcher.distanceToSqr(mob) > 18 * 18 || Minecraft.getInstance().options.hideGui) {
            return;
        }
        pose.pushPose();
        pose.translate(0, mob.getBbHeight() + 0.45, 0);
        pose.mulPose(entityRenderDispatcher.cameraOrientation());
        pose.scale(0.02f, -0.02f, -0.02f); // từ 1.21 hướng camera xoay thêm nửa vòng quanh trục đứng
        Matrix4f matrix = pose.last().pose();
        int gap = mob.level_() - ClientState.DATA.level;
        String name = "C" + mob.level_() + "  " + mob.kind().title;
        int color = gap >= 4 ? 0xFFFF6A5A : gap <= -4 ? 0xFFB8B8B8 : mob.kind().rank == Balance.Rank.ELITE ? 0xFFFFB84A : 0xFFF2E9D8;
        Font font = getFont();
        font.drawInBatch(name, -font.width(name) / 2f, -11, color, false, matrix, buffers, Font.DisplayMode.NORMAL, 0x60000000, LightTexture.FULL_BRIGHT);
        float part = mob.getHealth() / mob.getMaxHealth();
        quad(buffers, matrix, -25, 0, 25, 4, 0xD0000000, 0);
        quad(buffers, matrix, -24, 1, -24 + 48 * part, 3, mob.stunned() ? 0xFFFFE070 : 0xFFD0463C, -0.01f);
        pose.popPose();
    }

    /** Nét phép con quái đang vẽ dở, lơ lửng trước ngực nó, vẽ tới đâu hiện tới đó. */
    private static void glyph(RpgMob mob, float partial) {
        io.github.ducklearnit.vaeloria.core.Element element = mob.drawing();
        if (element != null) {
            net.minecraft.world.phys.Vec3 at = mob.getPosition(partial).add(mob.facing().multiply(0.75, 0, 0.75)).add(0, mob.getBbHeight() * 0.74, 0);
            io.github.ducklearnit.vaeloria.client.fx.Hands.enemy(at, element, net.minecraft.util.Mth.clamp((mob.moveTick + partial) / (mob.windup(mob.move()) - 3f), 0, 1), mob.moveTick + partial);
        }
    }

    private static void quad(MultiBufferSource buffers, Matrix4f matrix, float x0, float y0, float x1, float y1, int color, float z) {
        var buffer = buffers.getBuffer(RenderType.textBackground());
        for (float[] p : new float[][] {{x0, y0}, {x0, y1}, {x1, y1}, {x1, y0}}) {
            buffer.addVertex(matrix, p[0], p[1], z).setColor(color).setLight(LightTexture.FULL_BRIGHT);
        }
    }

    @Override
    protected boolean shouldShowName(RpgMob entity) {
        return false;
    }
}
