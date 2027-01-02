package io.github.ducklearnit.vaeloria.client;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

/** Cờ người chơi tự cắm trên bản đồ. Mỗi thế giới một file nhỏ trong thư mục game, máy chủ không cần biết. */
final class Pins {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int MOST = 24;

    record Pin(double x, double y, double z, String name) {
        Vec3 at() {
            return new Vec3(x, y, z);
        }
    }

    private static List<Pin> pins = new ArrayList<>();
    private static Object world;

    private Pins() {}

    private static Path file() {
        Minecraft mc = Minecraft.getInstance();
        String id = mc.getSingleplayerServer() != null ? mc.getSingleplayerServer().getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).toAbsolutePath().normalize().getFileName().toString()
                : mc.getCurrentServer() != null ? mc.getCurrentServer().ip : "khac";
        return mc.gameDirectory.toPath().resolve("vaeloria").resolve("co-" + id.replaceAll("[^\\p{L}\\p{N} ._-]", "_") + ".json");
    }

    static List<Pin> all() {
        Object now = Minecraft.getInstance().level;
        if (world != now) {
            world = now;
            pins = new ArrayList<>();
            Path file = file();
            if (now != null && Files.exists(file)) {
                try {
                    List<Pin> read = new Gson().fromJson(Files.readString(file), new TypeToken<List<Pin>>() {}.getType());
                    if (read != null) {
                        pins.addAll(read);
                    }
                } catch (IOException | RuntimeException e) {
                    LOGGER.warn("Không đọc được cờ trên bản đồ: {}", file, e);
                }
            }
        }
        return pins;
    }

    static Pin add(Vec3 at) {
        List<Pin> all = all();
        if (all.size() >= MOST) {
            return null;
        }
        int n = 1;
        for (int i = 0; i < all.size(); i++) { // số nhỏ nhất chưa dùng
            if (all.get(i).name.equals("Cờ " + n)) {
                n++;
                i = -1;
            }
        }
        Pin pin = new Pin(at.x, at.y, at.z, "Cờ " + n);
        all.add(pin);
        save();
        return pin;
    }

    static void remove(Pin pin) {
        all().remove(pin);
        save();
    }

    private static void save() {
        try {
            Files.createDirectories(file().getParent());
            Files.writeString(file(), new Gson().toJson(pins));
        } catch (IOException e) {
            LOGGER.warn("Không lưu được cờ trên bản đồ", e);
        }
    }
}
