package melons.innocent.road.spec;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * A section of a road, as a thing there is: which road's, and from where to where along it. It says nothing else. What
 * is so of it, how high it lies or anything else there comes to be to say, is said of it apart, each kind of thing by
 * itself ({@link SectionValues}), and only where there is something to say. So a new kind of thing to say changes
 * neither this nor a {@link Road}, whose own {@link Section}s are how it is laid out.
 *
 * @param road which road, by name
 * @param from how far along it the section begins, in centimetres
 * @param to   how far along it ends
 */
public record RoadSection(String road, double from, double to) implements Scalar {

    public RoadSection {
        Measure.INSTANCE.named(road, "the road a section is of");
        Measure.INSTANCE.least(from, "where a section begins");
        if (!(to > from) || !Double.isFinite(to)) {
            throw new IllegalArgumentException("a section runs on from " + from + ", not to " + to);
        }
    }

    /** Whether {@code s} along {@code called} is in it. */
    public boolean holds(final String called, final double s) {
        return road.equals(called) && s >= from && s <= to;
    }

    /** Whether any of it is {@code other}'s too. */
    public boolean over(final RoadSection other) {
        return road.equals(other.road) && from < other.to && other.from < to;
    }
}
