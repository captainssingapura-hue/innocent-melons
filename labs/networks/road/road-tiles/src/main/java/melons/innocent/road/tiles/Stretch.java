package melons.innocent.road.tiles;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * A short stretch of a road, not made yet: which road, from where to where along it, and the box round it on the map.
 *
 * @param road which, by name
 * @param from where it begins, in centimetres
 * @param to   where it ends
 * @param box  what is round it
 */
public record Stretch(String road, double from, double to, Box box) implements Scalar {

    /** A box over the map. */
    public record Box(double x0, double z0, double x1, double z1) implements Scalar {

        /** How far a place is from it: nothing, in it. */
        public double from(final double x, final double z) {
            return Math.hypot(Math.max(0, Math.max(x0 - x, x - x1)), Math.max(0, Math.max(z0 - z, z - z1)));
        }

        /** Whether it and {@code other} share any ground. */
        boolean over(final Box other) {
            return x0 < other.x1 && other.x0 < x1 && z0 < other.z1 && other.z0 < z1;
        }
    }
}
