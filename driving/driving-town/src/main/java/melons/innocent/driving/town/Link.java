package melons.innocent.driving.town;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Sweep;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Junction;
import melons.innocent.road.spec.Mouth;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Section;

import java.util.ArrayList;
import java.util.List;

/**
 * Where a street goes from one junction to another, or back to the same: straight from corner to corner, and round
 * each in a curve.
 *
 * @param street  the street
 * @param from    the junction it is drawn from, by name
 * @param to      and to
 * @param corners the corners on its way between their middles, across the map and along it, in metres
 * @param round   how far round its middle goes at each, in metres
 */
record Link(Street street, String from, String to, List<Sweep.Spot> corners, double round) implements Scalar {

    private static final double METRE = 100;

    Link {
        corners = List.copyOf(corners);
    }

    /** Straight from the one to the other. */
    Link(final Street street, final String from, final String to) {
        this(street, from, to, List.of(), 0);
    }

    /** Which way it goes out of its {@code first} junction, the one's middle at {@code start}; or else of its other. */
    double bearing(final boolean first, final Sweep.Spot start, final Sweep.Spot finish) {
        final Sweep.Spot next = first ? corners.isEmpty() ? finish : corners.getFirst()
                : corners.isEmpty() ? start : corners.getLast();
        return heading(first ? start : finish, next);
    }

    /** Both its ways, between {@code one} and {@code other}, each kept on its lines however its bends are eased. */
    List<Road> roads(final Junction one, final Junction other, final Eases eases) {
        final List<Sweep.Spot> way = new ArrayList<>(List.of(new Sweep.Spot(one.x() / METRE, one.z() / METRE)));
        way.addAll(corners);
        way.add(new Sweep.Spot(other.x() / METRE, other.z() / METRE));
        return List.of(road(street.there(), one, other, way, eases), road(street.back(), other, one, way.reversed(),
                eases));
    }

    /** It drawn as if its bends were not eased, and then again as they are. */
    private Road road(final String name, final Junction one, final Junction other, final List<Sweep.Spot> way,
                      final Eases eases) {
        return road(name, one, other, way, eases.of(road(name, one, other, way, List.<Double>of())));
    }

    private Road road(final String name, final Junction one, final Junction other, final List<Sweep.Spot> way,
                      final List<Double> eased) {
        final List<Section> sections = new Course(way, round).sections(street.gap() / 2, far(one, street.out(name)),
                far(other, street.in(name)), street.laid(), eased);
        return new Road(name, street.asked(), new Given.Derived<>(), new Given.Derived<>(), street.strips(),
                new End.Gate(one.name(), street.out(name)), new End.Gate(other.name(), street.in(name)), sections,
                List.of(), List.of());
    }

    /** How far out of a junction's middle a mouth is, along its street's. */
    private double far(final Junction junction, final String called) {
        final Mouth mouth = junction.mouth(called).orElseThrow();
        return Math.sqrt(mouth.x() * mouth.x() + mouth.z() * mouth.z() - street.gap() * street.gap() / 4);
    }

    private double heading(final Sweep.Spot from, final Sweep.Spot to) {
        return Math.toDegrees(Math.atan2(to.x() - from.x(), to.z() - from.z()));
    }
}
