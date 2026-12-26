package melons.innocent.road.map;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * A place by its name, to find one's way on a map by.
 *
 * @param name it
 * @param x    how far east of the map's middle, in metres
 * @param z    how far north
 */
public record Named(String name, double x, double z) implements Scalar {
}
