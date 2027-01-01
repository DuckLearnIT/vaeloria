package io.github.ducklearnit.vaeloria.client.fx;

import io.github.ducklearnit.vaeloria.core.Element;

/** Ba sắc của mỗi hệ: nóng ở lõi, chính, và sẫm khi tan. */
enum Palette {
    FIRE(0xFFE2A0, 0xFF7A22, 0xC22A0C), ICE(0xF0FBFF, 0x86D2FF, 0x3C74E4), WIND(0xF2FFF4, 0x96F0C0, 0x38B48E), WATER(0xD2F4FF, 0x3C9AFF, 0x1A48D0),
    EARTH(0xFFE0A6, 0xD8934A, 0x8A5426), WOOD(0xF0FFB4, 0x80DC48, 0x2C8C38), THUNDER(0xF6EEFF, 0xB488FF, 0x5C34F0), LIGHT(0xFFFBE8, 0xFFDC7C, 0xFFA63A);

    final int hot;
    final int main;
    final int deep;

    Palette(int hot, int main, int deep) {
        this.hot = hot;
        this.main = main;
        this.deep = deep;
    }

    static Palette of(Element element) {
        return element == null ? LIGHT : values()[element.ordinal()];
    }
}
