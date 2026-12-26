package melons.innocent.grounds.core;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * How the side of an earthwork goes at a place along it.
 *
 * @param rise how much it goes up for as much as it goes out; less than nothing, down
 * @param out  how far out it goes, in centimetres
 */
public record Slant(double rise, double out) implements Scalar {
}
