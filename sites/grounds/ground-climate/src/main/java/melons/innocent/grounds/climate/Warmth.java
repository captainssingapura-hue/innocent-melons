package melons.innocent.grounds.climate;

import hue.captains.singapura.tao.ontology.Scalar;

/** The mean of a month: so many degrees Celsius at the height of the sea, and so many fewer the higher. */
public record Warmth(double atSea) implements Scalar {

    /** How many degrees colder it is a metre further up. */
    private static final double COLDER = 0.0065;

    /** That which is so warm so many metres over the sea. */
    Warmth(final double warm, final double high) {
        this(warm + COLDER * high);
    }

    /** How warm it is so many metres over the sea. */
    public double at(final double high) {
        return atSea - COLDER * high;
    }
}
