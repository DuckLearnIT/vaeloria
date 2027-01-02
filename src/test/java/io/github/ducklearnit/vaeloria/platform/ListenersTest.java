package io.github.ducklearnit.vaeloria.platform;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;

/** Lớp nào nhận sự kiện mà quên khai trong Listeners thì cả phần đó im lặng không chạy, nên phải dò ngay lúc build. */
class ListenersTest {
    private static final Path ROOT = Path.of("src/main/java/io/github/ducklearnit/vaeloria");

    @Test
    void everyListenerIsDeclared() throws IOException {
        Set<String> found = new TreeSet<>();
        try (var files = Files.walk(ROOT)) {
            for (Path file : files.filter(f -> f.toString().endsWith(".java") && !f.startsWith(ROOT.resolve("platform"))).toList()) {
                if (Files.readString(file).contains("@SubscribeEvent")) {
                    String name = ROOT.relativize(file).toString().replace('\\', '.').replace('/', '.');
                    found.add(name.substring(0, name.length() - ".java".length()));
                }
            }
        }
        Set<String> declared = new TreeSet<>();
        Arrays.stream(Listeners.COMMON).map(name -> name.replaceAll("\\$.*", "")).forEach(declared::add);
        Arrays.stream(Listeners.CLIENT).map(name -> name.replaceAll("\\$.*", "")).forEach(declared::add);
        assertEquals(found, declared);
    }

    @Test
    void clientListenersStayOnTheClient() {
        assertEquals(0, Arrays.stream(Listeners.COMMON).filter(name -> name.startsWith("client.")).count());
    }
}
