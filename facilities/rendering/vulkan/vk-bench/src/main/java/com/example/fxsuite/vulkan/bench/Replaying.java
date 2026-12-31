package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.avatar.hear.Hearing;
import com.example.fxsuite.avatar.sim.Clock;
import com.example.fxsuite.vulkan.bench.play.Played;
import com.example.fxsuite.vulkan.bench.play.Replayed;
import com.example.fxsuite.vulkan.bench.play.Take;

import java.util.Optional;

/**
 * A take gone through in the place that is open, while the run that was going stands still: another run, told what the
 * take was told, taken on to where the take begins with nothing seen or heard of it; and from there played in the
 * window. Whatever goes wrong with it ends it and not the walk, which says what it was.
 */
final class Replaying {

    /** How long it is taken on at a time before the desk is heard, in thousand-millionths of a second. */
    private static final long AT_A_TIME = 50_000_000;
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

    /** {@code take} gone through. */
    void gone(final Take take) {
        String said;
        final Runnable back = roamer.aside();
        try {
            said = through(take);
        } catch (final RuntimeException failed) {
            failed.printStackTrace();
            said = "It could not be played again: " + failed.getMessage();
        } finally {
            back.run();
        }
        open.deck().over(said);
    }

    private String through(final Take take) {
        final Turning told = new Turning(new Replayed(take.file()));
        told.dials(open.staged().place().dials());
        final Skies skies = new Skies(open.asked());
        final Roaming roaming = roamer.again().roaming(told, Optional.empty(), skies);
        try (Carded carded = new Carded(roaming, open.card(), open.laid())) {
            carded.roaming().inTheWay(open.staged().place().inTheWay());
            return played(take, roaming, skies, told);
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
}
