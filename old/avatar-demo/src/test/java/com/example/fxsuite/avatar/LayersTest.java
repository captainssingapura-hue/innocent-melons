package com.example.fxsuite.avatar;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Keeps the game's layers apart, by what each file imports: what flies and what is built on roads are worked out, not
 * drawn and not heard; what is drawn is not heard; and OpenAL is touched by none of them, only by the sound's own
 * module. The simulation's and the sound's layers are kept by tests of their own, in their modules.
 */
class LayersTest {

    private static final Path ROOT = Path.of("src/main/java/com/example/fxsuite/avatar");
    private static final String BASE = "com.example.fxsuite.avatar.";

    @Test
    void eachLayerImportsOnlyWhatItMay() throws IOException {
        final List<String> wrong = new ArrayList<>();
        forbid(wrong, "air", "javafx.", "javax.sound", "org.lwjgl", BASE + "look", BASE + "view", BASE + "sound",
                BASE + "audio", BASE + "bench", BASE + "hear");
        forbid(wrong, "look", "javax.sound", "org.lwjgl", BASE + "sound", BASE + "audio", BASE + "hear",
                BASE + "bench");
        // what is built on roads: worked out, not drawn, not heard
        forbid(wrong, "roads", "javafx.", "javax.sound", "org.lwjgl", BASE + "look", BASE + "view", BASE + "sound",
                BASE + "audio", BASE + "bench", BASE + "hear");
        assertEquals(List.of(), wrong);
    }

    @Test
    void nothingOfTheGameTouchesOpenAlItself() throws IOException {
        final List<String> users = new ArrayList<>();
        try (Stream<Path> files = Files.walk(ROOT)) {
            for (final Path file : files.filter(f -> f.toString().endsWith(".java")).toList()) {
                if (Files.readString(file).contains("import org.lwjgl")) {
                    users.add(file.getFileName().toString());
                }
            }
        }
        assertEquals(List.of(), users);
    }

    private static void forbid(final List<String> wrong, final String layer, final String... prefixes)
            throws IOException {
        try (Stream<Path> files = Files.list(ROOT.resolve(layer))) {
            for (final Path file : files.toList()) {
                for (final String line : Files.readAllLines(file)) {
                    final String text = line.strip();
                    if (!text.startsWith("import ")) {
                        continue;
                    }
                    final String imported = text.replaceFirst("^import (static )?", "");
                    for (final String prefix : prefixes) {
                        if (imported.startsWith(prefix)) {
                            wrong.add(layer + "/" + file.getFileName() + " imports " + imported);
                        }
                    }
                }
            }
        }
    }
}
