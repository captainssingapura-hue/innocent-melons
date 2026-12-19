package melons.innocent.tenancies.core;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.index.Bounds;

/**
 * The room a tenancy is let, in its own frame: across, up and along, its front toward the least along, its lowest
 * floor at the room's least height. Whatever the tenancy builds lies within it.
 */
public record Room(Bounds box) implements Scalar {
}
