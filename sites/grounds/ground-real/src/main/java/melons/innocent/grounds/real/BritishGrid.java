package melons.innocent.grounds.real;

/**
 * The grid Great Britain is surveyed on, the Ordnance Survey's National Grid. It is laid over an Earth of 1830, a
 * little smaller than the one all else is measured on now and with its middle some 500 m elsewhere; so a latitude and
 * longitude is first taken over to that one, by the seven figures the Ordnance Survey publishes for it. They fit the
 * whole island to within some metres, and not better: the old survey is bent a little, differently everywhere.
 */
record BritishGrid() implements Grid {

    private static final double RADIUS = 6_378_137;
    private static final double FLAT = 1 / 298.257223563;
    private static final double OLD_RADIUS = 6_377_563.396;
    private static final double OLD_FLAT = 1 - 6_356_256.909 / OLD_RADIUS;
    /** How far the old Earth's middle is from the new one's, in metres; how much smaller it is; how it is turned. */
    private static final double[] MOVED = {-446.448, 125.157, -542.060};
    private static final double LARGER = 1 + 20.4894e-6;
    private static final double[] TURNED = {Math.toRadians(-0.1502 / 3600), Math.toRadians(-0.2470 / 3600), Math
            .toRadians(-0.8421 / 3600)};
    /** Its map: how much smaller than the Earth on its middle line, two degrees west, and where its corner is. */
    private static final double SCALE = 0.9996012717;
    private static final double MIDDLE = -2;
    private static final double FROM = 49;
    private static final double EAST = 400_000;
    private static final double NORTH = -100_000;
    /** How often a latitude is made better: each time some hundreds of times. */
    private static final int TIMES = 6;

    @Override
    public On on(final double north, final double east) {
        final double up = Math.toRadians(north);
        final double round = Math.toRadians(east);
        final double oval = FLAT * (2 - FLAT);
        final double out = RADIUS / Math.sqrt(1 - oval * Math.sin(up) * Math.sin(up));
        final double x = out * Math.cos(up) * Math.cos(round);
        final double y = out * Math.cos(up) * Math.sin(round);
        final double z = (1 - oval) * out * Math.sin(up);
        return old(MOVED[0] + LARGER * x - TURNED[2] * y + TURNED[1] * z, MOVED[1] + TURNED[2] * x + LARGER * y
                - TURNED[0] * z, MOVED[2] - TURNED[1] * x + TURNED[0] * y + LARGER * z);
    }

    /** Where a spot so far from the old Earth's middle is on the map. */
    private On old(final double x, final double y, final double z) {
        final double oval = OLD_FLAT * (2 - OLD_FLAT);
        final double aside = Math.hypot(x, y);
        double up = Math.atan2(z, aside * (1 - oval));
        for (int time = 0; time < TIMES; time++) {
            up = Math.atan2(z + oval * OLD_RADIUS / Math.sqrt(1 - oval * Math.sin(up) * Math.sin(up)) * Math.sin(up),
                    aside);
        }
        final Mercator map = new Mercator(OLD_RADIUS, OLD_FLAT, SCALE, MIDDLE);
        final On on = map.on(Math.toDegrees(up), Math.toDegrees(Math.atan2(y, x)));
        return new On(EAST + on.east(), NORTH + on.north() - map.on(FROM, MIDDLE).north());
    }
}
