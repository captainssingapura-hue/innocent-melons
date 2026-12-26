package melons.innocent.driving.town;

import melons.innocent.driving.navigator.Direction;
import melons.innocent.driving.navigator.Directions;
import melons.innocent.driving.navigator.Leg;
import melons.innocent.driving.navigator.Place;
import melons.innocent.driving.navigator.Route;
import melons.innocent.driving.navigator.Router;
import melons.innocent.road.design.Layout;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The made-up map is routed on: every road may be got to from Station Avenue and back, and the cloverleaf turns as one
 * there would, by its slip where that is the way, and else by its loops; and a route is told as a driver is.
 */
@Tag("slow")
class TestMapRoutesTest {

    private final TestMap map = new TestMap();
    private final Layout layout = new Layout(map.network(), map.standards());
    private final Router router = new Router(layout);
    private final Place avenue = new Place("Station Avenue 1", 30_000);

    @Test
    void everyRoadIsGotToAndFrom() {
        final List<String> not = new ArrayList<>();
        for (final String road : layout.lines().keySet()) {
            final Place middle = new Place(road, layout.lines().get(road).road().length() / 2);
            if (router.route(avenue, middle).isEmpty()) {
                not.add("to " + road);
            }
            if (router.route(middle, avenue).isEmpty()) {
                not.add("from " + road);
            }
        }
        assertEquals(List.of(), not);
    }

    @Test
    void turnsLeftByTheLoop() {
        assertEquals(List.of("Station Avenue 1", "Station loop south-east", "Ring Road 1"), roads(new Place(
                "Ring Road 1", 270_000)));
    }

    @Test
    void turnsRightByTheSlip() {
        assertEquals(List.of("Station Avenue 1", "Station slip south-west", "Ring Road 2"), roads(new Place(
                "Ring Road 2", 360_000)));
    }

    @Test
    void turnsRightByThreeLoopsWhereTheSlipJoinsTooLate() {
        assertEquals(List.of("Station Avenue 1", "Station loop south-east", "Ring Road 1", "Station loop north-east",
                "Station Avenue 2", "Station loop north-west", "Ring Road 2"), roads(new Place("Ring Road 2",
                330_000)));
    }

    @Test
    void legsAddUp() {
        final Route route = router.route(avenue, new Place("Diagonal 1", 300_000)).orElseThrow();
        assertEquals(route.length(), route.legs().stream().mapToDouble(Leg::length).sum(), 1e-6);
        assertEquals(route.legs().size() - 1, route.via().size());
    }

    @Test
    void toldAsADriverIs() {
        final Directions directions = new Directions(layout);
        assertEquals(List.of("Head north on Park Lane", "At Rose Circle, take the 3rd exit onto Rose Road",
                "Arrive, on Rose Road"), told(directions, new Place("Park Lane 1", 5_000), new Place("Rose Road 1",
                10_000)));
        assertEquals(List.of("Head south on Mill Road", "At Mill Circus, take the 2nd exit, towards Ring Road",
                "Join Ring Road", "Arrive, on Ring Road"), told(directions, new Place("Mill Road 1", 5_000), new Place(
                "Ring Road 1", 150_000)));
        assertEquals(List.of("Head east on Station Avenue", "Keep right, towards Ring Road", "Arrive, on Ring Road"),
                told(directions, avenue, new Place("Ring Road 1", 270_000)));
    }

    private List<String> told(final Directions directions, final Place from, final Place to) {
        return directions.of(router.route(from, to).orElseThrow()).stream().map(Direction::says).toList();
    }

    private List<String> roads(final Place to) {
        return router.route(avenue, to).orElseThrow().legs().stream().map(Leg::road).toList();
    }
}
