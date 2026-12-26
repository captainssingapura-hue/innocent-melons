package melons.innocent.road.spec;

import melons.innocent.road.core.Grade;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.OptionalDouble;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A road as it is asked to be: its sections and their strips held together, splitting one changing nothing; a length
 * left open only where two ends settle it; what it crosses and what carries it stated once; and what is no road
 * refused.
 */
class RoadTest {

    private final Examples examples = new Examples();
    private final Road ferry = examples.ferryRoad(new Given.Derived<>());

    @Test
    void thePapersRoadIsSoundAndAsLongAsItsSections() {
        assertEquals(List.of(), ferry.problems());
        assertEquals(OptionalDouble.of(70_000), ferry.length());
        assertEquals(900, ferry.sections().getFirst().wide());
        assertEquals(5_138, ferry.crossings().getFirst().opening(900), 1);
        assertEquals(List.of(), examples.track().problems());
        assertEquals(1.0 / 1_800, examples.track().sections().getLast().bend().curvature());
    }

    @Test
    void splittingASectionChangesNothing() {
        final Section up = ferry.sections().getFirst();
        final Road split = with(List.of(up.then(10_000), up.then(15_000), ferry.sections().get(1),
                ferry.sections().get(2)), ferry.finish());
        assertNotEquals(ferry, split);
        assertEquals(ferry, split.merged());
        assertEquals(ferry, ferry.merged());
    }

    @Test
    void aLengthLeftOpenOnlyBetweenTwoFixedEnds() {
        final Section up = ferry.sections().getFirst();
        final Section bend = up.then().bending(new Bend.Curve(15_000, Side.RIGHT));
        final List<Section> open = List.of(up.then(), bend, up.then(), up.then().rising(new Grade(-2)));
        final Road loose = with(open, new End.Free());
        assertTrue(loose.length().isEmpty());
        assertEquals(1, loose.problems().size());
        assertEquals(List.of(), with(open, new End.Placed(new Pose(30_000, 36_000, 900, 160))).problems());
        assertEquals(1, with(List.of(up.then(), bend, up.then(), bend), new End.Gate("a", "b")).problems().size());
    }

    @Test
    void whatCarriesItStatedOnceForAnyOfIt() {
        final Carrier arch = new Carrier.Bridge(new Given.Stated<>(Carrier.Kind.ARCH), new Given.Stated<>(6_000.0),
                new Given.Derived<>(), new Given.Derived<>());
        final Road over = examples.ferryRoad(new Given.Stated<>(arch));
        assertEquals(List.of(), over.problems());
        assertEquals(List.of(), carried(over, new Stretch(0, 10_000, new Carrier.Kept("old arches"))).problems());
        assertEquals(1, carried(over, new Stretch(30_000, 40_000, arch)).problems().size());
        assertEquals(1, carried(over, new Stretch(0, 80_000, new Carrier.Tunnel())).problems().stream()
                .filter(p -> p.contains("past its end")).count());
        assertEquals(1, carried(ferry, new Stretch(0, 100, arch), new Stretch(99, 200, arch)).problems().size());
        assertEquals(List.of(), carried(ferry, new Stretch(0, 100, arch), new Stretch(100, 200, arch)).problems());
        assertThrows(IllegalArgumentException.class, () -> examples.ferryRoad(new Given.Stated<>(
                new Carrier.Earthworks(new Given.Derived<>(), new Given.Derived<>()))));
    }

    @Test
    void whatIsNoRoadRefused() {
        final Section up = ferry.sections().getFirst();
        assertThrows(IllegalArgumentException.class, () -> with(List.of(), ferry.finish()));
        assertThrows(IllegalArgumentException.class, () -> with(List.of(up.across(List.of(examples.falling()))),
                ferry.finish()));
        assertThrows(IllegalArgumentException.class, () -> up.then(0));
        assertThrows(IllegalArgumentException.class, () -> up.then(Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> new Bend.Curve(0, Side.LEFT));
        assertThrows(IllegalArgumentException.class, () -> up.across(List.of(new Laid(0), new Laid(0))));
        assertThrows(IllegalArgumentException.class, () -> new Strips(List.of(new Strip.Kerb("kerb", 15)), 0));
        assertThrows(IllegalArgumentException.class, () -> new Road("nowhere", new Asked(60), new Given.Derived<>(),
                new Given.Derived<>(),
                examples.twoWay(), new End.Free(), new End.Free(), List.of(up), List.of(), List.of()));
        assertFalse(up.carriesOn(up.rising(new Grade(1))));
    }

    private Road with(final List<Section> sections, final End finish) {
        return new Road(ferry.name(), ferry.asked(), ferry.governed(), ferry.headroom(), ferry.strips(),
                ferry.start(), finish, sections,
                ferry.crossings(), ferry.carried());
    }

    private Road carried(final Road road, final Stretch... stretches) {
        return new Road(road.name(), road.asked(), road.governed(), road.headroom(), road.strips(), road.start(),
                road.finish(),
                road.sections(), road.crossings(), List.of(stretches));
    }
}
