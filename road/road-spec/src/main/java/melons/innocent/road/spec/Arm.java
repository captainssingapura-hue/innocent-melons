package melons.innocent.road.spec;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.Objects;

/**
 * An arm of a junction: where one road's end meets it. Which road, the road says ({@link End.Gate}).
 *
 * @param name     what it is called, its own at its junction
 * @param bearing  which way it leaves, in degrees round from along the map toward across it
 * @param left     how far round the corner is to its left, going out, in centimetres; unless stated, its standard's
 * @param right    how far round the corner is to its right
 * @param approach the way to it from its road
 */
public record Arm(String name, double bearing, Given<Double> left, Given<Double> right, Given<Approach> approach)
        implements Scalar {

    public Arm {
        Measure.INSTANCE.named(name, "an arm");
        Measure.INSTANCE.some(bearing, "an arm's bearing");
        Measure.INSTANCE.above(left, "a corner's radius");
        Measure.INSTANCE.above(right, "a corner's radius");
        Objects.requireNonNull(approach, "approach");
    }

    /** Leaving so, the rest derived. */
    public Arm(final String name, final double bearing) {
        this(name, bearing, new Given.Derived<>(), new Given.Derived<>(), new Given.Derived<>());
    }
}
