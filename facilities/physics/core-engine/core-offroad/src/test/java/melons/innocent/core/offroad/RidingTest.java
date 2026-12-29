package melons.innocent.core.offroad;

import melons.innocent.core.motion.Spot;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** What is on wheels in one line is kept up by whoever rides it, and by nothing else; with a sidecar it stands. */
class RidingTest {

    private static final Asked BRAKED = new Asked(0, 1, 0, 0);
    private static final Spot NOUGHT = new Spot(0, 0, 0);

    private Driven motorcycle(final double grip, final double fast) {
        return new Driven(Driven.level(), Driven.motorcycle(false), NOUGHT, grip).told(BRAKED, 0.5).going(new Spot(0, 0,
                fast));
    }

    /** How far it leans to its right, in degrees. */
    private double leans(final Driven it) {
        final Rough now = it.now();
        return Math.toDegrees(Math.atan2(-now.over().cross(now.ahead()).up(), now.over().up()));
    }

    /** How far of its lock it is steered for a bend that pulls so much across, going so fast. */
    private Asked bend(final double pulls, final double fast) {
        return new Asked(0.1, 0, Math.atan(pulls * Driven.G * 1.5 / (fast * fast)) / Math.toRadians(35), 0);
    }

    @Test
    void standingItIsHeldUpright() {
        final Driven it = motorcycle(1, 0).told(BRAKED, 3);
        assertEquals(0, leans(it), 0.1);
        assertEquals(2, it.now().standing());
        assertTrue(it.now().moves().goes().length() < 0.01, () -> it.now().moves().toString());
    }

    @Test
    void itLeansIntoABendAsFarAsThatPulls() {
        for (final double fast : new double[] {8, 20}) {
            final Driven it = motorcycle(1, fast).told(bend(0.4, fast), 2.5);
            assertEquals(Math.toDegrees(Math.atan(0.4)), leans(it), 3, "at " + fast);
            assertTrue(it.now().ahead().across() > 0.3, "and goes round it");
        }
    }

    @Test
    void toLeanOneWayItIsFirstSteeredTheOther() {
        final Driven it = motorcycle(1, 15).told(bend(0.4, 15), 0.1);
        assertTrue(it.now().steered() < 0, () -> "steered " + it.now().steered());
        assertTrue(leans(it) > 0);
    }

    @Test
    void onLooseGroundItLeansLessAndBrakesInABendAndStaysUp() {
        final Driven it = motorcycle(0.4, 15).told(bend(0.5, 15), 2);
        assertTrue(leans(it) > 8 && leans(it) < 20, () -> "leans " + leans(it));
        it.told(new Asked(0, 1, 0.1, 0), 3);
        assertTrue(leans(it) > -2 && leans(it) < 25, () -> "leans " + leans(it));
        assertTrue(it.now().speed() < 9, () -> "at " + it.now().speed());
    }

    @Test
    void itFallsWhereItsTyresHoldNothingAndLiesThere() {
        final Driven it = motorcycle(0.03, 15).told(bend(0.5, 15), 5).told(new Asked(1, 0, 0, 0), 5);
        assertTrue(Math.abs(leans(it)) > 65, () -> "leans " + leans(it));
        final Spot lies = it.now().nought();
        it.on(Driven.level()).told(new Asked(1, 0, 0, 0), 1);
        assertTrue(Math.abs(leans(it)) > 65, "nobody drives it on");
        assertTrue(it.now().nought().minus(lies).length() < 15);
    }

    @Test
    void pushedBackItGoesNoFasterThanAWalk() {
        final double back = motorcycle(1, 0).told(new Asked(-1, 0, 0, 0), 3).now().speed();
        assertTrue(back < -0.5 && back > -2, () -> "at " + back);
    }

    @Test
    void withASidecarItStandsOnThreeAndGoesToThatSideAsItPulls() {
        final Driven it = new Driven(Driven.level(), Driven.motorcycle(true), NOUGHT).told(BRAKED, 2);
        assertEquals(0, leans(it), 0.5);
        final double weight = 400 * Driven.G;
        assertEquals(0.36, it.now().wheels().getFirst().load() / weight, 0.02);
        assertTrue(it.now().wheels().get(1).load() < it.now().wheels().get(2).load(), "less on the sidecar's");
        it.told(new Asked(1, 0, 0, 0), 4);
        assertTrue(it.now().ahead().across() > 0.02, () -> it.now().ahead().toString());
        assertTrue(it.now().over().up() > 0.99);
    }
}
