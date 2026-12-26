package melons.innocent.driving.guidance;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * Where a car is, at a moment. In centimetres.
 *
 * @param x   how far east
 * @param z   how far north
 * @param up  how high the ground under it is
 * @param yaw which way it heads, in degrees round from north toward east
 */
public record Fix(double x, double z, double up, double yaw) implements Scalar {
}
