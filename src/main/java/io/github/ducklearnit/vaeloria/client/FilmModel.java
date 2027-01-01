package io.github.ducklearnit.vaeloria.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;

/**
 * Người có khuỷu tay và đầu gối, dùng chung skin 64x64 của game. Thân là gốc của đầu và hai tay nên cúi người thì tay đi theo.
 * Bản lề đặt ở mép phía ngoài chỗ gập, nên gập lại không hở khe.
 */
final class FilmModel {
    private final ModelPart torso;
    private final ModelPart head;
    private final ModelPart[] arm = new ModelPart[2];
    private final ModelPart[] fore = new ModelPart[2];
    private final ModelPart[] leg = new ModelPart[2];
    private final ModelPart[] shin = new ModelPart[2];
    private final boolean slim;

    /** {@code grow} phồng ra ngoài, dùng cho lớp giáp. */
    FilmModel(boolean slim, float grow) {
        this.slim = slim;
        int w = slim ? 3 : 4;
        head = part(List.of(box(0, 0, -4, -8, -4, 8, 8, 8, grow, ALL), box(32, 0, -4, -8, -4, 8, 8, 8, grow + 0.5f, ALL)), Map.of());
        head.setPos(0, -12, 0);
        for (int i = 0; i < 2; i++) {
            boolean right = i == 0;
            float x = right ? slim ? -2 : -3 : -1, middle = x + w / 2f;
            fore[i] = lower(right ? 40 : 32, right ? 16 : 48, right ? 40 : 48, right ? 32 : 48, w, -4, grow);
            fore[i].setPos(middle, 4, 2);
            arm[i] = part(upper(right ? 40 : 32, right ? 16 : 48, right ? 40 : 48, right ? 32 : 48, x, -2, w, grow), Map.of("fore", fore[i]));
            arm[i].setPos(right ? -5 : 5, slim ? -9.5f : -10, 0);
            shin[i] = lower(right ? 0 : 16, right ? 16 : 48, 0, right ? 32 : 48, 4, 0, grow);
            shin[i].setPos(0, 6, -2);
            leg[i] = part(upper(right ? 0 : 16, right ? 16 : 48, 0, right ? 32 : 48, -2, 0, 4, grow), Map.of("shin", shin[i]));
            leg[i].setPos(right ? -1.9f : 1.9f, 12, 0);
        }
        torso = part(List.of(box(16, 16, -4, -12, -2, 8, 12, 4, grow, ALL), box(16, 32, -4, -12, -2, 8, 12, 4, grow + 0.25f, ALL)),
                Map.of("head", head, "right", arm[0], "left", arm[1]));
        torso.setPos(0, 12, 0);
    }

    private static final EnumSet<Direction> ALL = EnumSet.allOf(Direction.class);
    private static final EnumSet<Direction> TIP = EnumSet.of(Direction.UP);
    private static final EnumSet<Direction> OPEN = EnumSet.complementOf(TIP);

    private static ModelPart part(List<ModelPart.Cube> cubes, Map<String, ModelPart> children) {
        return new ModelPart(cubes, children);
    }

    private static ModelPart.Cube box(int u, int v, float x, float y, float z, float w, float h, float d, float grow, EnumSet<Direction> faces) {
        return new ModelPart.Cube(u, v, x, y, z, w, h, d, grow, grow, grow, false, 64, 64, faces);
    }

    private static List<ModelPart.Cube> upper(int u, int v, int u2, int v2, float x, float y, int w, float grow) {
        return List.of(box(u, v, x, y, -2, w, 6, 4, grow, ALL), box(u2, v2, x, y, -2, w, 6, 4, grow + 0.25f, ALL));
    }

    /** Nửa dưới: mặt bên lấy nửa dưới của ô da, đầu mút lấy đúng hình bàn tay, bàn chân. {@code z} -4 là bản lề ở mép sau (khuỷu), 0 là ở mép trước (gối). */
    private static ModelPart lower(int u, int v, int u2, int v2, int w, float z, float grow) {
        float x = -w / 2f, slip = 0.012f;
        return part(List.of(box(u, v + 6, x, 0, z, w, 6, 4, grow + slip, OPEN), box(u, v, x, -6, z, w, 12, 4, grow + slip, TIP),
                box(u2, v2 + 6, x, 0, z, w, 6, 4, grow + 0.25f + slip, OPEN), box(u2, v2, x, -6, z, w, 12, 4, grow + 0.25f + slip, TIP)), Map.of());
    }

    void pose(float[] p) {
        float r = Mth.DEG_TO_RAD;
        torso.setRotation(p[FilmPose.LEAN] * r, p[FilmPose.TWIST] * r, p[FilmPose.TILT] * r);
        head.setRotation(p[FilmPose.HX] * r, (p[FilmPose.HY] - p[FilmPose.TWIST]) * r, p[FilmPose.HZ] * r);
        for (int i = 0; i < 2; i++) {
            int a = i == 0 ? FilmPose.RA : FilmPose.LA, l = i == 0 ? FilmPose.RL : FilmPose.LL;
            arm[i].setRotation(p[a] * r, p[a + 1] * r, p[a + 2] * r);
            fore[i].setRotation(-p[a + 3] * r, 0, 0);
            leg[i].setRotation(p[l] * r, p[l + 1] * r, p[l + 2] * r);
            shin[i].setRotation(p[l + 3] * r, 0, 0);
        }
    }

    /** Dời và ngả cả người, gọi trước khi vẽ hay gắn đồ vào tay. */
    static void root(PoseStack pose, float[] p) {
        pose.translate(p[FilmPose.SIDE] / 16f, p[FilmPose.DOWN] / 16f, -p[FilmPose.FWD] / 16f);
        if (p[FilmPose.PITCH] != 0 || p[FilmPose.ROLL] != 0) {
            pose.translate(0, 1.5, 0);
            pose.mulPose(com.mojang.math.Axis.XP.rotationDegrees(p[FilmPose.PITCH]));
            pose.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(p[FilmPose.ROLL]));
            pose.translate(0, -1.5, 0);
        }
    }

    void render(PoseStack pose, VertexConsumer buffer, int light, int overlay) {
        torso.render(pose, buffer, light, overlay);
        leg[0].render(pose, buffer, light, overlay);
        leg[1].render(pose, buffer, light, overlay);
    }

    /** Đưa hệ trục tới chỗ món đồ trong tay, giống cách game gốc đặt đồ trong tay người. */
    void hand(PoseStack pose, boolean right) {
        int i = right ? 0 : 1;
        torso.translateAndRotate(pose);
        arm[i].translateAndRotate(pose);
        fore[i].translateAndRotate(pose);
        float middle = (right ? slim ? -2 : -3 : -1) + (slim ? 1.5f : 2);
        pose.translate(-middle / 16f, -4 / 16f, -2 / 16f);
    }
}
