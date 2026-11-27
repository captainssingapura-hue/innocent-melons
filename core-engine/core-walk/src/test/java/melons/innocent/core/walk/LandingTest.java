package melons.innocent.core.walk;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.rest.Gravity;
import melons.innocent.core.tick.Ticker;
import melons.innocent.physics.existences.Conditions;
import melons.innocent.physics.existences.Surfaces;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Coming onto a surface from the air, with nothing else of a world round it. A walker lands where its feet meet a
 * surface along the way the surface faces: one they have come down through, and as well one that has come up
 * under them as it went. So a walker that jumps as it runs up a slope leaves the slope by as much as it would
 * leave level ground, comes down on the slope again and is never under it; and one in the air whose feet come
 * over a ledge no higher over them than a step is on the ledge. A ledge higher than that is not landed on: that is
 * a side run into, and the core's to bar.
 */
class LandingTest {

    private final Walks walks = new Walks();
    /** The engine, with the core's part played for the surface a walker is stood on. */
    private final Cored cored = new Cored(walks);
    /** A walker that reaches nowhere in the air, so its feet keep to the path its jump gave it. */
    private final Walker walker = new Walker("someone").reaching(0);
    private final Ticker ticker = new Ticker();
    private final Spot nowhere = new Spot(0, 0, 0);

    /** A slope rising by {@code grade} for each centimetre along, through where the walker starts. */
    private Under slope(final double grade) {
        return (spot, reach) -> spot.up() >= grade * spot.along() && spot.up() - grade * spot.along() <= reach
                ? Optional.of(new Stood("the slope", grade * spot.along(), new Spot(0, 1, -grade).unit(), nowhere,
                        new Surfaces.Slope(), new Conditions.Dry())) : Optional.empty();
    }

    /** Level ground, with a ledge so {@code high} from two metres along onward. */
    private Under ledge(final double high) {
        return (spot, reach) -> {
            final double top = spot.along() >= 200 && spot.up() >= high ? high : 0;
            return spot.up() >= top && spot.up() - top <= reach
                    ? Optional.of(new Stood(top > 0 ? "the ledge" : "the ground", top, new Spot(0, 1, 0),
                            nowhere, new Surfaces.Level(), new Conditions.Dry())) : Optional.empty();
        };
    }

    @Test
    void jumpingAsItRunsUpASlopeItLeavesItAsFarAsLevelGroundAndComesDownOnItAndIsNeverUnderIt() {
        for (final double grade : new double[] {0.2, 0.5, -0.3}) {
            Walking walking = new Walking(walker, new Standing(nowhere, 0, nowhere, Optional.of("the slope"), 0),
                    slope(grade), new Gravity());
            double clear = 0;
            int landings = 0;
            for (int tick = 0; tick < 600; tick++) {
                // running along it; a jump gathered from the second second for all the legs can give, and let go
                final Wish wish = new Wish(1, 0, 0, true, tick >= 120 && tick < 220);
                final boolean aloft = !walking.standing().afoot();
                walking = cored.simulated(walking, ticker.at(tick), List.of(wish)).state();
                final Spot feet = walking.standing().feet();
                assertTrue(feet.up() >= grade * feet.along() - 1e-6, "never under the slope, at " + feet);
                clear = Math.max(clear, feet.up() - grade * feet.along());
                landings += aloft && walking.standing().afoot() ? 1 : 0;
            }
            // three metres a second off the ground, under the Earth's pull, is forty-six centimetres
            assertEquals(300.0 * 300 / (2 * 981), clear, 1, "as far off the slope as off level ground: " + grade);
            assertEquals(1, landings, "and down on it once");
            assertEquals(Optional.of("the slope"), walking.standing().on());
        }
    }

    @Test
    void inTheAirItsFeetComeOverALedgeNoHigherThanAStepAndItIsOnTheLedge() {
        // rising still, its feet ten centimetres under the ledge's top as they come over its edge
        final Standing rising = new Standing(new Spot(0, 5, 196), 0, new Spot(0, 100, 760), Optional.empty(), 0);
        final Walking on = cored.simulated(new Walking(walker, rising, ledge(15), new Gravity()), ticker.first(),
                List.of(new Wish())).state();
        assertEquals(Optional.of("the ledge"), on.standing().on());
        assertEquals(15, on.standing().feet().up(), 0, "its feet on the ledge's top");
        assertEquals(0, on.standing().going().up(), 0, "and rising no more");
    }

    @Test
    void aLedgeHigherOverItsFeetThanAStepIsNotLandedOn() {
        final Standing rising = new Standing(new Spot(0, 5, 196), 0, new Spot(0, 100, 760), Optional.empty(), 0);
        final Walking past = cored.simulated(new Walking(walker, rising, ledge(60), new Gravity()), ticker.first(),
                List.of(new Wish())).state();
        assertFalse(past.standing().afoot(), "that is a side it has run into, and is barred by");
    }
}
