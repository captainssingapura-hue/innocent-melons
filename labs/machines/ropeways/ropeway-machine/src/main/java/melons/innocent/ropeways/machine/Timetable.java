package melons.innocent.ropeways.machine;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * Where each carrier of a lift is on its loop at any moment: the one rule of speed that makes it a fixed grip or one
 * that lets go. Every carrier goes round the same loop the same way, as fast at any place of it as the rule says for
 * that place: the line's speed along the line, the station's within a station's length to either side of a great
 * wheel, and changing evenly between the two over a short run. So where a carrier is follows from the time alone, and
 * the carriers, set out evenly in time, are close together where they go slowly and far apart where they go fast.
 * Nothing is kept from one moment to the next.
 *
 * @param lift   the lift
 * @param whole  how long the loop is
 * @param wheels how far round the loop each great wheel's middle is
 */
public record Timetable(Lift lift, double whole, double[] wheels) implements Scalar {

    /** How fine the loop is reckoned, and over how long a run a carrier changes speed. */
    private static final double FINE = 25;
    private static final double RUN = 1_500;

    /** The timetable of {@code lift}, its rope going round {@code loop}. */
    public Timetable(final Lift lift, final Loop loop) {
        this(lift, loop.course().length(), loop.wheels());
    }

    /** How fast a carrier goes so far round the loop. */
    public double speed(final double far) {
        final double at = (far % whole + whole) % whole;
        double nearest = Double.MAX_VALUE;
        for (final double wheel : wheels) {
            final double off = Math.abs(at - wheel);
            nearest = Math.min(nearest, Math.min(off, whole - off));
        }
        final double within = lift.station();
        if (nearest <= within) {
            return lift.slow();
        }
        return nearest >= within + RUN ? lift.fast() : lift.slow() + (lift.fast() - lift.slow()) * (nearest - within)
                / RUN;
    }

    /** How long each stretch of the loop takes, summed from its beginning: the time to each fine step's end. */
    private double[] times() {
        final int steps = (int) Math.ceil(whole / FINE);
        final double[] times = new double[steps + 1];
        for (int at = 0; at < steps; at++) {
            final double long2 = Math.min(FINE, whole - at * FINE);
            times[at + 1] = times[at] + long2 / speed(at * FINE + long2 / 2);
        }
        return times;
    }

    /** Whether a carrier so far along is going as slowly as it does in a station, where its doors may be open. */
    public boolean boarding(final double far) {
        return lift.detaches() && speed(far) <= lift.slow() * 1.5;
    }

    /** How long once round takes, in seconds. */
    public double round() {
        final double[] times = times();
        return times[times.length - 1];
    }

    /** How many carriers there are: as many as come every so many seconds, round the whole loop. */
    public int carriers() {
        return Math.max(1, (int) Math.round(round() / lift.every()));
    }

    /** A reckoning of the loop made once, to ask many carriers and moments of. */
    public Reckoned reckoned() {
        return new Reckoned(times(), carriers(), whole);
    }

    /**
     * The loop reckoned: the time to each fine step's end.
     *
     * @param times    those times
     * @param carriers how many carriers there are
     * @param whole    how long the loop is
     */
    public record Reckoned(double[] times, int carriers, double whole) {

        /** How far round the loop the carrier numbered so is after so many seconds: counted on, round after round. */
        public double far(final int carrier, final double seconds) {
            final double round = times[times.length - 1];
            final double clock = seconds + round * carrier / carriers;
            final double rounds = Math.floor(clock / round);
            final double into = clock - rounds * round;
            int low = 0;
            int high = times.length - 1;
            while (high - low > 1) {
                final int middle = (low + high) / 2;
                if (times[middle] <= into) {
                    low = middle;
                } else {
                    high = middle;
                }
            }
            final double step = times[high] - times[low];
            final double long2 = Math.min(FINE, whole - low * FINE);
            return rounds * whole + low * FINE + (step == 0 ? 0 : long2 * (into - times[low]) / step);
        }
    }
}
