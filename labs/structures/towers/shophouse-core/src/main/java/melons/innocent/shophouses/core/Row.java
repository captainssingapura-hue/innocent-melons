package melons.innocent.shophouses.core;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * How a row of shop houses is laid out on the ground: how many shops stand side by side along the street, how far
 * it is from one shear wall to the next, and how deep the row is from its front to its back, centimetres.
 */
public record Row(int bays, double bay, double deep) implements Scalar {
}
