package melons.innocent.road.sections;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * An end of a section on a map: of which section, and of which of its roads.
 *
 * @param section the section, by name
 * @param road    which of its roads, at a fork
 * @param end     the end itself
 */
public record Joint(String section, Way.Road road, End end) implements Scalar {
}
