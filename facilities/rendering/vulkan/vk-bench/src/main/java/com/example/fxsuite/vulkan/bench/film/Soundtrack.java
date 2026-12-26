package com.example.fxsuite.vulkan.bench.film;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.function.Predicate;

/**
 * A film's sound: a WAV file beside the film, named as it is, which the run is asked to write its own samples into as
 * it is made, before its first step; and, where it does, joined to the film once both are made, by FFmpeg, the
 * pictures copied as they are and the sound made AAC, the film made afresh in its place. The WAV is left beside it.
 * What FFmpeg says is kept beside the film, in a file of the film's name with {@code .sound.log} after it. A run that
 * does not sound leaves its film as it was made, silent.
 */
public final class Soundtrack {

    private final Path film;
    private final String ffmpeg;
    private final boolean sounded;

    /**
     * The sound of {@code film}, joined by the FFmpeg {@code ffmpeg} names (a path, or a name it is found by), the run
     * asked by {@code recording} to write itself into the track, and saying whether it will.
     */
    public Soundtrack(final Path film, final String ffmpeg, final Predicate<Path> recording) {
        this.film = film.toAbsolutePath();
        this.ffmpeg = ffmpeg;
        this.sounded = recording.test(track());
    }

    /** The file the run's sound is written into: the film's name, its ending {@code .wav}. */
    public Path track() {
        final String name = film.getFileName().toString();
        final int dot = name.lastIndexOf('.');
        return film.resolveSibling((dot > 0 ? name.substring(0, dot) : name) + ".wav");
    }

    /** Whether the run sounds, and its film is to have its sound. */
    public boolean sounded() {
        return sounded;
    }

    /**
     * Where the run sounds, its track finished by {@code finished} and joined to the film, the film replaced by the two
     * together; else nothing.
     */
    public void joined(final Runnable finished) {
        if (!sounded) {
            return;
        }
        finished.run();
        final Path both = film.resolveSibling("joining-" + film.getFileName());
        final Path log = Path.of(film + ".sound.log");
        try {
            final Process joining = new ProcessBuilder(ffmpeg, "-y", "-loglevel", "error", "-i", film.toString(),
                    "-i", track().toString(), "-map", "0:v:0", "-map", "1:a:0", "-c:v", "copy", "-c:a", "aac",
                    "-b:a", "192k", "-movflags", "+faststart", both.toString())
                    .redirectOutput(log.toFile()).redirectErrorStream(true).start();
            final int ended = joining.waitFor();
            if (ended != 0) {
                throw new IllegalStateException("FFmpeg could not join the sound to " + film + " (it ended " + ended
                        + "): " + Files.readString(log, StandardCharsets.UTF_8));
            }
            Files.move(both, film, StandardCopyOption.REPLACE_EXISTING);
            System.out.printf("its sound joined to it from %s%n", track());
        } catch (final IOException failed) {
            throw new UncheckedIOException("the sound could not be joined to " + film, failed);
        } catch (final InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("the sound was left unjoined to " + film, interrupted);
        }
    }
}
