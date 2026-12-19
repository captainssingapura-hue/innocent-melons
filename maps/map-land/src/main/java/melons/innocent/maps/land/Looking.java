package melons.innocent.maps.land;

/**
 * Where a map is looked at and how near: what is in the middle of the window, and how many of its points a metre of the
 * ground takes. North is up.
 *
 * @param x     how far east of the map's middle, in metres
 * @param z     how far north
 * @param scale points to a metre
 */
public record Looking(double x, double z, double scale) {

    /** As near as the land has anything more to show, it being known every thirty metres or so. */
    private static final double NEAREST = 2;
    private static final double FURTHEST = 0.004;
    /** How much of a window the whole of a land fills. */
    private static final double FILLED = 0.96;

    public Looking {
        scale = Math.clamp(scale, FURTHEST, NEAREST);
    }

    /** The whole of a land so many metres wide and deep, in a window so many points wide and tall. */
    public Looking(final double wide, final double deep, final double across, final double down) {
        this(0, 0, FILLED * Math.min(across / wide, down / deep));
    }

    /** How far across a window {@code wide} a place so far east is. */
    public double across(final double east, final double wide) {
        return wide / 2 + (east - x) * scale;
    }

    /** How far down a window {@code tall} a place so far north is. */
    public double down(final double north, final double tall) {
        return tall / 2 - (north - z) * scale;
    }

    /** How far east what is so far across a window {@code wide} is. */
    public double east(final double across, final double wide) {
        return x + (across - wide / 2) / scale;
    }

    /** How far north what is so far down a window {@code tall} is. */
    public double north(final double down, final double tall) {
        return z - (down - tall / 2) / scale;
    }

    /** It dragged so many points across and down. */
    public Looking dragged(final double across, final double down) {
        return new Looking(x - across / scale, z + down / scale, scale);
    }

    /** It {@code times} nearer, the place {@code across} and {@code down} from the window's middle staying there. */
    public Looking nearer(final double times, final double across, final double down) {
        final double near = new Looking(x, z, scale * times).scale;
        return new Looking(x + across / scale - across / near, z - down / scale + down / near, near);
    }
}
