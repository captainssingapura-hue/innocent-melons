package melons.innocent.driving.town;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.Pose;

import java.util.ArrayList;
import java.util.List;

/**
 * Where two roads laid out go across each other, seen from above: each place, as how far along the one it is and how
 * far along the other.
 *
 * @param layout them
 */
record Crossed(Layout layout) implements Scalar {

    /** How far apart along a road the places are that its line is followed by, in centimetres. */
    private static final double STEP = 1_000;

    /** Each place {@code one} and {@code other} go across each other: how far along the one, and the other. */
    List<double[]> crossings(final String one, final String other) {
        final List<Pose> a = places(layout.lines().get(one));
        final List<Pose> b = places(layout.lines().get(other));
        final List<double[]> crossings = new ArrayList<>();
        for (int k = 1; k < a.size(); k++) {
            for (int j = 1; j < b.size(); j++) {
                final double[] at = across(a.get(k - 1), a.get(k), b.get(j - 1), b.get(j));
                if (at.length > 0) {
                    crossings.add(new double[] {STEP * (k - 1 + at[0]), STEP * (j - 1 + at[1])});
                }
            }
        }
        return crossings;
    }

    /** How near {@code one} and {@code other} come to each other anywhere, seen from above, in centimetres. */
    double nearest(final String one, final String other) {
        final List<Pose> a = places(layout.lines().get(one));
        final List<Pose> b = places(layout.lines().get(other));
        double nearest = Double.POSITIVE_INFINITY;
        for (final Pose p : a) {
            for (final Pose q : b) {
                nearest = Math.min(nearest, Math.hypot(p.x() - q.x(), p.z() - q.z()));
            }
        }
        return nearest;
    }

    private List<Pose> places(final Alignment line) {
        final List<Pose> places = new ArrayList<>();
        for (double s = 0; s < line.road().length(); s += STEP) {
            places.add(line.at(s));
        }
        places.add(line.end());
        return places;
    }

    /** How far along each of two pieces, from nothing to one, they go across each other; nothing, if they do not. */
    private double[] across(final Pose a, final Pose b, final Pose c, final Pose d) {
        final double ux = b.x() - a.x();
        final double uz = b.z() - a.z();
        final double vx = d.x() - c.x();
        final double vz = d.z() - c.z();
        final double cross = ux * vz - uz * vx;
        if (cross == 0) {
            return new double[0];
        }
        final double t = ((c.x() - a.x()) * vz - (c.z() - a.z()) * vx) / cross;
        final double u = ((c.x() - a.x()) * uz - (c.z() - a.z()) * ux) / cross;
        return t >= 0 && t < 1 && u >= 0 && u < 1 ? new double[] {t, u} : new double[0];
    }
}
