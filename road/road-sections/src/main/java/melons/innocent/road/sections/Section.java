package melons.innocent.road.sections;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * A section, as specified: a piece of made ground that carries a road's works, touching others only at its ends. Where
 * it is, is said in itself, by the end it begins from, so it can be told of without looking at any other.
 */
public sealed interface Section extends Scalar permits PlainSection, ForkSection,
        JunctionSection {

    /** What it is called, its own among all there are. */
    String name();

    /** What can be told of it. */
    Works works();
}
