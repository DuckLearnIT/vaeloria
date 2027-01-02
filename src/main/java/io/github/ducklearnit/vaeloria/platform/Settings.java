package io.github.ducklearnit.vaeloria.platform;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import org.slf4j.Logger;

/** File cấu hình nhỏ trong thư mục config, mỗi dòng {@code tên = giá trị}, giữ được file của bản Forge. */
public final class Settings {
    private static final Logger LOGGER = LogUtils.getLogger();

    private final Map<String, Value<?>> values;
    private Path file;

    private Settings(Map<String, Value<?>> values) {
        this.values = values;
    }

    public static class Value<T> {
        private final String note;
        private final Function<String, T> reader;
        private volatile T now;

        private Value(String note, T first, Function<String, T> reader) {
            this.note = note;
            this.reader = reader;
            now = first;
        }

        public T get() {
            return now;
        }

        public void set(T value) {
            now = value;
        }
    }

    public static final class IntValue extends Value<Integer> {
        private IntValue(String note, int first, int min, int max) {
            super(note, first, text -> Math.max(min, Math.min(max, Integer.parseInt(text))));
        }
    }

    public static final class BooleanValue extends Value<Boolean> {
        private BooleanValue(String note, boolean first) {
            super(note, first, text -> {
                if (!text.equals("true") && !text.equals("false")) {
                    throw new IllegalArgumentException(text);
                }
                return text.equals("true");
            });
        }
    }

    public static final class Builder {
        private final Map<String, Value<?>> values = new LinkedHashMap<>();
        private String note = "";

        public Builder comment(String text) {
            note = text;
            return this;
        }

        public IntValue defineInRange(String name, int first, int min, int max) {
            IntValue value = new IntValue(note, first, min, max);
            values.put(name, value);
            return value;
        }

        public BooleanValue define(String name, boolean first) {
            BooleanValue value = new BooleanValue(note, first);
            values.put(name, value);
            return value;
        }

        public Settings build() {
            return new Settings(values);
        }
    }

    public boolean isLoaded() {
        return file != null;
    }

    /** Dòng hỏng hay thiếu thì dùng mức mặc định, rồi ghi lại file cho đủ. */
    public void load(Path path) {
        if (Files.isRegularFile(path)) {
            try {
                for (String line : Files.readAllLines(path)) {
                    int at = line.indexOf('=');
                    if (at > 0 && !line.stripLeading().startsWith("#") && values.get(line.substring(0, at).strip()) instanceof Value<?> value) {
                        read(value, line.substring(at + 1).strip());
                    }
                }
            } catch (IOException e) {
                LOGGER.warn("Không đọc được {}", path, e);
            }
        }
        file = path;
        save();
    }

    private static <T> void read(Value<T> value, String text) {
        try {
            value.set(value.reader.apply(text));
        } catch (IllegalArgumentException e) {
            LOGGER.warn("Cấu hình sai, dùng mức mặc định: {}", text);
        }
    }

    public void save() {
        StringBuilder out = new StringBuilder();
        values.forEach((name, value) -> out.append('#').append(value.note).append('\n').append(name).append(" = ").append(value.get()).append('\n'));
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, out);
        } catch (IOException e) {
            LOGGER.warn("Không ghi được {}", file, e);
        }
    }
}
