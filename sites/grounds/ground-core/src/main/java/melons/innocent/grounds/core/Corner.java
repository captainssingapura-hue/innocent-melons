package melons.innocent.grounds.core;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.motion.Spot;

/** A named point of a surface's graph. */
public record Corner(String name, Spot at) implements Scalar {
}
