package io.github.ducklearnit.vaeloria.world;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;

/** Bản đồ vẽ sẵn, đọc một lần từ các ảnh trong {@code data/vaeloria/world}. Tâm ảnh là (0, 0). */
public final class WorldMap {
    public static final int SIZE = 4608;
    public static final int HALF = SIZE / 2;
    public static final int SEA_LEVEL = 63;
    private static final int OCEAN_FLOOR = 44;
    private static final String ROOT = "/data/vaeloria/world/";

    public record Town(String name, String kingdom, String kind, int x, int z, int y, int radius) {}

    public record Region(String name, String kingdom, int min, int max) {}

    public record Gate(String name, List<int[]> points, String opens) {}

    /** Lớp phủ: {@code mix} pha loang theo mảng, {@code bands} là vỉa đá ngang theo độ cao. */
    public record Cover(List<String> mix, List<String> bands) {}

    private static final class Info {
        List<String> biomes;
        LinkedHashMap<String, Town> towns;
        LinkedHashMap<String, Gate> gates;
        LinkedHashMap<String, Region> regions;
        List<Cover> covers;
    }

    private static final WorldMap INSTANCE = new WorldMap();

    private final byte[] height = pixels("height.png", SIZE);
    private final byte[] biome = pixels("biome.png", SIZE / 4);
    private final byte[] barrier = pixels("barrier.png", SIZE / 4);
    private final byte[] cover = pixels("cover.png", SIZE);
    private final Info info;

    private WorldMap() {
        try (InputStream in = open("world.json")) {
            info = new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), Info.class);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static WorldMap get() {
        return INSTANCE;
    }

    /** Độ cao của khối đất trên cùng. */
    public int height(int x, int z) {
        return inside(x, z) ? height[(z + HALF) * SIZE + x + HALF] & 0xFF : OCEAN_FLOOR;
    }

    /** Số thứ tự lớp phủ, tính từ 1; 0 là đất cỏ bình thường của biome. */
    public int coverIndex(int x, int z) {
        return inside(x, z) ? cover[(z + HALF) * SIZE + x + HALF] & 0xFF : 0;
    }

    public List<Cover> covers() {
        return info.covers;
    }

    public int biomeIndex(int x, int z) {
        return inside(x, z) ? biome[cell(x, z)] & 0xFF : info.biomes.indexOf("vaeloria:storm");
    }

    public String regionId(int x, int z) {
        return info.biomes.get(biomeIndex(x, z)).substring("vaeloria:".length());
    }

    public Region region(String id) {
        return info.regions.get(id);
    }

    public boolean barrier(int x, int z) {
        return inside(x, z) && barrier[cell(x, z)] != 0;
    }

    public List<String> biomes() {
        return info.biomes;
    }

    public Map<String, Town> towns() {
        return info.towns;
    }

    public Map<String, Gate> gates() {
        return info.gates;
    }

    /** Khu dân cư chứa điểm này, kể cả phần rìa rộng thêm {@code margin}, hoặc null. */
    public Town townAt(int x, int z, int margin) {
        for (Town town : info.towns.values()) {
            long dx = x - town.x, dz = z - town.z, r = town.radius + margin;
            if (dx * dx + dz * dz < r * r) {
                return town;
            }
        }
        return null;
    }

    private static boolean inside(int x, int z) {
        return x >= -HALF && x < HALF && z >= -HALF && z < HALF;
    }

    private static int cell(int x, int z) {
        return ((z + HALF) >> 2) * (SIZE / 4) + ((x + HALF) >> 2);
    }

    static InputStream open(String name) throws IOException {
        InputStream in = WorldMap.class.getResourceAsStream(ROOT + name);
        if (in == null) {
            throw new IOException("Thiếu file " + ROOT + name + " trong mod");
        }
        return in;
    }

    private static byte[] pixels(String name, int size) {
        try (InputStream in = open(name)) {
            BufferedImage image = ImageIO.read(in);
            if (image.getWidth() != size || image.getHeight() != size) {
                throw new IllegalStateException(name + " phải rộng " + size + " pixel");
            }
            int[] row = image.getRaster().getPixels(0, 0, size, size, (int[]) null);
            byte[] out = new byte[row.length];
            for (int i = 0; i < row.length; i++) {
                out[i] = (byte) row[i];
            }
            return out;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
