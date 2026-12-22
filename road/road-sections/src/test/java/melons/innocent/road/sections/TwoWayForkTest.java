package melons.innocent.road.sections;

import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Grade;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Requirement;
import melons.innocent.road.spec.Side;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.standard.common.CommonStandard;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A fork on a road for both ways: a slip leaves the eastbound lane to the right, and further on another joins it, and
 * what goes west goes on past both along the far side. The road is one road all the way, its sections meeting the
 * forks' ends both ways; each fork's lanes go where they should, and only those; and nothing is wrong with any of it.
 */
class TwoWayForkTest {

    private static final double METRE = 100;
    private static final String ROAD = "Valley Road";
    private static final String LANE = "Lake Lane";
    private static final String CORNER = "Lake Corner";
    /** A lane either way and a shoulder outside each, the two lanes side by side. */
    private static final Lanes WAY = new Lanes(0, List.of(350.0), 50);
    private static final BothWays BOTH = new BothWays(WAY, 0, WAY);
    private static final Lanes WHOLE = new Lanes(50, List.of(350.0, 350.0), 50);
    private static final Lanes SLIP = new Lanes(50, List.of(350.0), 50);
    private static final Run LEVEL = new Run(100 * METRE, new Curvature(0), new Grade(2), new Crossfall(2));

    /** The road, told eastward: so far, a fork where a slip leaves, a little further, one where another joins. */
    private final PlainSection before = new PlainSection("west", new End(new Pose(0, 0, 0, 90), new Grade(2),
            new Crossfall(2), new Curvature(0), WHOLE), LEVEL, WHOLE).shared(BOTH);
    private final ForkSection off = new ForkSection("off", ForkSection.Kind.PARTING, ((PlainWorks) before
            .works()).out(), fork(), WHOLE, Side.RIGHT, SLIP, new Crossfall(2), METRE).shared(BOTH);
    private final PlainSection between = new PlainSection("between", whole(off), LEVEL, WHOLE).shared(BOTH);
    private final ForkSection on = new ForkSection("on", ForkSection.Kind.JOINING, ((PlainWorks) between
            .works()).out(), fork(), WHOLE, Side.RIGHT, SLIP, new Crossfall(2), METRE)
            .shared(BOTH);
    private final PlainSection after = new PlainSection("east", ((ForkWorks) on.works()).out(), LEVEL, WHOLE)
            .shared(BOTH);
    private final PlainSection slip = new PlainSection("slip", ((ForkWorks) off.works()).branch(), new Run(40 * METRE,
            new Curvature(1 / (300 * METRE)), new Grade(0), new Crossfall(3)), SLIP);

    private static Run fork() {
        return new Run(60 * METRE, new Curvature(0), new Grade(2), new Crossfall(2));
    }

    /** Where a fork goes out on the road that leads, all across it. */
    private static End whole(final ForkSection fork) {
        return ((ForkWorks) fork.works()).out();
    }

    /** Where the slip goes on as a road of its own. */
    private final PlainSection lane = new PlainSection("lane", slip.works().out(Way.MAIN), new Run(60 * METRE,
            new Curvature(0), new Grade(0), new Crossfall(2)), SLIP);

    private RoadMap map() {
        final Owned.Owner road = new Owned.Owner.OfRoad(ROAD);
        final Owned.Owner corner = new Owned.Owner.OfIntersection(CORNER);
        final Given<Requirement> slow = new Given.Stated<>(new CommonRoad.Slip(
                CommonRoad.Slip.Speed.KMH_30));
        final CommonRoad street = new CommonRoad.Street(CommonRoad.Role.ARTERIAL, CommonRoad.Street.Speed.KMH_50);
        return new RoadMap(List.of(new Road(ROAD, street), new Road(LANE, street)), List.of(new Intersection(CORNER,
                List.of(ROAD, LANE), new CommonRoad.Slip(CommonRoad.Slip.Speed.KMH_30))), List.of(new Owned(before,
                        road), new Owned(off, corner), new Owned(between, road), new Owned(on, corner), new Owned(after,
                                road), new Owned(slip, corner, slow), new Owned(lane, new Owned.Owner.OfRoad(LANE))));
    }

    @Test
    void theRoadGoesOnThroughEachForkBothWaysAndTheSlipLeavesTheFirst() {
        final MapWorks works = new MapWorks(map());
        assertEquals("off", next(works, "west", Way.MAIN));
        assertEquals("between", next(works, "off", Way.MAIN));
        assertEquals("slip", next(works, "off", Way.BRANCH));
        assertEquals("on", next(works, "between", Way.MAIN));
        assertEquals("east", next(works, "on", Way.MAIN));
        // and back the other way, past both, along their far sides
        assertEquals("on", next(works, "east", Way.AGAINST));
        assertEquals("between", next(works, "on", Way.AGAINST));
        assertEquals("off", next(works, "between", Way.AGAINST));
        assertEquals("west", next(works, "off", Way.AGAINST));
        // a course each way, the one eastward past where the slip leaves, the other westward past both forks
        assertEquals(2, works.courses(ROAD).size());
    }

    private String next(final MapWorks works, final String section, final String road) {
        return works.next(new Joint(section, road, works.works().get(section).out(road))).orElseThrow().section();
    }

    @Test
    void eachForkHasTheLanesOfTheWayItIsToldAndTheOtherWayGoesOn() {
        assertEquals(List.of(new Way(Way.MAIN, 1, Way.MAIN, 1), new Way(Way.MAIN, 1, Way.BRANCH, 1), new Way(Way
                .AGAINST, 1, Way.AGAINST, 1)), off.works().ways());
        assertEquals(List.of(new Way(Way.MAIN, 1, Way.MAIN, 1), new Way(Way.BRANCH, 1, Way.MAIN, 1), new Way(Way
                .AGAINST, 1, Way.AGAINST, 1)), on.works().ways());
        for (final ForkSection fork : List.of(off, on)) {
            final Works works = fork.works();
            for (final Way way : works.ways()) {
                final List<Pose> path = works.path(way, METRE);
                // on its surface all along, from the end it comes in by to the one it goes out by
                for (final Pose at : path) {
                    assertEquals(at.up(), works.height(at.x(), at.z()).orElseThrow(), 1e-6, fork.name() + " " + way);
                }
                final End in = works.in(way.comes());
                final End out = works.out(way.goes());
                assertEquals(in.across(in.lanes().middle(way.in())).x(), path.getFirst().x(), 1, way.toString());
                assertEquals(in.across(in.lanes().middle(way.in())).z(), path.getFirst().z(), 1, way.toString());
                assertEquals(out.across(out.lanes().middle(way.out())).x(), path.getLast().x(), 1, way.toString());
                assertEquals(out.across(out.lanes().middle(way.out())).z(), path.getLast().z(), 1, way.toString());
            }
        }
    }

    @Test
    void nothingIsWrongWithIt() {
        final CommonStandard standard = new CommonStandard();
        assertEquals(List.of(), new MapChecks(new MapWorks(map()), asked -> standard.rules((CommonRoad) asked))
                .found());
    }

    @Test
    void itsBranchIsOnTheRightOfTheWayItIsTold() {
        assertThrows(IllegalArgumentException.class, () -> new ForkSection("left", ForkSection.Kind.PARTING, before
                .works().out(Way.MAIN), fork(), WHOLE, Side.LEFT, SLIP, new Crossfall(2), METRE, Optional.of(BOTH)));
        assertTrue(off.both().isPresent());
    }
}
