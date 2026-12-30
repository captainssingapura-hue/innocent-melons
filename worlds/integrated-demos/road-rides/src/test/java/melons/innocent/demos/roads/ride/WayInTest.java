package melons.innocent.demos.roads.ride;

import java.util.List;
import java.util.Optional;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.onboard.Airstrip;
import melons.innocent.core.onboard.Readings;
import melons.innocent.core.onboard.Under;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** How an aeroplane lies to the way in to a strip going north from nought, come down to 1 in 20. */
class WayInTest {

    private final Airstrip.Use use = new Airstrip.Use(Math.atan(0.05), true, true);
    private final WayIn.Found found = new WayIn.Found(new Strips(List.of(new Airstrip("Main", new Spot(0, 100, 0), new
            Spot(0, 100, 1_000), 30, use, use))));

    /** That of one there, going north at 35 metres a second. */
    private Optional<WayIn> at(final double across, final double high, final double along) {
        final Spot at = new Spot(across, high, along);
        return found.by(new Readings(35, 35, 0, high, 0, 0, 0, 0, 0, 0, 0, at, new Spot(0, 0, 35), new Spot(0, 0, 0),
                new Under(), false));
    }

    @Test
    void onItsWayInItIsNeitherBesideItNorOverIt() {
        final WayIn in = at(0, 100 + 0.05 * 2_025, -2_000).orElseThrow();
        assertEquals(0, in.right(), 1e-9);
        assertEquals(0, in.over(), 1e-9);
        assertEquals("Main 36", in.to().called());
    }

    @Test
    void toItsRightAndOverItItIsSaidSo() {
        final WayIn in = at(60, 250, -2_000).orElseThrow();
        assertTrue(in.right() > 0.015 && in.over() > 0.02);
        assertTrue(at(-60, 150, -2_000).orElseThrow().over() < 0);
    }

    @Test
    void beyondItsEndOrFarOffTheLineThereIsNone() {
        assertTrue(at(0, 120, 300).isEmpty());
        assertTrue(at(2_500, 250, -2_000).isEmpty());
    }
}
