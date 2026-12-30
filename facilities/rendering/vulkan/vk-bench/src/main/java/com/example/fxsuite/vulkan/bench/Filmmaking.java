package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.avatar.sim.Clock;
import com.example.fxsuite.vulkan.bench.film.Encoder;
import com.example.fxsuite.vulkan.bench.film.Sampling;
import com.example.fxsuite.vulkan.bench.film.Soundtrack;
import com.example.fxsuite.vulkan.bench.play.Replayed;
import com.example.fxsuite.vulkan.bench.play.Take;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;
import java.util.function.DoublePredicate;

/**
 * Films made of a take with no window, one after another in the one place: the take gone through for each from its
 * beginning, whatever it goes among put back as it was in between. A film that goes wrong is left out, and the others
 * made; left, it and those after it are not.
 *
 * @param card      the card they are drawn on
 * @param laid      the layouts of every look
 * @param picturing how a frame is drawn, under whichever sky
 * @param roamer    what moves
 */
record Filmmaking(Card card, Laid laid, Under picturing, Roamer roamer) {

    /** How long a take is taken on at a time before that is told, in thousand-millionths of a second. */
    private static final long AT_A_TIME = 200_000_000;
    private static final double METRE = 100;
    /** From how far a film sees what it is of, in metres, however near or far it was played from. */
    private static final double NEAREST = 8;
    private static final double FURTHEST = 60;
    private static final int WHOLE = 100;

    /** How frames are drawn under a sky. */
    interface Under {
        Picturing of(Skies skies);
    }

    /** {@code films} made of {@code take}, {@code making} told how they go. */
    void made(final Take take, final List<Filmed> films, final Asked asked, final Making making) {
        for (final Filmed film : films) {
            Optional<String> why;
            final Runnable back = roamer.aside();
            try {
                why = through(take, film, new Skies(asked), making) ? Optional.empty() : Optional.of("it was left");
            } catch (final IOException | RuntimeException failed) {
                failed.printStackTrace();
                why = Optional.of(String.valueOf(failed.getMessage()));
            } finally {
                back.run();
            }
            making.over(film, why);
        }
    }

    private boolean through(final Take take, final Filmed film, final Skies skies, final Making making)
            throws IOException {
        if (!making.goes(film, "beginning")) {
            return false;
        }
        final Picturing pictures = picturing.of(skies);
        final Place place = pictures.staged().place();
        final Turning told = new Turning(new Replayed(take.file()), film.finely());
        told.dials(place.dials());
        final Roaming roaming = roamer.again().roaming(told, Optional.empty(), skies);
        final Path beside = Files.createTempDirectory("film");
        try (Carded carded = new Carded(roaming, card, laid)) {
            carded.roaming().inTheWay(place.inTheWay());
            final Path part = beside.resolve("film.mp4");
            // told before its first step, and written from the first that is heard
            final Soundtrack track = new Soundtrack(part, film.ffmpeg(), roaming::recording);
            if (!wound(roaming, take, pictures, share -> making.goes(film, "winding on, " + said(share)))
                    || !drawn(take, film, part, roaming, pictures, making)) {
                return false;
            }
            track.joined(roaming::ended);
            Files.createDirectories(film.film().toAbsolutePath().getParent());
            Files.move(part, film.film(), StandardCopyOption.REPLACE_EXISTING);
            return true;
        } finally {
            roaming.ended();
            told.back();
            emptied(beside);
        }
    }

    /** {@code roaming} taken on to where {@code take} begins, with nothing seen or heard of it. */
    private boolean wound(final Roaming roaming, final Take take, final Picturing pictures,
                          final DoublePredicate going) {
        roaming.hushed(true);
        for (long step = 0; step < take.from();) {
            if (!going.test((double) step / take.from())) {
                return false;
            }
            pictures.passed(roaming);
            final long until = System.nanoTime() + AT_A_TIME;
            for (; step < take.from() && System.nanoTime() < until; step++) {
                roaming.stepped(Clock.STEP);
            }
        }
        roaming.hushed(false);
        roaming.readied();
        return true;
    }

    /** The film's pictures drawn into {@code part}; whether it was gone through to its end. */
    private boolean drawn(final Take take, final Filmed film, final Path part, final Roaming roaming,
                          final Picturing pictures, final Making making) {
        final double seconds = take.steps() * Clock.STEP;
        final double away = Math.clamp(roaming.camera(1).eye().minus(roaming.head(1)).length() / METRE, NEAREST,
                FURTHEST);
        final Filming filming = new Filming(film.rate(), film.width(), film.height(), film.angles().shots(seconds,
                away), film.over(), film.sampling());
        final Settling settling = new Settling(pictures.staged().place());
        try (Encoder encoder = filming.encoder(part, film.ffmpeg())) {
            return filming.filmed(card, roaming, seconds, encoder, (target, camera, blend, time) -> {
                if (time == 0) {
                    settling.settled(camera);
                }
                final Pictured now = new Asking(roaming, blend);
                if (time == 0 && (!film.sampling().many() || encoder.frames() == 0)) {
                    // made many times over too, the first is drawn once before: for how bright it is to be read
                    pictures.frame(target, roaming, now, camera, 1 / film.rate(), new Unheld(), false);
                }
                if (film.sampling().many()) {
                    pictures.taken(target, roaming, now, taking(film, camera, roaming.head(blend), time), 1 / film
                            .rate());
                }
            }, () -> making.goes(film, said(encoder.frames() / film.rate() / seconds)));
        }
    }

    /** How {@code film}'s picture seen by {@code camera} is made the {@code time}th time, {@code head} in focus. */
    private Taking taking(final Filmed film, final Camera camera, final Vec3 head, final int time) {
        final Sampling sampling = film.sampling();
        final double focus = head.minus(camera.eye()).dot(camera.ahead());
        return new Taking(camera, sampling.taken(camera, time, film.height(), focus), light -> light.sunTowards(sampling
                .shining(light.sunTowards(), time)), time, sampling.times());
    }

    private String said(final double share) {
        return Math.min(WHOLE, Math.round(share * WHOLE)) + "%";
    }

    private void emptied(final Path folder) {
        try (var files = Files.list(folder)) {
            for (final Path file : files.toList()) {
                Files.deleteIfExists(file);
            }
            Files.deleteIfExists(folder);
        } catch (final IOException left) {
            throw new UncheckedIOException("what a film was made in could not be cleared away: " + folder, left);
        }
    }
}
