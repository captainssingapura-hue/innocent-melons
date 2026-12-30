package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.avatar.sim.Clock;
import com.example.fxsuite.vulkan.bench.film.Angles;
import com.example.fxsuite.vulkan.bench.film.Encoder;
import com.example.fxsuite.vulkan.bench.film.Sampling;
import com.example.fxsuite.vulkan.bench.film.Sight;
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
import java.util.concurrent.atomic.AtomicReference;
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
    private static final int WHOLE = 100;

    /** How frames are drawn under a sky. */
    interface Under {
        Picturing of(Skies skies);
    }

    /** {@code films} made of {@code take}, {@code making} told how they go. */
    void made(final Take take, final List<Filmed> films, final Asked asked, final Making making) {
        for (final Filmed film : films) {
            Optional<String> why;
            try {
                final AtomicReference<Sight> sight = new AtomicReference<>(new Sight());
                final boolean ahead = film.aimed().angles() == Angles.PLAYED || through(take, film, new Skies(asked),
                        making, (roaming, pictures, beside) -> looked(take, film, sight, roaming, pictures, making));
                why = ahead && through(take, film, new Skies(asked), making, (roaming, pictures, beside) -> filmed(take,
                        film, sight.get(), beside, roaming, pictures, making)) ? Optional.empty() : Optional.of(
                                "it was left");
            } catch (final IOException | RuntimeException failed) {
                failed.printStackTrace();
                why = Optional.of(String.valueOf(failed.getMessage()));
            }
            making.over(film, why);
        }
    }

    /** What is done of a take, wound on to where it begins; whether it was gone through to its end. */
    private interface Doing {
        boolean done(Roaming roaming, Picturing pictures, Path beside) throws IOException;
    }

    /** {@code doing} done of {@code take} from its beginning, all that a run changes put back after. */
    private boolean through(final Take take, final Filmed film, final Skies skies, final Making making,
                            final Doing doing) throws IOException {
        if (!making.goes(film, "beginning")) {
            return false;
        }
        final Runnable back = roamer.aside();
        try {
            return gone(take, film, skies, making, doing);
        } finally {
            back.run();
        }
    }

    private boolean gone(final Take take, final Filmed film, final Skies skies, final Making making,
                         final Doing doing) throws IOException {
        final Picturing pictures = picturing.of(skies);
        final Place place = pictures.staged().place();
        final Turning told = new Turning(new Replayed(take.file()), film.finely());
        told.dials(place.dials());
        final Roaming roaming = roamer.again().roaming(told, Optional.empty(), skies);
        final Path beside = Files.createTempDirectory("film");
        try (Carded carded = new Carded(roaming, card, laid)) {
            carded.roaming().inTheWay(place.inTheWay());
            return doing.done(roaming, pictures, beside);
        } finally {
            roaming.ended();
            told.back();
            emptied(beside);
        }
    }

    /** How far off {@code film}'s camera can stand found, all through {@code take}, nothing of it seen or heard. */
    private boolean looked(final Take take, final Filmed film, final AtomicReference<Sight> sight,
                           final Roaming roaming, final Picturing pictures, final Making making) {
        if (!wound(roaming, take, pictures, share -> making.goes(film, "looking ahead, " + said(share)))) {
            return false;
        }
        roaming.hushed(true);
        sight.set(filming(take, film, new Sight(), roaming).looked(roaming, take.steps() * Clock.STEP, film.aimed()
                .least()));
        return true;
    }

    private boolean filmed(final Take take, final Filmed film, final Sight sight, final Path beside,
                           final Roaming roaming, final Picturing pictures, final Making making) throws IOException {
        final Path part = beside.resolve("film.mp4");
        // told before its first step, and written from the first that is heard
        final Soundtrack track = new Soundtrack(part, film.ffmpeg(), roaming::recording);
        if (!wound(roaming, take, pictures, share -> making.goes(film, "winding on, " + said(share)))
                || !drawn(take, film, filming(take, film, sight, roaming), part, roaming, pictures, making)) {
            return false;
        }
        track.joined(roaming::ended);
        Files.createDirectories(film.film().toAbsolutePath().getParent());
        Files.move(part, film.film(), StandardCopyOption.REPLACE_EXISTING);
        return true;
    }

    /** How {@code film} is made, {@code roaming} standing where it begins. */
    private Filming filming(final Take take, final Filmed film, final Sight sight, final Roaming roaming) {
        return new Filming(film.rate(), film.width(), film.height(), film.aimed().shots(take.steps() * Clock.STEP,
                roaming.large(), (double) film.width() / film.height()), sight, true, film.over(), film.sampling());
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
    private boolean drawn(final Take take, final Filmed film, final Filming filming, final Path part,
                          final Roaming roaming, final Picturing pictures, final Making making) {
        final double seconds = take.steps() * Clock.STEP;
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
                    pictures.taken(target, roaming, now, taking(film, camera, filming.at(roaming, blend), time),
                            1 / film.rate());
                }
            }, () -> making.goes(film, said(encoder.frames() / film.rate() / seconds)));
        }
    }

    /** How {@code film}'s picture seen by {@code camera} is made the {@code time}th time, {@code head} in focus. */
    private Taking taking(final Filmed film, final Camera camera, final Vec3 head, final int time) {
        final Sampling sampling = film.sampling();
        final double focus = head.minus(camera.eye()).dot(camera.ahead());
        return new Taking(camera, sampling.taken(camera, time, film.width(), film.height(), focus),
                light -> light.sunTowards(sampling.shining(light.sunTowards(), time)), time, sampling.times());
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
