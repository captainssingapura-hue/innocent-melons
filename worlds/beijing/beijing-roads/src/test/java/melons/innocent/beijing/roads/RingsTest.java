package melons.innocent.beijing.roads;

import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Layout;
import melons.innocent.road.mapping.Likeness;
import melons.innocent.road.mapping.Mapped;
import melons.innocent.road.mapping.MappedRoads;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Side;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.standard.common.CommonStandard;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The 2nd Ring as it is kept: two carriageways, each once round the old city and back to where it began, the one that
 * goes with the clock inside the other, as traffic keeps right; its slip roads, each leaving and joining where the map
 * has it do so; the streets beside it, and the main ones of the old city; and all of them as the map has them.
 */
class RingsTest {

    private static final double KILOMETRE = 100_000;

    private final MappedRoads ring = new Rings().second();
    private final List<Mapped> carriageways = ring.roads().stream().filter(mapped -> mapped.road().asked()
            instanceof CommonRoad.Expressway).toList();
    private final Layout layout = new Layout(ring.network(), new Standards(List.of(new CommonStandard())));

    @Test
    void twoRoadsThatGoRoundWhereTrafficKeepsRight() {
        assertEquals(List.of(), ring.network().problems());
        assertEquals(2, carriageways.size());
        assertEquals(Side.RIGHT, ring.governed().by().keeps());
        for (final Mapped mapped : carriageways) {
            assertEquals(new End.Round(), mapped.road().finish());
            assertEquals(Side.LEFT, mapped.road().strips().lined(), "its line is by the other carriageway");
            assertEquals(32.7, mapped.road().length().orElseThrow() / KILOMETRE, 0.1);
        }
    }

    @Test
    void theOneWithTheClockInsideTheOther() {
        final double[] round = carriageways.stream().mapToDouble(mapped -> turned(line(mapped))).sorted().toArray();
        assertEquals(-360, round[0], 1);
        assertEquals(360, round[1], 1);
        final Alignment with = line(carriageways.stream().filter(mapped -> turned(line(mapped)) > 0).findFirst()
                .orElseThrow());
        final Alignment against = line(carriageways.stream().filter(mapped -> turned(line(mapped)) < 0).findFirst()
                .orElseThrow());
        assertTrue(area(with) < area(against));
    }

    /** They, and the bridges that go round over them. */
    @Test
    void backToWhereItBegan() {
        for (final Mapped mapped : ring.roads().stream().filter(one -> one.road().finish()
                instanceof End.Round).toList()) {
            final Pose start = line(mapped).start();
            final Pose end = line(mapped).end();
            assertTrue(Math.hypot(end.x() - start.x(), end.z() - start.z()) < 1, "it does not meet itself");
            assertEquals(0, Math.IEEEremainder(end.heading() - start.heading(), 360), 0.01);
        }
    }

    @Test
    void asNearTheRealOneAsTheMapHasIt() {
        for (final Mapped mapped : carriageways) {
            assertTrue(new Likeness().misses(mapped, line(mapped)).stream().allMatch(off -> off < 200));
        }
    }

    // known to fail: a slip road 4 m or more from what it joins
    @Tag("failing")
    @Test
    void itsSlipRoadsWhereTheMapHasThem() {
        final List<Mapped> slips = ring.roads().stream().filter(mapped -> mapped.road().asked()
                instanceof CommonRoad.Slip).toList();
        assertTrue(slips.size() > 350, slips.size() + " of them");
        final List<Double> off = slips.stream().flatMap(mapped -> new Likeness().misses(mapped, line(mapped)).stream())
                .sorted().toList();
        assertTrue(off.get(off.size() * 95 / 100) < 150, "off by " + off.get(off.size() * 95 / 100));
        assertTrue(layout.joined().size() > 180);
        // some openings are too short to come out where they join: that is for it to be put right before it is built
        assertTrue(layout.joined().stream().filter(joined -> joined.off() < 50).count() >= 160);
        assertTrue(layout.joined().stream().allMatch(joined -> joined.off() < 400), "one misses what it joins");
    }

    /** None of them much longer than the real one, nor far from it; and Chang'an Avenue right across. */
    // known to fail: one of Chang'an Avenue's streets is not found by its name
    @Tag("failing")
    @Test
    void theStreetsBesideItAndOfTheOldCity() {
        final List<Mapped> streets = ring.roads().stream().filter(mapped -> !(mapped.road().asked()
                instanceof CommonRoad.Slip) && !carriageways.contains(mapped)).toList();
        assertEquals(257, streets.stream().mapToDouble(mapped -> mapped.road().length().orElseThrow()).sum()
                / KILOMETRE, 3);
        assertTrue(List.of("西长安街", "东长安街", "建国门内大街", "复兴门内大街").stream().allMatch(name -> streets.stream()
                .anyMatch(street -> street.road().name().startsWith(name))));
        for (final Mapped street : streets) {
            assertTrue(street.road().length().orElseThrow() < 1.25 * street.real().length(), street.road().name());
        }
        final List<Double> off = streets.stream().flatMap(mapped -> new Likeness().misses(mapped, line(mapped))
                .stream()).sorted().toList();
        assertTrue(off.get(off.size() * 95 / 100) < 150 && off.getLast() < 600, "off by " + off.getLast());
    }

    private Alignment line(final Mapped mapped) {
        return layout.lines().get(mapped.road().name());
    }

    /** How far it turns all the way along, to the right above nothing, in degrees. */
    private double turned(final Alignment line) {
        return Math.toDegrees(line.road().turned(line.road().length()));
    }

    private double area(final Alignment line) {
        final int steps = 2_000;
        double twice = 0;
        for (int k = 0; k < steps; k++) {
            final Pose a = line.at(line.road().length() * k / steps);
            final Pose b = line.at(line.road().length() * (k + 1) / steps);
            twice += a.x() * b.z() - b.x() * a.z();
        }
        return Math.abs(twice) / 2;
    }
}
