package io.github.ducklearnit.vaeloria.core;

/** Tám đầu tên. Trừ đầu thép, đầu nào cũng là món đồ phải làm hoặc mua, bắn trượt thì nhặt lại được. */
public enum Tip {
    STEEL("Đầu Thép", "", 0xD8E0E8, 1, 1),
    PIERCE("Đục Giáp", "tip_pierce", 0xA8B4D8, 0.95f, 0.82f),
    SAW("Răng Cưa", "tip_saw", 0xE07060, 0.85f, 0.95f),
    ROPE("Tên Dây", "tip_rope", 0xC8A878, 0.6f, 0.8f),
    BELL("Tên Chuông", "tip_bell", 0xFFD870, 0.5f, 0.85f),
    SMOKE("Tên Khói", "tip_smoke", 0xB8C0C8, 0.5f, 0.8f),
    OIL("Tên Dầu", "tip_oil", 0xC08840, 0.6f, 0.8f),
    SAP("Nhựa Cây", "tip_sap", 0xE0A850, 0.7f, 0.85f);

    public final String title;
    public final String item;
    public final int color;
    public final float power;
    public final float speed;

    Tip(String title, String item, int color, float power, float speed) {
        this.title = title;
        this.item = item;
        this.color = color;
        this.power = power;
        this.speed = speed;
    }

    public static Tip at(int i) {
        return values()[Math.floorMod(i, values().length)];
    }
}
