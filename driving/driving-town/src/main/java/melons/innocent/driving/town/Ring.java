package melons.innocent.driving.town;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Sweep;
import melons.innocent.road.spec.Bend;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Section;
import melons.innocent.road.spec.Side;

import java.util.ArrayList;
import java.util.List;

/**
 * A road that goes round and comes back to where it began, both its ways: straight from corner to corner and round
 * each in a curve, beginning half way along the first straight.
 *
 * @param street  what it is, and how far apart its two ways are
 * @param corners its corners, in order, across the map and along it, in metres
 * @param round   how far round its middle goes at each, in metres
 */
record Ring(Street street, List<Sweep.Spot> corners, double round) implements Scalar {

    private static final double METRE = 100;

    Ring {
        corners = List.copyOf(corners);
    }

    /** Its two ways, each going round: the one as its corners are drawn, and the one the other way. */
    List<Road> roads() {
        return List.of(road(street.there(), corners), road(street.back(), corners.reversed()));
    }

    private Road road(final String name, final List<Sweep.Spot> way) {
        final int many = way.size();
        final List<Section> sections = new ArrayList<>();
        double cut = 0;
        for (int k = 0; k < many; k++) {
            final Sweep.Spot from = way.get(k);
            final Sweep.Spot to = way.get((k + 1) % many);
            final Sweep.Spot after = way.get((k + 2) % many);
            final double straight = METRE * Math.hypot(to.x() - from.x(), to.z() - from.z());
            final double turn = Math.IEEEremainder(heading(to, after) - heading(from, to), 360);
            final double taken = round * METRE * Math.tan(Math.toRadians(Math.abs(turn)) / 2);
            // the first straight is had half at the start and half at the end, so as to come round to where it began
            final double start = k == 0 ? straight / 2 : cut;
            sections.add(new Section(straight - start - taken, street.laid()));
            // what keeps to the right of the middle goes round less to the right, and more to the left
            final double radius = round * METRE - Math.signum(turn) * street.gap() / 2;
            sections.add(new Section(radius * Math.toRadians(Math.abs(turn)), street.laid()).bending(new Bend.Curve(
                    radius, turn > 0 ? Side.RIGHT : Side.LEFT)));
            cut = taken;
        }
        final Sweep.Spot first = way.getFirst();
        final Sweep.Spot second = way.get(1);
        sections.add(new Section(METRE * Math.hypot(second.x() - first.x(), second.z() - first.z()) / 2 - cut,
                street.laid()));
        final double heading = heading(first, second);
        final double side = street.gap() / 2;
        final double way0 = Math.toRadians(heading);
        final Pose start = new Pose(METRE * (first.x() + second.x()) / 2 + side * Math.cos(way0), METRE * (first.z()
                + second.z()) / 2 - side * Math.sin(way0), 0, heading);
        return new Road(name, street.asked(), new Given.Derived<>(), new Given.Derived<>(), street.strips(),
                new End.Placed(start), new End.Round(), sections, List.of(), List.of());
    }

    private double heading(final Sweep.Spot from, final Sweep.Spot to) {
        return Math.toDegrees(Math.atan2(to.x() - from.x(), to.z() - from.z()));
    }
}
