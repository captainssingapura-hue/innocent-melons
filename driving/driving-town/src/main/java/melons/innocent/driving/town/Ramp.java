package melons.innocent.driving.town;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Sweep;
import melons.innocent.road.spec.Bend;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Junction;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Section;
import melons.innocent.road.spec.Side;
import melons.innocent.road.survey.Gathering;

import java.util.ArrayList;
import java.util.List;

/**
 * A road off a carriageway to a junction on a street, or from it on to the carriageway: it leaves or joins the
 * carriageway's outer lane at a fork, on its right, and comes to the junction square across the street, heading as the
 * carriageway heads. Between the two it bends away and back, so far round each way, and goes straight on the rest.
 *
 * @param street   what it is, of its lanes; its name the road's own
 * @param road     the carriageway, by name
 * @param near     about where on the carriageway its fork is, across the map and along it, in metres
 * @param junction the junction, by name
 * @param bearing  which way it comes to the junction from, in degrees round from along the map toward across it
 * @param leaves   whether it leaves the carriageway for the junction; or else it comes from there on to it
 * @param radius   how far round its line goes where it bends, in centimetres
 * @param angle    how far round it bends each way, in degrees
 */
record Ramp(Street street, String road, Sweep.Spot near, String junction, double bearing, boolean leaves,
            double radius, double angle) implements Scalar {

    private static final double METRE = 100;
    /** How near two ways are to be one, in degrees. */
    private static final double SAME = 0.01;

    /** It as a street that comes to the junction called {@code junction}, if it comes there. */
    List<Gathering.Street> streets(final String junction, final double corner) {
        final double wide = street.wide();
        return this.junction.equals(junction) ? List.of(new Gathering.Street(street.name(), bearing, List.of(leaves
                ? new Gathering.Way(mouth(), wide / 2, -wide, 0) : new Gathering.Way(mouth(), -wide / 2, 0, wide)),
                corner)) : List.of();
    }

    /** Its fork, on the carriageway as it is laid out on {@code flat}: as near where it is said to be as it can. */
    Fork fork(final Layout flat) {
        final Alignment line = flat.lines().get(road);
        double best = 0;
        double nearest = Double.POSITIVE_INFINITY;
        for (double s = 0; s <= line.road().length(); s += METRE) {
            final Pose at = line.at(s);
            final double far = StrictMath.hypot(at.x() - near.x() * METRE, at.z() - near.z() * METRE);
            if (far < nearest) {
                nearest = far;
                best = s;
            }
        }
        return new Fork(street.name() + (leaves ? " off" : " on"), road, best, Side.RIGHT);
    }

    /** It as it will do until it is known where its fork is: straight. */
    Road unknown() {
        return road(List.of(new Section(METRE * METRE, street.laid())));
    }

    /** It, its fork where it is on {@code laid}, and its junction among {@code junctions}. */
    Road road(final Layout laid, final List<Junction> junctions) {
        final Fork fork = laid.network().fork(street.name() + (leaves ? " off" : " on")).orElseThrow();
        final Pose gate = laid.forked(fork).orElseThrow().gate();
        final Junction at = junctions.stream().filter(one -> one.name().equals(junction)).findFirst().orElseThrow();
        final Pose mouth = at.pose(at.mouth(mouth()).orElseThrow());
        return road(leaves ? sections(gate, new Pose(mouth.x(), mouth.z(), mouth.up(), mouth.heading() + 180))
                : sections(mouth, gate));
    }

    /** From {@code start} to {@code finish}, which head one way: away and back, and straight on by the junction. */
    private List<Section> sections(final Pose start, final Pose finish) {
        if (Math.abs(Math.IEEEremainder(finish.heading() - start.heading(), 360)) > SAME) {
            throw new IllegalArgumentException(street.name() + " goes from " + start + " to " + finish
                    + ", which head other ways");
        }
        final double way = Math.toRadians(start.heading());
        final double dx = finish.x() - start.x();
        final double dz = finish.z() - start.z();
        final double along = dx * StrictMath.sin(way) + dz * StrictMath.cos(way);
        final double aside = dx * StrictMath.cos(way) - dz * StrictMath.sin(way);
        final double turn = Math.toRadians(angle);
        final double between = (Math.abs(aside) - 2 * radius * (1 - StrictMath.cos(turn))) / StrictMath.sin(turn);
        final double straight = along - 2 * radius * StrictMath.sin(turn) - between * StrictMath.cos(turn);
        if (between < 0 || straight < 0) {
            throw new IllegalArgumentException(street.name() + " has no room to go " + along + " on and " + aside
                    + " aside");
        }
        final Side toward = aside > 0 ? Side.RIGHT : Side.LEFT;
        final Side back = aside > 0 ? Side.LEFT : Side.RIGHT;
        final List<Section> sections = new ArrayList<>(List.of(bend(toward), new Section(between, street.laid()),
                bend(back)));
        sections.add(leaves ? sections.size() : 0, new Section(straight, street.laid()));
        return sections;
    }

    private Section bend(final Side side) {
        return new Section(radius * Math.toRadians(angle), street.laid()).bending(new Bend.Curve(radius, side));
    }

    private Road road(final List<Section> sections) {
        final End fork = new End.Gate(street.name() + (leaves ? " off" : " on"), Fork.GATE);
        final End mouth = new End.Gate(junction, mouth());
        return new Road(street.name(), street.asked(), new Given.Derived<>(), new Given.Derived<>(), street.strips(),
                leaves ? fork : mouth, leaves ? mouth : fork, sections, List.of(), List.of());
    }

    private String mouth() {
        return street.name() + (leaves ? " in" : " out");
    }
}
