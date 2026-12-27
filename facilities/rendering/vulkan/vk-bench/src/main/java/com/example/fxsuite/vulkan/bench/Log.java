package com.example.fxsuite.vulkan.bench;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * What a console is told, logged as it is told, a line each time with the time before it: to the run's own output and,
 * where {@code -Dbench.log=} names a file, to the end of that file.
 */
public record Log() {

    /** {@code said} logged, all of it in one line. */
    public void logged(final List<String> said) {
        final String line = LocalTime.now().truncatedTo(ChronoUnit.SECONDS) + "  " + String.join("; ", said);
        System.out.println(line);
        final String file = System.getProperty("bench.log", "");
        if (!file.isBlank() && !file.equals("true")) {
            try {
                Files.writeString(Path.of(file), line + System.lineSeparator(), StandardCharsets.UTF_8,
                        StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            } catch (final IOException unwritten) {
                throw new IllegalStateException("the log could not be written to " + file, unwritten);
            }
        }
    }
}
