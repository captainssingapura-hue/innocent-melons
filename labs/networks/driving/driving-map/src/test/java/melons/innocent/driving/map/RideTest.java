package melons.innocent.driving.map;

import melons.innocent.driving.guidance.Finder;
import melons.innocent.driving.guidance.Fix;
import melons.innocent.driving.guidance.Guide;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.Routes;
import melons.innocent.road.sections.Way;
import melons.innocent.road.sections.town.TownMap;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The car that goes by itself over the made-up map. */
class RideTest {

    private static final long TICK = 100_000_000;
    private final MapWorks map = new MapWorks(new TownMap().map());

    @Test
    void itGoesWhereItIsToldWithNoJumpAndStandsThere() {
        final Ride ride = new Ride(map, new Routes.Place("Ring Road 2, 5084.832 m along", Way.MAIN, 1_000), 2_500);
        final Guide guide = new Guide(map);
        final Routes.Place to = new Routes.Place("Park Street 1, 27.2 m along", Way.MAIN, 5_000);
        long now = TICK;
        Fix before = ride.fix(now);
        ride.to(Optional.of(to));
        guide.to(to);
        String told = "";
        for (int k = 0; k < 4_000 && !told.equals("You are there"); k++) {
            now += TICK;
            final Fix fix = ride.fix(now);
            assertTrue(Math.hypot(fix.x() - before.x(), fix.z() - before.z()) < 500, before + " and then " + fix);
            told = guide.along(fix).orElseThrow().next();
            before = fix;
        }
        assertEquals("You are there", told);
        ride.to(Optional.empty());
        final Fix stands = ride.fix(now + 50 * TICK);
        assertEquals(0, Math.hypot(stands.x() - before.x(), stands.z() - before.z()), 1);
        assertEquals("Park Street", new Finder(map).spot(stands).orElseThrow().of());
    }
}
