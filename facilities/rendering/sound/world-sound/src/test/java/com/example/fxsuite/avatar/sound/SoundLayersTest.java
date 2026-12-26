package com.example.fxsuite.avatar.sound;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Keeps the sound's layers apart, by what each file imports: what is heard is worked out with no sound library; only
 * the device layer touches one, and only one file of it touches OpenAL, so the rest runs without it.
 */
class SoundLayersTest {

    private static final String BASE = "com.example.fxsuite.avatar.";

    private final Path root = Path.of("src/main/java/com/example/fxsuite/avatar");

    @Test
    void eachLayerImportsOnlyWhatItMay() throws IOException {
        final List<String> wrong = new ArrayList<>();
        forbid(wrong, "sound", "javax.sound", "org.lwjgl", BASE + "view", BASE + "audio");
        forbid(wrong, "audio", BASE + "view");
        forbid(wrong, "hear", "javax.sound", "org.lwjgl");
        assertEquals(List.of(), wrong);
    }

    @Test
    void onlyTheOpenAlOutputTouchesOpenAl() throws IOException {
        final List<String> users = new ArrayList<>();
        try (Stream<Path> files = Files.walk(root)) {
            for (final Path file : files.filter(f -> f.toString().endsWith(".java")).toList()) {
                if (Files.readString(file).contains("import org.lwjgl")) {
                    users.add(file.getFileName().toString());
                }
            }
        }
        assertEquals(List.of("OpenAlSpeakers.java"), users);
    }

    private void forbid(final List<String> wrong, final String layer, final String... prefixes) throws IOException {
        try (Stream<Path> files = Files.list(root.resolve(layer))) {
            for (final Path file : files.toList()) {
                for (final String line : Files.readAllLines(file)) {
                    for (final String prefix : prefixes) {
                        if (line.startsWith("import " + prefix) || line.startsWith("import static " + prefix)) {
                            wrong.add(layer + "/" + file.getFileName() + ": " + line);
                        }
                    }
                }
            }
        }
    }
}
