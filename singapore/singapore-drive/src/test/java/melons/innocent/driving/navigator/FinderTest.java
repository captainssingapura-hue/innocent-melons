package melons.innocent.driving.navigator;

import melons.innocent.road.design.Layout;
import melons.innocent.road.tiles.Roads;
import melons.innocent.road.tiles.Row;
import melons.innocent.singapore.roads.RoadText;
import melons.innocent.singapore.roads.SingaporeDefaults;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A car put here and there on the expressways is found where it was put, and said to be there. It is the navigator's
 * own test, kept with roads for it to be tried on.
 */
@Tag("slow")
class FinderTest {

    private static final double METRE = 100;
    private static final double ROWS = 8 * METRE;

    private final Roads roads = new Roads(new Layout(new RoadText().raised(),
            new SingaporeDefaults().standards()));
    private final Finder finder = new Finder(new Plan(roads));
    private final Called called = new Called(roads.layout(), "singapore");

    /** Every lane of every road, every 40 m: the road, how far along it to a metre, and the lane. */
    @Test
    void foundOnEveryLaneOfEveryRoad() {
        final List<String> wrong = roads.layout().lines().keySet().parallelStream().flatMap(road -> IntStream
                .range(0, (int) (length(road) / (40 * METRE))).mapToObj(k -> missed(road, (k + 0.5) * 40 * METRE)))
                .flatMap(Optional::stream).toList();
        assertEquals("", wrong.stream().limit(20).collect(Collectors.joining("\n")), wrong.size() + " missed");
    }

    private Optional<String> missed(final String road, final double s) {
        final Row row = roads.row(road, s);
        if (roads.row(road, Math.max(0, s - ROWS)).lines().size() != roads.row(road, Math.min(length(road), s + ROWS))
                .lines().size()) {
            // a lane opens or closes about here, and it may be either's count
            return Optional.empty();
        }
        for (int lane = 1; lane < row.lines().size(); lane++) {
            final Spot spot = finder.spot(on(row, lane), Optional.of(road)).orElseThrow();
            if (!spot.road().equals(road) || spot.lane() != lane || Math.abs(spot.along() - s) > METRE) {
                return Optional.of(String.format("%s at %.0f m, lane %d: %s", road, s / METRE, lane, spot));
            }
        }
        return Optional.empty();
    }

    /** A road over another at the same place on the map: told apart by how high the car is. */
    @Test
    void theRoadItStandsOnAndNotTheOneUnderIt() {
        final Row under = roads.row("CTE 1", 1_250_000);
        final Fix down = on(under, 1);
        final Spot found = finder.spot(down, Optional.empty()).orElseThrow();
        assertEquals("CTE 1", found.road());
        assertEquals(Length.Lies.TUNNEL, found.lies());
        final Spot above = finder.spot(new Fix(down.x(), down.z(), 0, 0, 0), Optional.empty()).orElseThrow();
        assertTrue(called.lying(found).startsWith("In a tunnel, 1"), called.lying(found));
        assertTrue(!above.road().equals("CTE 1") || above.lies() == Length.Lies.TUNNEL, above.toString());
    }

    @Test
    void beyondTheRoadsNothing() {
        assertEquals(Optional.empty(), finder.spot(new Fix(1e8, 1e8, 0, 0, 0), Optional.empty()));
    }

    @Test
    void saidInWords() {
        final Row row = roads.row("CTE 1", 650_000);
        final Spot spot = finder.spot(on(row, 2), Optional.empty()).orElseThrow();
        assertEquals("southbound", called.going("CTE 1"));
        assertEquals("northbound", called.going("CTE 2"));
        assertEquals("from CTE 1 to a street", called.going("slip 305"));
        assertEquals("6.50 km of 15.78 km, lane 2 of " + spot.lanes() + " from the right", called.along(spot));
        assertEquals("90 km/h, heading north (000\u00b0)", called.moving(new Fix(0, 0, 0, -360, 2_500)));
        assertEquals("CTE 1 at 6500 m, lane 2 of " + spot.lanes()
                + " (\"-Dsingapore.road=CTE 1\" -Dsingapore.at=6500)", called.told(spot));
    }

    /** What is in the middle of a window stays there as it is turned, and what is dragged goes with the mouse. */
    @Test
    void lookedAt() {
        final Looking east = new Looking(1_000, 2_000, 2, 90, 400, 300);
        assertEquals(200, east.across(1_000, 2_000), 1e-9);
        assertEquals(130, east.down(2_000, 2_000), 1e-9, "10 m on the way that is up, at 2 points to a metre");
        final Looking dragged = east.dragged(30, -20);
        assertEquals(230, dragged.across(1_000, 2_000), 1e-9);
        assertEquals(130, dragged.down(1_000, 2_000), 1e-9);
    }

    private Fix on(final Row row, final int lane) {
        final double u = (row.lines().get(lane - 1) + row.lines().get(lane)) / 2;
        return new Fix(row.x(u), row.z(u), row.up(), 0, 0);
    }

    private double length(final String road) {
        return roads.layout().lines().get(road).road().length();
    }
}
