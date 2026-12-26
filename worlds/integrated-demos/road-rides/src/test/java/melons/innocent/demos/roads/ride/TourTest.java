package melons.innocent.demos.roads.ride;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Locale;
import java.util.TreeSet;
import java.util.Set;
import melons.innocent.core.driving.Facts;
import melons.innocent.core.driving.Lie;
import melons.innocent.core.driving.Sampled;
import melons.innocent.core.driving.balance.Balance;
import melons.innocent.core.driving.balance.Balanced;
import melons.innocent.core.driving.balance.Met;
import melons.innocent.core.driving.rider.Rider;
import melons.innocent.core.step.Explained;
import melons.innocent.core.step.Explaining;
import melons.innocent.core.tick.Tick;
import melons.innocent.maps.testroads.TestRoads;
import melons.innocent.road.sections.ForkWorks;
import melons.innocent.road.sections.JunctionWorks;
import melons.innocent.road.sections.MapWorks;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** The tour of the made-up map's roads: one line, unbroken and on the roads all the way, and ridden to its end. */
@Tag("slow")
class TourTest {

    private final TestRoads roads = new TestRoads();
    private final MapWorks map = new MapWorks(roads.map());
    private final Ridable tour = new Ridable(map, roads.tour(map), new Works(roads.works()), 0, 80);
    private final Stated.Read read = tour.read();

    @Test
    void itGoesThroughForksAndJunctionsAndEndsWhereItBegan() {
        final List<MapWorks.Course.Step> steps = tour.course().steps();
        assertEquals(steps.getFirst(), steps.getLast());
        assertTrue(steps.stream().filter(step -> map.works().get(step.section()) instanceof ForkWorks).count() > 20);
        assertTrue(steps.stream().filter(step -> map.works().get(step.section()) instanceof JunctionWorks).count()
                > 20);
    }

    @Test
    void itsLineIsUnbrokenAndLiesOnTheRoads() {
        final Sampled road = read.sampled();
        Lie before = road.at(0);
        for (double s = 1; s < road.length(); s += 1) {
            final Lie here = road.at(s);
            final String where = tour.at(read, s);
            assertTrue(Math.hypot(here.x() - before.x(), here.z() - before.z()) < 1.05, "broken: " + where);
            assertTrue(Math.abs(here.up() - before.up()) < 0.09, "a step of " + (here.up() - before.up()) + ": "
                    + where);
            assertTrue(Math.abs(here.bend()) < 0.2, "a bend of " + here.bend() + ": " + where);
            assertTrue(here.left() > 0.5 && here.right() > 0.5, "no room: " + where + here);
            final double up = here.up() * 100;
            assertTrue(map.levels(here.x() * 100, here.z() * 100).stream().anyMatch(level -> Math.abs(level - up) < 4),
                    "off the road: " + where + here);
            before = here;
        }
    }

    @Test
    void itIsRiddenToItsEndAndNoEdgeIsMet() {
        final Sampled road = read.sampled();
        final Rider rider = tour.rider(read);
        final Balance engine = new Balance(new Explaining(false));
        Balanced now = new Balanced(tour.bike(), road, 0, 0, new Geared(), new Facts());
        Tick tick = new Tick(0, Ridable.RATE);
        final Set<String> met = new TreeSet<>();
        double aside = 0;
        String where = "";
        double fastest = 0;
        while (now.own().along() < road.length() - 1 && tick.count() < 3L * 3600 * Ridable.RATE) {
            final Explained<?, Balanced, ?> next = engine.simulated(now, tick, List.of(rider.told(now)));
            now = next.state();
            if (next.said().stream().anyMatch(Met.class::isInstance)) {
                met.add(tour.at(read, now.own().along()));
            }
            if (Math.abs(now.own().aside()) > aside) {
                aside = Math.abs(now.own().aside());
                where = tour.at(read, now.own().along());
            }
            fastest = Math.max(fastest, now.speed());
            tick = tick.next();
        }
        System.out.println(String.format(Locale.ROOT, "%.1f km in %.0f min, %.0f km/h at most; %.2f m off its line at"
                + " most, %s", road.length() / 1000, tick.elapsed() / 60, fastest * 3.6, aside, where));
        assertTrue(now.own().along() >= road.length() - 1, "ridden to its end, not to " + tour.at(read, now.own()
                .along()));
        assertEquals(Set.of(), met, "the edges met");
        // half a lane: it is brisk in the roundabout, for it knows one speed for all the roads
        assertTrue(aside < 1.75, "within its lane: " + aside + ", " + where);
    }
}
