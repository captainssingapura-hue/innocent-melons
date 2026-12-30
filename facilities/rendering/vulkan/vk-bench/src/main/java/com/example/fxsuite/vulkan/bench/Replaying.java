package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.avatar.hear.Hearing;
import com.example.fxsuite.avatar.sim.Clock;
import com.example.fxsuite.vulkan.bench.film.Encoder;
import com.example.fxsuite.vulkan.bench.film.Soundtrack;
import com.example.fxsuite.vulkan.bench.play.Played;
import com.example.fxsuite.vulkan.bench.play.Replayed;
import com.example.fxsuite.vulkan.bench.play.Take;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Optional;

/**
 * A take gone through in the place that is open, while the run that was going stands still: another run, told what the
 * take was told, taken on to where the take begins with nothing seen or heard of it; and from there played in the
 * window, or made a film of. Whatever goes wrong with it ends it and not the walk, which says what it was.
 */
final class Replaying {

    /** How long it is taken on at a time before the desk is heard, in thousand-millionths of a second. */
    private static final long AT_A_TIME = 50_000_000;
    private static final double METRE = 100;
    /** From how far a film sees what it is of, in metres, however near or far it was played from. */
    private static final double NEAREST = 8;
    private static final double FURTHEST = 60;
    private static final int WHOLE = 100;

    private final Opened open;
    private final Roamer roamer;
    private final Hearing hearing;

    /** In what is {@code open}, moving what {@code roamer} does, heard by {@code hearing}. */
    Replaying(final Opened open, final Roamer roamer, final Hearing hearing) {
        this.open = open;
        this.roamer = roamer;
        this.hearing = hearing;
    }

    /** {@code what} done. */
    void gone(final Deck.Again what) {
        String said;
        final Runnable back = roamer.aside();
        try {
            said = through(what);
        } catch (final IOException | RuntimeException failed) {
            failed.printStackTrace();
            said = (what.film().isPresent() ? "No film could be made: " : "It could not be played again: ") + failed
                    .getMessage();
        } finally {
            back.run();
        }
        open.deck().over(said);
    }

    private String through(final Deck.Again what) throws IOException {
        final Turning told = new Turning(new Replayed(what.take().file()));
        told.dials(open.staged().place().dials());
        final Skies skies = new Skies(open.asked());
        final Roaming roaming = roamer.again().roaming(told, Optional.empty(), skies);
        try (Carded carded = new Carded(roaming, open.card(), open.laid())) {
            carded.roaming().inTheWay(open.staged().place().inTheWay());
            return what.film().isPresent() ? filmed(what.take(), what.film().get(), roaming, skies) : played(what
                    .take(), roaming, skies, told);
        } finally {
            roaming.ended();
            told.back();
        }
    }

    /** {@code take} played in the window, from its beginning. */
    private String played(final Take take, final Roaming roaming, final Skies skies, final Turning told) {
        final Deck deck = open.deck();
        if (wound(roaming, take, skies)) {
            final Captions captions = new Captions(deck::bare, () -> {
                deck.doing("Playing again: " + deck.length(Math.max(0, told.told() - take.from())) + " of " + deck
                        .length(take.steps()));
                return deck.notice();
            });
            new Walking(open, open.picturing(skies, captions), new Played(), -1).walked(roaming, hearing);
        }
        return deck.ending() ? "Left: " + take.name() : "Played again: " + take.name();
    }

    /** {@code roaming} taken on to where {@code take} begins; not, where it is left before. */
    private boolean wound(final Roaming roaming, final Take take, final Skies skies) {
        final Picturing picturing = open.picturing(skies, new Captions(open.deck()));
        roaming.hushed(true);
        for (long step = 0; step < take.from();) {
            open.deck().doing("Winding on to where it begins: " + step * WHOLE / take.from() + "%");
            // what is gone through is seen hurrying by
            picturing.frame(open.window(), roaming, new Asking(roaming, 1), roaming.camera(1), Clock.STEP, new Unheld(),
                    false);
            open.desk().heard();
            if (!open.goes() || open.deck().ending()) {
                return false;
            }
            final long until = System.nanoTime() + AT_A_TIME;
            for (; step < take.from() && System.nanoTime() < until; step++) {
                roaming.stepped(Clock.STEP);
            }
        }
        roaming.hushed(false);
        return true;
    }

    /** A film made of {@code take}, beside where it is to be and put there once it is whole. */
    private String filmed(final Take take, final Filmed as, final Roaming roaming, final Skies skies)
            throws IOException {
        final Path beside = Files.createTempDirectory("film");
        final Path part = beside.resolve("film.mp4");
        try {
            // told before its first step, and written from the first that is heard
            final Soundtrack track = new Soundtrack(part, as.ffmpeg(), roaming::recording);
            if (!wound(roaming, take, skies) || !drawn(take, as, part, roaming, skies)) {
                return "The film was left unmade";
            }
            track.joined(roaming::ended);
            Files.createDirectories(as.film().toAbsolutePath().getParent());
            Files.move(part, as.film(), StandardCopyOption.REPLACE_EXISTING);
            return "Film made: " + as.film();
        } finally {
            emptied(beside);
        }
    }

    /** The film's pictures drawn into {@code part}; whether it was gone through to its end. */
    private boolean drawn(final Take take, final Filmed as, final Path part, final Roaming roaming,
                          final Skies skies) {
        final double seconds = take.steps() * Clock.STEP;
        final double away = Math.clamp(roaming.camera(1).eye().minus(roaming.head(1)).length() / METRE, NEAREST,
                FURTHEST);
        final Filming filming = new Filming(as.rate(), as.width(), as.height(), as.angles().shots(seconds, away));
        final Staged window = open.staged();
        final Settling settling = new Settling(window.place());
        try (Developing developing = new Developing(open.card());
             Lamplighter lamps = new Lamplighter(open.card(), true);
             Encoder encoder = filming.encoder(part, as.ffmpeg())) {
            final Staged staged = new Staged(window.place(), window.cast(), window.shadows(), window.overlay(), window
                    .heavens(), developing, lamps);
            final Picturing picturing = new Picturing(staged, skies, open.asked(), open.laid(), open.shaded(),
                    new Captions(open.deck()::bare, () -> ""));
            return filming.filmed(open.card(), roaming, seconds, encoder, (target, camera, blend) -> {
                settling.settled(camera);
                picturing.frame(target, roaming, new Asking(roaming, blend), camera, 1 / as.rate(), new Unheld(),
                        false);
            }, () -> goingOn(encoder.frames() / as.rate() / seconds));
        }
    }

    /** Told that so much of a film is made: whether to go on with it. */
    private boolean goingOn(final double share) {
        open.deck().doing("Making a film: " + Math.min(WHOLE, Math.round(share * WHOLE)) + "%");
        open.desk().heard();
        return open.goes() && !open.deck().ending();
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
