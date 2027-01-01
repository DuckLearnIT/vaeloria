package io.github.ducklearnit.vaeloria.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Kiếm và trượng trên tay người đang có động tác: đặt đúng hướng mà {@link Motion} muốn, thêm thanh tay trái và vỏ kiếm bên hông. */
public final class Arms<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    public Arms(RenderLayerParent<T, M> parent) {
        super(parent);
    }

    static void place(PoseStack pose, Vector3f at, Vector3f dir, Vector3f edge, float size) {
        pose.translate(at.x / 16, at.y / 16, at.z / 16);
        Vector3f y = new Vector3f(dir).normalize(), x = new Vector3f(edge);
        x.sub(new Vector3f(y).mul(x.dot(y)));
        if (x.lengthSquared() < 1e-5f) {
            x.set(1, 0, 0).sub(new Vector3f(y).mul(y.x));
        }
        x.normalize();
        Vector3f z = new Vector3f(x).cross(y);
        pose.mulPoseMatrix(new Matrix4f(x.x, x.y, x.z, 0, y.x, y.y, y.z, 0, z.x, z.y, z.z, 0, 0, 0, 0, 1));
        pose.last().normal().mul(new Matrix3f(x.x, x.y, x.z, y.x, y.y, y.z, z.x, z.y, z.z));
        pose.scale(size, size, size);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, T who, float limb, float amount, float partial, float age, float yaw, float pitch) {
        Motion.Actor a = Motion.live;
        if (a == null || who.isInvisible()) {
            return;
        }
        if (a.hunt >= 0) {
            if (getParentModel() instanceof net.minecraft.client.model.HumanoidModel<?> body && a.hunt <= Draws.SHORT) { // ống tên trên lưng
                pose.pushPose();
                body.body.translateAndRotate(pose);
                pose.translate(0.1, 0.68, 0.2);
                pose.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(180 - 24));
                pose.scale(0.95f, 0.95f, 0.95f);
                Bows.quiver(who == net.minecraft.client.Minecraft.getInstance().player ? io.github.ducklearnit.vaeloria.core.Tip.at(io.github.ducklearnit.vaeloria.client.ClientState.quiver.pick()) : io.github.ducklearnit.vaeloria.core.Tip.STEEL, pose, buffers, light);
                pose.popPose();
            }
            Draws.carried(who, a, pose, buffers, light, partial);
            return;
        }
        if (a.hold >= 0) {
            Stands.carried(who, a, pose, buffers, light, partial);
            return;
        }
        if (a.staff) {
            pose.pushPose();
            place(pose, a.hand[0], a.dir[0], a.edge[0], 0.98f);
            pose.translate(-0.5, -0.5, -0.5);
            Staffs.get().renderByItem(a.held, ItemDisplayContext.NONE, pose, buffers, light, OverlayTexture.NO_OVERLAY);
            pose.popPose();
            return;
        }
        float size = a.style == Swings.DAI ? 0.8f : 0.86f;
        Swings.Fighter f = Swings.of(who);
        float shine = f == null ? 0 : Swings.shine(f, partial);
        boolean drawn = Swords.drawn(a.held), sheathed = drawn && a.now.v[Frame.SHEATH] > 0.5f;
        Vector3f hipDir = new Vector3f(-0.25f, -0.28f, 0.92f), hipEdge = new Vector3f(0.1f, 1, 0.3f);
        if (drawn) {
            a.hipTurn.transform(hipDir);
            a.hipTurn.transform(hipEdge);
            hipDir.set(-hipDir.x, -hipDir.y, hipDir.z);
            hipEdge.set(-hipEdge.x, -hipEdge.y, hipEdge.z);
            pose.pushPose();
            place(pose, a.hip, hipDir, hipEdge, size);
            Swords.sheath(a.held, pose, buffers, light);
            if (sheathed) {
                Swords.draw(a.held, pose, buffers, light, shine, false);
            }
            pose.popPose();
        }
        if (!sheathed) {
            pose.pushPose();
            place(pose, a.hand[0], a.dir[0], a.edge[0], size);
            Swords.draw(a.held, pose, buffers, light, shine, false);
            pose.popPose();
        }
        if (a.style == Swings.SONG) {
            pose.pushPose();
            place(pose, a.hand[1], a.dir[1], a.edge[1], size);
            Swords.draw(a.held, pose, buffers, light, shine, false);
            pose.popPose();
        }
    }
}
