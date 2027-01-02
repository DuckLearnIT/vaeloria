package io.github.ducklearnit.vaeloria.client.fx;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat;
import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.core.Element;
import java.io.IOException;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4fStack;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL30;

/**
 * Bút vẽ hiệu ứng: gom mọi hình trong một khung hình vào vài lượt vẽ. Tọa độ truyền vào là tọa độ thế giới.
 * {@code solid} 0 là cộng sáng thuần, 1 là che hẳn phía sau; {@code heat} là độ trắng của lõi; {@code erode} 0 là nguyên, trên 1.15 là tan hết.
 */
public final class Brush {
    static ShaderInstance shader;
    private static final ResourceLocation SPRITES = Vaeloria.id("textures/fx/sprites.png");
    private static final ResourceLocation STREAKS = Vaeloria.id("textures/fx/streaks.png");
    private static final float CELL_U = 1f / Sprite.COLUMNS;
    private static final float CELL_V = 1f / Sprite.ROWS;
    private static final int STRIPS = 8;
    static final int BEAM = 0;
    static final int WEAVE = 1;
    static final int FLAME = 2;
    static final int WATER = 3;
    static final int GUST = 4;
    static final int BARK = 5;
    static final int SHINE = 6;
    static final int SOFT = 7;

    private final ByteBufferBuilder solidsRoom = new ByteBufferBuilder(1 << 16);
    private BufferBuilder solids;
    private final ByteBufferBuilder spritesRoom = new ByteBufferBuilder(1 << 17);
    private BufferBuilder sprites;
    private final ByteBufferBuilder streaksRoom = new ByteBufferBuilder(1 << 16);
    private BufferBuilder streaks;
    private final BufferBuilder[] circles = new BufferBuilder[Element.values().length];
    private final ByteBufferBuilder[] circleRooms = new ByteBufferBuilder[circles.length];
    private boolean open;
    private boolean loaded;
    private double cx;
    private double cy;
    private double cz;
    /** Hai trục của mặt phẳng nhìn. */
    final Vector3f right = new Vector3f();
    final Vector3f up = new Vector3f();
    int quads;
    int lastQuads;

    /** Ảnh có bộ thu nhỏ sẵn nên nét mảnh nhìn xa không bị răng cưa. */
    private static final class Smooth extends SimpleTexture {
        Smooth(ResourceLocation at) {
            super(at);
        }

        @Override
        public void load(ResourceManager manager) throws IOException {
            super.load(manager);
            if (!RenderSystem.isOnRenderThreadOrInit()) {
                RenderSystem.recordRenderCall(this::smooth);
            } else {
                smooth();
            }
        }

        private void smooth() {
            bind();
            GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_MAX_LEVEL, 4);
            GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_MAX_LOD, 4);
            GL30.glGenerateMipmap(GL11.GL_TEXTURE_2D);
            setFilter(true, true);
        }
    }

    Brush() {
        for (int i = 0; i < circles.length; i++) {
            circleRooms[i] = new ByteBufferBuilder(1 << 12);
        }
    }

    private static ResourceLocation circle(Element element) {
        return Vaeloria.id("textures/fx/circle_" + element.id() + ".png");
    }

    private void load() {
        TextureManager textures = Minecraft.getInstance().getTextureManager();
        textures.register(SPRITES, new Smooth(SPRITES));
        textures.register(STREAKS, new Smooth(STREAKS));
        for (Element element : Element.values()) {
            textures.register(circle(element), new Smooth(circle(element)));
        }
        loaded = true;
    }

    /** Mở bút cho khung hình mới, gọi bao nhiêu lần cũng được. */
    void begin() {
        if (open) {
            return;
        }
        if (!loaded) {
            load();
        }
        Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        cx = camera.getPosition().x;
        cy = camera.getPosition().y;
        cz = camera.getPosition().z;
        net.minecraft.client.multiplayer.ClientLevel level = Minecraft.getInstance().level;
        day = level == null ? 0 : level.getBrightness(net.minecraft.world.level.LightLayer.SKY, camera.getBlockPosition()) / 15f * Mth.clamp((level.getSkyDarken(1) - 0.2f) / 0.8f, 0, 1);
        right.set(camera.getLeftVector()).negate();
        up.set(camera.getUpVector());
        solids = new BufferBuilder(solidsRoom, VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
        sprites = new BufferBuilder(spritesRoom, VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
        streaks = new BufferBuilder(streaksRoom, VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
        for (int i = 0; i < circles.length; i++) {
            circles[i] = new BufferBuilder(circleRooms[i], VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
        }
        quads = 0;
        open = true;
    }

    void flush(PoseStack pose) {
        if (!open) {
            return;
        }
        open = false;
        lastQuads = quads;
        if (shader == null || quads == 0) {
            drop(solids);
            drop(sprites);
            drop(streaks);
            for (BufferBuilder circle : circles) {
                drop(circle);
            }
            return;
        }
        Matrix4fStack view = RenderSystem.getModelViewStack();
        view.pushMatrix();
        view.mul(pose.last().pose());
        RenderSystem.applyModelViewMatrix();
        RenderSystem.setShader(() -> shader);
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        for (Element element : Element.values()) {
            draw(circles[element.ordinal()], circle(element));
        }
        draw(solids, SPRITES);
        draw(streaks, STREAKS);
        draw(sprites, SPRITES);
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        view.popMatrix();
        RenderSystem.applyModelViewMatrix();
    }

    private static void drop(BufferBuilder buffer) {
        MeshData done = buffer.build();
        if (done != null) {
            done.close();
        }
    }

    private static void draw(BufferBuilder buffer, ResourceLocation texture) {
        MeshData done = buffer.build();
        if (done != null) {
            RenderSystem.setShaderTexture(0, texture);
            BufferUploader.drawWithShader(done);
        }
    }

    /** Nền càng sáng thì ánh phép càng phải che bớt nền và bớt trắng, không thì giữa trưa chỉ còn một mảng nhạt. */
    private static float day;

    /** Độ đặc tối thiểu cho các nét vẽ kế tiếp; đặt xong nhớ trả về 0. */
    float solid;

    private int pack(float solid, float heat) {
        return (int) (Mth.clamp(Math.max(Math.max(solid, this.solid), day * 0.56f), 0, 1) * 255) | (int) (Mth.clamp(heat * (1 - 0.45f * day), 0, 1) * 127) << 8;
    }

    private static void put(BufferBuilder out, double x, double y, double z, float u, float v, int color, float alpha, int erode, int kind) {
        out.addVertex((float) x, (float) y, (float) z).setUv(u, v).setColor(color >> 16 & 255, color >> 8 & 255, color & 255, (int) (Mth.clamp(alpha, 0, 1) * 255)).setUv2(erode, kind);
    }

    double distance(double x, double y, double z) {
        return Math.sqrt((x - cx) * (x - cx) + (y - cy) * (y - cy) + (z - cz) * (z - cz));
    }

    /** Một ô ảnh trên mặt phẳng hai trục a (sang phải) và b (lên trên), đã nhân sẵn nửa cạnh. */
    void plane(Sprite sprite, double x, double y, double z, double ax, double ay, double az, double bx, double by, double bz, int color, float alpha, float erode, float solid, float heat) {
        if (alpha <= 0.004f) {
            return;
        }
        x -= cx;
        y -= cy;
        z -= cz;
        int e = (int) (Mth.clamp(erode, 0, 1.2f) * 255), k = pack(solid, heat);
        float u0 = sprite.u0, v0 = sprite.v0, u1 = u0 + CELL_U, v1 = v0 + CELL_V;
        BufferBuilder out = solid > 0.5f ? solids : sprites;
        put(out, x - ax - bx, y - ay - by, z - az - bz, u0, v1, color, alpha, e, k);
        put(out, x + ax - bx, y + ay - by, z + az - bz, u1, v1, color, alpha, e, k);
        put(out, x + ax + bx, y + ay + by, z + az + bz, u1, v0, color, alpha, e, k);
        put(out, x - ax + bx, y - ay + by, z - az + bz, u0, v0, color, alpha, e, k);
        quads++;
    }

    /** Luôn quay mặt về phía người nhìn. */
    void face(Sprite sprite, double x, double y, double z, float wide, float tall, float roll, int color, float alpha, float erode, float solid, float heat) {
        float c = Mth.cos(roll), s = Mth.sin(roll);
        plane(sprite, x, y, z, (right.x * c + up.x * s) * wide, (right.y * c + up.y * s) * wide, (right.z * c + up.z * s) * wide,
                (up.x * c - right.x * s) * tall, (up.y * c - right.y * s) * tall, (up.z * c - right.z * s) * tall, color, alpha, erode, solid, heat);
    }

    void glow(double x, double y, double z, float size, int color, float alpha) {
        if (size > 1.2f && FxConfig.level() == 0) {
            return;
        }
        face(Sprite.GLOW, x, y, z, size, size, 0, color, alpha, 0, 0, 0);
    }

    /** Nằm trên đất. */
    void flat(Sprite sprite, double x, double y, double z, float size, float turn, int color, float alpha, float erode, float solid, float heat) {
        float c = Mth.cos(turn) * size, s = Mth.sin(turn) * size;
        plane(sprite, x, y, z, c, 0, s, s, 0, -c, color, alpha, erode, solid, heat);
    }

    /** Dài theo một hướng, mặt rộng quay về phía người nhìn; đầu ảnh (phía trên) nằm ở hướng d. */
    void along(Sprite sprite, double x, double y, double z, double dx, double dy, double dz, float wide, float tall, int color, float alpha, float erode, float solid, float heat) {
        double l = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (l < 1e-5) {
            face(sprite, x, y, z, wide, tall, 0, color, alpha, erode, solid, heat);
            return;
        }
        dx /= l;
        dy /= l;
        dz /= l;
        double vx = x - cx, vy = y - cy, vz = z - cz, sx = dy * vz - dz * vy, sy = dz * vx - dx * vz, sz = dx * vy - dy * vx, sl = Math.sqrt(sx * sx + sy * sy + sz * sz);
        if (sl < 1e-4) {
            sx = right.x;
            sy = right.y;
            sz = right.z;
            sl = 1;
        }
        plane(sprite, x, y, z, sx / sl * wide, sy / sl * wide, sz / sl * wide, dx * tall, dy * tall, dz * tall, color, alpha, erode, solid, heat);
    }

    interface Along {
        float at(float t);
    }

    /**
     * Dải dài đi qua các điểm.
     *
     * @param points x, y, z nối tiếp nhau
     * @param count  số điểm
     * @param repeat số lần lặp ảnh trên một khối chiều dài
     */
    void ribbon(int strip, double[] points, int count, Along width, int color, int end, Along alpha, float scroll, float repeat, float erode, float solid, float heat) {
        if (count < 2) {
            return;
        }
        int e = (int) (Mth.clamp(erode, 0, 1.2f) * 255), k = pack(solid, heat);
        float v0 = (strip * 64 + 1) / (64f * STRIPS), v1 = (strip * 64 + 63) / (64f * STRIPS), u = scroll;
        double lx = 0, ly = 0, lz = 0, ox = 0, oy = 0, oz = 0;
        float lu = 0, la = 0;
        int lc = color;
        for (int i = 0; i < count; i++) {
            int a = Math.max(0, i - 1) * 3, b = Math.min(count - 1, i + 1) * 3;
            double x = points[i * 3] - cx, y = points[i * 3 + 1] - cy, z = points[i * 3 + 2] - cz;
            double dx = points[b] - points[a], dy = points[b + 1] - points[a + 1], dz = points[b + 2] - points[a + 2];
            double sx = dy * z - dz * y, sy = dz * x - dx * z, sz = dx * y - dy * x, sl = Math.sqrt(sx * sx + sy * sy + sz * sz);
            float t = i / (float) (count - 1), w = width.at(t), al = alpha.at(t);
            if (sl < 1e-6) {
                sl = 1;
            }
            sx *= w / sl;
            sy *= w / sl;
            sz *= w / sl;
            int c = color == end ? color : mix(color, end, t);
            if (i > 0) {
                double leg = Math.sqrt((x - lx) * (x - lx) + (y - ly) * (y - ly) + (z - lz) * (z - lz));
                u += (float) leg * repeat;
                if (al > 0.004f || la > 0.004f) {
                    put(streaks, lx - ox, ly - oy, lz - oz, lu, v1, lc, la, e, k);
                    put(streaks, x - sx, y - sy, z - sz, u, v1, c, al, e, k);
                    put(streaks, x + sx, y + sy, z + sz, u, v0, c, al, e, k);
                    put(streaks, lx + ox, ly + oy, lz + oz, lu, v0, lc, la, e, k);
                    quads++;
                }
            }
            lx = x;
            ly = y;
            lz = z;
            ox = sx;
            oy = sy;
            oz = sz;
            lu = u;
            la = al;
            lc = c;
        }
    }

    private final double[] scratch = new double[3 * 96];

    void beam(int strip, Vec3 from, Vec3 to, float width, int color, float alpha, float scroll, float repeat, float heat) {
        int n = 8;
        for (int i = 0; i < n; i++) {
            double t = i / (n - 1.0);
            scratch[i * 3] = from.x + (to.x - from.x) * t;
            scratch[i * 3 + 1] = from.y + (to.y - from.y) * t;
            scratch[i * 3 + 2] = from.z + (to.z - from.z) * t;
        }
        ribbon(strip, scratch, n, t -> width, color, color, t -> alpha * Math.min(1, Math.min(t, 1 - t) * 12 + 0.25f), scroll, repeat, 0, 0, heat);
    }

    /** Vòng dây khép kín quanh một tâm, trục do hai véc-tơ a, b chọn. */
    void hoop(int strip, double x, double y, double z, double ax, double ay, double az, double bx, double by, double bz, float width, int color, float alpha, float scroll, float repeat, float from, float span, float erode, float heat) {
        int n = Math.max(8, (int) (span * 5.2f) + 1);
        for (int i = 0; i < n; i++) {
            double t = from + span * i / (n - 1.0), c = Math.cos(t), s = Math.sin(t);
            scratch[i * 3] = x + ax * c + bx * s;
            scratch[i * 3 + 1] = y + ay * c + by * s;
            scratch[i * 3 + 2] = z + az * c + bz * s;
        }
        boolean closed = span > 6.2f;
        ribbon(strip, scratch, n, t -> width, color, color, t -> closed ? alpha : alpha * Mth.sin(t * Mth.PI), scroll, repeat, erode, 0, heat);
    }

    /**
     * Tia sét gãy khúc có nhánh. Cùng {@code seed} thì cùng hình, đổi seed vài tick một lần là nó giật.
     */
    void lightning(Vec3 from, Vec3 to, float width, float jag, long seed, int color, float alpha, int forks) {
        RandomSource random = RandomSource.create(seed);
        double length = from.distanceTo(to);
        int n = 17;
        double[] p = new double[n * 3];
        p[0] = from.x;
        p[1] = from.y;
        p[2] = from.z;
        p[48] = to.x;
        p[49] = to.y;
        p[50] = to.z;
        double off = length * jag;
        for (int step = 16; step > 1; step /= 2, off *= 0.55) {
            for (int i = step / 2; i < 16; i += step) {
                for (int axis = 0; axis < 3; axis++) {
                    p[i * 3 + axis] = (p[(i - step / 2) * 3 + axis] + p[(i + step / 2) * 3 + axis]) / 2 + random.triangle(0, off);
                }
            }
        }
        ribbon(SOFT, p, n, t -> width * 5, color, color, t -> alpha * 0.5f, 0, 0.1f, 0, 0, 0);
        ribbon(BEAM, p, n, t -> width * (1.25f - 0.5f * t), color, color, t -> alpha, 0, 0.1f, 0, 0, 1);
        for (int i = 0; i < forks; i++) {
            int at = 2 + random.nextInt(11);
            Vec3 root = new Vec3(p[at * 3], p[at * 3 + 1], p[at * 3 + 2]);
            Vec3 dir = to.subtract(from).normalize().add(random.triangle(0, 1), random.triangle(0, 1), random.triangle(0, 1)).scale(length * (0.1 + 0.16 * random.nextDouble()));
            lightning(root, root.add(dir), width * 0.5f, 0.22f, random.nextLong(), color, alpha * 0.8f, 0);
        }
    }

    /** Mặt cong: lưới điểm {@code rows} hàng, mỗi hàng {@code n} điểm x, y, z; màu và độ rõ riêng cho từng hàng. */
    void sheet(int strip, double[][] rows, int n, int[] colors, float[] alphas, float scroll, float repeat, float solid, float heat) {
        float v0 = (strip * 64 + 2) / (64f * STRIPS), v1 = (strip * 64 + 62) / (64f * STRIPS);
        int k = pack(solid, heat);
        for (int r = 0; r + 1 < rows.length; r++) {
            float a = Mth.lerp(r / (rows.length - 1f), v1, v0), b = Mth.lerp((r + 1) / (rows.length - 1f), v1, v0), u = scroll + r * 0.07f;
            for (int i = 0; i + 1 < n; i++) {
                int p = i * 3, q = p + 3;
                double[] x = rows[r], y = rows[r + 1];
                float next = u + repeat;
                put(streaks, x[p] - cx, x[p + 1] - cy, x[p + 2] - cz, u, a, colors[r], alphas[r], 0, k);
                put(streaks, x[q] - cx, x[q + 1] - cy, x[q + 2] - cz, next, a, colors[r], alphas[r], 0, k);
                put(streaks, y[q] - cx, y[q + 1] - cy, y[q + 2] - cz, next + 0.07f, b, colors[r + 1], alphas[r + 1], 0, k);
                put(streaks, y[p] - cx, y[p + 1] - cy, y[p + 2] - cz, u + 0.07f, b, colors[r + 1], alphas[r + 1], 0, k);
                u = next;
                quads++;
            }
        }
    }

    /**
     * Dải nằm giữa hai đường cong {@code inner} và {@code outer}, mỗi đường {@code n} điểm x, y, z: thân của vệt chém.
     * Mép ngoài mang màu {@code edge}, mép trong màu {@code deep}; độ rõ đổi dọc theo đường.
     */
    void fan(int strip, double[] inner, double[] outer, int n, int deep, int edge, Along alpha, float scroll, float repeat, float erode, float solid, float heat) {
        float v0 = (strip * 64 + 2) / (64f * STRIPS), v1 = (strip * 64 + 62) / (64f * STRIPS);
        int k = pack(solid, heat), e = (int) (Mth.clamp(erode, 0, 1.2f) * 255);
        for (int i = 0; i + 1 < n; i++) {
            int p = i * 3, q = p + 3;
            float a0 = alpha.at(i / (n - 1f)), a1 = alpha.at((i + 1) / (n - 1f)), u0 = scroll + i * repeat, u1 = u0 + repeat;
            if (a0 < 0.004f && a1 < 0.004f) {
                continue;
            }
            put(streaks, inner[p] - cx, inner[p + 1] - cy, inner[p + 2] - cz, u0, v1, deep, a0, e, k);
            put(streaks, inner[q] - cx, inner[q + 1] - cy, inner[q + 2] - cz, u1, v1, deep, a1, e, k);
            put(streaks, outer[q] - cx, outer[q + 1] - cy, outer[q + 2] - cz, u1, v0, edge, a1, e, k);
            put(streaks, outer[p] - cx, outer[p + 1] - cy, outer[p + 2] - cz, u0, v0, edge, a0, e, k);
            quads++;
        }
    }

    /** Màn sáng đứng quanh một vòng tròn, mờ dần lên trên. */
    void curtain(double x, double y, double z, float radius, float height, int color, float alpha, float turn) {
        if (FxConfig.level() == 0) {
            return;
        }
        int n = 20;
        float v1 = Sprite.WALL.v0 + CELL_V * 0.93f, v0 = Sprite.WALL.v0 + CELL_V * 0.06f;
        x -= cx;
        y -= cy;
        z -= cz;
        for (int i = 0; i < n; i++) {
            float a = turn + i * Mth.TWO_PI / n, b = turn + (i + 1) * Mth.TWO_PI / n;
            float u0 = Sprite.WALL.u0 + CELL_U * (0.14f + 0.144f * Math.abs(i % 10 - 5)), u1 = Sprite.WALL.u0 + CELL_U * (0.14f + 0.144f * Math.abs((i + 1) % 10 - 5));
            double x0 = x + Mth.cos(a) * radius, z0 = z + Mth.sin(a) * radius, x1 = x + Mth.cos(b) * radius, z1 = z + Mth.sin(b) * radius;
            put(sprites, x0, y, z0, u0, v1, color, alpha, 0, 0);
            put(sprites, x1, y, z1, u1, v1, color, alpha, 0, 0);
            put(sprites, x1, y + height, z1, u1, v0, color, alpha, 0, 0);
            put(sprites, x0, y + height, z0, u0, v0, color, alpha, 0, 0);
            quads++;
        }
    }

    /**
     * Vòng phép nhiều lớp quay ngược nhau. Phép hòa hệ thì hai lớp giữa lấy hoa văn của hệ thứ hai.
     *
     * @param a    trục ngang, {@code b} trục dọc của mặt vòng, cả hai dài bằng 1
     * @param open 0 là chưa vẽ nét nào, 1 là đã hiện đủ
     */
    void circle(double x, double y, double z, Vector3f a, Vector3f b, float radius, Element one, Element two, float alpha, float open, float time) {
        Vector3f n = new Vector3f(a).cross(b);
        Element other = two == null ? one : two;
        float[] turn = {time * 0.010f, -time * 0.017f, time * 0.030f, 0};
        float[] size = {1, 0.78f, 0.46f, 0.20f};
        for (int i = 0; i < 4; i++) {
            Element e = i == 1 || i == 2 ? other : one;
            float in = Mth.clamp(open * 1.9f - i * 0.28f, 0, 1), grow = 1 + (1 - in) * (1 - in) * (i % 2 == 0 ? 0.28f : -0.35f), r = radius * size[i] * grow * 1.075f, lift = radius * (i == 0 ? 0 : 0.014f * i);
            if (in <= 0) {
                continue;
            }
            float c = Mth.cos(turn[i]) * r, s = Mth.sin(turn[i]) * r;
            layer(circles[e.ordinal()], i, x + n.x * lift, y + n.y * lift, z + n.z * lift, a.x * c + b.x * s, a.y * c + b.y * s, a.z * c + b.z * s, b.x * c - a.x * s, b.y * c - a.y * s, b.z * c - a.z * s,
                    Palette.of(e).main, alpha * (i == 3 ? 1 : 0.95f), 1.14f * (1 - in), 0.5f, 0.55f);
        }
    }

    private void layer(BufferBuilder out, int cell, double x, double y, double z, double ax, double ay, double az, double bx, double by, double bz, int color, float alpha, float erode, float solid, float heat) {
        x -= cx;
        y -= cy;
        z -= cz;
        int e = (int) (Mth.clamp(erode, 0, 1.2f) * 255), k = pack(solid, heat);
        float u0 = cell % 2 * 0.5f, v0 = cell / 2 * 0.5f, u1 = u0 + 0.5f, v1 = v0 + 0.5f;
        put(out, x - ax - bx, y - ay - by, z - az - bz, u0, v1, color, alpha, e, k);
        put(out, x + ax - bx, y + ay - by, z + az - bz, u1, v1, color, alpha, e, k);
        put(out, x + ax + bx, y + ay + by, z + az + bz, u1, v0, color, alpha, e, k);
        put(out, x - ax + bx, y - ay + by, z - az + bz, u0, v0, color, alpha, e, k);
        quads++;
    }

    static final Vector3f EAST = new Vector3f(1, 0, 0);
    static final Vector3f NORTH = new Vector3f(0, 0, -1);

    void ground(double x, double y, double z, float radius, Element one, Element two, float alpha, float open, float time) {
        circle(x, y, z, EAST, NORTH, radius, one, two, alpha, open, time);
    }

    static int mix(int a, int b, float t) {
        int r = (int) Mth.lerp(t, a >> 16 & 255, b >> 16 & 255), g = (int) Mth.lerp(t, a >> 8 & 255, b >> 8 & 255), l = (int) Mth.lerp(t, a & 255, b & 255);
        return r << 16 | g << 8 | l;
    }
}
