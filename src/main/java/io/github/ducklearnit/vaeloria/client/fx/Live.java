package io.github.ducklearnit.vaeloria.client.fx;

/** Một hiệu ứng đang diễn: tự thêm mảnh bay mỗi tick và tự vẽ mỗi khung hình. */
abstract class Live {
    int age;
    int life;

    Live(int life) {
        this.life = life;
    }

    void tick() {}

    void draw(Brush b, float time, float t) {}
}
