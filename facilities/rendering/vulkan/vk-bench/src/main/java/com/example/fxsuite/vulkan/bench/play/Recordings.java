package com.example.fxsuite.vulkan.bench.play;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.StringTokenizer;
import java.util.stream.Stream;

/**
 * The takes that are kept, each a file in {@code folder}.
 *
 * @param folder where they are
 */
public record Recordings(Path folder) {

    private static final String ENDS = ".take";

    /** Those of whoever plays: in their own folder, unless {@code -Dbench.recordings=} says where. */
    public Recordings() {
        this(Path.of(System.getProperty("bench.recordings", Path.of(System.getProperty("user.home"),
                ".innocent-melons", "recordings").toString())));
    }

    /** Those of runs of {@code about}, the last kept first. */
    public List<Take> of(final String about) {
        return all().stream().filter(take -> take.about().equals(about)).toList();
    }

    /** All of them, the last kept first. A file that is no take is passed over. */
    public List<Take> all() {
        if (!Files.isDirectory(folder)) {
            return List.of();
        }
        try (Stream<Path> files = Files.list(folder)) {
            return files.filter(file -> file.getFileName().toString().endsWith(ENDS)).sorted(Comparator.comparing(
                    Path::getFileName).reversed()).map(this::read).flatMap(Optional::stream).toList();
        } catch (final IOException failed) {
            throw new UncheckedIOException("the recordings cannot be read from " + folder, failed);
        }
    }

    /** A file for a take kept at {@code when}, that none is in yet. */
    public Path fresh(final LocalDateTime when) {
        final String name = when.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH.mm.ss", Locale.ROOT));
        Path file = folder.resolve(name + ENDS);
        for (int more = 2; Files.exists(file); more++) {
            file = folder.resolve(name + " (" + more + ")" + ENDS);
        }
        return file;
    }

    /** {@code take} kept no longer, nor how a film was cut of it. */
    public void deleted(final Take take) {
        try {
            Files.deleteIfExists(take.file());
            Files.deleteIfExists(take.edit());
        } catch (final IOException failed) {
            throw new UncheckedIOException("the recording cannot be deleted: " + take.file(), failed);
        }
    }

    /** The take in {@code file}, by what it says of itself before its first step; nothing, where it is none. */
    private Optional<Take> read(final Path file) {
        String about = "";
        try (BufferedReader lines = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            if (!Keeping.FORMAT.equals(lines.readLine())) {
                return Optional.empty();
            }
            for (String line = lines.readLine(); line != null; line = lines.readLine()) {
                if (line.startsWith(Keeping.ABOUT)) {
                    about = line.substring(Keeping.ABOUT.length());
                } else if (line.startsWith(Keeping.TAKE)) {
                    final List<Long> steps = new ArrayList<>();
                    final StringTokenizer said = new StringTokenizer(line.substring(Keeping.TAKE.length()));
                    while (said.hasMoreTokens()) {
                        steps.add(Long.parseLong(said.nextToken()));
                    }
                    return Optional.of(new Take(file, about, steps.getFirst(), steps.getLast()));
                } else if (!line.startsWith(Keeping.PLACE)) {
                    return Optional.empty();
                }
            }
            return Optional.empty();
        } catch (final IOException | IllegalArgumentException unread) {
            return Optional.empty();
        }
    }
}
