package melons.innocent.maps.aotai.road;

import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.Routes;
import melons.innocent.road.sections.Way;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Ways along the ridge's road, found from its sections. */
class RidgeRoutesTest {

    private final RidgeRoads roads = new RidgeRoads();

    @Test
    void thereIsAWayFromItsWestEndToWhereItTurnsBackAndBackAgain() {
        final MapWorks works = new MapWorks(roads.map());
        final Routes routes = new Routes(works);
        final double end = works.works().get("Westbound 1").length(Way.MAIN, Way.MAIN);
        final Routes.Route route = routes.route(new Routes.Place("Eastbound 1", Way.MAIN, 0), new Routes.Place(
                "Westbound 1", Way.MAIN, end)).orElseThrow();
        assertEquals(works.courses(RidgeRoads.NAME).getFirst().steps().stream().map(MapWorks.Course.Step::section)
                .toList(), route.legs().stream().map(Routes.Leg::section).toList());
        final List<String> both = works.works().keySet().stream().filter(one -> one.startsWith("Both ways ")).toList();
        assertEquals(4 * 5 + 1 + 1, both.size(), "four winding roads of three legs and two hairpins, and one of a leg"
                + " alone, which the junction of the road to 大爷海 cuts in two");
        for (final String section : both) {
            assertEquals(List.of(Way.MAIN, Way.AGAINST), route.legs().stream().filter(leg -> leg.section().equals(
                    section)).map(Routes.Leg::comes).toList());
        }
        // nobody turns back on the way, and the road comes to an end in the west
        final double back = routes.route(new Routes.Place("Eastbound 6", Way.MAIN, 100), new Routes.Place("Eastbound 6",
                Way.MAIN, 5_100)).orElseThrow().length();
        assertEquals(5_000, back, 1e-9);
        assertTrue(routes.route(new Routes.Place("Eastbound 6", Way.MAIN, 5_100), new Routes.Place("Eastbound 6",
                Way.MAIN, 100)).isEmpty());
    }
}
