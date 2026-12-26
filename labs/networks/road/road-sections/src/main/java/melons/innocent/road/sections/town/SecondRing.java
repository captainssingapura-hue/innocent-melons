package melons.innocent.road.sections.town;

import melons.innocent.road.sections.Intersection;
import melons.innocent.road.sections.Owned;
import melons.innocent.road.sections.making.Corner;
import melons.innocent.road.sections.making.Cornered;
import melons.innocent.road.sections.making.Profile;
import melons.innocent.road.sections.making.Profile.Held;
import melons.innocent.road.sections.making.Stack;
import melons.innocent.road.sections.making.Trace;
import melons.innocent.road.standard.common.CommonRoad;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The made-up map's 2nd Ring, round the first, and over both the two radials and the diagonal, with a stack wherever
 * one of these crosses the 2nd Ring.
 */
final class SecondRing {

    static final String SECOND = "2nd Ring";
    private static final CommonRoad SLIP = new CommonRoad.Slip(CommonRoad.Slip.Speed.KMH_60);
    /** How far round its corners are. */
    private static final double SECOND_ROUND = 500 * FirstRing.METRE;
    /** How far either side of a stack a road is as high as there; where its forks begin, and its flyovers leave. */
    private static final double STACK = 1_220 * FirstRing.METRE;
    private static final double OUT = 1_000 * FirstRing.METRE;
    private static final double SPLIT = 140 * FirstRing.METRE;

    private final TownPlan plan;
    private final Streets streets;
    private final Laid laid;
    private final Map<String, Trace> traces = new HashMap<>();

    SecondRing(final TownPlan plan, final Streets streets, final Laid laid) {
        this.plan = plan;
        this.streets = streets;
        this.laid = laid;
    }

    /** The 2nd Ring, and all that crosses it. */
    void laid() {
        laid.road(SECOND, TownPlan.FASTER);
        final Cornered ring = new Cornered(SECOND, List.of(at(-3_800, -3_900), at(6_000, -3_900), at(6_000, 4_400), at(
                -3_800, 4_400)), SECOND_ROUND, FirstRing.THREE, FirstRing.MEDIAN, 0, TownPlan.FASTER.speed(),
                        Streets.CAMBER, FirstRing.BANKED);
        final Trace one = ring.way(SECOND + " 1", false);
        final Trace two = ring.way(SECOND + " 2", true);
        final double corner = SECOND_ROUND * (1 - StrictMath.sqrt(0.5)) / FirstRing.METRE;
        final Map<String, Link> links = new HashMap<>();
        for (final Link link : plan.expressways()) {
            laid.road(link.road(), link.asked());
            links.put(link.name(), link);
        }
        final Corner southWest = at(-3_800 + corner, -3_900 + corner);
        final Corner northEast = at(6_000 - corner, 4_400 - corner);
        final Corner west = at(-3_800, 2_615.6);
        final Corner east = at(6_000, -2_115.3);
        radial(links.get(TownPlan.SOUTH_WEST), southWest, new Corner(-800 * FirstRing.METRE + FirstRing.CORNER, -900 *
                FirstRing.METRE + FirstRing.CORNER));
        radial(links.get(TownPlan.NORTH_EAST), northEast, new Corner(3_000 * FirstRing.METRE - FirstRing.CORNER, 1_400 *
                FirstRing.METRE - FirstRing.CORNER));
        for (final boolean back : new boolean[] {false, true}) {
            final Trace way = streets.way(links.get(TownPlan.DIAGONAL), back, TownPlan.FASTER.speed(), FirstRing.BANKED,
                    flat -> new Profile(TownPlan.FASTER.speed(), FirstRing.STEEP).along(List.of(new Held(0, 0, 0), new
                            Held(FirstRing.OVER, flat.nearest(back ? east.x() : west.x(), back ? east.z() : west.z()) -
                                    STACK, flat.nearest(back ? west.x() : east.x(), back ? west.z() : east.z()) +
                                            STACK), new Held(0, flat.length(), flat.length())), flat.length()));
            traces.put(way.name(), way);
        }
        stacks(one, two, southWest, northEast, west, east);
    }

    /** A radial: on the ground over the first ring, and up over the second. */
    private void radial(final Link link, final Corner second, final Corner first) {
        for (final boolean back : new boolean[] {false, true}) {
            final Trace way = streets.way(link, back, TownPlan.FASTER.speed(), FirstRing.BANKED, flat -> {
                final double over = flat.nearest(second.x(), second.z());
                final double low = flat.nearest(first.x(), first.z());
                final Held high = new Held(FirstRing.OVER, over - STACK, over + STACK);
                final Held start = new Held(0, 0, back ? 0 : low + FirstRing.LEVEL);
                final Held end = new Held(0, back ? low - FirstRing.LEVEL : flat.length(), flat.length());
                return new Profile(TownPlan.FASTER.speed(), FirstRing.STEEP).along(List.of(start, high, end),
                        flat.length());
            });
            traces.put(way.name(), way);
        }
    }

    private void stacks(final Trace one, final Trace two, final Corner southWest, final Corner northEast,
                        final Corner west, final Corner east) {
        final List<Stacked> stacks = List.of(stacked("South-West Stack", one, two, TownPlan.SOUTH_WEST, southWest),
                stacked("North-East Stack", one, two, TownPlan.NORTH_EAST, northEast), stacked("West Stack", two, one,
                        TownPlan.DIAGONAL, west), stacked("East Stack", one, two, TownPlan.DIAGONAL, east));
        final Map<String, List<Trace.Forked>> forks = new HashMap<>();
        for (final Stacked stack : stacks) {
            for (int k = 0; k < 4; k++) {
                forks.computeIfAbsent(stack.ways().get(k).name(), none -> new ArrayList<>()).addAll(stack.stack().forks(
                        k));
            }
        }
        for (final Trace ring : List.of(one, two)) {
            laid.cut(ring, forks.get(ring.name()), new Owned.Owner.OfRoad(SECOND));
        }
        for (final Link link : plan.expressways()) {
            for (final boolean back : new boolean[] {false, true}) {
                laid.cut(traces.get(link.way(back)), forks.get(link.way(back)), new Owned.Owner.OfRoad(link.road()));
            }
        }
        for (final Stacked stack : stacks) {
            laid.add(stack.stack().links(stack.ways().stream().map(way -> laid.ends(way.name())).toList()));
        }
    }

    private record Stacked(Stack stack, List<Trace> ways) {
    }

    /**
     * A stack: the ring's one way there, the road's on from it to the right, the ring's other, and the road's other.
     */
    private Stacked stacked(final String name, final Trace one, final Trace other, final String road,
                            final Corner at) {
        final List<Trace> ways = List.of(one, traces.get(road + " 1"), other, traces.get(road + " 2"));
        final Intersection crossing = new Intersection(name, List.of(SECOND, road), SLIP);
        laid.intersection(crossing);
        return new Stacked(new Stack(crossing, ways.stream().map(way -> new Stack.Crossing(way, way.nearest(at.x(), at
                .z()))).toList(), OUT, SPLIT, List.of(2 * FirstRing.OVER, 3 * FirstRing.OVER), SLIP.speed()), ways);
    }

    private Corner at(final double x, final double z) {
        return new Corner(x * FirstRing.METRE, z * FirstRing.METRE);
    }
}
