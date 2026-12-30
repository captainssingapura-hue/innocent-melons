package com.example.fxsuite.vulkan.bench.film;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * A film's camera looked after, what the film is of going as its trace says: how far off it can stand all through with
 * what it looks at in sight; and where what flies it goes. What is found is kept.
 */
public final class Ahead {

    private final Shots shots;
    private final Trace trace;
    private final Lie land;
    private final Map<Integer, Double> found = new HashMap<>();
    private final Map<Integer, Flight> flown = new HashMap<>();

    /** Seen by {@code shots}, over {@code land}. */
    public Ahead(final Shots shots, final Trace trace, final Lie land) {
        this.shots = shots;
        this.trace = trace;
        this.land = land;
    }

    /** All through it. */
    public Sight sight() {
        return sight(0, trace.moments().size());
    }

    /** Just what it is {@code at} seconds on. */
    public Sight around(final double at) {
        final int middle = (int) (at / trace.apart());
        final int reach = (int) Math.ceil(2 * Sight.AROUND / trace.apart()) + 2;
        final int last = Math.clamp(middle + reach + 1L, 1, trace.moments().size());
        return sight(Math.clamp(middle - (long) reach, 0, last - 1), last);
    }

    /** How the {@code piece}th piece is flown; nothing, where it is not. */
    public Optional<Flight> flown(final int piece) {
        final Shot shot = shots.shots().get(piece);
        return shot.kind() != Shot.Kind.FLOWN ? Optional.empty() : Optional.of(flown.computeIfAbsent(piece,
                one -> new Flight(shot, shots.until(one), trace, land)));
    }

    private Sight sight(final int first, final int last) {
        final List<Double> shares = new ArrayList<>();
        final List<Integer> pieces = new ArrayList<>();
        for (int moment = first; moment < last; moment++) {
            shares.add(found.computeIfAbsent(moment, this::share));
            pieces.add(shots.now(moment * trace.apart()));
        }
        final Map<Integer, Flight> flights = new HashMap<>();
        pieces.stream().distinct().forEach(piece -> flown(piece).ifPresent(flight -> flights.put(piece, flight)));
        return new Sight(shares, pieces, first * trace.apart(), trace.apart(), flights).slowly();
    }

    private double share(final int moment) {
        final double at = moment * trace.apart();
        final Trace.Moment there = trace.moments().get(moment);
        final double least = shots.least(at);
        return least >= 1 ? 1 : new Clear(land.tops(), least).share(there.middle(), shots.camera(at, there.middle(),
                there.yaw(), there.played()).eye());
    }
}
