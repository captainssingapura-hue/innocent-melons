package melons.innocent.driving.navigator;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * A place on a road, to set out from or to go to.
 *
 * @param road  which road, by name
 * @param along how far along it, in centimetres
 */
public record Place(String road, double along) implements Scalar {
}
