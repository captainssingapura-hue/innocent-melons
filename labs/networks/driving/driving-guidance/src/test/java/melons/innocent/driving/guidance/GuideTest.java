package melons.innocent.driving.guidance;

import melons.innocent.maps.aotai.road.RidgeRoads;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.Routes;
import melons.innocent.road.sections.Way;
import melons.innocent.road.sections.town.TownMap;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A car led along routes, over the ridge's road and over the made-up map, by the same guide. */
@Tag("slow")
class GuideTest {

    private static final String THERE = "You are there";
    private final MapWorks ridge = new MapWorks(new RidgeRoads().map());
    private final MapWorks town = new MapWorks(new TownMap().map());

    /** One that is led from the one place to the other, and goes as it is told: what it was told to do. */
    private List<String> led(final MapWorks map, final String from, final String to) {
        final Driven driven = new Driven(map);
        final Guide guide = new Guide(map);
        guide.to(driven.middle(to));
        final String comes = driven.middle(from).comes();
        final Routes.Route way = new Routes(map).route(new Routes.Place(from, comes, 0), driven.middle(to))
                .orElseThrow();
        double left = Double.POSITIVE_INFINITY;
        Routes.Route first = null;
        String last = "";
        for (final Fix fix : driven.route(way)) {
            final Guide.Told told = guide.along(fix).orElseThrow();
            first = first == null ? guide.route().orElseThrow() : first;
            assertSame(first, guide.route().orElseThrow(), "it is never found to have left it");
            assertTrue(told.left() <= left + 1 && told.ahead() <= told.left() + 1, from + ": " + told);
            left = told.left();
            last = told.next();
            if (last.equals(THERE)) {
                break;
            }
        }
        assertEquals(THERE, last);
        return guide.directions().stream().map(Direction::says).toList();
    }

    @Test
    void alongTheRidgeAndBackThereIsNothingToDoButGoOn() {
        assertEquals(List.of("Head east on Ao-Tai Road", "Arrive, on Ao-Tai Road"), led(ridge, "Eastbound 1",
                "Westbound 1"));
    }

    @Test
    void throughTheTownItIsToldEachTurn() {
        final List<String> told = led(town, "Ring Road 2, 5084.832 m along", "Park Street 1, 27.2 m along");
        assertTrue(told.contains("Keep right for Rose Road"), told.toString());
        assertTrue(told.contains("Turn right at Rose Gate for Rose Road"), told.toString());
        assertTrue(told.stream().anyMatch(one -> one.startsWith("At Rose Circle, take the ")), told.toString());
    }

    @Test
    void fromManyPlacesToManyOthersItArrives() {
        final List<String> names = List.copyOf(town.works().keySet());
        for (int k = 0; k < 24; k++) {
            led(town, names.get((31 + 197 * k) % names.size()), names.get((811 + 389 * k) % names.size()));
        }
    }

    @Test
    void oneThatLeavesTheWayIsFoundAnother() {
        final Driven driven = new Driven(town);
        final Guide guide = new Guide(town);
        assertEquals(Optional.empty(), guide.along(new Fix(0, 0, 0, 0)));
        guide.to(driven.middle("Park Street 1, 27.2 m along"));
        assertEquals("Finding the way", guide.along(new Fix(9e7, 9e7, 0, 0)).orElseThrow().next());
        // set out on the ring, led off it, and gone on round it
        final List<MapWorks.Course.Step> ring = town.courses("Ring Road").stream().filter(course -> course.steps()
                .stream().anyMatch(step -> step.section().equals("Ring Road 2, 5084.832 m along"))).findFirst()
                .orElseThrow().steps();
        Routes.Route before = null;
        int others = 0;
        for (final MapWorks.Course.Step step : ring) {
            final Way way = town.works().get(step.section()).ways().stream().filter(one -> one.comes().equals(step
                    .comes()) && one.goes().equals(step.goes())).findFirst().orElseThrow();
            for (final Fix fix : driven.lane(step.section(), way, 0)) {
                guide.along(fix);
                final Routes.Route now = guide.route().orElseThrow();
                others += before != null && before != now ? 1 : 0;
                before = now;
            }
        }
        assertTrue(others > 0 && others < 40, others + " ways");
    }
}
