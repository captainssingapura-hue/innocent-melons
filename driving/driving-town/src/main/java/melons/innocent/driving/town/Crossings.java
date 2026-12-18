package melons.innocent.driving.town;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Separation;

import java.util.ArrayList;
import java.util.List;

/**
 * Where roads laid out pass over one another.
 *
 * @param layout them
 */
record Crossings(Layout layout) implements Scalar {

    /** How far apart along a road the places are that are looked at, in centimetres. */
    private static final double STEP = 500;

    /** How far along the road over it {@code over} is, and how far along the road under it, about. */
    double[] at(final Separation over) {
        final List<Pose> upper = places(layout.lines().get(over.upper()));
        final List<Pose> lower = places(layout.lines().get(over.lower()));
        double nearest = Double.POSITIVE_INFINITY;
        final double[] at = new double[2];
        for (int k = 0; k < upper.size(); k++) {
            for (int j = 0; j < lower.size(); j++) {
                final double far = StrictMath.hypot(upper.get(k).x() - lower.get(j).x(), upper.get(k).z()
                        - lower.get(j).z());
                if (far < nearest) {
                    nearest = far;
                    at[0] = k * STEP;
                    at[1] = j * STEP;
                }
            }
        }
        return at;
    }

    private List<Pose> places(final Alignment line) {
        final List<Pose> places = new ArrayList<>();
        for (double s = 0; s <= line.road().length(); s += STEP) {
            places.add(line.at(s));
        }
        return places;
    }
}
