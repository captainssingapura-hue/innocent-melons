package melons.innocent.road.runs;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * A lift: what carries skiers up from one joint to another.
 *
 * @param name what it is called, its own in its area
 * @param code what its signs say, if anything
 * @param kind how it carries them
 * @param from the joint it is boarded at
 * @param to   the joint it sets down at
 */
public record Lift(String name, String code, Kind kind, String from, String to) implements Scalar {

    /** In cabins, on chairs, or standing on a moving belt. */
    public enum Kind {
        GONDOLA, CHAIR, CARPET
    }

    public Lift {
        if (name == null || name.isBlank() || code == null || kind == null || from == null || to == null
                || from.equals(to)) {
            throw new IllegalArgumentException("a lift has a name and goes from one joint up to another: " + name);
        }
    }
}
