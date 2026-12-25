package melons.innocent.road.runs;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * A place in a ski area where runs or lifts begin, end, part or come together.
 *
 * @param name what it is called, its own in its area
 * @param kind what it is
 */
public record Joint(String name, Kind kind) implements Scalar {

    /** A top nothing skied comes down to; a foot nothing skied goes on from; or a meeting on the way. */
    public enum Kind {
        TOP, FOOT, MEETING
    }

    public Joint {
        if (name == null || name.isBlank() || kind == null) {
            throw new IllegalArgumentException("a joint has a name and is of a kind");
        }
    }
}
