package io.github.ducklearnit.vaeloria.core;

import net.minecraft.util.Mth;

/**
 * Vòng ngắm theo hơi thở, chạy giống hệt nhau ở máy khách và máy chủ.
 *
 * @param draw   số tick kéo tới hết cỡ
 * @param breath số tick của một nhịp co rồi nở
 */
public record Breath(int draw, int breath) {
    private static final Breath LONG = new Breath(18, 32);
    private static final Breath SHORT = new Breath(9, 18);
    private static final Breath SPEAR = new Breath(13, 26);
    private static final float TIGHT = 0.13f;

    public static Breath of(String style) {
        return switch (style) {
            case "doan_cung" -> SHORT;
            case "tho_bay" -> SPEAR;
            default -> LONG;
        };
    }

    /** Kéo nhanh hơn hay chậm hơn bình thường. */
    public Breath faster(float times) {
        return times == 1 ? this : new Breath(Math.max(3, Math.round(draw / times)), Math.max(8, Math.round(breath / times)));
    }

    /**
     * Vòng ngắm rộng bao nhiêu: 0 là nhỏ nhất, 1 là hết một nhịp thở, lớn hơn 1 là dây chưa căng.
     *
     * @param steady bậc thành thạo, 0 tới 4
     */
    public float ring(float held, int steady) {
        if (held < draw) {
            return 1 + 0.9f * (1 - Math.max(0, held) / draw);
        }
        float t = (held - draw) / breath, tired = Math.max(0, t - 2) * 0.2f;
        float wave = 0.5f + 0.5f * Mth.cos(t * Mth.TWO_PI);
        return Math.min(1, Math.min(0.7f, tired * (1 - 0.15f * steady)) + (1 - Math.min(0.7f, tired)) * wave);
    }

    public boolean perfect(float held, int steady) {
        return held >= draw && ring(held, steady) < TIGHT + 0.03f * steady;
    }

    /** Đang ở lần nhỏ nhất thứ mấy, 0 là dây chưa căng. */
    public int turn(float held) {
        return held < draw ? 0 : 1 + (int) ((held - draw) / breath);
    }

    /** Dây căng được bao nhiêu phần. */
    public float pull(float held) {
        return Mth.clamp(held / draw, 0, 1);
    }
}
