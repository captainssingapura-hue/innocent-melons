package melons.innocent.driving.town;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Sweep;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;

import java.util.ArrayList;
import java.util.List;

/**
 * A road that goes round and comes back to where it began, both its ways: straight from corner to corner and round
 * each in a curve, beginning half way along the first straight, each kept on its lines however its bends are eased.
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
    List<Road> roads(final Eases eases) {
        return List.of(road(street.there(), corners, eases), road(street.back(), corners.reversed(), eases));
    }

    /** It drawn as if its bends were not eased, and then again as they are. */
    private Road road(final String name, final List<Sweep.Spot> way, final Eases eases) {
        return road(name, way, eases.of(road(name, way, List.of())));
    }

    private Road road(final String name, final List<Sweep.Spot> way, final List<Double> eased) {
        final Sweep.Spot first = way.getFirst();
        final Sweep.Spot second = way.get(1);
        final Sweep.Spot half = new Sweep.Spot((first.x() + second.x()) / 2, (first.z() + second.z()) / 2);
        // from half way along the first straight round every corner, and back to there
        final List<Sweep.Spot> round = new ArrayList<>(List.of(half));
        round.addAll(way.subList(1, way.size()));
        round.add(first);
        round.add(half);
        final double heading = Math.toDegrees(StrictMath.atan2(second.x() - first.x(), second.z() - first.z()));
        final double side = street.gap() / 2;
        final double way0 = Math.toRadians(heading);
        final Pose start = new Pose(METRE * half.x() + side * StrictMath.cos(way0), METRE * half.z() - side
                * StrictMath.sin(way0), 0, heading);
        return new Road(name, street.asked(), new Given.Derived<>(), new Given.Derived<>(), street.strips(),
                new End.Placed(start), new End.Round(), new Course(round, this.round).sections(side, 0, 0,
                        street.laid(), eased), List.of(), List.of());
    }
}
