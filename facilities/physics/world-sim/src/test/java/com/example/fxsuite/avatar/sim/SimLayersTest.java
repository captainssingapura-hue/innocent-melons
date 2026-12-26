package com.example.fxsuite.avatar.sim;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Keeps the simulation's layers apart, by what each file imports: the simulation knows neither who looks at it nor how
 * a figure is posed, and the viewpoint knows only the simulation. That none draws or reaches a sound library is kept
 * by the module, which has neither, but for Java's own sound, which every module has.
 */
class SimLayersTest {

    private static final String BASE = "com.example.fxsuite.avatar.";

    private final Path root = Path.of("src/main/java/com/example/fxsuite/avatar");

    @Test
    void eachLayerImportsOnlyWhatItMay() throws IOException {
        final List<String> wrong = new ArrayList<>();
        forbid(wrong, "sim", "javax.sound", BASE + "look", BASE + "view");
        forbid(wrong, "view", "javax.sound", BASE + "look");
        assertEquals(List.of(), wrong);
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
