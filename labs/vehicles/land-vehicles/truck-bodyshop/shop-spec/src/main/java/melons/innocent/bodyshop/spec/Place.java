package melons.innocent.bodyshop.spec;

/**
 * A place in a cab, or a way in it, in centimetres: its middle line at nought across, the underside of its floor at
 * nought up and the outside of a day cab's back at nought along; or on a bed, its nought where that says.
 *
 * @param across to the right
 * @param up     up
 * @param along  ahead
 */
public record Place(double across, double up, double along) {

    /** This and {@code other}. */
    public Place plus(final Place other) {
        return new Place(across + other.across, up + other.up, along + other.along);
    }

    /** From {@code other} to this. */
    public Place minus(final Place other) {
        return new Place(across - other.across, up - other.up, along - other.along);
    }

    /** So many times it. */
    public Place times(final double many) {
        return new Place(across * many, up * many, along * many);
    }

    /** How far the two run the same way. */
    public double dot(final Place other) {
        return across * other.across + up * other.up + along * other.along;
    }

    /** How long it is. */
    public double length() {
        return Math.sqrt(dot(this));
    }

    /** The same way, one long. */
    public Place unit() {
        return times(1 / length());
    }

    /** The same on the other side. */
    public Place mirrored() {
        return new Place(-across, up, along);
    }
}
