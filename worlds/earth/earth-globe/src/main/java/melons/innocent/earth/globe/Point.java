package melons.innocent.earth.globe;

/**
 * A point, or a way and how far along it, from the middle of the Earth, whose radius is one: {@code x} towards where
 * the equator meets the meridian of Greenwich, {@code y} towards 90 degrees east on the equator, {@code z} north.
 */
public record Point(double x, double y, double z) {

    /** This and another put together. */
    public Point plus(final Point other) {
        return new Point(x + other.x, y + other.y, z + other.z);
    }

    /** This from another. */
    public Point minus(final Point other) {
        return new Point(x - other.x, y - other.y, z - other.z);
    }

    /** This, so many times as long. */
    public Point times(final double much) {
        return new Point(x * much, y * much, z * much);
    }

    /** How far the two go the same way. */
    public double dot(final Point other) {
        return x * other.x + y * other.y + z * other.z;
    }

    /** Square to both, by the right hand. */
    public Point cross(final Point other) {
        return new Point(y * other.z - z * other.y, z * other.x - x * other.z, x * other.y - y * other.x);
    }

    /** How long it is. */
    public double length() {
        return Math.sqrt(dot(this));
    }

    /** The same way, one long. */
    public Point one() {
        return times(1 / length());
    }

    /** The spot straight below it. */
    public Spot spot() {
        return new Spot(Math.toDegrees(Math.atan2(z, Math.hypot(x, y))), Math.toDegrees(Math.atan2(y, x)));
    }
}
