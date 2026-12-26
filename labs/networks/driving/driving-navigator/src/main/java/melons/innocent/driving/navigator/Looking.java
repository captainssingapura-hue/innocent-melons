package melons.innocent.driving.navigator;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * How the map is looked at, in a window: what is in its middle, how near, and which way is up.
 *
 * @param x     how far east the middle is, in centimetres
 * @param z     how far north
 * @param scale points to a metre
 * @param up    which way is up, in degrees round from north toward east
 * @param wide  how wide the window is, in points
 * @param tall  how tall
 */
record Looking(double x, double z, double scale, double up, double wide, double tall) implements Scalar {

    private static final double METRE = 100;
    private static final double NEAREST = 20;
    private static final double FURTHEST = 0.004;

    Looking {
        scale = Math.clamp(scale, FURTHEST, NEAREST);
    }

    /** How far across the window a place is. */
    double across(final double east, final double north) {
        return wide / 2 + ((east - x) * cos() - (north - z) * sin()) * scale / METRE;
    }

    /** How far down it. */
    double down(final double east, final double north) {
        return tall / 2 - ((east - x) * sin() + (north - z) * cos()) * scale / METRE;
    }

    /** Where on the map a place in the window is, so far across it and down: how far east, and how far north. */
    double[] place(final double across, final double down) {
        final double right = (across - wide / 2) / scale * METRE;
        final double ahead = (tall / 2 - down) / scale * METRE;
        return new double[] {x + right * cos() + ahead * sin(), z - right * sin() + ahead * cos()};
    }

    /** How far it is from the middle of the window to a corner, in centimetres. */
    double reach() {
        return Math.hypot(wide, tall) / 2 / scale * METRE;
    }

    /** It with what is {@code points} over the window's middle brought to the middle. */
    Looking ahead(final double points) {
        return dragged(0, points);
    }

    /** It dragged so many points across and down. */
    Looking dragged(final double across, final double down) {
        final double right = -across / scale * METRE;
        final double ahead = down / scale * METRE;
        return new Looking(x + right * cos() + ahead * sin(), z - right * sin() + ahead * cos(), scale, up, wide, tall);
    }

    /** It {@code times} nearer, the middle staying there. */
    Looking nearer(final double times) {
        return new Looking(x, z, scale * times, up, wide, tall);
    }

    private double cos() {
        return Math.cos(Math.toRadians(up));
    }

    private double sin() {
        return Math.sin(Math.toRadians(up));
    }
}
