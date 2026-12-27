package melons.innocent.earth.globe;

/**
 * A spot on the Earth, which is taken for a ball.
 *
 * @param north degrees north of the equator, less than nothing to the south
 * @param east  degrees east of Greenwich, less than nothing to the west
 */
public record Spot(double north, double east) {

    /** How far it is from the middle of the Earth to the sea, in kilometres. */
    public static final double RADIUS_KM = 6_371;

    public Spot {
        if (!(north >= -90 && north <= 90)) {
            throw new IllegalArgumentException("no spot is so far north: " + north);
        }
        if (!(east >= -360 && east <= 360)) {
            throw new IllegalArgumentException("no spot is so far east: " + east);
        }
    }

    /** Where it is from the middle of the Earth, at the height of the sea. */
    public Point point() {
        final double up = Math.toRadians(north);
        final double round = Math.toRadians(east);
        return new Point(Math.cos(up) * Math.cos(round), Math.cos(up) * Math.sin(round), Math.sin(up));
    }

    /** How far it is to another over the ground, in kilometres. */
    public double km(final Spot other) {
        final Point here = point();
        final Point there = other.point();
        return RADIUS_KM * Math.atan2(here.cross(there).length(), here.dot(there));
    }
}
