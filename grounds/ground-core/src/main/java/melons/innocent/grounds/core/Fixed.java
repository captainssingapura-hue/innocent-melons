package melons.innocent.grounds.core;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.attributes.Kind;
import melons.innocent.core.motion.Spot;

/**
 * Something attached to a pitch, as the pitch says it: of what kind, what it is called on the pitch, where its own
 * frame lies in the pitch's, and whether it is turned about to face the other way.
 */
public record Fixed(Kind kind, String name, Spot at, boolean turned) implements Scalar {
}
