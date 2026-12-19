package melons.innocent.road.sections.making;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Grade;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.Intersection;
import melons.innocent.road.sections.Lanes;
import melons.innocent.road.sections.Owned;
import melons.innocent.road.sections.Road;
import melons.innocent.road.sections.RoadMap;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Requirement;

import java.util.ArrayList;
import java.util.List;

/**
 * A cloverleaf, laid out where two straight roads cross at a right angle and traffic keeps right: one for any such two,
 * wherever they are. From each of the four ways a slip turns right before the crossing, round the outside, and a loop
 * turns right through three quarters after it, so nothing crosses anything on a level. Between where one loop joins a
 * way and the next leaves it there is a lane more, over the crossing or under it, where the two weave. Part of making
 * a specification: what comes of it says where everything is.
 *
 * @param name    what the intersection is called
 * @param x       where the middle of the crossing is, across the map, in centimetres
 * @param z       and along it
 * @param heading which way the road that passes under heads, one way of it, in degrees
 * @param under   that road
 * @param over    the one that passes over it
 * @param slips   what class of road its slips are
 * @param loops   and its loops
 */
public record Cloverleaf(String name, double x, double z, double heading, Crossed under, Crossed over,
                         Requirement slips, Requirement loops) implements Scalar {

    /**
     * A road that crosses.
     *
     * @param road   it
     * @param lanes  how many lanes it has each way
     * @param median how far apart its two ways are, in centimetres
     * @param up     how high it is where it is level, before the crossing and after
     * @param steep  how steeply it climbs to pass over, in percent; nothing, it stays level
     */
    public record Crossed(Road road, int lanes, double median, double up, double steep) implements Scalar {
    }

    private static final double METRE = 100;
    private static final double LANE = 350;
    private static final double SHOULDER = 50;
    private static final double CAMBER = 2.5;
    private static final double NOSE = 150;
    private static final double QUARTER = 90;
    /** How far from the crossing each way begins; where its slope is steady; and where it begins to go over the top. */
    private static final double FAR = 500 * METRE;
    private static final double STEADY = 220 * METRE;
    private static final double CREST = 115 * METRE;
    /**
     * How far the noses of slips and of loops are from the corner between the two ways they link, each from where the
     * other way's is: so that each goes alike at both its ends, however wide the two roads are. And how long forks are.
     */
    private static final double SLIP = 268 * METRE;
    private static final double SLIP_PARTS = 120 * METRE;
    private static final double LOOP = 60 * METRE;
    private static final double LOOP_PARTS = 32 * METRE;
    private static final double SLIP_BANKED = 4;
    private static final double SLIP_EASED = 60 * METRE;
    private static final double SLIP_RADIUS = 290 * METRE;
    private static final double LOOP_BANKED = 5;
    private static final double LOOP_EASED = 22 * METRE;
    private static final double LOOP_RADIUS = 55 * METRE;
    private static final List<String> WAYS = List.of("north", "east", "south", "west");

    /** What its four ways come to: where a slip leaves each and joins it, and a loop. */
    private record Ends(End slipOff, End loopOn, End loopOff, End slipOn) {
    }

    /** It all, its two roads as far as it goes, and the intersection on them. */
    public RoadMap laid() {
        final List<Owned> sections = new ArrayList<>();
        final List<Ends> ends = new ArrayList<>();
        for (int k = 0; k < 4; k++) {
            ends.add(way(k, sections));
        }
        for (int k = 0; k < 4; k++) {
            final String from = bound(k);
            final int right = (k + 1) % 4;
            sections.addAll(link("slip from " + from + " to " + bound(right), ends.get(k).slipOff(), ends.get(right)
                    .slipOn(), SLIP_EASED, SLIP_BANKED, QUARTER, SLIP_RADIUS, slips));
            final int left = (k + 3) % 4;
            sections.addAll(link("loop from " + from + " to " + bound(left), ends.get(k).loopOff(), ends.get(left)
                    .loopOn(), LOOP_EASED, LOOP_BANKED, 3 * QUARTER, LOOP_RADIUS, loops));
        }
        return new RoadMap(List.of(under.road(), over.road()), List.of(new Intersection(name, List.of(under.road()
                .name(), over.road().name()), slips)), sections);
    }

    private Crossed road(final int k) {
        return k % 2 == 0 ? under : over;
    }

    /** What the {@code k}th way is called: its road, and which way that is bound. */
    private String bound(final int k) {
        return road(k).road().name() + " " + WAYS.get((int) Math.floorMod(Math.round((heading + k * QUARTER) / QUARTER),
                4L)) + "bound";
    }

    /** How far from the middle between its ways a road's branches are, where they have parted from it. */
    private double beside(final Crossed road) {
        return road.median() / 2 + new Lanes(road.lanes(), LANE, SHOULDER).width() + NOSE;
    }

    /** The {@code k}th way, from as far before the crossing as after. */
    private Ends way(final int k, final List<Owned> sections) {
        final Crossed road = road(k);
        final double way = heading + k * QUARTER;
        final double turned = StrictMath.toRadians(way);
        final double aside = road.median() / 2;
        final Lanes lanes = new Lanes(road.lanes(), LANE, SHOULDER);
        final Lanes more = new Lanes(road.lanes() + 1, LANE, SHOULDER);
        final Lanes one = new Lanes(1, LANE, SHOULDER);
        final double steep = road.steep();
        final Carriageway laid = new Carriageway(bound(k), new Owned.Owner.OfRoad(road.road().name()),
                new Owned.Owner.OfIntersection(name), new End(new Pose(x - FAR * StrictMath.sin(turned) + aside
                        * StrictMath.cos(turned), z - FAR * StrictMath.cos(turned) - aside * StrictMath.sin(turned),
                        road.up(), way), new Grade(0), new Crossfall(CAMBER), new Curvature(0), lanes));
        final double slip = SLIP + beside(road(k + 1));
        final double loop = LOOP + beside(road(k + 1));
        final double weave = loop - LOOP_PARTS;
        laid.on("coming to " + name, FAR - slip - SLIP_PARTS, 0);
        final End slipOff = laid.off("where its slip leaves", SLIP_PARTS, 0, lanes, one, SLIP_BANKED, NOSE);
        if (steep > 0) {
            laid.on("beginning to climb", slip - STEADY, steep);
            laid.on("climbing", STEADY - CREST, steep);
            laid.on("before its loops", CREST - loop, steep * loop / CREST);
        } else {
            laid.on("before its loops", slip - loop, 0);
        }
        final End loopOn = laid.joined("where a loop joins", LOOP_PARTS, steep * weave / CREST, more, one,
                LOOP_BANKED, NOSE);
        laid.on("at the crossing", 2 * weave, -steep * weave / CREST);
        final End loopOff = laid.off("where a loop leaves", LOOP_PARTS, -steep * loop / CREST, lanes, one,
                LOOP_BANKED, NOSE);
        if (steep > 0) {
            laid.on("after its loops", CREST - loop, -steep);
            laid.on("going down", STEADY - CREST, -steep);
            laid.on("coming level", slip - STEADY, 0);
        } else {
            laid.on("after its loops", slip - loop, 0);
        }
        final End slipOn = laid.joined("where a slip joins", SLIP_PARTS, 0, lanes, one, SLIP_BANKED, NOSE);
        laid.on("going on from " + name, FAR - slip - SLIP_PARTS, 0);
        sections.addAll(laid.sections());
        return new Ends(slipOff, loopOn, loopOff, slipOn);
    }

    private List<Owned> link(final String link, final End from, final End to, final double eased, final double banked,
                             final double turned, final double radius, final Requirement asked) {
        return new Closing(name + ", " + link, from, to, eased, new Crossfall(banked)).sections(turned, radius).stream()
                .map(section -> new Owned(section, new Owned.Owner.OfIntersection(name),
                        new Given.Stated<>(asked))).toList();
    }
}
