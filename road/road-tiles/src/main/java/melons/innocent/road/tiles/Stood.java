package melons.innocent.road.tiles;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * A tree as it stands between two ways. In centimetres.
 *
 * @param name   what it is
 * @param x      where its foot is, across the map
 * @param z      and along it
 * @param up     how high that is
 * @param number which of its kind it is: the same there every time, and no telling from one to the next
 */
public record Stood(String name, double x, double z, double up, int number) implements Scalar {
}
