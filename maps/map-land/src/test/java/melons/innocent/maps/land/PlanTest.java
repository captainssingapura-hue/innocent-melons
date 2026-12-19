package melons.innocent.maps.land;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.OptionalDouble;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** A plan goes evenly from height to height, is nowhere but between its ends, and never goes back along its course. */
class PlanTest {

    private final Plan plan = new Plan("road", List.of(new Plan.Level(1_000, 500), new Plan.Level(3_000, 400),
            new Plan.Level(4_000, 430)));

    @Test
    void itGoesEvenlyFromHeightToHeight() {
        assertEquals(475, plan.metres(1_500).orElseThrow(), 1e-9);
        assertEquals(400, plan.metres(3_000).orElseThrow(), 1e-9);
        assertEquals(-0.05, plan.slope(1), 1e-12);
        assertEquals(0.03, plan.slope(2), 1e-12);
    }

    @Test
    void itIsNowhereBeyondItsEnds() {
        assertEquals(OptionalDouble.empty(), plan.metres(999));
        assertEquals(OptionalDouble.empty(), plan.metres(4_001));
    }

    @Test
    void itNeverGoesBack() {
        assertThrows(IllegalArgumentException.class, () -> new Plan("back", List.of(new Plan.Level(1_000, 500),
                new Plan.Level(900, 500))));
    }
}
