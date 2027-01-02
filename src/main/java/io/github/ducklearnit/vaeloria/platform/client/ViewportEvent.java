package io.github.ducklearnit.vaeloria.platform.client;

import com.mojang.blaze3d.shaders.FogShape;
import io.github.ducklearnit.vaeloria.platform.Event;
import net.minecraft.world.level.material.FogType;

/** Góc máy, tầm nhìn và sương. */
public abstract class ViewportEvent extends Event {
    private final double partialTick;

    protected ViewportEvent(double partialTick) {
        this.partialTick = partialTick;
    }

    public double getPartialTick() {
        return partialTick;
    }

    public static class ComputeCameraAngles extends ViewportEvent {
        private float yaw;
        private float pitch;
        private float roll;

        public ComputeCameraAngles(double partialTick, float yaw, float pitch, float roll) {
            super(partialTick);
            this.yaw = yaw;
            this.pitch = pitch;
            this.roll = roll;
        }

        public float getYaw() {
            return yaw;
        }

        public void setYaw(float yaw) {
            this.yaw = yaw;
        }

        public float getPitch() {
            return pitch;
        }

        public void setPitch(float pitch) {
            this.pitch = pitch;
        }

        public float getRoll() {
            return roll;
        }

        public void setRoll(float roll) {
            this.roll = roll;
        }
    }

    public static class ComputeFov extends ViewportEvent {
        private double FOV;

        public ComputeFov(double partialTick, double FOV) {
            super(partialTick);
            this.FOV = FOV;
        }

        public double getFOV() {
            return FOV;
        }

        public void setFOV(double FOV) {
            this.FOV = FOV;
        }
    }

    public static class ComputeFogColor extends ViewportEvent {
        private float red;
        private float green;
        private float blue;

        public ComputeFogColor(double partialTick, float red, float green, float blue) {
            super(partialTick);
            this.red = red;
            this.green = green;
            this.blue = blue;
        }

        public float getRed() {
            return red;
        }

        public void setRed(float red) {
            this.red = red;
        }

        public float getGreen() {
            return green;
        }

        public void setGreen(float green) {
            this.green = green;
        }

        public float getBlue() {
            return blue;
        }

        public void setBlue(float blue) {
            this.blue = blue;
        }
    }

    public static class RenderFog extends ViewportEvent {
        private final FogType type;
        private float nearPlaneDistance;
        private float farPlaneDistance;
        private FogShape fogShape;

        public RenderFog(double partialTick, FogType type, float nearPlaneDistance, float farPlaneDistance, FogShape fogShape) {
            super(partialTick);
            this.type = type;
            this.nearPlaneDistance = nearPlaneDistance;
            this.farPlaneDistance = farPlaneDistance;
            this.fogShape = fogShape;
        }

        public FogType getType() {
            return type;
        }

        public float getNearPlaneDistance() {
            return nearPlaneDistance;
        }

        public void setNearPlaneDistance(float nearPlaneDistance) {
            this.nearPlaneDistance = nearPlaneDistance;
        }

        public float getFarPlaneDistance() {
            return farPlaneDistance;
        }

        public void setFarPlaneDistance(float farPlaneDistance) {
            this.farPlaneDistance = farPlaneDistance;
        }

        public FogShape getFogShape() {
            return fogShape;
        }

        public void setFogShape(FogShape fogShape) {
            this.fogShape = fogShape;
        }
    }
}
