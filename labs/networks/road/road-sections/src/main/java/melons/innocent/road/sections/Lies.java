package melons.innocent.road.sections;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * How a road's top lies at a place of the map: worked out from the road's own line there, and not between places told
 * along it.
 *
 * @param high how high it is, in centimetres
 * @param byX  how much it rises for each centimetre further across the map
 * @param byZ  and for each further along it
 */
public record Lies(double high, double byX, double byZ) implements Scalar {
}
