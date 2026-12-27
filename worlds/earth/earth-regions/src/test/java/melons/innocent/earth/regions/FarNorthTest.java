package melons.innocent.earth.regions;

import melons.innocent.earth.globe.Relief;
import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Study;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Near a pole, where a degree of longitude is little land, borders still shut and islands are still seen whole. */
class FarNorthTest {

    private final Made made = new Made();

    /** Land a hundred metres high wherever that holds, and sea everywhere else. */
    private record Level(Predicate<Spot> land) implements Relief {

        @Override
        public double metres(final double north, final double east, final double apart) {
            return land.test(new Spot(north, east)) ? 100 : -100;
        }

        @Override
        public boolean known() {
            return true;
        }

        @Override
        public int finest() {
            return 5;
        }
    }

    @Test
    void aBorderFarNorthHasNoHoles() {
        final OnLand there = new OnLand(new Study("far north", "nothing", new Spot(78, 20), 3_000, List.of(made.border(
                "edge", Follows.EDGE, 82, 5, 82, 0, 74, 0, 74, 35, 74, 40, 82, 40, 82, 5), made.border("between",
                Follows.EDGE, 82, 5, 74, 35)), List.of(made.region("west", 76, 5), made.region("east", 80, 35)),
                List.of(), List.of()), new Level(spot -> true));
        assertEquals(List.of(), there.gaps());
        assertEquals("west", there.at(new Spot(75, 20)).orElseThrow().name());
        assertEquals("east", there.at(new Spot(81, 20)).orElseThrow().name());
    }

    @Test
    void anIslandFarNorthIsSeenWhole() {
        final Spot middle = new Spot(80, 20);
        final OnLand there = new OnLand(new Study("island", "nothing", middle, 300, List.of(), List.of(made.region(
                "all", 80, 20)), List.of(), List.of()), new Level(spot -> spot.km(middle) < 60));
        assertEquals(List.of(), there.gaps());
        assertTrue(there.at(new Spot(80, 22.8)).isPresent());
        assertTrue(there.at(new Spot(80, 24)).isEmpty());
    }
}
