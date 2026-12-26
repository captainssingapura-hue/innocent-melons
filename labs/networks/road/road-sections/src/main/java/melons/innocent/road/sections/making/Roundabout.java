package melons.innocent.road.sections.making;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Grade;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.JunctionSection;
import melons.innocent.road.sections.Lanes;
import melons.innocent.road.sections.Mouth;
import melons.innocent.road.sections.Owned;
import melons.innocent.road.sections.PlainSection;
import melons.innocent.road.sections.Run;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Side;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Traffic going round an island, against the clock, where it keeps right: a junction where each street comes to it,
 * and round a piece of the circle from each to the next. Who goes round goes on; who comes in by a street gives way.
 * It is level. Part of making a specification.
 *
 * @param name   what it is called
 * @param x      where its middle is, across the map, in centimetres
 * @param z      and along it
 * @param up     how high it is
 * @param radius how far from its middle the inner edge of the way round is
 * @param lanes  what lies across that
 * @param arms   the streets that come to it, each with the corner either side of it; none climbs or falls
 */
public record Roundabout(String name, double x, double z, double up, double radius, Lanes lanes,
                         List<Meeting.Street> arms) implements Scalar {

    /** How far round from where a street comes its junction goes, either way, in degrees. */
    private static final double HALF = 15;
    private static final double QUARTER = 90;
    private static final double ALL = 360;
    /** The edge of the island is drawn a hair tighter than it is, so that there is room for it. */
    private static final double HAIR = 0.9999;
    private static final String ROUND = "the way round ";

    public Roundabout {
        arms = arms.stream().sorted(Comparator.comparingDouble((Meeting.Street arm) -> (arm.bearing() % ALL + ALL)
                % ALL).reversed()).toList();
    }

    /** Its junctions, each called as it is and after its street, and what goes round between them. */
    public List<Owned> laid() {
        final Owned.Owner of = new Owned.Owner.OfIntersection(name);
        final List<Owned> laid = new ArrayList<>();
        for (int k = 0; k < arms.size(); k++) {
            final Meeting.Street arm = arms.get(k);
            final Meeting.Street next = arms.get((k + 1) % arms.size());
            laid.add(new Owned(junction(arm), of));
            final double turned = ((arm.bearing() - next.bearing()) % ALL + ALL) % ALL;
            final double between = (turned == 0 ? ALL : turned) - 2 * HALF;
            if (between <= 0) {
                throw new IllegalArgumentException(name + " has no room between " + arm.name() + " and " + next.name());
            }
            laid.add(new Owned(new PlainSection(name + ", from " + arm.name() + " to " + next.name(), round(arm
                    .bearing() - HALF), new Run(radius * StrictMath.toRadians(between), new Curvature(-1 / radius),
                            new Grade(0), new Crossfall(0)), lanes), of));
        }
        return laid;
    }

    /** The way round where it goes by so far round from along the map. */
    private End round(final double bearing) {
        final double way = StrictMath.toRadians(bearing);
        return new End(new Pose(x + radius * StrictMath.sin(way), z + radius * StrictMath.cos(way), up, bearing
                - QUARTER), new Grade(0), new Crossfall(0), new Curvature(-1 / radius), lanes);
    }

    private JunctionSection junction(final Meeting.Street arm) {
        final String called = name + ", " + arm.name();
        final List<Mouth> mouths = new ArrayList<>(new Meeting(called, x, z, up, Side.RIGHT, List.of(arm)).mouths(arm,
                radius + lanes.width() + arm.corner(), arm.corner()));
        mouths.add(new Mouth(ROUND + "in", ROUND + "in", true, round(arm.bearing() + HALF), radius * HAIR));
        mouths.add(new Mouth(ROUND + "out", ROUND + "out", false, round(arm.bearing() - HALF), arm.corner()));
        return new JunctionSection(called, mouths, List.of(new JunctionSection.Lead(ROUND + "in", ROUND + "out")),
                new Given.Derived<>());
    }
}
