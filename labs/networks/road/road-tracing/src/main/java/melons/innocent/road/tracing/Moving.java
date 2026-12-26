package melons.innocent.road.tracing;

import java.util.Optional;

/**
 * Moving a line nearer the places it is to pass, a little at a time, each time the way that brings it nearest of all
 * the ways its numbers could be moved together (Levenberg's and Marquardt's method), until it comes no nearer.
 *
 * @param trace  what it is to pass
 * @param finish what its far end is to run into; nothing, if it only ends
 */
record Moving(Trace trace, Optional<Fixed> finish) {

    private static final int TIMES = 40;
    private static final int TRIES = 8;
    /** How short a piece may be. */
    private static final double SHORTEST = 2_500;
    /** How much a change of curvature, a length other than the trace's, and too little room for a change count. */
    private static final double TURNING = 6e5;
    private static final double LONGER = 0.2;
    private static final double CRAMPED = 0.1;
    /** How much it counts that the first change leaves what is settled before it alone. */
    private static final double SETTLED = 2;
    /** How much a fixed far end counts: being there, and heading so, for a radian. */
    private static final double THERE = 10;
    private static final double HEADING = 2e5;

    /** {@code arcs} moved as near as it comes. */
    Arcs nearest(final Arcs arcs, final boolean loose) {
        final double[] stations = trace.stations();
        Arcs best = arcs;
        double[] miss = misses(best, stations);
        double care = 1e-2;
        for (int time = 0; time < TIMES; time++) {
            final double[] numbers = best.numbers(loose);
            final double[][] normal = normal(best, numbers, miss, stations, loose);
            boolean nearer = false;
            for (int attempt = 0; attempt < TRIES && !nearer; attempt++) {
                final Arcs moved = best.moved(step(normal, numbers, care), loose);
                final double[] then = sound(moved) ? misses(moved, stations) : null;
                if (then != null && squares(then) < squares(miss)) {
                    nearer = squares(miss) - squares(then) > 1e-4 * squares(miss);
                    best = moved;
                    miss = then;
                    care /= 5;
                    if (!nearer) {
                        return best;
                    }
                } else {
                    care *= 5;
                }
            }
            if (!nearer) {
                return best;
            }
        }
        return best;
    }

    private boolean sound(final Arcs arcs) {
        for (final double length : arcs.lengths()) {
            if (!(length >= SHORTEST)) {
                return false;
            }
        }
        return true;
    }

    /** All that is to be made small: each place's miss, both ends', and what makes a road no one would lay out. */
    private double[] misses(final Arcs arcs, final double[] stations) {
        final double[][] line = arcs.line();
        final double[][] each = new Misses(line, trace, stations).each();
        final int n = arcs.pieces();
        final double[] misses = new double[each.length + 6 + (n - 1) + n + 1];
        int at = 0;
        for (final double[] miss : each) {
            misses[at++] = miss[0];
        }
        final double[] end = line[line.length - 1];
        final Trace.Place first = trace.places().getFirst();
        final Trace.Place last = trace.places().getLast();
        final double there = finish.isPresent() ? THERE : 1;
        misses[at++] = line[0][0] - first.x();
        misses[at++] = line[0][1] - first.z();
        misses[at++] = there * (end[0] - last.x());
        misses[at++] = there * (end[1] - last.z());
        misses[at++] = finish.map(to -> HEADING * Math.IEEEremainder(end[2] - Math.toRadians(to.at().heading()),
                2 * Math.PI)).orElse(0.0);
        misses[at++] = finish.map(to -> TURNING * (arcs.bends()[n - 1] - to.curvature())).orElse(0.0);
        final double[][] changes = arcs.changes();
        for (int k = 0; k + 1 < n; k++) {
            misses[at++] = TURNING * (arcs.bends()[k + 1] - arcs.bends()[k]);
        }
        for (int k = 0; k < n; k++) {
            final double wanted = ((k == 0 ? 0 : changes[k - 1][1]) + (k == n - 1 ? 0 : changes[k][1])) / 2;
            misses[at++] = (k == 0 && arcs.held()[0] && n > 1 ? SETTLED : CRAMPED)
                    * Math.max(0, wanted - arcs.lengths()[k]);
        }
        misses[at] = LONGER * (arcs.length() - stations[stations.length - 1]);
        return misses;
    }

    private double squares(final double[] misses) {
        double squares = 0;
        for (final double miss : misses) {
            squares += miss * miss;
        }
        return squares;
    }

    /** How the misses change with each number, times itself, and times the misses in its last column. */
    private double[][] normal(final Arcs arcs, final double[] numbers, final double[] miss, final double[] stations,
                              final boolean loose) {
        final int n = numbers.length;
        final double[][] changes = new double[n][];
        for (int k = 0; k < n; k++) {
            final double[] nudged = numbers.clone();
            nudged[k] += 1;
            changes[k] = misses(arcs.moved(nudged, loose), stations);
            for (int i = 0; i < miss.length; i++) {
                changes[k][i] -= miss[i];
            }
        }
        final double[][] normal = new double[n][n + 1];
        for (int a = 0; a < n; a++) {
            for (int b = 0; b < n; b++) {
                for (int i = 0; i < miss.length; i++) {
                    normal[a][b] += changes[a][i] * changes[b][i];
                }
            }
            for (int i = 0; i < miss.length; i++) {
                normal[a][n] -= changes[a][i] * miss[i];
            }
        }
        return normal;
    }

    /** {@code numbers} moved the way {@code normal} says, the less the more {@code care} is taken. */
    private double[] step(final double[][] normal, final double[] numbers, final double care) {
        final int n = numbers.length;
        final double[][] rows = new double[n][];
        for (int k = 0; k < n; k++) {
            rows[k] = normal[k].clone();
            rows[k][k] += care * normal[k][k] + 1e-12;
        }
        final double[] by = new Solved(rows).answers();
        final double[] moved = numbers.clone();
        for (int k = 0; k < n; k++) {
            moved[k] += by[k];
        }
        return moved;
    }
}
