package io.github.ducklearnit.vaeloria.client;

import net.minecraftforge.common.ForgeConfigSpec;

/** Các nút chỉnh cỡ chữ và chỉ dẫn nhiệm vụ, lưu theo máy người chơi. Đổi trong sổ tay, thẻ Tùy chỉnh. */
public final class GuideConfig {
    public static final ForgeConfigSpec SPEC;
    public static final String FILE = "vaeloria-giao-dien.toml";
    private static final ForgeConfigSpec.IntValue TEXT;
    private static final ForgeConfigSpec.IntValue TRAIL;
    private static final ForgeConfigSpec.BooleanValue MARKS;
    private static final ForgeConfigSpec.BooleanValue GLOW;
    private static final ForgeConfigSpec.BooleanValue BOARD;
    private static final ForgeConfigSpec.BooleanValue MINIMAP;
    static final int COUNT = 6;
    static final int NEVER = 0;
    static final int ASKED = 1;
    static final int ALWAYS = 2;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        TEXT = builder.comment("Cỡ chữ của khung thoại, sổ tay, bản đồ: 0 nhỏ, 1 vừa, 2 lớn").defineInRange("co_chu", 1, 0, 2);
        TRAIL = builder.comment("Vệt dẫn đường: 0 tắt, 1 khi cần, 2 luôn hiện").defineInRange("vet_dan_duong", ASKED, NEVER, ALWAYS);
        MARKS = builder.comment("Dấu trên người và chỗ của nhiệm vụ").define("dau_nhiem_vu", true);
        GLOW = builder.comment("Ánh sáng ở vật nhặt được, đọc được").define("vat_phat_sang", true);
        BOARD = builder.comment("Bảng việc đang theo ở góc màn hình").define("bang_nhiem_vu", true);
        MINIMAP = builder.comment("Bản đồ nhỏ ở góc màn hình").define("ban_do_nho", true);
        SPEC = builder.build();
    }

    private GuideConfig() {}

    static int text() {
        return SPEC.isLoaded() ? TEXT.get() : 1;
    }

    static int trail() {
        return SPEC.isLoaded() ? TRAIL.get() : ASKED;
    }

    private static boolean on(ForgeConfigSpec.BooleanValue value) {
        return !SPEC.isLoaded() || value.get();
    }

    static boolean marks() {
        return on(MARKS);
    }

    static boolean glow() {
        return on(GLOW);
    }

    static boolean board() {
        return on(BOARD);
    }

    static boolean minimap() {
        return on(MINIMAP);
    }

    /** Tên và mức đang chọn của nút thứ i. */
    static String[] text(int i) {
        return switch (i) {
            case 0 -> new String[] {"Cỡ chữ", new String[] {"Nhỏ", "Vừa", "Lớn"}[text()], "Khung thoại, sổ tay, bản đồ và bảng nhiệm vụ."};
            case 1 -> new String[] {"Vệt dẫn đường", new String[] {"Tắt", "Khi cần", "Luôn hiện"}[trail()], "Khi cần: hiện lúc sang bước mới hoặc khi bạn bấm phím thao tác vào chỗ trống."};
            case 2 -> new String[] {"Dấu nhiệm vụ", marks() ? "Bật" : "Tắt", "Dấu kèm số mét trên đầu người, đồ vật cần tới."};
            case 3 -> new String[] {"Vật phát sáng", glow() ? "Bật" : "Tắt", "Ánh sáng nhẹ ở đồ nhặt được và giấy tờ đọc được."};
            case 4 -> new String[] {"Việc đang ghim", board() ? "Bật" : "Tắt", "Một dòng nhỏ dưới bản đồ nhỏ, báo việc cần làm."};
            default -> new String[] {"Bản đồ nhỏ", minimap() ? "Bật" : "Tắt", "Ở góc phải phía trên."};
        };
    }

    static void press(int i, int step) {
        switch (i) {
            case 0 -> TEXT.set(Math.floorMod(text() + step, 3));
            case 1 -> TRAIL.set(Math.floorMod(trail() + step, 3));
            case 2 -> MARKS.set(!marks());
            case 3 -> GLOW.set(!glow());
            case 4 -> BOARD.set(!board());
            default -> MINIMAP.set(!minimap());
        }
        SPEC.save();
    }
}
