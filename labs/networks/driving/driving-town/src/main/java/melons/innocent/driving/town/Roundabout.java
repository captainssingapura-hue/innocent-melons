package melons.innocent.driving.town;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Sweep;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Junction;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.RightOfWay;
import melons.innocent.road.survey.Gathering;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Traffic going round an island, against the clock where it keeps right: a junction where each street comes to it, and
 * a road on from each to the next, one way. Whoever comes in by a street gives way to whoever is going round. Each road
 * goes straight on out of a junction as the round goes there, and round a curve to the next.
 *
 * @param name   what it is called
 * @param middle where its middle is, across the map and along it, in metres
 * @param radius how far from there its junctions are, in metres
 * @param round  how far round the middle of the way round goes between them, in metres
 * @param street what goes round, of its lanes; how far apart its ways are is not asked
 * @param arms   its streets, by what way each is from the middle: a quarter round at most from one to the next
 */
record Roundabout(String name, Sweep.Spot middle, double radius, double round, Street street, List<Arm> arms)
        implements Scalar {

    /**
     * A street that comes to it.
     *
     * @param name    what way it is, and so what its junction is called besides the roundabout's name
     * @param bearing which way that is from the middle, in degrees round from along the map toward across it
     */
    record Arm(String name, double bearing) implements Scalar {
    }

    Roundabout {
        // going round as the traffic does, against the clock
        arms = arms.stream().sorted(Comparator.comparingDouble((Arm arm) -> (arm.bearing() % 360 + 360) % 360)
                .reversed()).toList();
    }

    /** What its junction where {@code arm} comes is called. */
    String at(final Arm arm) {
        return name + " " + arm.name();
    }

    /** Where its junctions' middles are, by their names, in metres. */
    Map<String, Sweep.Spot> places() {
        final Map<String, Sweep.Spot> places = new LinkedHashMap<>();
        arms.forEach(arm -> places.put(at(arm), out(arm.bearing(), radius)));
        return places;
    }

    /** The ways round that come to the junction called {@code junction}, as streets to be gathered there. */
    List<Gathering.Street> streets(final String junction, final double corner) {
        final List<Gathering.Street> streets = new ArrayList<>();
        for (int k = 0; k < arms.size(); k++) {
            if (at(arms.get(k)).equals(junction)) {
                final double bearing = arms.get(k).bearing();
                final double wide = street.wide();
                streets.add(new Gathering.Street(road(k), bearing - 90, List.of(new Gathering.Way(street.out(road(k)),
                        -wide / 2, 0, wide)), corner));
                final String in = road(k + arms.size() - 1);
                streets.add(new Gathering.Street(in, bearing + 90, List.of(new Gathering.Way(street.in(in), wide / 2,
                        -wide, 0)), corner));
            }
        }
        return streets;
    }

    /** {@code junction}, if it is one of its own, whoever comes in by a street giving way. */
    Junction ruled(final Junction junction) {
        if (!places().containsKey(junction.name())) {
            return junction;
        }
        final List<String> round = arms.stream().map(arm -> road(arms.indexOf(arm))).toList();
        final List<String> streets = junction.arms().stream().map(arm -> arm.name()).filter(arm -> !round.contains(arm))
                .toList();
        return new Junction(junction.name(), junction.x(), junction.z(), junction.up(), junction.arms(), junction
                .movements(), new Given.Stated<>(new RightOfWay.GiveWay(streets)), junction.round());
    }

    /** Its roads, each from one of its junctions to the next, kept on their lines however their bends are eased. */
    List<Road> roads(final Map<String, Junction> junctions, final Eases eases) {
        final List<Road> roads = new ArrayList<>();
        for (int k = 0; k < arms.size(); k++) {
            final Arm from = arms.get(k);
            final Arm to = arms.get((k + 1) % arms.size());
            final double turned = ((from.bearing() - to.bearing()) % 360 + 360) % 360;
            if (!(turned > 0 && turned <= 90)) {
                throw new IllegalArgumentException(name + " goes round " + turned + " from " + from.name() + " to "
                        + to.name() + ": a quarter round at most");
            }
            final Junction one = junctions.get(at(from));
            final Junction other = junctions.get(at(to));
            final Sweep.Spot corner = out(from.bearing() - turned / 2, radius / StrictMath.cos(Math.toRadians(turned
                    / 2)));
            final String name = road(k);
            final List<Sweep.Spot> way = List.of(out(from.bearing(), radius), corner, out(to.bearing(), radius));
            roads.add(road(name, one, other, way, eases.of(road(name, one, other, way, List.of()))));
        }
        return roads;
    }

    private Road road(final String name, final Junction one, final Junction other, final List<Sweep.Spot> way,
                      final List<Double> eased) {
        final Course course = new Course(way, round);
        return new Road(name, street.asked(), new Given.Derived<>(), new Given.Derived<>(), street.strips(),
                new End.Gate(one.name(), street.out(name)), new End.Gate(other.name(), street.in(name)),
                course.sections(-street.wide() / 2, course.out(one.mouth(street.out(name)).orElseThrow()),
                        course.out(other.mouth(street.in(name)).orElseThrow()), street.laid(), eased), List.of(),
                List.of());
    }

    /** What the road from the {@code k}th junction to the next is called. */
    String road(final int k) {
        return name + ", " + arms.get(k % arms.size()).name() + " to " + arms.get((k + 1) % arms.size()).name();
    }

    private Sweep.Spot out(final double bearing, final double far) {
        final double way = Math.toRadians(bearing);
        return new Sweep.Spot(middle.x() + far * StrictMath.sin(way), middle.z() + far * StrictMath.cos(way));
    }
}
