package melons.innocent.grounds.real;

/**
 * The map most countries survey on: the Earth rolled off on a cylinder that lies on it along one line from pole to
 * pole, so that near that line all is as it is on the ground, and only a little too large further off. By Krueger's
 * series as far as a millimetre needs it.
 *
 * @param radius how far the Earth's middle is from its equator, in metres, as the country takes it
 * @param flat   how much less far it is from the poles, as a part of that
 * @param scale  how much smaller the map is than the Earth on its middle line
 * @param middle where that line is, in degrees east
 */
record Mercator(double radius, double flat, double scale, double middle) {

    /** Where a latitude and longitude is, in metres from the middle line and from the equator. */
    Grid.On on(final double north, final double east) {
        final double third = flat / (2 - flat);
        final double round = radius / (1 + third) * (1 + third * third / 4 + Math.pow(third, 4) / 64);
        final double[] terms = {third / 2 - 2 * third * third / 3 + 5 * Math.pow(third, 3) / 16, 13 * third * third
                / 48 - 3 * Math.pow(third, 3) / 5, 61 * Math.pow(third, 3) / 240};
        final double up = Math.toRadians(north);
        final double aside = Math.toRadians(east - middle);
        final double oval = Math.sqrt(flat * (2 - flat));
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
        return new Grid.On(scale * round * across, scale * round * along);
    }

    private double atanh(final double of) {
        return Math.log((1 + of) / (1 - of)) / 2;
    }
}
