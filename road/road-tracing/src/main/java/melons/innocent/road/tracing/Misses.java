package melons.innocent.road.tracing;

import java.util.List;

/**
 * How far a line misses the places it is to pass, each looked for near as far along the line as it is along the trace.
 *
 * @param line     the line's places
 * @param trace    what it is to pass
 * @param stations how far along the trace each of its places is
 */
record Misses(double[][] line, Trace trace, double[] stations) {

    /** How far along the line from where it should be a place is looked for. */
    private static final double NEAR = 8_000;

    /** How far each place is off the line, to its right above nothing; and how far along the line it is beside. */
    double[][] each() {
        final List<Trace.Place> places = trace.places();
        final double[][] each = new double[places.size()][];
        final double step = line[1][3];
        final double scale = line[line.length - 1][3] / stations[stations.length - 1];
        final int near = (int) Math.ceil(NEAR / step);
        for (int k = 0; k < each.length; k++) {
            final int middle = (int) (stations[k] * scale / step);
            each[k] = nearest(places.get(k), Math.max(0, middle - near), Math.min(line.length - 1, middle + near));
        }
        return each;
    }

    private double[] nearest(final Trace.Place place, final int from, final int to) {
        double least = Double.POSITIVE_INFINITY;
        double[] nearest = {0, 0};
        for (int k = from; k < to; k++) {
            final double x = line[k + 1][0] - line[k][0];
            final double z = line[k + 1][1] - line[k][1];
            final double along = Math.clamp(((place.x() - line[k][0]) * x + (place.z() - line[k][1]) * z)
                    / (x * x + z * z), 0, 1);
            final double offX = place.x() - line[k][0] - along * x;
            final double offZ = place.z() - line[k][1] - along * z;
            final double off = Math.hypot(offX, offZ);
            if (off < least) {
                least = off;
                nearest = new double[] {Math.copySign(off, offX * z - offZ * x),
                    line[k][3] + along * (line[k + 1][3] - line[k][3])};
            }
        }
        return nearest;
    }

    /** The furthest any place is off the line. */
    double furthest() {
        double furthest = 0;
        for (final double[] miss : each()) {
            furthest = Math.max(furthest, Math.abs(miss[0]));
        }
        return furthest;
    }
}
