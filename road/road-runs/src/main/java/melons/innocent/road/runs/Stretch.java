package melons.innocent.road.runs;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * A stretch of run between two joints, skied one way, down: the piece of road a ski area is built of. Any number of
 * named runs may go along it.
 *
 * @param name what it is called, its own in its area
 * @param from the joint it leaves
 * @param to   the joint it comes down to
 */
public record Stretch(String name, String from, String to) implements Scalar {

    public Stretch {
        if (name == null || name.isBlank() || from == null || to == null || from.equals(to)) {
            throw new IllegalArgumentException("a stretch has a name and goes from one joint to another: " + name);
        }
    }
}
