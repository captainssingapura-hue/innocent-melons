package melons.innocent.core.faces;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.index.Bounds;

/**
 * One flat piece of a thing's faces: the room it takes, square to the thing's own frame, and what it is of.
 */
public record Panel(Bounds box, Cover cover) implements Scalar {
}
