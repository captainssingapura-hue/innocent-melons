package melons.innocent.maps.aotai.road;

import melons.innocent.road.sections.End;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.Routes;
import melons.innocent.road.sections.Way;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The road to 大爷海, off the fifth winding road: as it is written, where it ends, and who may turn off to it and come
 * back from it by its slips, which is nobody that would cross the winding road.
 */
class SideRoadTest {

    private final RidgeRoads roads = new RidgeRoads();
    private final SideRoad side = roads.sideRoads().getFirst();

    @Test
    void whatIsWrittenIsReadAsItWas() {
        for (final SideRoad one : roads.sideRoads()) {
            assertEquals(one, new SideRoadText().told(new SideRoadText().text(one, "again"), one.name(), one
                    .junction()));
        }
    }

    @Test
    void itLeavesTheFifthWindingRoadAndEndsWhereItIsSaidTo() {
        assertEquals("大爷海 Road", side.name());
        assertEquals(5, side.winding());
        // its left edge, all across it, comes to where its end is said to be, so far as a hair
        final End end = side.trace(side.from(roads.leg(side))).whole().works().out(Way.MAIN);
        assertEquals(side.end().at().x(), end.at().x(), 0.01);
        assertEquals(side.end().at().z(), end.at().z(), 0.01);
        assertEquals(side.end().at().up(), end.at().up(), 0.01);
    }

    @Test
    void whoComesDownTheWindingRoadTurnsOffAndComesBackOnAndWhoGoesUpGoesOnPast() {
        final MapWorks works = new MapWorks(roads.map());
        // each fork told the way who comes down goes: they turn off at the one and come on at the other, and who goes
        // up goes on along the far side of both
        assertEquals(List.of(new Way(Way.MAIN, 1, Way.MAIN, 1), new Way(Way.MAIN, 1, Way.BRANCH, 1), new Way(Way
                .AGAINST, 1, Way.AGAINST, 1)), works.works().get(side.junction() + ", off").ways());
        assertEquals(List.of(new Way(Way.MAIN, 1, Way.MAIN, 1), new Way(Way.BRANCH, 1, Way.MAIN, 1), new Way(Way
                .AGAINST, 1, Way.AGAINST, 1)), works.works().get(side.junction() + ", on").ways());
    }

    @Test
    void whoComesUpGoesOnToWhereTheRoadTurnsBackAndTurnsOffComingDown() {
        final MapWorks works = new MapWorks(roads.map());
        final Routes routes = new Routes(works);
        final double end = works.works().get(side.name()).length(Way.MAIN, Way.MAIN);
        final List<String> there = routes.route(new Routes.Place("Eastbound 1", Way.MAIN, 0), new Routes.Place(
                side.name(), Way.MAIN, end)).orElseThrow().legs().stream().map(Routes.Leg::section).toList();
        assertTrue(there.contains("Where it turns back"), "up the winding road, on to the end and back down");
        assertEquals(List.of(side.junction() + ", off", side.junction() + ", slip off", side.name()), there.subList(
                there.size() - 3, there.size()));
        // and from the lake by the slip on, down the winding road, and away west
        final double west = works.works().get("Westbound 1").length(Way.MAIN, Way.MAIN);
        final List<String> back = routes.route(new Routes.Place(side.name(), Way.AGAINST, 0), new Routes.Place(
                "Westbound 1", Way.MAIN, west)).orElseThrow().legs().stream().map(Routes.Leg::section).toList();
        assertEquals(List.of(side.name(), side.junction() + ", slip on", side.junction() + ", on"), back.subList(0, 3));
        assertTrue(!back.contains("Where it turns back"), "nobody from the lake goes up to the end first");
    }
}
