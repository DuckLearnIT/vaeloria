package io.github.ducklearnit.vaeloria.client.fx;

import net.minecraftforge.common.ForgeConfigSpec;

/** Ba nút chỉnh hiệu ứng phép, lưu theo máy người chơi. */
public final class FxConfig {
    public static final ForgeConfigSpec SPEC;
    private static final ForgeConfigSpec.IntValue LEVEL;
    private static final ForgeConfigSpec.BooleanValue SHAKE;
    private static final ForgeConfigSpec.BooleanValue FLASH;
    private static final String[] LEVELS = {"Ít", "Vừa", "Đủ"};

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        LEVEL = builder.comment("Mức hiệu ứng phép: 0 ít, 1 vừa, 2 đủ").defineInRange("muc_hieu_ung", 2, 0, 2);
        SHAKE = builder.comment("Rung màn hình khi phép lớn nổ").define("rung_man_hinh", true);
        FLASH = builder.comment("Chớp sáng màn hình khi phép lớn nổ").define("chop_sang", true);
        SPEC = builder.build();
    }

    private FxConfig() {}

    static int level() {
        return SPEC.isLoaded() ? LEVEL.get() : 2;
    }

    static boolean shake() {
        return !SPEC.isLoaded() || SHAKE.get();
    }

    static boolean flash() {
        return !SPEC.isLoaded() || FLASH.get();
    }

    /** Chữ trên nút thứ i trong sổ phép. */
    public static String text(int i) {
        return switch (i) {
            case 0 -> "Hiệu ứng: " + LEVELS[level()];
            case 1 -> "Rung: " + (shake() ? "bật" : "tắt");
            default -> "Chớp: " + (flash() ? "bật" : "tắt");
        };
    }

    public static void press(int i) {
        switch (i) {
            case 0 -> LEVEL.set((level() + 1) % 3);
            case 1 -> SHAKE.set(!shake());
            default -> FLASH.set(!flash());
        }
        SPEC.save();
    }
}
