package melons.innocent.driving.guidance;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * Something a driver is told to do on a route.
 *
 * @param at   how far along the route it is to be done, in centimetres
 * @param says what, in words
 */
public record Direction(double at, String says) implements Scalar {
}
