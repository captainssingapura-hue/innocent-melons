package melons.innocent.road.spec;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;

/**
 * What the walls of a tunnel are lined with, along a section of a road where that is said; where it is not, they are as
 * they were built. Panels, in courses one over another from a little over the road up, the same on both sides. In
 * centimetres.
 *
 * @param name    what it is called
 * @param from    how high over the road the lowest course begins
 * @param courses them, from the lowest up
 */
public record Lining(String name, double from, List<Course> courses) implements Scalar {

    /**
     * A course of panels, all alike. A band of colour is one that is not high.
     *
     * @param high   how high it is
     * @param length how long each panel is, along the road
     * @param colour what colour, as {@code #rrggbb}
     * @param gloss  how glossy, from nothing to one
     */
    public record Course(double high, double length, String colour, double gloss) implements Scalar {

        private static final String COLOUR = "#[0-9a-f]{6}";

        public Course {
            Measure.INSTANCE.above(high, "how high a course of panels is");
            Measure.INSTANCE.above(length, "how long a panel is");
            Measure.INSTANCE.least(gloss, "how glossy a panel is");
            if (colour == null || !colour.matches(COLOUR) || gloss > 1) {
                throw new IllegalArgumentException("a panel is of a colour, and as glossy as may be at one, not "
                        + colour + " and " + gloss);
            }
        }
    }

    public Lining {
        Measure.INSTANCE.named(name, "a lining");
        Measure.INSTANCE.least(from, "how high over the road a lining begins");
        courses = List.copyOf(courses);
        if (courses.isEmpty()) {
            throw new IllegalArgumentException(name + " has no course of panels");
        }
    }
}
