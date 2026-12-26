package melons.innocent.driving.navigator;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * What to do, and where on a route to do it.
 *
 * @param at   how far along the route it is done, in centimetres
 * @param says what to do, in words
 */
public record Direction(double at, String says) implements Scalar {
}
