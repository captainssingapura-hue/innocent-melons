package melons.innocent.driving.town;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Sweep;
import melons.innocent.road.spec.Pose;

/**
 * A road's line as it is laid out, to find places on.
 *
 * @param line it
 */
record Along(Alignment line) implements Scalar {

    private static final double METRE = 100;

    /** How far along it, to the whole metre, the place on it is that is nearest {@code spot}, in metres on the map. */
    double nearest(final Sweep.Spot spot) {
        double best = 0;
        double nearest = Double.POSITIVE_INFINITY;
        for (double s = 0; s <= line.road().length(); s += METRE) {
            final Pose at = line.at(s);
            final double far = StrictMath.hypot(at.x() - spot.x() * METRE, at.z() - spot.z() * METRE);
            if (far < nearest) {
                nearest = far;
                best = s;
            }
        }
        return best;
    }
}
