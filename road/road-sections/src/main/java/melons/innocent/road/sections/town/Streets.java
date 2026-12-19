package melons.innocent.road.sections.town;

import melons.innocent.road.core.Crossfall;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.ForkSection;
import melons.innocent.road.sections.Intersection;
import melons.innocent.road.sections.Lanes;
import melons.innocent.road.sections.Owned;
import melons.innocent.road.sections.making.Closing;
import melons.innocent.road.sections.making.Corner;
import melons.innocent.road.sections.making.Drawn;
import melons.innocent.road.sections.making.Meeting;
import melons.innocent.road.sections.making.Rising;
import melons.innocent.road.sections.making.Roundabout;
import melons.innocent.road.sections.making.Trace;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Side;
import melons.innocent.road.standard.common.CommonRoad;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** The made-up map's streets: their junctions, what lies between those, and the slips past one square's corners. */
final class Streets {

    static final double CAMBER = 2.5;
    private static final CommonRoad TURN = new CommonRoad.Slip(CommonRoad.Slip.Speed.KMH_30);
    private static final Lanes ONE = new Lanes(1, 350, 50);
    private static final double NOSE = 150;
    /** How far round corners are; and between streets close beside each other. */
    private static final double CORNER = 1_000;
    private static final double CLOSE = 600;
    private static final double NARROW = 55;
    private static final double ISLAND = 6_000;
    /** How far from a junction's mouth a slip's fork begins, or ends; and how long it is. */
    private static final double SLIP = 9_500;
    private static final double PARTS = 4_000;
    private static final double EASED = 1_500;
    private static final double ALL = 360;
    /** Which way past which corner each slip goes: off the one, and on to the other. */
    private static final List<List<String>> SLIPS = List.of(List.of("High Street 1", "Mill Street 2"), List.of(
            "Rose Street 2", "High Street 2"), List.of("High Street East 2", "Rose Street 1"), List.of("Mill Street 1",
                    "High Street East 1"));

    private static final String LEAVES = "where a slip to the right leaves";
    private static final String JOINS = "where a slip from the left joins";
    private static final Owned.Owner SQUARE = new Owned.Owner.OfIntersection(TownPlan.SQUARE);

    private final TownPlan plan;
    private final List<Link> links;
    private final List<Ramp> ramps;
    private final Laid laid;

    /** To be laid into {@code laid}: junctions where any of {@code links} come together, and {@code ramps}. */
    Streets(final TownPlan plan, final List<Link> links, final List<Ramp> ramps, final Laid laid) {
        this.plan = plan;
        this.links = links;
        this.ramps = ramps;
        this.laid = laid;
    }

    /** Its junctions, and its roundabout, which everything else goes on from. */
    void junctions() {
        final Map<String, Corner> places = plan.places();
        places.forEach((place, at) -> {
            final List<Meeting.Street> arms = arms(place, at);
            if (arms.size() < 2) {
                return;
            }
            final List<String> roads = links.stream().filter(link -> link.from().equals(place) || link.to().equals(
                    place)).map(Link::road).distinct().toList();
            laid.intersection(new Intersection(place, roads, TownPlan.ROUND));
            laid.add(place.equals(TownPlan.ROSE) ? new Roundabout(place, at.x(), at.z(), 0, ISLAND, ONE, arms).laid()
                    : List.of(new Owned(new Meeting(place, at.x(), at.z(), 0, Side.RIGHT, cornered(arms)).laid(
                            List.of()), new Owned.Owner.OfIntersection(place))));
        });
    }

    private List<Meeting.Street> arms(final String place, final Corner at) {
        final List<Meeting.Street> arms = new ArrayList<>();
        for (final Link link : links) {
            final Corner start = plan.places().get(link.from());
            final Corner finish = plan.places().get(link.to());
            final List<Corner> line = link.line(start, finish).places();
            final boolean round = link.name().equals(TownPlan.CIRCUS);
            if (link.from().equals(place)) {
                arms.add(arm(link, true, start.heading(line.get(1)), round));
            }
            if (link.to().equals(place)) {
                arms.add(arm(link, false, finish.heading(line.get(line.size() - 2)), round));
            }
        }
        for (final Ramp ramp : ramps) {
            if (ramp.place().equals(place)) {
                arms.add(new Meeting.Street(ramp.name(), ramp.bearing(), ramp.leaves() ? Optional.of(ONE) : Optional
                        .empty(), ramp.leaves() ? Optional.empty() : Optional.of(ONE), 0, false, 0, 0, CORNER));
            }
        }
        return arms;
    }

    private Meeting.Street arm(final Link link, final boolean first, final double bearing, final boolean round) {
        return new Meeting.Street(link.arm(first), bearing, Optional.of(link.across()), Optional.of(link.across()), link
                .median(), round, 0, 0, CORNER);
    }

    /** Each with the corner there is room for after it, with the clock. */
    private List<Meeting.Street> cornered(final List<Meeting.Street> arms) {
        return arms.stream().map(arm -> {
            final double next = arms.stream().filter(other -> other != arm).mapToDouble(other -> ((other.bearing() - arm
                    .bearing()) % 360 + 360) % 360).min().orElseThrow();
            return new Meeting.Street(arm.name(), arm.bearing(), arm.in(), arm.out(), arm.median(), arm.round(), 0, 0,
                    next < NARROW ? CLOSE : CORNER);
        }).toList();
    }

    /** One way of {@code link}, from the one junction to the other. */
    Trace way(final Link link, final boolean back, final double speed, final double banked, final Rising rising) {
        final List<Corner> edge = new ArrayList<>((back ? link.line(plan.places().get(link.from()), plan.places().get(
                link.to())).back() : link.line(plan.places().get(link.from()), plan.places().get(link.to()))).beside(
                        link.median() / 2).places());
        final String from = back ? link.to() : link.from();
        final String to = back ? link.from() : link.to();
        final double half = link.median() / 2;
        return new Drawn(link.way(back), laid.end(from, link.arm(!back) + " out"), laid.end(to, link.arm(back) + " in"),
                edge.subList(1, edge.size() - 1), link.radius() - half, link.radius() + half, 0, speed, CAMBER, banked)
                .trace(rising);
    }

    /** All that lies between its junctions, and the slips. */
    void between(final List<Link> streets) {
        for (final Link link : streets) {
            laid.road(link.road(), link.asked());
            for (final boolean back : new boolean[] {false, true}) {
                final Trace way = way(link, back, link.asked().speed(), CAMBER, flat -> List.of());
                laid.cut(way, forks(way), new Owned.Owner.OfRoad(link.road()));
            }
        }
        for (final List<String> slip : SLIPS) {
            final End from = laid.end(slip.get(0), LEAVES);
            final End to = laid.end(slip.get(1), JOINS);
            // about as tight as one even curve from the one to the other would be
            final double turned = (to.at().heading() - from.at().heading() + 2 * ALL) % ALL;
            final double round = StrictMath.hypot(to.at().x() - from.at().x(), to.at().z() - from.at().z()) / 2
                    / StrictMath.sin(StrictMath.toRadians(turned / 2));
            laid.add(new Closing(TownPlan.SQUARE + ", slip from " + slip.get(0) + " to " + slip.get(1), from, to, EASED,
                    new Crossfall(CAMBER)).sections(turned, round).stream().map(section -> new Owned(section, SQUARE,
                            new Given.Stated<>(TURN))).toList());
        }
    }

    private List<Trace.Forked> forks(final Trace way) {
        final List<Trace.Forked> forks = new ArrayList<>();
        for (final List<String> slip : SLIPS) {
            if (way.name().equals(slip.get(0))) {
                forks.add(new Trace.Forked(LEAVES, SQUARE, way.length() - SLIP, PARTS, ForkSection.Kind.PARTING, way
                        .from().lanes(), ONE, CAMBER, NOSE));
            }
            if (way.name().equals(slip.get(1))) {
                forks.add(new Trace.Forked(JOINS, SQUARE, SLIP - PARTS, PARTS, ForkSection.Kind.JOINING, way.from()
                        .lanes(), ONE, CAMBER, NOSE));
            }
        }
        return forks;
    }
}
