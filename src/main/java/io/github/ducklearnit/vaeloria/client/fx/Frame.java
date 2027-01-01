package io.github.ducklearnit.vaeloria.client.fx;

import net.minecraft.util.Mth;

/**
 * Một dáng người. Hệ trục: x sang phải, y lên, z ra sau lưng; độ dài tính bằng điểm ảnh của da (một khối là 16), gốc ở giữa hai bàn chân.
 * Góc tính bằng radian: xoay dương là quay sang trái, cúi dương là ngả về trước, nghiêng dương là ngả sang phải, chân dương là đưa ra trước.
 */
final class Frame {
    static final int AIM = 0, HIP_YAW = 1, HIP_X = 2, HIP_Z = 3, LEG_R = 4, OUT_R = 5, LEG_L = 6, OUT_L = 7, W_LEGS = 8;
    static final int PITCH = 9, YAW = 10, ROLL = 11, W_TORSO = 12;
    static final int HAND_R = 13, W_R = 16, DIR_R = 17, AXIS_R = 20;
    static final int HAND_L = 23, W_L = 26, GRIP = 27, DIR_L = 28, AXIS_L = 31;
    static final int NOD = 34, SHEATH = 35, SIZE = 36;

    final float[] v = new float[SIZE];

    Frame copy() {
        return new Frame().set(this);
    }

    Frame set(Frame o) {
        System.arraycopy(o.v, 0, v, 0, SIZE);
        return this;
    }

    Frame toward(Frame o, float t) {
        for (int i = 0; i < SIZE; i++) {
            v[i] = Mth.lerp(t, v[i], o.v[i]);
        }
        return this;
    }

    Frame hips(float yaw, float x, float z) {
        v[HIP_YAW] = yaw;
        v[HIP_X] = x;
        v[HIP_Z] = z;
        return this;
    }

    Frame legs(float right, float outRight, float left, float outLeft) {
        v[LEG_R] = right;
        v[OUT_R] = outRight;
        v[LEG_L] = left;
        v[OUT_L] = outLeft;
        v[W_LEGS] = 1;
        return this;
    }

    Frame torso(float pitch, float yaw, float roll) {
        v[PITCH] = pitch;
        v[YAW] = yaw;
        v[ROLL] = roll;
        v[W_TORSO] = 1;
        return this;
    }

    private Frame three(int at, float x, float y, float z) {
        v[at] = x;
        v[at + 1] = y;
        v[at + 2] = z;
        return this;
    }

    /** Tay phải: bàn tay ở đâu, lưỡi chỉ hướng nào. */
    Frame right(float x, float y, float z, float dx, float dy, float dz) {
        v[W_R] = 1;
        return three(HAND_R, x, y, z).three(DIR_R, dx, dy, dz);
    }

    Frame left(float x, float y, float z, float dx, float dy, float dz) {
        v[W_L] = 1;
        v[GRIP] = 0;
        return three(HAND_L, x, y, z).three(DIR_L, dx, dy, dz);
    }

    /** Trục mà lưỡi đang quay quanh, để biết mép nào đi trước. */
    Frame axis(float x, float y, float z) {
        return three(AXIS_R, x, y, z).three(AXIS_L, x, y, z);
    }

    /** Tay trái cùng nắm chuôi. */
    Frame both() {
        v[W_L] = 1;
        v[GRIP] = 1;
        return this;
    }

    Frame put(int at, float value) {
        v[at] = value;
        return this;
    }

    Frame add(int at, float value) {
        v[at] += value;
        return this;
    }

    /** Đổi bên trái phải. */
    Frame mirror() {
        for (int i : new int[] {HIP_YAW, HIP_X, YAW, ROLL}) {
            v[i] = -v[i];
        }
        swap(LEG_R, LEG_L, 2);
        swap(HAND_R, HAND_L, 4);
        swap(DIR_R, DIR_L, 3);
        swap(AXIS_R, AXIS_L, 3);
        for (int i : new int[] {HAND_R, HAND_L, DIR_R, DIR_L}) {
            v[i] = -v[i];
        }
        for (int i : new int[] {AXIS_R + 1, AXIS_R + 2, AXIS_L + 1, AXIS_L + 2}) {
            v[i] = -v[i];
        }
        return this;
    }

    private void swap(int a, int b, int n) {
        for (int i = 0; i < n; i++) {
            float t = v[a + i];
            v[a + i] = v[b + i];
            v[b + i] = t;
        }
    }
}
