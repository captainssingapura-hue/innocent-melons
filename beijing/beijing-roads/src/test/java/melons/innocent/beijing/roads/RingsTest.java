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
import melons.innocent.road.standard.common.CommonStandard;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The 2nd Ring as it is kept: two carriageways, each once round the old city and back to where it began, the one that
 * goes with the clock inside the other, as traffic keeps right; and both as the map has them.
 */
class RingsTest {

    private static final double KILOMETRE = 100_000;

    private final MappedRoads ring = new Rings().second();
    private final Layout layout = new Layout(ring.network(), new Standards(List.of(new CommonStandard())));

    @Test
    void twoRoadsThatGoRoundWhereTrafficKeepsRight() {
        assertEquals(List.of(), ring.network().problems());
        assertEquals(2, ring.roads().size());
        assertEquals(Side.RIGHT, ring.governed().by().keeps());
        for (final Mapped mapped : ring.roads()) {
            assertEquals(new End.Round(), mapped.road().finish());
            assertEquals(Side.LEFT, mapped.road().strips().lined(), "its line is by the other carriageway");
            assertEquals(32.7, mapped.road().length().orElseThrow() / KILOMETRE, 0.1);
        }
    }

    @Test
    void theOneWithTheClockInsideTheOther() {
        final double[] round = ring.roads().stream().mapToDouble(mapped -> turned(line(mapped))).sorted().toArray();
        assertEquals(-360, round[0], 1);
        assertEquals(360, round[1], 1);
        final Alignment with = line(ring.roads().stream().filter(mapped -> turned(line(mapped)) > 0).findFirst()
                .orElseThrow());
        final Alignment against = line(ring.roads().stream().filter(mapped -> turned(line(mapped)) < 0).findFirst()
                .orElseThrow());
        assertTrue(area(with) < area(against));
    }

    @Test
    void backToWhereItBegan() {
        for (final Mapped mapped : ring.roads()) {
            final Pose start = line(mapped).start();
            final Pose end = line(mapped).end();
            assertTrue(Math.hypot(end.x() - start.x(), end.z() - start.z()) < 1, "it does not meet itself");
            assertEquals(0, Math.IEEEremainder(end.heading() - start.heading(), 360), 0.01);
        }
    }

    @Test
    void asNearTheRealOneAsTheMapHasIt() {
        for (final Mapped mapped : ring.roads()) {
            assertTrue(new Likeness().misses(mapped, line(mapped)).stream().allMatch(off -> off < 200));
        }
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
