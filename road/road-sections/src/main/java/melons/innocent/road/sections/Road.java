package melons.innocent.road.sections;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.Requirement;

/**
 * A road, as a concept on a network: a name, and what is asked of whatever is built of it. It has no shape, no place
 * and no height, and keeps no list of its sections; they say that they are of it.
 *
 * @param name  what it is called
 * @param asked what class of road it is
 */
public record Road(String name, Requirement asked) implements Scalar {
}
