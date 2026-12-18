package melons.innocent.grounds.core;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.index.Bounds;

/**
 * One piece of what a piece of ground is said by: a full shape in three dimensions, and what it is of throughout. So
 * far its shape is a box square to the ground's own frame, which is all a level layer wants.
 */
public record Piece(Bounds shape, Ground of) implements Scalar {
}
