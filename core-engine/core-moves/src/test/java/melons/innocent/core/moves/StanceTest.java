package melons.innocent.core.moves;

import melons.innocent.core.subworld.Footing;
import melons.innocent.core.subworld.Level;
import melons.innocent.physics.existences.SubWorlds;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Where two feet go beside a line, each 12 cm wide and reaching 30 cm out, on planks across it. */
class StanceTest {

    private final Stance stance = new Stance(12, 30);

    /** Planks across the line, each from so far right of it to so far. */
    private Optional<Stance.Feet> on(final double[]... planks) {
        final Found found = new Found(new Level("a plank", new SubWorlds.GenericBuilding(), 0, 1), new Footing(0, 1));
        return stance.on(aside -> {
            for (final double[] plank : planks) {
                if (aside >= plank[0] && aside <= plank[1]) {
                    return Optional.of(found);
                }
            }
            return Optional.empty();
        });
    }

    @Test
    void onBroadGroundTheyAreSideBySideUnderIt() {
        assertEquals(new Stance.Feet(-6, 6), on(new double[] {-500, 500}).orElseThrow());
    }

    @Test
    void onAPlankTwoFeetWideBothGoAndOnANarrowerOneNot() {
        assertTrue(on(new double[] {-12.5, 12.5}).isPresent());
        assertTrue(on(new double[] {-10, 10}).isEmpty());
    }

    @Test
    void aPlankTwoFeetWideHoldsItThoughTheLineIsALittleToOneSide() {
        assertTrue(on(new double[] {-8, 18}).isPresent());
        assertTrue(on(new double[] {14, 60}).isEmpty(), "but not with the line off it");
    }

    @Test
    void onTwoNarrowPlanksThereIsAFootOnEachWithNothingUnderTheLine() {
        final Stance.Feet feet = on(new double[] {-25, -10}, new double[] {10, 25}).orElseThrow();
        assertEquals(-16, feet.left(), 0.3);
        assertEquals(16, feet.right(), 0.3);
    }

    @Test
    void planksNarrowerThanAFootOrOutOfReachHoldNothing() {
        assertTrue(on(new double[] {-20, -10}, new double[] {10, 20}).isEmpty());
        assertTrue(on(new double[] {-60, -22}, new double[] {22, 60}).isEmpty());
        assertTrue(on(new double[] {-60, -10}).isEmpty(), "nor one to one side only");
    }
}
