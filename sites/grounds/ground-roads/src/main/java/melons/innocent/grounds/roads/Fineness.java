package melons.innocent.grounds.roads;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * How finely a road is told, for whoever asks: a section is a curve, and is only ever straight from place to place
 * because somebody wants it so. Who is far from it wants it in few pieces, who is on it in many.
 *
 * @param off   how far what is straight between two places may be off the road, in centimetres
 * @param apart how far two places are from each other at most, in centimetres
 */
public record Fineness(double off, double apart) implements Scalar {

    /** What a road is told by that is met and seen from near by: a finger's breadth, and no length over four metres. */
    private static final double NEAR = 1;
    private static final double SHORT = 400;
    /** How long a length may be of a road that is told for its shape alone. */
    private static final double LONG = 25_600;
    /** How near each other the places are, at the furthest, that a road is looked at to be told, in centimetres. */
    private static final double LOOKED = 50;

    public Fineness {
        if (!(off > 0 && apart > 0) || !Double.isFinite(apart)) {
            throw new IllegalArgumentException("so far off at most and so far apart, not " + off + " and " + apart);
        }
    }

    /** As finely as whoever is on the road wants it. */
    public Fineness() {
        this(NEAR, SHORT);
    }

    /** In as few pieces as it takes to be no further off the road than so many centimetres. */
    public Fineness(final double off) {
        this(off, LONG);
    }

    /** Into how many at most a length that is as long as any is parted, halved over and over. */
    int parted() {
        int parted = 1;
        while (apart / parted > LOOKED) {
            parted *= 2;
        }
        return parted;
    }
}
