package io.github.ducklearnit.vaeloria.core;

/** Nhịp chém. Nhát kế ra đúng lúc nhát trước vừa hết thì đỡ tốn sức; ra sớm thì yếu, bấm loạn mãi thì yếu thêm. */
public final class Beat {
    /** Sau khi nhát trước hết, còn chừng này tick để nối đúng nhịp. */
    private static final int OPEN = 4;
    private static final float WEARY = 0.07f;
    private static final float FLOOR = 0.7f;

    private Beat() {}

    /**
     * @param since số tick từ nhát trước
     * @param beat  độ dài một nhát
     * @param rash  số nhát sớm liên tiếp vừa rồi
     */
    public static float power(int since, int beat, int rash) {
        float c = Math.min(1, since / (float) Math.max(1, beat));
        return (0.25f + 0.75f * c * c) * Math.max(FLOOR, 1 - WEARY * rash);
    }

    public static boolean perfect(int since, int beat, int wider) {
        return since >= beat - 1 - wider / 2 && since <= beat + OPEN + wider;
    }
}
