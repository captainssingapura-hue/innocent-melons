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
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A low block on the ground, higher than a walker's step and lower than its jump: a box thirty centimetres each
 * way. Its top is a ledge to whoever comes at it lower than that. On foot a walker is stopped at it, though there
 * is ground under the block as there is everywhere. In the air it is stopped at it too: hopping at it too low to
 * clear it, its feet never pass into its side, and it comes down in front of it and stays out. Jumping high enough,
 * it comes down on the block's top; and a ledge no higher than its step it still steps up.
 */
class LedgeTest {

    private final Walks walks = new Walks();
    /** The engine, with the core's part played for the surface a walker is stood on. */
    private final Cored cored = new Cored(walks);
    private final Ticker ticker = new Ticker();
    private final Spot nowhere = new Spot(0, 0, 0);

    /** Ground everywhere, and a block so high whose top is the surface under any spot over it, 300 ahead. */
    private Under block(final double high) {
        return (spot, reach) -> {
            final boolean over = Math.abs(spot.across()) < 15 && Math.abs(spot.along() - 300) < 15;
            final double top = over && spot.up() >= high ? high : 0;
            return spot.up() >= top && spot.up() - top <= reach ? Optional.of(new Stood(top > 0 ? "the block"
                    : "the ground", top, new Spot(0, 1, 0), nowhere, new Surfaces.Level(), new Conditions.Dry()))
                    : Optional.empty();
        };
    }

    /** The lowest its feet are while its middle is over the block, going at it from so far for so long a hold. */
    private double lowestOverIt(final Walker walker, final double from, final int held, final boolean run) {
        Walking walking = new Walking(walker, new Standing(new Spot(0, 0, 300 - from), 0, nowhere,
                Optional.of("the ground"), 0), block(30), new Gravity());
        double lowest = Double.POSITIVE_INFINITY;
        for (int tick = 0; tick < 360; tick++) {
            walking = cored.simulated(walking, ticker.at(tick),
                    List.of(new Wish(tick < held + 90 ? 1 : 0, 0, 0, run, tick < held))).state();
            final Spot feet = walking.standing().feet();
            if (Math.abs(feet.along() - 300) < 14.9) {
                lowest = Math.min(lowest, feet.up());
            }
        }
        return lowest;
    }

    @Test
    void onFootItIsStoppedAtALedgeThoughThereIsGroundUnderIt() {
        Walking walking = new Walking(new Walker("someone"), new Standing(new Spot(0, 0, 270), 0, nowhere,
                Optional.of("the ground"), 0), block(30), new Gravity());
        for (int tick = 0; tick < 240; tick++) {
            walking = cored.simulated(walking, ticker.at(tick), List.of(new Wish(1, 0, 0, false, false))).state();
            assertTrue(walking.standing().feet().along() <= 285, "never into its side: " + walking.standing().feet());
        }
        assertEquals(Optional.of("the ground"), walking.standing().on());
    }

    @Test
    void hoppingAtItTooLowToClearItItsFeetNeverPassIntoItsSide() {
        final Walker walker = new Walker("someone");
        int tried = 0;
        for (final boolean run : new boolean[] {false, true}) {
            for (int from = 40; from <= 400; from += 20) {
                for (final int held : new int[] {1, 20, 45, 90}) {
                    final double lowest = lowestOverIt(walker, from, held, run);
                    assertTrue(lowest >= 30 - 1e-6, "from " + from + ", held " + held + (run ? ", at a run" : "")
                            + ": its feet were " + lowest + " up over the block, inside it");
                    tried++;
                }
            }
        }
        assertEquals(152, tried);
    }

    @Test
    void jumpingHighEnoughItComesDownOnItsTop() {
        Walking walking = new Walking(new Walker("someone").jumping(450), new Standing(new Spot(0, 0, 150), 0,
                nowhere, Optional.of("the ground"), 0), block(30), new Gravity());
        boolean stood = false;
        for (int tick = 0; tick < 240 && !stood; tick++) {
            walking = cored.simulated(walking, ticker.at(tick),
                    List.of(new Wish(tick < 150 ? 1 : 0, 0, 0, false, tick < 84))).state();
            stood = walking.standing().on().equals(Optional.of("the block"));
        }
        assertTrue(stood, "it came down on the block: " + walking.standing().feet());
        assertEquals(30, walking.standing().feet().up(), 1e-9);
    }

    @Test
    void aLedgeNoHigherThanItsStepItStillStepsUp() {
        Walking walking = new Walking(new Walker("someone"), new Standing(new Spot(0, 0, 270), 0, nowhere,
                Optional.of("the ground"), 0), block(20), new Gravity());
        boolean stood = false;
        for (int tick = 0; tick < 120; tick++) {
            walking = cored.simulated(walking, ticker.at(tick), List.of(new Wish(1, 0, 0, false, false))).state();
            stood |= walking.standing().on().equals(Optional.of("the block"));
        }
        assertTrue(stood, "a block a step high is stepped up onto");
    }
}
