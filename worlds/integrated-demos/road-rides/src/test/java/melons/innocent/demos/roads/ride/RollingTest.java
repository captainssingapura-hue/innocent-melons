package melons.innocent.demos.roads.ride;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import melons.innocent.core.driving.balance.Balanced;
import melons.innocent.core.tick.Tick;
import melons.innocent.maps.testroads.TestRoads;
import melons.innocent.road.sections.JunctionWorks;
import melons.innocent.road.sections.MapWorks;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** The motorcycle taken from the rider and given back: nothing jumps, and the rider finds the way on from anywhere. */
@Tag("slow")
class RollingTest {

    private static final Keys RIDER = new Keys(0, 0, 0, false, 0, true, false);
    private static final Keys ON = new Keys(0.35, 0, 0, false, 0, false, false);

    private final TestRoads roads = new TestRoads();
    private final MapWorks map = new MapWorks(roads.map());
    private final Riding tour = new Riding(new Ridable(map, roads.tour(map), new Works(roads.works()), 0, 80));
    private long tick;

    private void ridden(final Rolling rolling, final Keys keys, final boolean taken, final double seconds) {
        for (int k = 0; k < seconds * Ridable.RATE; k++) {
            final Balanced before = rolling.now();
            final Balanced now = rolling.stepped(keys, taken && k == 0, new Tick(tick++, Ridable.RATE));
            assertTrue(now.going().at().minus(before.going().at()).length() < 25, "it jumped, " + rolling.where());
        }
    }

    @Test
    void takenStraightOnWhereTheTourTurnsItIsRiddenBackToTheTour() {
        final List<Stated.Leg> turns = new ArrayList<>();
        for (final Stated.Leg leg : tour.read().legs()) {
            final double turned = Math.toDegrees(tour.read().sampled().at(leg.to()).heading() - tour.read().sampled()
                    .at(leg.from()).heading());
            if (map.works().get(leg.section()) instanceof JunctionWorks && Math.abs(turned) > 60) {
                turns.add(leg);
            }
        }
        assertTrue(turns.size() > 8, "the tour turns at many: " + turns.size());
        for (final Stated.Leg leg : turns) {
            final Rolling rolling = new Rolling(tour, tour.first(leg.from() - 25));
            ridden(rolling, RIDER, false, 3);
            assertTrue(rolling.self());
            ridden(rolling, ON, false, 9);
            assertFalse(rolling.self());
            // stopped, and set on a lane: whoever goes straight on may have come to an edge
            ridden(rolling, new Keys(0, 1, 0, false, 0, false, false), false, 3);
            rolling.stepped(new Keys(0, 0, 0, false, 0, false, true), false, new Tick(tick++, Ridable.RATE));
            rolling.stepped(RIDER, true, new Tick(tick++, Ridable.RATE));
            assertTrue(rolling.self(), "no way on from " + rolling.where());
            ridden(rolling, RIDER, false, 40);
            assertTrue(rolling.now().speed() > 1, "it is on its way, " + rolling.where());
            assertTrue(Math.abs(rolling.now().own().aside()) < 1.75, "in its lane, " + rolling.where());
        }
    }

    @Test
    void takenAndGivenBackOnTheWayItGoesOnAsItWas() {
        final Rolling rolling = new Rolling(tour, tour.first(4_000));
        ridden(rolling, RIDER, false, 12);
        final double speed = rolling.now().speed();
        final double heading = rolling.now().going().heading();
        ridden(rolling, ON, false, 0.1);
        assertFalse(rolling.self());
        assertEquals(speed, rolling.now().speed(), 0.5);
        ridden(rolling, RIDER, true, 0.1);
        assertTrue(rolling.self());
        assertEquals(speed, rolling.now().speed(), 1);
        assertEquals(0, Math.IEEEremainder(heading - rolling.now().going().heading(), 360), 5);
    }
}
