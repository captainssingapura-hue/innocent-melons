package melons.innocent.demos.minimap;

import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.roads.LaidMap;
import melons.innocent.grounds.roads.finding.RoadGroundworks;
import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Grade;
import melons.innocent.road.sections.BothWays;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.Lanes;
import melons.innocent.road.sections.Owned;
import melons.innocent.road.sections.PlainSection;
import melons.innocent.road.sections.Road;
import melons.innocent.road.sections.RoadMap;
import melons.innocent.road.sections.Way;
import melons.innocent.road.sections.dressing.Dressing;
import melons.innocent.road.sections.dressing.Kerb;
import melons.innocent.road.sections.dressing.Mark;
import melons.innocent.road.sections.dressing.Marks;
import melons.innocent.road.sections.making.Corner;
import melons.innocent.road.sections.making.Drawn;
import melons.innocent.road.sections.making.Profile;
import melons.innocent.road.sections.making.Trace;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Requirement;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The village's one road, as the road works specify any: from near the map's west edge to near its east, a lane each
 * way between kerbs, straight from corner to corner with a plain bend at each, rising and falling with the land, level
 * where it goes between the shops, and at either end going round and back into itself. No junction, no bridge, no
 * tunnel: it is banked up a little or dug in a little, and crosses no water. It is one road and three sections, so who
 * goes along it comes round to where they were.
 *
 * @param natural the land as it lies
 * @param level   how high its top is between the shops, in the land's frame, in centimetres
 * @param datum   how high over the sea the land's height of nothing is, in centimetres
 */
record VillageRoad(Relief natural, double level, double datum) {

    static final String NAME = "the village road";
    static final String STREET = "the village street";

    /** What is asked of it: how it is sorted is this map's own, there being the one road. */
    enum Asked implements Requirement { STREET, TURNING }

    /** Where its middle goes between the shops, along the map, in metres; and from where to where it is level. */
    static final double MIDDLE = 72.5;
    private static final double WEST = -264;
    private static final double EAST = -196;
    /** How wide each lane and the shoulder outside it is. */
    private static final double LANE = 325;
    private static final double SHOULDER = 75;
    static final double HALF = LANE + SHOULDER;
    /** How wide its lines are, and how long the strokes of its middle one and the gaps between. */
    private static final double LINE = 10;
    private static final double STROKE = 200;
    private static final double GAP = 400;
    private static final double METRE = 100;
    /** How fast it is made for, in km/h, and how steep it may be, in percent. */
    private static final double SPEED = 30;
    private static final double STEEPEST = 6;

    /** A corner of its middle line, or an end of it, in metres on the map. */
    private record At(double x, double z) {
    }

    /** A height its top comes to: where along the map, and how high over the land's height of nothing, in metres. */
    private record High(double x, double up) {
    }

    private List<At> line() {
        return List.of(new At(-945, 88), new At(-620, 42), new At(-320, MIDDLE), new At(-150, MIDDLE), new At(195, 95),
                new At(620, 32), new At(945, 40));
    }

    /** Its heights beyond the street, chosen by the land: seldom more than a metre and a half over it or under. */
    private List<High> heights() {
        final double street = level / METRE;
        return List.of(new High(-945, 159.6), new High(-905, 159.6), new High(-700, 157.9), new High(-600, 154.7),
                new High(-520, 154.0), new High(-410, 150.6), new High(-330, 148.8), new High(WEST, street), new High(
                        EAST, street), new High(-120, 146.3), new High(-20, 143.7), new High(60, 143.4), new High(200,
                                136.9), new High(350, 134.2), new High(430, 132.6), new High(560, 128.6), new High(690,
                                        126.0), new High(850, 125.6), new High(905, 124.2), new High(945, 124.2));
    }

    private Lanes across() {
        return new Lanes(SHOULDER, List.of(LANE, LANE), SHOULDER);
    }

    private BothWays shared() {
        final Lanes way = new Lanes(0, List.of(LANE), SHOULDER);
        return new BothWays(way, 0, way);
    }

    /** What it has besides its pavement: a kerb either side and lines along its lanes, and no rail. */
    Dressing dressing() {
        final Mark edge = new Mark(LINE, Mark.Paint.WHITE);
        return new Dressing().with(new Marks(Optional.of(edge), Optional.of(new Mark(LINE, STROKE, GAP,
                Mark.Paint.WHITE)), Optional.of(edge))).with(new Kerb(Centre.KERB, Centre.HIGH));
    }

    /** An end of it, told along its left edge, half its width beside its middle. */
    private End end(final At at, final At on, final double up) {
        final double way = StrictMath.atan2(on.x() - at.x(), on.z() - at.z());
        return new End(new Pose(at.x() * METRE - HALF * StrictMath.cos(way), at.z() * METRE + HALF * StrictMath.sin(
                way), up * METRE + datum, StrictMath.toDegrees(way)), new Grade(0), new Crossfall(0), new Curvature(0),
                across());
    }

    /** The street itself, for both ways, told eastward. */
    PlainSection street() {
        final List<At> line = line();
        final List<High> highs = heights();
        final End from = end(line.get(0), line.get(1), highs.getFirst().up());
        final At last = line.getLast();
        final At before = line.get(line.size() - 2);
        final End to = end(last, new At(2 * last.x() - before.x(), 2 * last.z() - before.z()), highs.getLast().up());
        final Drawn drawn = new Drawn(STREET, from, to, corners(line), 0, 0, 0, SPEED, 0, 0, 0);
        return drawn.trace(road -> new Profile(SPEED, STEEPEST).through(met(road))).whole().shared(shared());
    }

    /** The corners of its left edge: where the lines half its width beside its middle's two lines there cross. */
    private List<Corner> corners(final List<At> line) {
        final List<Corner> corners = new ArrayList<>();
        for (int k = 1; k + 1 < line.size(); k++) {
            final double in = StrictMath.atan2(line.get(k).x() - line.get(k - 1).x(), line.get(k).z() - line.get(k - 1)
                    .z());
            final double out = StrictMath.atan2(line.get(k + 1).x() - line.get(k).x(), line.get(k + 1).z() - line.get(k)
                    .z());
            final double half = (in + out) / 2;
            final double far = HALF / StrictMath.cos((out - in) / 2);
            corners.add(new Corner(line.get(k).x() * METRE - far * StrictMath.cos(half), line.get(k).z() * METRE + far
                    * StrictMath.sin(half)));
        }
        return corners;
    }

    private List<Profile.Met> met(final Trace road) {
        final List<High> highs = heights();
        final List<Profile.Met> met = new ArrayList<>();
        for (int k = 0; k < highs.size(); k++) {
            final High high = highs.get(k);
            final double along = k == 0 ? 0 : k == highs.size() - 1 ? road.length() : road.nearest(high.x()
                    * METRE, z(high.x()) * METRE + HALF);
            met.add(new Profile.Met(along, high.up() * METRE + datum));
        }
        return met;
    }

    /** Where its middle is along the map, so far across it, in metres: its bends left out. */
    private double z(final double x) {
        final List<At> line = line();
        int k = 1;
        while (k + 1 < line.size() && line.get(k).x() < x) {
            k++;
        }
        final At one = line.get(k - 1);
        final At other = line.get(k);
        return one.z() + (other.z() - one.z()) * (x - one.x()) / (other.x() - one.x());
    }

    /** All of it: the street, and where it turns back at either end. */
    RoadMap map() {
        final PlainSection street = street();
        final Owned.Owner road = new Owned.Owner.OfRoad(NAME);
        final Given<Requirement> slow = new Given.Stated<>(Asked.TURNING);
        final Given<Dressing> plain = new Given.Stated<>(dressing().with(new Marks()));
        return new RoadMap(List.of(new Road(NAME, Asked.STREET, new Given.Stated<>(dressing()))), List.of(), List.of(
                new Owned(street, road), new Owned(new Loop("the road's east end", street.works().out(Way.MAIN)).trace()
                        .whole(), road, slow, plain), new Owned(new Loop("the road's west end", street.works().out(
                                Way.AGAINST)).trace().whole(), road, slow, plain)));
    }

    /** It with what is under it, found on the land as it lies. */
    LaidMap laid() {
        final RoadMap map = map();
        return new LaidMap(map, new RoadGroundworks(map, dressing(), natural, datum).found(), dressing(), datum);
    }
}
