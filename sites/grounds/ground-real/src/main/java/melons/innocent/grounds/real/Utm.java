package melons.innocent.grounds.real;

/**
 * A zone of the grid many countries survey on, the Universal Transverse Mercator: metres east and north on a map of
 * the zone's own, six degrees wide and laid out from its middle line. North of the equator, on the ellipsoid of 1980,
 * which for a height every few metres is that of 1984 as well.
 *
 * @param zone which zone, one beginning at 180 degrees west
 */
record Utm(int zone) {

    private static final double RADIUS = 6_378_137;
    private static final double FLAT = 1 / 298.257222101;
    /** How much smaller the map is than the Earth on its middle line, and how far east that line is said to be. */
    private static final double SCALE = 0.9996;
    private static final double MIDDLE = 500_000;

    /** A spot of the map, in metres. */
    record On(double east, double north) {
    }

    /** Where a latitude and longitude is, by Krueger's series as far as a millimetre needs it. */
    On on(final double north, final double east) {
        final double third = FLAT / (2 - FLAT);
        final double round = RADIUS / (1 + third) * (1 + third * third / 4 + Math.pow(third, 4) / 64);
        final double[] terms = {third / 2 - 2 * third * third / 3 + 5 * Math.pow(third, 3) / 16, 13 * third * third
                / 48 - 3 * Math.pow(third, 3) / 5, 61 * Math.pow(third, 3) / 240};
        final double up = Math.toRadians(north);
        final double aside = Math.toRadians(east - (zone * 6 - 183));
        final double oval = Math.sqrt(FLAT * (2 - FLAT));
        final double even = Math.sinh(atanh(Math.sin(up)) - oval * atanh(oval * Math.sin(up)));
        final double x = Math.atan2(even, Math.cos(aside));
        final double y = atanh(Math.sin(aside) / Math.sqrt(1 + even * even));
        double along = x;
        double across = y;
        for (int term = 0; term < terms.length; term++) {
            final double times = 2 * (term + 1);
            along += terms[term] * Math.sin(times * x) * Math.cosh(times * y);
            across += terms[term] * Math.cos(times * x) * Math.sinh(times * y);
        }
        return new On(MIDDLE + SCALE * round * across, SCALE * round * along);
    }

    private double atanh(final double of) {
        return Math.log((1 + of) / (1 - of)) / 2;
    }
}
