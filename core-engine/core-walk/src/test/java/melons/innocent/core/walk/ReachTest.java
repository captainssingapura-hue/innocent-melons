package melons.innocent.core.walk;

import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The reach of a walker's feet in the air, by itself. Asked nowhere, its feet stay on the path of its jump; asked
 * to go, they are moved toward that way, a little each tick, and come as far off the path as it reaches and never
 * further, however long it is asked; asked another way, they come round to that; and a walker that reaches nowhere
 * is never moved.
 */
class ReachTest {

    private final Reach reach = new Reach();
    private final Walker walker = new Walker("someone");
    private final Spot nowhere = new Spot(0, 0, 0);
    private final Wish ahead = new Wish(1, 0, 0, true, false);

    /** How far its feet are reached after so many ticks of being asked the same. */
    private Spot after(final Walker who, final Spot from, final Wish wish, final int ticks) {
        Spot reached = from;
        for (int tick = 0; tick < ticks; tick++) {
            reached = reach.of(who, reached, wish, 0, 1.0 / 120);
        }
        return reached;
    }

    @Test
    void askedNowhereItsFeetStayOnThePathOfItsJump() {
        assertEquals(nowhere, after(walker, nowhere, new Wish(), 60));
        final Spot kept = new Spot(10, 0, 20);
        assertEquals(kept, after(walker, kept, new Wish(), 60), "and stay where they have been reached to");
    }

    @Test
    void askedToGoTheyAreMovedThatWayALittleEachTick() {
        final Spot first = after(walker, nowhere, ahead, 1);
        assertEquals(40 / 0.25 / 120, first.along(), 1e-9, "its whole reach in a quarter of a second");
        assertEquals(0, first.across(), 0);
        assertEquals(20, after(walker, nowhere, ahead, 15).along(), 1e-9, "half way in an eighth");
    }

    @Test
    void theyComeAsFarAsItReachesAndNeverFurtherHoweverLongItIsAsked() {
        assertEquals(0, after(walker, nowhere, ahead, 30).minus(new Spot(0, 0, 40)).length(), 1e-9);
        assertEquals(0, after(walker, nowhere, ahead, 600).minus(new Spot(0, 0, 40)).length(), 1e-9);
        Spot reached = nowhere;
        for (int tick = 0; tick < 300; tick++) {
            reached = reach.of(walker, reached, new Wish(tick % 2 == 0 ? 1 : -1, 1, 0, tick % 3 == 0, false), 0,
                    1.0 / 120);
            assertTrue(reached.length() <= 40 + 1e-9, "never further than its reach: " + reached.length());
        }
    }

    @Test
    void askedAnotherWayTheyComeRoundToThat() {
        final Spot forward = after(walker, nowhere, ahead, 60);
        final Spot aside = after(walker, forward, new Wish(0, 1, 0, true, false), 120);
        assertEquals(0, aside.minus(new Spot(40, 0, 0)).length(), 1e-9, "to its right, as far as it reaches");
    }

    @Test
    void aWalkerThatReachesNowhereIsNeverMoved() {
        assertEquals(nowhere, after(walker.reaching(0), nowhere, ahead, 120));
        assertEquals(0, after(walker.reaching(70), nowhere, ahead, 120).minus(new Spot(0, 0, 70)).length(), 1e-9);
    }
}
