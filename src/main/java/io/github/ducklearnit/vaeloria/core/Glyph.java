package io.github.ducklearnit.vaeloria.core;

import java.util.ArrayList;
import java.util.List;

/** Các nét vẽ phép. Trục y hướng xuống như trên màn hình. Nét đầu chọn hệ, nét sau chọn hình phép. */
public enum Glyph {
    FIRE(true, "Hỏa", closed(0, -1, 0.95, 0.7, -0.95, 0.7)),
    ICE(true, "Băng", open(-1, -0.7, -0.5, 0.7, 0, -0.5, 0.5, 0.7, 1, -0.7)),
    WIND(true, "Phong", waves()),
    WATER(true, "Thủy", bowl()),
    EARTH(true, "Thổ", closed(-0.8, -0.8, 0.8, -0.8, 0.8, 0.8, -0.8, 0.8)),
    WOOD(true, "Mộc", letterH()),
    THUNDER(true, "Lôi", open(-0.8, -0.8, 0.8, -0.8, -0.8, 0.8, 0.8, 0.8)),
    LIGHT(true, "Quang", star()),

    BOLT(false, "Bắn", open(0, 1, 0, -1)),
    SPREAD(false, "Lan", waves()),
    SWIRL(false, "Xoáy", spirals()),
    FALL(false, "Giáng", open(-0.75, -0.9, 0, 0.9, 0.75, -0.9)),
    RISE(false, "Trồi", open(-0.75, 0.9, 0, -0.9, 0.75, 0.9)),
    GUARD(false, "Hộ", circle()),
    WALL(false, "Tường", open(-1, 0, 1, 0)),
    TRAP(false, "Bẫy", open(-0.9, 0.8, -0.6, -0.8, 0, 0.5, 0.6, -0.8, 0.9, 0.8)),
    BIND(false, "Trói", hooks()),
    RUSH(false, "Lướt", eight());

    /** Nét này chọn hệ hay chọn hình. */
    public final boolean element;
    public final String title;
    /** Các cách vẽ được chấp nhận, mỗi cách là dãy x, y. Chiều ngược lại thì bộ nhận nét tự thử. */
    final List<double[]> forms;

    Glyph(boolean element, String title, List<double[]> forms) {
        this.element = element;
        this.title = title;
        this.forms = forms;
    }

    public String id() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }

    /** Nét mẫu để vẽ gợi ý trên màn hình. */
    public double[] shape() {
        return forms.get(0);
    }

    private static List<double[]> open(double... points) {
        return List.of(points);
    }

    /** Hình khép kín: người vẽ có thể bắt đầu từ góc nào hoặc giữa cạnh nào cũng được. */
    private static List<double[]> closed(double... corners) {
        List<double[]> forms = new ArrayList<>();
        int n = corners.length / 2;
        for (int start = 0; start < n; start++) {
            for (int half = 0; half < 2; half++) {
                double[] form = new double[(n + 1 + half) * 2];
                int k = 0;
                if (half == 1) {
                    int b = (start + n - 1) % n;
                    form[k++] = (corners[start * 2] + corners[b * 2]) / 2;
                    form[k++] = (corners[start * 2 + 1] + corners[b * 2 + 1]) / 2;
                }
                for (int i = 0; i < n; i++) {
                    form[k++] = corners[(start + i) % n * 2];
                    form[k++] = corners[(start + i) % n * 2 + 1];
                }
                form[k++] = form[0];
                form[k] = form[1];
                forms.add(form);
            }
        }
        return forms;
    }

    private interface Curve {
        double at(double t);
    }

    private static double[] curve(int dots, Curve x, Curve y) {
        double[] form = new double[dots * 2];
        for (int i = 0; i < dots; i++) {
            double t = i / (dots - 1.0);
            form[i * 2] = x.at(t);
            form[i * 2 + 1] = y.at(t);
        }
        return form;
    }

    /** Lượn sóng một nhịp hoặc nhịp rưỡi, bắt đầu lên hay xuống đều được. */
    private static List<double[]> waves() {
        List<double[]> forms = new ArrayList<>();
        for (double beats : new double[] {1, 1.5, 2}) {
            for (int side : new int[] {-1, 1}) {
                forms.add(curve(40, t -> t * 2 - 1, t -> side * 0.36 * Math.sin(t * Math.PI * 2 * beats)));
            }
        }
        return forms;
    }

    private static List<double[]> bowl() {
        return List.of(curve(40, t -> -0.75 * Math.cos(t * Math.PI), t -> t < 0.5 ? -0.9 + 1.8 * Math.pow(Math.sin(t * Math.PI), 0.55) : -0.9 + 1.8 * Math.pow(Math.sin(t * Math.PI), 0.55)),
                open(-0.7, -0.9, -0.7, 0.2, -0.5, 0.7, 0, 0.9, 0.5, 0.7, 0.7, 0.2, 0.7, -0.9).get(0));
    }

    /** Chữ h một nét: sổ xuống, ngược lên nửa thân rồi vòng sang phải. */
    private static List<double[]> letterH() {
        return open(-0.55, -1, -0.55, 1, -0.55, 0.15, -0.3, -0.12, 0.1, -0.2, 0.42, -0.05, 0.55, 0.3, 0.55, 1);
    }

    /** Ngôi sao năm cánh một nét, bắt đầu từ cánh nào cũng được. */
    private static List<double[]> star() {
        double[] tips = new double[10];
        for (int i = 0; i < 5; i++) {
            double a = -Math.PI / 2 + i * Math.PI * 4 / 5;
            tips[i * 2] = Math.cos(a);
            tips[i * 2 + 1] = Math.sin(a);
        }
        return closed(tips);
    }

    private static List<double[]> circle() {
        List<double[]> forms = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            double from = i * Math.PI / 6;
            forms.add(curve(40, t -> Math.cos(from + t * Math.PI * 2), t -> Math.sin(from + t * Math.PI * 2)));
        }
        return forms;
    }

    /** Xoắn ốc từ trong ra, hai tới ba vòng, thuận hay ngược chiều kim. */
    private static List<double[]> spirals() {
        List<double[]> forms = new ArrayList<>();
        for (double turns : new double[] {1.75, 2.25, 2.75, 3.25}) {
            for (int side : new int[] {-1, 1}) {
                for (int i = 0; i < 8; i++) {
                    double from = i * Math.PI / 4;
                    forms.add(curve(90, t -> (0.08 + 0.92 * t) * Math.cos(from + side * t * turns * Math.PI * 2), t -> (0.08 + 0.92 * t) * Math.sin(from + side * t * turns * Math.PI * 2)));
                }
            }
        }
        return forms;
    }

    /** Móc câu: sổ thẳng rồi hất lên một bên, như chữ J hoặc J soi gương. */
    private static List<double[]> hooks() {
        List<double[]> forms = new ArrayList<>();
        for (int side : new int[] {-1, 1}) {
            forms.add(new double[] {-side * 0.4, -1, -side * 0.4, 0.45, -side * 0.28, 0.8, 0, 0.95, side * 0.3, 0.8, side * 0.45, 0.45});
        }
        return forms;
    }

    /** Số 8 nằm. */
    private static List<double[]> eight() {
        List<double[]> forms = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            double from = i * Math.PI / 6;
            forms.add(curve(60, t -> Math.sin(from + t * Math.PI * 2), t -> 0.5 * Math.sin(2 * (from + t * Math.PI * 2))));
        }
        return forms;
    }
}
