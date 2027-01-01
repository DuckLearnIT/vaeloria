package io.github.ducklearnit.vaeloria.core;

/** Năm nhát căn bản của kiếm, tên gọi theo hướng lưỡi đi nhìn từ phía người chém. */
public enum Cut {
    LEFT('T', "Trái", -1, 0), RIGHT('P', "Phải", 1, 0), DOWN('B', "Bổ", 0, 1), UP('H', "Hất", 0, -1), THRUST('D', "Đâm", 0, 0);

    /** Camera quay quá chừng này độ trong lúc bấm thì mới tính là vẩy. */
    public static final double FLICK = 3.6;

    public final char key;
    public final String title;
    /** Hướng trên màn hình: x sang phải, y xuống dưới. */
    public final int x;
    public final int y;

    Cut(char key, String title, int x, int y) {
        this.key = key;
        this.title = title;
        this.x = x;
        this.y = y;
    }

    public int bit() {
        return 1 << ordinal();
    }

    public static Cut of(char key) {
        for (Cut cut : values()) {
            if (cut.key == key) {
                return cut;
            }
        }
        return null;
    }

    /** Đọc cú vẩy: {@code dx} là số độ camera quay sang phải, {@code dy} là cúi xuống. Không vẩy là đâm. */
    public static Cut read(double dx, double dy) {
        if (Math.hypot(dx, dy) < FLICK) {
            return THRUST;
        }
        return Math.abs(dx) >= Math.abs(dy) ? dx < 0 ? LEFT : RIGHT : dy < 0 ? UP : DOWN;
    }
}
