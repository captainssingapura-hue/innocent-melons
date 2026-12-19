package melons.innocent.road.sections;

import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Grade;
import melons.innocent.road.sections.making.Corner;
import melons.innocent.road.sections.making.Cornered;
import melons.innocent.road.sections.making.Stack;
import melons.innocent.road.sections.making.Step;
import melons.innocent.road.sections.making.Trace;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Side;
import melons.innocent.road.standard.common.CommonRoad;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A ring road some ten kilometres across, with two expressways over it and a stack at each: the one out through the
 * middle of a corner, where the ring bends, and the other over a side, at a slant.
 *
 * @param second how high the two expressways are, and the flyovers from the ring and from them, in centimetres
 */
record Ringed(double second, double third, double fourth) {

    static final String RING = "2nd Ring";
    static final String RADIAL = "North-East Radial";
    static final String DIAGONAL = "Diagonal";
    private static final Lanes THREE = new Lanes(3, 350, 50);
    private static final CommonRoad FAST = new CommonRoad.Expressway(CommonRoad.Expressway.Speed.KMH_100);

    /** As it should be. */
    Ringed() {
        this(760, 1_520, 2_280);
    }

    /** The ring by itself. */
    Cornered ring() {
        return new Cornered(RING, List.of(new Corner(-380_000, -390_000), new Corner(600_000,
                -390_000), new Corner(600_000, 440_000), new Corner(-380_000, 440_000)), 50_000,
                THREE, 400, 0, 100, 2.5, 5);
    }

    RoadMap alone() {
        final List<Owned> sections = new ArrayList<>();
        for (final boolean back : new boolean[] {false, true}) {
            sections.addAll(way(back).cut(List.of(), new Owned.Owner.OfRoad(RING)).sections());
        }
        return new RoadMap(List.of(new Road(RING, FAST)), List.of(), sections);
    }

    Trace way(final boolean back) {
        return ring().way(RING + (back ? " clockwise" : " anticlockwise"), back);
    }

    /** All of it. */
    RoadMap map() {
        final Trace anticlockwise = way(false);
        final Trace clockwise = way(true);
        final Trace out = line(RADIAL + " outbound", 250_000, 90_000, 800_000, 640_000);
        final Trace in = line(RADIAL + " inbound", 800_000, 640_000, 250_000, 90_000);
        final Trace east = line(DIAGONAL + " eastbound", -660_000, 396_722, 110_000, 25_025);
        final Trace west = line(DIAGONAL + " westbound", 110_000, 25_025, -660_000, 396_722);
        final Stack corner = stack("North-East Stack", RADIAL, List.of(anticlockwise, out, clockwise, in), 585_400,
                425_400);
        final Stack side = stack("West Stack", DIAGONAL, List.of(clockwise, east, anticlockwise, west), -380_000,
                261_560);
        final List<Owned> sections = new ArrayList<>();
        final Map<String, Map<String, End>> ends = new HashMap<>();
        cut(anticlockwise, RING, List.of(corner.forks(0), side.forks(2)), sections, ends);
        cut(clockwise, RING, List.of(corner.forks(2), side.forks(0)), sections, ends);
        cut(out, RADIAL, List.of(corner.forks(1)), sections, ends);
        cut(in, RADIAL, List.of(corner.forks(3)), sections, ends);
        cut(east, DIAGONAL, List.of(side.forks(1)), sections, ends);
        cut(west, DIAGONAL, List.of(side.forks(3)), sections, ends);
        sections.addAll(corner.links(List.of(ends.get(anticlockwise.name()), ends.get(out.name()), ends.get(clockwise
                .name()), ends.get(in.name()))));
        sections.addAll(side.links(List.of(ends.get(clockwise.name()), ends.get(east.name()), ends.get(anticlockwise
                .name()), ends.get(west.name()))));
        return new RoadMap(List.of(new Road(RING, FAST), new Road(RADIAL, FAST), new Road(DIAGONAL, FAST)), List.of(
                crossing("North-East Stack", RADIAL), crossing("West Stack", DIAGONAL)), sections);
    }

    private void cut(final Trace way, final String road, final List<List<Trace.Forked>> forks,
                     final List<Owned> sections, final Map<String, Map<String, End>> ends) {
        final Trace.Cut cut = way.cut(forks.stream().flatMap(List::stream).toList(), new Owned.Owner.OfRoad(road));
        sections.addAll(cut.sections());
        ends.put(way.name(), cut.branches());
    }

    private Stack stack(final String name, final String other, final List<Trace> ways, final double x,
                        final double z) {
        return new Stack(crossing(name, other), ways.stream().map(way -> new Stack.Crossing(way, way.nearest(x, z)))
                .toList(), 100_000, 14_000, List.of(third, fourth), 60);
    }

    private Intersection crossing(final String name, final String other) {
        return new Intersection(name, List.of(RING, other), new CommonRoad.Slip(CommonRoad.Slip.Speed.KMH_60));
    }

    /** One way of an expressway, straight, its left edge 3 m to the right of the line between its two ways. */
    private Trace line(final String name, final double x0, final double z0, final double x1, final double z1) {
        final double way = StrictMath.atan2(x1 - x0, z1 - z0);
        final Pose at = new Pose(x0 + 300 * StrictMath.cos(way), z0 - 300 * StrictMath.sin(way), second, StrictMath
                .toDegrees(way));
        return new Trace(name, new End(at, new Grade(0), new Crossfall(2.5), new Curvature(0), THREE), Side.RIGHT,
                List.of(new Step(StrictMath.hypot(x1 - x0, z1 - z0), 0)), List.of(), List.of());
    }
}
