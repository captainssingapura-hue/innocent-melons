package melons.innocent.driving.navigator;

import melons.innocent.driving.town.TestMap;
import melons.innocent.road.design.Layout;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A car is led on the made-up map: told what to do next and how far ahead as it goes along its route, led a new way
 * once it has gone off it, and told it is there at the end.
 */
class TestMapGuideTest {

    private final TestMap map = new TestMap();
    private final Layout layout = new Layout(map.network(), map.standards());
    private final Guide guide = new Guide(layout);

    @Test
    void ledAlongOffAndThere() {
        guide.to(new Place("Ring Road 1", 270_000));
        final Guide.Told first = guide.along(at("Station Avenue 1", 30_000)).orElseThrow();
        assertEquals("Keep right, towards Ring Road", first.next());
        assertEquals(52_500, first.ahead(), 1);
        final Guide.Told nearer = guide.along(at("Station Avenue 1", 60_000)).orElseThrow();
        assertEquals(22_500, nearer.ahead(), 1);
        assertTrue(nearer.left() < first.left());
        // gone on past the way off, along the avenue
        for (int k = 0; k < 40; k++) {
            guide.along(at("Station Avenue 1", 100_000));
        }
        assertEquals("Station Avenue 1", guide.route().orElseThrow().legs().getFirst().road());
        assertEquals(100_000, guide.route().orElseThrow().legs().getFirst().from(), 1);
        guide.to(new Place("Ring Road 1", 270_000));
        guide.along(at("Ring Road 1", 260_000));
        assertEquals("You are there", guide.along(at("Ring Road 1", 269_000)).orElseThrow().next());
    }

    private Optional<Spot> at(final String road, final double along) {
        return Optional.of(new Spot(road, along, 1, 2, 0, Length.Lies.GROUND, 0));
    }
}
