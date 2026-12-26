package melons.innocent.road.sections;

import melons.innocent.road.sections.making.Cornered;
import melons.innocent.road.sections.making.Trace;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.standard.common.CommonStandard;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A ring road with rounded corners, and the stacks where two expressways go over it, as one map. */
@Tag("slow")
class RingedTest {

    private final Ringed ringed = new Ringed();

    @Test
    void theRingComesBackToWhereItBegan() {
        for (final boolean back : new boolean[] {false, true}) {
            final Trace way = ringed.way(back);
            final End end = way.cut(List.of(), new Owned.Owner.OfRoad(Ringed.RING)).out();
            assertEquals(way.from().at().x(), end.at().x(), 0.001);
            assertEquals(way.from().at().z(), end.at().z(), 0.001);
            assertEquals(way.from().at().up(), end.at().up(), 0.001);
            assertEquals(0, Math.IEEEremainder(way.from().at().heading() - end.at().heading(), 360), 1e-9);
        }
    }

    @Test
    void theRingIsSoundAndGoesRound() {
        final MapWorks works = new MapWorks(ringed.alone());
        assertEquals(List.of(), checks(works).found());
        // nothing comes on to the map or goes off it, and there are two ways round, with each section on one
        assertEquals(List.of(), works.entries());
        assertEquals(List.of(), works.exits());
        assertEquals(List.of(17, 17), works.courses(Ringed.RING).stream().map(course ->
                course.steps().size()).toList());
    }

    @Test
    void aRingWithAPieceMissingIsFound() {
        final RoadMap whole = ringed.alone();
        final MapWorks works = new MapWorks(new RoadMap(whole.roads(), whole.intersections(),
                whole.sections().subList(0, whole.sections().size() - 1)));
        assertTrue(checks(works).whole().stream().anyMatch(one -> one.contains("and begins again at")));
    }

    @Test
    void theStacksAreSound() {
        assertEquals(List.of(), checks(new MapWorks(ringed.map())).found());
    }

    @Test
    void everyWayOnLeadsToEveryWayOff() {
        final MapWorks works = new MapWorks(ringed.map());
        assertEquals(4, works.entries().size());
        assertEquals(4, works.exits().size());
        works.entries().forEach(in -> works.exits().forEach(out -> assertTrue(works.course(in, out).isPresent(), in
                .section() + " to " + out.section())));
    }

    @Test
    void flyoversTooLowAreFound() {
        final List<String> found = checks(new MapWorks(new Ringed(760, 1_520, 2_000).map())).together().sharing();
        assertTrue(found.stream().anyMatch(one -> one.contains("North-East Stack")), found.toString());
        assertTrue(found.stream().anyMatch(one -> one.contains("West Stack")), found.toString());
    }

    @Test
    void whatHasNoRoomIsRefused() {
        final Cornered ring = ringed.ring();
        assertThrows(IllegalArgumentException.class, () -> new Cornered("a small ring", ring.corners(), 450_000, ring
                .lanes(), 400, 0, 100, 2.5, 5).way("round", false));
        final Trace way = ringed.way(false);
        // a fork where the ring begins to bend
        final Trace.Forked fork = new Trace.Forked("a fork", new Owned.Owner.OfRoad(Ringed.RING), 437_000, 22_000,
                ForkSection.Kind.PARTING, way.from().lanes(), new Lanes(1, 350, 50), 2.5, 150);
        assertThrows(IllegalArgumentException.class, () -> way.cut(List.of(fork), new Owned.Owner.OfRoad(Ringed.RING)));
    }

    private MapChecks checks(final MapWorks works) {
        final CommonStandard standard = new CommonStandard();
        return new MapChecks(works, asked -> standard.rules((CommonRoad) asked));
    }
}
