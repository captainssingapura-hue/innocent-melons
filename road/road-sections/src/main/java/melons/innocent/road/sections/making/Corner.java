package melons.innocent.road.sections.making;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * A place on the map where a line turns.
 *
 * @param x across the map, in centimetres
 * @param z and along it
 */
public record Corner(double x, double z) implements Scalar {

    /** How far it is from here to {@code other}. */
    public double far(final Corner other) {
        return StrictMath.hypot(other.x - x, other.z - z);
    }

    /** Which way {@code other} is from here, in degrees. */
    public double heading(final Corner other) {
        return StrictMath.toDegrees(StrictMath.atan2(other.x - x, other.z - z));
    }
}
