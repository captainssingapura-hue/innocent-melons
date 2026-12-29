package melons.innocent.grounds.real;

import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Snow over spots of an even slope: how much of it is covered. */
class SettledTest {

    private static final int EACH_WAY = 60;
    private static final double APART = 2_000;

    /** The share of a slope of so many degrees that is covered, where snow lies so deep on the level. */
    private double share(final double degrees, final double deep) {
        final double rises = Math.tan(Math.toRadians(degrees));
        final double upward = Math.cos(Math.toRadians(degrees));
        int covered = 0;
        for (int spot = 0; spot < EACH_WAY * EACH_WAY; spot++) {
            covered += new Settled(46).covers(spot % EACH_WAY * APART, spot / EACH_WAY * APART, deep, upward, (across,
                    along) -> across * rises) ? 1 : 0;
        }
        return (double) covered / EACH_WAY / EACH_WAY;
    }

    @Test
    void levelGroundIsAllUnderSnowAndAFaceIsBare() {
        assertEquals(1, share(0, 37));
        assertEquals(1, share(20, 37));
        assertEquals(0, share(70, 200));
        assertEquals(0, share(0, 0));
    }

    @Test
    void theSteeperTheLessOfItAndNeverAllAtOnce() {
        double was = 1;
        for (int degrees = 46; degrees <= 66; degrees += 4) {
            final double now = share(degrees, 37);
            assertTrue(now <= was, degrees + " degrees: " + now + " after " + was);
            was = now;
        }
        assertTrue(share(56, 37) > 0.2 && share(56, 37) < 0.95, "some of it is bare, and some not: " + share(56, 37));
    }

    @Test
    void deepSnowCoversSteeperGroundThanADustingDoes() {
        assertTrue(share(52, 150) > share(52, 8) + 0.2, share(52, 150) + " and " + share(52, 8));
    }

    /** What spots of a slope facing so much north count for on the whole, on a land so far north. */
    private double higher(final double north, final double facing) {
        double sum = 0;
        for (int spot = 0; spot < EACH_WAY * EACH_WAY; spot++) {
            sum += new Settled(north).higher(spot % EACH_WAY * APART, spot / EACH_WAY * APART, new Spot(0, 1, facing)
                    .unit());
        }
        return sum / EACH_WAY / EACH_WAY;
    }

    @Test
    void aSlopeTurnedFromTheSunCountsForHigherThanOneThatFacesIt() {
        assertTrue(higher(46, 0.6) > 50 && higher(46, -0.6) < -50, higher(46, 0.6) + " and " + higher(46, -0.6));
        assertTrue(higher(-46, 0.6) < -50, "south of the equator it is the other way round");
        assertEquals(higher(0, 0.6), higher(0, -0.6), 1e-9, "on it neither faces it more");
    }

    @Test
    void aDustingLiesInPatches() {
        assertTrue(share(5, 3) > 0.2 && share(5, 3) < 0.8, share(5, 3) + "");
    }
}
