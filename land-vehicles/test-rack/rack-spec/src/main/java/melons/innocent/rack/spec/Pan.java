package melons.innocent.rack.spec;

/**
 * What a tyre stands on, in centimetres: a plate, flat under the tyre and turned up ahead of it and behind.
 *
 * @param wide  how wide it is, across the vehicle
 * @param flat  how long its flat is, along it
 * @param thick how thick it is
 * @param lip   how high it is turned up at its ends, and how far out they go
 */
public record Pan(double wide, double flat, double thick, double lip) {

    public Pan {
        if (!(wide > 0 && flat > 0 && thick > 0 && lip > thick)) {
            throw new IllegalArgumentException("a pan is some size, turned up more than it is thick: " + lip);
        }
    }

    /** How long it is, from one lip's end to the other's. */
    public double length() {
        return flat + 2 * lip;
    }

    /** Whether a tyre {@code radius} high at its axle and {@code across} wide stands in it, clear of its lips. */
    public boolean takes(final double radius, final double across) {
        final double at = length() / 2;
        final double under = at >= radius ? radius : radius - Math.sqrt(radius * radius - at * at);
        return across < wide && under > lip;
    }
}
