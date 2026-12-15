package melons.innocent.road.tracing;

import java.util.ArrayList;
import java.util.List;

/**
 * A trace with more places put between its own, along a smooth curve that starts and ends with the headings said: what
 * a line between two fixed ends is first taken to be where the trace's own places are too few to tell.
 *
 * @param trace  it
 * @param start  which way the curve heads at its first place, in radians
 * @param finish and at its last
 */
record Smoothed(Trace trace, double start, double finish) {

    /** How far apart the places are put. */
    private static final double APART = 1_000;

    /** It with the places between. */
    Trace places() {
        final List<Trace.Place> own = trace.places();
        final List<Trace.Place> places = new ArrayList<>(List.of(own.getFirst()));
        for (int k = 0; k + 1 < own.size(); k++) {
            final int parts = Math.max(1, (int) Math.round(own.get(k).from(own.get(k + 1)) / APART));
            for (int part = 1; part < parts; part++) {
                places.add(between(k, (double) part / parts));
            }
            places.add(own.get(k + 1));
        }
        return new Trace(places);
    }

    /** The place {@code t} of the way from the trace's place {@code k} to its next. */
    private Trace.Place between(final int k, final double t) {
        final Trace.Place one = trace.places().get(k);
        final Trace.Place other = trace.places().get(k + 1);
        final double apart = one.from(other);
        final double out = heading(k);
        final double in = heading(k + 1);
        final double leaving = apart * t * (1 - t) * (1 - t);
        final double coming = apart * t * t * (t - 1);
        final double gone = t * t * (3 - 2 * t);
        return new Trace.Place(one.x() + gone * (other.x() - one.x()) + leaving * Math.sin(out) + coming * Math.sin(in),
                one.z() + gone * (other.z() - one.z()) + leaving * Math.cos(out) + coming * Math.cos(in));
    }

    /** Which way the curve heads at the trace's place {@code k}: between its ends, as its neighbours lie. */
    private double heading(final int k) {
        final int last = trace.places().size() - 1;
        if (k == 0) {
            return start;
        }
        if (k == last) {
            return finish;
        }
        final Trace.Place before = trace.places().get(k - 1);
        final Trace.Place after = trace.places().get(k + 1);
        return Math.atan2(after.x() - before.x(), after.z() - before.z());
    }
}
