package melons.innocent.grounds.real;

/**
 * A zone of the grid many countries survey on, the Universal Transverse Mercator: metres east and north on a map of
 * the zone's own, six degrees wide and laid out from its middle line. North of the equator, on the ellipsoid of 1980,
 * which for a height every few metres is that of 1984 as well.
 *
 * @param zone which zone, one beginning at 180 degrees west
 */
record Utm(int zone) implements Grid {

    private static final double RADIUS = 6_378_137;
    private static final double FLAT = 1 / 298.257222101;
    /** How much smaller the map is than the Earth on its middle line, and how far east that line is said to be. */
    private static final double SCALE = 0.9996;
    private static final double MIDDLE = 500_000;

    @Override
    public On on(final double north, final double east) {
        final On on = new Mercator(RADIUS, FLAT, SCALE, zone * 6 - 183).on(north, east);
        return new On(MIDDLE + on.east(), on.north());
    }
}
