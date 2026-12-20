package melons.innocent.road.sections.town;

import melons.innocent.road.sections.Joint;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.Routes;
import melons.innocent.road.sections.Way;
import melons.innocent.road.sections.Works;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Ways over the made-up map, found from its sections. */
class TownRoutesTest {

    private static final int EVERY = 37;
    private final MapWorks works = new MapWorks(new TownMap().map());
    private final Routes routes = new Routes(works);

    @Test
    void thereIsAWayFromAnyOfThemToAnyOther() {
        final List<Routes.Place> places = new ArrayList<>();
        works.works().forEach((name, one) -> one.comes().forEach(gate -> places.add(new Routes.Place(name, gate.road(),
                0))));
        int many = 0;
        for (int k = 0; k < places.size(); k += EVERY) {
            for (int j = EVERY / 2; j < places.size(); j += EVERY) {
                goes(routes.route(places.get(k), places.get(j)).orElseThrow(), places.get(k), places.get(j));
                many++;
            }
        }
        assertTrue(many > 50, "" + many);
    }

    /** Whether {@code route} goes from the one to the other, each leg on into the next. */
    private void goes(final Routes.Route route, final Routes.Place from, final Routes.Place to) {
        double length = 0;
        for (int k = 0; k < route.legs().size(); k++) {
            final Routes.Leg leg = route.legs().get(k);
            length += leg.to() - leg.from();
            if (k > 0) {
                final Routes.Leg before = route.legs().get(k - 1);
                final Works left = works.works().get(before.section());
                final Joint into = works.next(new Joint(before.section(), before.goes(), left.out(before.goes())))
                        .orElseThrow();
                assertEquals(leg.section(), into.section());
                assertEquals(leg.comes(), into.road());
                assertTrue(left.ways().stream().anyMatch(way -> way.comes().equals(before.comes()) && way.goes().equals(
                        before.goes())));
            }
        }
        assertEquals(length, route.length(), 1e-6);
        assertEquals(from.section(), route.legs().getFirst().section());
        assertEquals(to.section(), route.legs().getLast().section());
    }

    @Test
    void itIsTheShortestThereIs() {
        // back to just behind where one sets out: round, and no further than going on by the road one is on
        final MapWorks.Course ring = works.courses("Ring Road").getFirst();
        double round = 0;
        for (final MapWorks.Course.Step step : ring.steps()) {
            round += works.works().get(step.section()).length(step.comes(), step.goes());
        }
        final String first = ring.steps().getFirst().section();
        final double back = routes.route(new Routes.Place(first, Way.MAIN, 200), new Routes.Place(first, Way.MAIN, 100))
                .orElseThrow().length();
        assertTrue(back > 0 && back <= round - 100 + 1e-6, back + " and round it is " + round);
    }
}
