package melons.innocent.grounds.roads;

import hue.captains.singapura.tao.ontology.Scalar;

/** From how far along a section to how far, in metres. */
public record Reach(double from, double to) implements Scalar {
}
