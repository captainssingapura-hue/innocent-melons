package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.avatar.hear.Hearing;
import com.example.fxsuite.vulkan.bench.film.Relief;
import com.example.fxsuite.vulkan.bench.film.Trace;
import com.example.fxsuite.vulkan.bench.play.Replayed;
import com.example.fxsuite.vulkan.bench.play.Take;
import com.example.fxsuite.vulkan.device.Key;
import com.example.fxsuite.vulkan.device.Refused;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * A take shown at whichever moment of it is asked for, as the film being cut of it has it. It is gone through once
 * before, for where what it is of goes to be known all through; then, a run going only on, again from its first step
 * for any moment before where it is, which is hurried to.
 */
final class Showing {

    /** How long a run is hurried on at a time before what is asked is heard, in thousand-millionths of a second. */
    private static final long AT_A_TIME = 40_000_000;
    /** How far apart the moments of what is known of it are, in seconds. */
    private static final double APART = 0.1;
    /** The most of a run gone on with at once, in seconds: a picture slower than that is of a run slowed. */
    private static final double MOST = 0.1;
    /** How many points across the map has. */
    private static final int MAP = 260;
    /** How far on or back an arrow goes, in seconds. */
    private static final double ARROW = 1;
    /** How many times over a picture that is kept is made. */
    private static final int KEPT = 64;
    private static final int WHOLE = 100;
    private static final double BILLION = 1e9;
    private static final double MILLION = 1e6;

    private final Opened open;
    private final Roamer roamer;
    private final Hearing hearing;
    private final Take take;
    private final Cutting cutting;
    private final Driven driven = new Driven();
    private final long until;
    /** Which moment is to be shown. */
    private double to;
    private long last = System.nanoTime();

    /**
     * {@code take} shown in what is {@code open}, moved as {@code roamer} moves it and heard by {@code hearing}, as
     * {@code cutting} asks; for {@code settle} thousandths of a second at most, unless that is less than nothing.
     */
    Showing(final Opened open, final Roamer roamer, final Hearing hearing, final Take take, final Cutting cutting,
            final long settle) {
        this.open = open;
        this.roamer = roamer;
        this.hearing = hearing;
        this.take = take;
        this.cutting = cutting;
        this.until = settle < 0 ? Long.MAX_VALUE : System.nanoTime() + Math.round(settle * MILLION);
    }

    /** It shown until its window is closed or it is asked to stop. */
    void shown() {
        while (goes()) {
            final Runnable back = roamer.aside();
            try {
                once();
            } finally {
                back.run();
            }
        }
    }

    private boolean goes() {
        return open.goes() && System.nanoTime() < until;
    }

    /** The run from its first step, until a moment before where it is is asked for. */
    private void once() {
        final Turning told = new Turning(new Replayed(take.file()));
        final Place place = open.staged().place();
        told.dials(place.dials());
        final Skies skies = new Skies(open.asked());
        final Roaming roaming = roamer.again().roaming(told, Optional.empty(), skies);
        final Passing run = new Passing(roaming, take);
        try (Carded carded = new Carded(roaming, open.card(), open.laid());
             Framing view = new Framing(open, cutting, run, open.picturing(skies, new Captions(() -> true, () -> "",
                     cutting::guides)))) {
            carded.roaming().inTheWay(place.inTheWay());
            roaming.hushed(true);
            if (cutting.known().isEmpty()) {
                known(run, view);
            } else {
                gone(run, view);
            }
        } finally {
            roaming.ended();
            told.back();
        }
    }

    /** The run gone through, for what is to be known of it. */
    private void known(final Passing run, final Framing view) {
        final List<Trace.Moment> moments = new ArrayList<>();
        while (moments.size() * APART <= run.seconds() + Passing.NEAR) {
            final double next = moments.size() * APART;
            run.towards(next, AT_A_TIME);
            if (run.at() + Passing.NEAR >= next) {
                moments.add(run.moment());
            }
            if (System.nanoTime() - last > AT_A_TIME) {
                last = System.nanoTime();
                cutting.said("Going through it once: " + Math.round(WHOLE * (run.at() + run.before()) / (run.seconds()
                        + run.before())) + "%");
                view.hurried(run.at());
                if (!heard()) {
                    return;
                }
            }
        }
        final Trace trace = new Trace(moments, APART);
        cutting.known(new Cutting.Known(trace, run.roaming().large(), new Relief(trace, run.roaming()::under, MAP),
                new Relief(trace, run.roaming()::tops, MAP)));
    }

    private void gone(final Passing run, final Framing view) {
        while (heard()) {
            cutting.asked().ifPresent(when -> to = when);
            if (to < run.at() - Passing.NEAR) {
                return;
            }
            if (to > run.at() + Passing.NEAR) {
                run.roaming().hushed(true);
                run.towards(to, AT_A_TIME);
                cutting.said("Going on to there: " + Math.round(WHOLE * (run.at() + run.before()) / (to + run
                        .before())) + "%");
                view.hurried(to);
            } else {
                there(run, view);
            }
        }
    }

    /** The run where it is to be shown: gone on with, where it is played. */
    private void there(final Passing run, final Framing view) {
        final long now = System.nanoTime();
        final double since = Math.min((now - last) / BILLION, MOST);
        last = now;
        final boolean playing = cutting.playing() && run.at() < run.seconds() - Passing.NEAR;
        cutting.said("");
        run.roaming().hushed(!playing);
        if (playing) {
            run.on(Math.min(since, run.seconds() - run.at()));
            run.roaming().heard(hearing, run.blend());
            to = run.at();
            view.now(since);
        } else {
            if (cutting.playing()) {
                cutting.ended();
            }
            view.still();
        }
        cutting.shown(run.at());
        cutting.still().ifPresent(file -> {
            cutting.said("Keeping the picture");
            view.kept(file, KEPT);
        });
    }

    /** What is done at the keys and asked of the windows heard; whether it goes on. */
    private boolean heard() {
        open.desk().heard();
        driven.heard(open.window());
        for (final String key : driven.pressed()) {
            if (key.equals(Key.SPACE.name())) {
                cutting.turned();
            } else if (key.equals(Key.LEFT.name())) {
                cutting.go(to - ARROW);
            } else if (key.equals(Key.RIGHT.name())) {
                cutting.go(to + ARROW);
            }
        }
        open.arranged().heard(open.window(), open.desk());
        open.asked().pixels().ifPresent(open.window()::pixels);
        final List<String> said = open.card().heard();
        if (!said.isEmpty()) {
            throw new Refused("the validation layer", String.join("\n", said));
        }
        return goes();
    }
}
