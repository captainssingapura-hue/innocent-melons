package melons.innocent.road.sections.town;

import melons.innocent.road.sections.End;
import melons.innocent.road.sections.ForkSection;
import melons.innocent.road.sections.Joint;
import melons.innocent.road.sections.Lanes;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.Owned;
import melons.innocent.road.sections.Road;
import melons.innocent.road.sections.RoadMap;
import melons.innocent.road.sections.making.Cloverleaf;
import melons.innocent.road.sections.making.Corner;
import melons.innocent.road.sections.making.Drawn;
import melons.innocent.road.sections.making.Line;
import melons.innocent.road.sections.making.Profile;
import melons.innocent.road.sections.making.Profile.Held;
import melons.innocent.road.sections.making.Trace;
import melons.innocent.road.spec.Given;
import melons.innocent.road.standard.common.CommonRoad;

import java.util.ArrayList;
import java.util.List;

/**
 * The made-up map's first ring: its interchange with Station Avenue, what goes round from that and back to it, and its
 * ramps.
 */
final class FirstRing {

    static final String FIRST = "Ring Road";
    static final double METRE = 100;
    static final double MEDIAN = 400;
    static final double BANKED = 5;
    private static final double NOSE = 150;
    private static final Lanes ONE = new Lanes(1, 350, 50);
    static final Lanes THREE = new Lanes(3, 350, 50);
    private static final CommonRoad RAMP = new CommonRoad.Slip(CommonRoad.Slip.Speed.KMH_40);
    private static final CommonRoad LOOP = new CommonRoad.Slip(CommonRoad.Slip.Speed.KMH_30);
    private static final String LEAF = "Station Interchange";
    /** How far one road is over another that it passes over: room for a lorry, and a deck. */
    static final double OVER = 760;
    /** How steep its roads are where they rise, in percent; and its ramps. */
    static final double STEEP = 3.5;
    private static final double RAMPS = 5;
    /** How far round its corners are. */
    private static final double FIRST_ROUND = 340 * METRE;
    /** How much nearer in the middle of each is than where its sides would meet. */
    static final double CORNER = FIRST_ROUND * (1 - StrictMath.sqrt(0.5));
    /** How far either side of a junction over the first ring its ramps part from that, how long that takes. */
    private static final double APART = 380 * METRE;
    private static final double PARTS = 120 * METRE;
    private static final double ENDED = 30 * METRE;
    private static final double SWUNG = 110 * METRE;
    /** How far either side of where it crosses another an expressway is level. */
    static final double LEVEL = 60 * METRE;

    private final TownPlan plan;
    private final Laid laid;

    FirstRing(final TownPlan plan, final Laid laid) {
        this.plan = plan;
        this.laid = laid;
    }

    /** The interchange with Station Avenue, whose ends that and the first ring go on from. */
    void interchange() {
        laid.road(FIRST, TownPlan.FAST);
        laid.road(TownPlan.STATION, TownPlan.SIDE);
        final RoadMap leaf = new Cloverleaf(LEAF, 3_000 * METRE, 0, 0, new Cloverleaf.Crossed(new Road(FIRST,
                TownPlan.FAST), 3, MEDIAN, 0, 0), new Cloverleaf.Crossed(new Road(TownPlan.STATION, TownPlan.SIDE), 2,
                        300, 0, 5), new CommonRoad.Slip(CommonRoad.Slip.Speed.KMH_60), LOOP).laid();
        leaf.intersections().forEach(laid::intersection);
        laid.add(leaf.sections());
        final MapWorks works = new MapWorks(leaf);
        for (final Joint in : works.entries()) {
            switch ((int) Math.round(in.end().at().heading())) {
                case 0 -> laid.end(FIRST, "against the clock, in", in.end());
                case 90 -> laid.end(TownPlan.STATION_W, "Station Avenue West in", in.end());
                case 180 -> laid.end(FIRST, "with the clock, in", in.end());
                default -> laid.end(TownPlan.STATION_E, "Station Avenue East in", in.end());
            }
        }
        for (final Joint out : works.exits()) {
            switch ((int) Math.round(out.end().at().heading())) {
                case 0 -> laid.end(FIRST, "against the clock, out", out.end());
                case 90 -> laid.end(TownPlan.STATION_E, "Station Avenue East out", out.end());
                case 180 -> laid.end(FIRST, "with the clock, out", out.end());
                default -> laid.end(TownPlan.STATION_W, "Station Avenue West out", out.end());
            }
        }
    }

    /**
     * The first ring but for that interchange: in a cutting to the north and the south, where streets and the radials
     * go over it as they are, and on the ground between, where the diagonal passes over.
     */
    void first() {
        final Line middle = new Line(List.of(at(3_000, 500), at(3_000, 1_400), at(-800, 1_400), at(-800, -900), at(
                3_000, -900), at(3_000, -500)), false);
        for (final boolean back : new boolean[] {false, true}) {
            final List<Corner> edge = (back ? middle.back() : middle).beside(MEDIAN / 2).places();
            final String way = back ? "with the clock" : "against the clock";
            final Trace ring = new Drawn(FIRST + (back ? " 2" : " 1"), laid.end(FIRST, way + ", out"), laid.end(FIRST,
                    way + ", in"), edge.subList(1, 5), FIRST_ROUND - MEDIAN / 2, FIRST_ROUND + MEDIAN / 2, 0,
                    TownPlan.FAST.speed(), Streets.CAMBER, BANKED).trace(flat -> new Profile(TownPlan.FAST.speed(),
                            STEEP).along(levels(flat, back), flat.length()));
            final List<Trace.Forked> forks = new ArrayList<>();
            for (final Ramp ramp : plan.ramps()) {
                if (ramp.back() == back) {
                    forks.add(forked(ring, ramp));
                }
            }
            laid.cut(ring, forks, new Owned.Owner.OfRoad(FIRST));
        }
        plan.ramps().forEach(this::ramp);
    }

    private List<Held> levels(final Trace ring, final boolean back) {
        final double north = 1_400 * METRE;
        final double south = -900 * METRE;
        final double west = -800 * METRE + CORNER;
        final double most = APART + PARTS + LEVEL / 4;
        // it is down, or up, before it bends, and does not tilt and dip at once
        final double bends = 1_000 * METRE;
        final double bent = 2_600 * METRE;
        final double middle = 1_700 * METRE;
        final List<Held> held = new ArrayList<>(List.of(new Held(0, 0, 0)));
        if (back) {
            held.add(held(0, 0, ring.nearest(bent, south)));
            held.add(held(-OVER, ring.nearest(middle + most, south), ring.nearest(west, south + CORNER) + LEVEL));
            held.add(across(ring));
            held.add(held(-OVER, ring.nearest(middle - most, north), ring.nearest(3_000 * METRE, bends)));
        } else {
            held.add(held(-OVER, ring.nearest(3_000 * METRE, bends), ring.nearest(middle - most, north)));
            held.add(across(ring));
            held.add(held(-OVER, ring.nearest(west, south + CORNER) - LEVEL, ring.nearest(middle + most, south)));
            held.add(held(0, ring.nearest(bent, south), ring.length()));
        }
        held.add(new Held(0, ring.length(), ring.length()));
        return held;
    }

    private Held held(final double up, final double from, final double to) {
        return new Held(up, from, to);
    }

    /** On the ground where the diagonal passes over its north-west corner. */
    private Held across(final Trace ring) {
        final double on = ring.nearest(-690 * METRE, 1_114 * METRE);
        return new Held(0, on - 2 * LEVEL, on + 2 * LEVEL);
    }

    private Corner at(final double x, final double z) {
        return new Corner(x * METRE, z * METRE);
    }

    private Trace.Forked forked(final Trace ring, final Ramp ramp) {
        final Corner place = plan.places().get(ramp.place());
        final double side = ramp.bearing() == 90 ? 1 : -1;
        final double nose = ring.nearest(place.x() + side * APART, place.z() > 0 ? 1_400 * METRE : -900 * METRE);
        return new Trace.Forked(ramp.where(), new Owned.Owner.OfIntersection(ramp.place()), ramp.leaves() ? nose - PARTS
                : nose, PARTS, ramp.leaves() ? ForkSection.Kind.PARTING : ForkSection.Kind.JOINING, THREE, ONE, 4,
                NOSE);
    }

    private void ramp(final Ramp ramp) {
        final End fork = laid.end(FIRST + (ramp.back() ? " 2" : " 1"), ramp.where());
        final End mouth = laid.end(ramp.place(), ramp.name() + (ramp.leaves() ? " in" : " out"));
        final End to = ramp.leaves() ? mouth : fork;
        final Trace way = new Drawn(ramp.name(), ramp.leaves() ? fork : mouth, to, List.of(), 0, 0, ENDED, RAMP.speed(),
                Streets.CAMBER, Streets.CAMBER).swung(SWUNG).trace(flat -> new Profile(RAMP.speed(), RAMPS).over(flat,
                        0, to.at().up(), to.slope().percent()));
        final Owned.Owner of = new Owned.Owner.OfIntersection(ramp.place());
        laid.add(way.cut(List.of(), of).sections().stream().map(one -> new Owned(one.section(), of, new Given.Stated<>(
                RAMP))).toList());
    }
}
