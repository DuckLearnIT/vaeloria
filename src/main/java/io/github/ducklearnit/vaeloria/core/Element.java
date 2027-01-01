package io.github.ducklearnit.vaeloria.core;

/** Ba sắc thái gốc của Vân Mạch khắc nhau: Hỏa khắc Băng, Băng khắc Phong, Phong khắc Hỏa. Năm hệ sau không khắc ai. */
public enum Element {
    FIRE("Hỏa", 0xFFFF9A4A), ICE("Băng", 0xFF9ADCF8), WIND("Phong", 0xFFB8F0C0),
    WATER("Thủy", 0xFF5AA0F0), EARTH("Thổ", 0xFFC89A60), WOOD("Mộc", 0xFF78C850), THUNDER("Lôi", 0xFFC8A0FF), LIGHT("Quang", 0xFFFFF0A0);

    private static final int CORE = 3;

    public final String title;
    public final int color;

    Element(String title, int color) {
        this.title = title;
        this.color = color;
    }

    /** @return null nếu chuỗi rỗng */
    public static Element of(String id) {
        return id == null || id.isEmpty() ? null : valueOf(id.toUpperCase(java.util.Locale.ROOT));
    }

    public String id() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }

    public Element next() {
        return values()[(ordinal() + 1) % CORE];
    }

    /** Hệ số khi đòn mang hệ này đánh vào kẻ mang hệ kia. */
    public double against(Element other) {
        return other == null || other == this || ordinal() >= CORE || other.ordinal() >= CORE ? 1 : next() == other ? 1.25 : 0.8;
    }
}
