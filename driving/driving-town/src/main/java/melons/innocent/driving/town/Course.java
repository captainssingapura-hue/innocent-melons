package melons.innocent.driving.town;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Sweep;
import melons.innocent.road.spec.Bend;
import melons.innocent.road.spec.Laid;
import melons.innocent.road.spec.Mouth;
import melons.innocent.road.spec.Section;
import melons.innocent.road.spec.Side;

import java.util.ArrayList;
import java.util.List;

/**
 * Where a road is drawn: straight from corner to corner, and round each in a curve.
 *
 * @param corners where it goes, from its first to its last, across the map and along it, in metres
 * @param round   how far round its middle goes at each corner between, in metres
 */
record Course(List<Sweep.Spot> corners, double round) implements Scalar {

    private static final double METRE = 100;

    Course {
        corners = List.copyOf(corners);
    }

    /**
     * Its sections, for a road whose line is {@code right} to the right of where it is drawn, beginning {@code first}
     * on from its first corner and ending {@code last} short of its last, each laid so.
     */
    List<Section> sections(final double right, final double first, final double last, final List<Laid> laid) {
        final List<Section> sections = new ArrayList<>();
        double cut = first;
        for (int k = 1; k < corners.size(); k++) {
            final Sweep.Spot from = corners.get(k - 1);
            final Sweep.Spot to = corners.get(k);
            final double straight = METRE * StrictMath.hypot(to.x() - from.x(), to.z() - from.z());
            final double turn = k == corners.size() - 1 ? 0 : Math.IEEEremainder(heading(to, corners.get(k + 1))
                    - heading(from, to), 360);
            final double taken = round * METRE * StrictMath.tan(Math.toRadians(Math.abs(turn)) / 2);
            final double left = straight - cut - (k == corners.size() - 1 ? last : taken);
            if (left < 0) {
                throw new IllegalArgumentException("no room to go straight from " + from + " to " + to + ": " + left);
            }
            sections.add(new Section(left, laid));
            if (turn != 0) {
                // what keeps to the right of the middle goes round less to the right, and more to the left
                sections.add(curve(round * METRE - Math.signum(turn) * right, turn, laid));
            }
            cut = taken;
        }
        return sections;
    }

    /** How far out of its junction's middle {@code mouth} is, the way it faces. */
    double out(final Mouth mouth) {
        final double way = Math.toRadians(mouth.facing());
        return mouth.x() * StrictMath.sin(way) + mouth.z() * StrictMath.cos(way);
    }

    Section curve(final double radius, final double turn, final List<Laid> laid) {
        return new Section(radius * Math.toRadians(Math.abs(turn)), laid).bending(new Bend.Curve(radius, turn > 0
                ? Side.RIGHT : Side.LEFT));
    }

    private double heading(final Sweep.Spot from, final Sweep.Spot to) {
        return Math.toDegrees(StrictMath.atan2(to.x() - from.x(), to.z() - from.z()));
    }
}
