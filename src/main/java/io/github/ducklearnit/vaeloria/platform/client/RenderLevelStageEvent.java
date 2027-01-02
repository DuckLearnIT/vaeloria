package io.github.ducklearnit.vaeloria.platform.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.ducklearnit.vaeloria.platform.Event;
import net.minecraft.client.Camera;
import org.joml.Matrix4f;

/**
 * Đang vẽ thế giới, tới một chặng nhất định. Từ 1.21 góc quay của camera nằm sẵn trong ma trận của RenderSystem,
 * nên {@link #getPoseStack()} chỉ là ma trận đơn vị; cần góc nhìn để tự tính thì lấy {@link #getView()}.
 */
public class RenderLevelStageEvent extends Event {
    public enum Stage { AFTER_ENTITIES, AFTER_PARTICLES }

    private final Stage stage;
    private final PoseStack poseStack = new PoseStack();
    private final Matrix4f view;
    private final Matrix4f projectionMatrix;
    private final Camera camera;
    private final float partialTick;

    public RenderLevelStageEvent(Stage stage, Matrix4f view, Matrix4f projectionMatrix, Camera camera, float partialTick) {
        this.stage = stage;
        this.view = view;
        this.projectionMatrix = projectionMatrix;
        this.camera = camera;
        this.partialTick = partialTick;
    }

    public Stage getStage() {
        return stage;
    }

    public PoseStack getPoseStack() {
        return poseStack;
    }

    public Matrix4f getView() {
        return view;
    }

    public Matrix4f getProjectionMatrix() {
        return projectionMatrix;
    }

    public Camera getCamera() {
        return camera;
    }

    public float getPartialTick() {
        return partialTick;
    }
}
