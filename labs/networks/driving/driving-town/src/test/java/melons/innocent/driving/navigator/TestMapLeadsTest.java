package melons.innocent.driving.navigator;

import melons.innocent.driving.town.TestMap;
import melons.innocent.road.design.Layout;
import melons.innocent.road.tiles.Roads;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The line a car is led along over the made-up map's roads: whole, its turns where a driver is told of them. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@Tag("slow")
class TestMapLeadsTest {

    private final TestMap map = new TestMap();
    private final Layout layout = new Layout(map.network(), map.standards());
    private final Router router = new Router(layout);
    private final Leads leads = new Leads(new Roads(layout));
    private final Place avenue = new Place("Station Avenue 1", 30_000);

    /** From the avenue to every road, nowhere does the line leap, aside, up or down, or turn at once. */
    @Test
    void wholeToEveryRoad() {
        final List<String> leaps = new ArrayList<>();
        for (final String road : layout.lines().keySet()) {
            final Lead lead = lead(avenue, new Place(road, layout.lines().get(road).road().length() / 2));
            for (int k = 1; k < lead.steps().size(); k++) {
                final Lead.Step one = lead.steps().get(k - 1);
                final Lead.Step other = lead.steps().get(k);
                final double far = other.along() - one.along();
                if (far > 260 || Math.abs(other.up() - one.up()) > 5 + 0.15 * far) {
                    leaps.add(String.format("to %s, %.0f m along: %.0f cm on, %.0f cm up", road, other.along() / 100,
                            far, other.up() - one.up()));
                }
            }
        }
        assertEquals(List.of(), leaps);
    }

    @Test
    void turnsWhereToldTo() {
        assertEquals(List.of(true), turns(avenue, new Place("Ring Road 1", 270_000)));
        assertEquals(List.of(true, true, true), turns(avenue, new Place("Ring Road 2", 330_000)));
        // off by both loops, left at the crossroads, off on to the 2nd Ring, and off it: none going straight on
        assertEquals(List.of(true, true, false, true, true), turns(avenue, new Place("Diagonal 1", 300_000)));
        // at the roundabout, the exit alone
        assertEquals(List.of(true), turns(new Place("Park Lane 1", 5_000), new Place("Rose Road 1", 10_000)));
    }

    @Test
    void carFoundAlongIt() {
        final Lead lead = lead(avenue, new Place("Ring Road 2", 330_000));
        double along = 0;
        for (double s = 0; s < lead.length(); s += 500) {
            final Lead.Step at = lead.at(s);
            along = lead.along(new Fix(at.x() + 100, at.z() + 100, at.up(), 0, 0), along).orElseThrow();
            assertTrue(Math.abs(along - s) < 300, along + " along, and is " + s);
        }
        final Lead.Step end = lead.at(lead.length());
        assertEquals(Optional.empty(), lead.along(new Fix(end.x() + 5_000, end.z(), end.up(), 0, 0), along));
    }

    private List<Boolean> turns(final Place from, final Place to) {
        return lead(from, to).turns().stream().map(Lead.Turn::right).toList();
    }

    private Lead lead(final Place from, final Place to) {
        return leads.of(router.route(from, to).orElseThrow(), 1);
    }
}
