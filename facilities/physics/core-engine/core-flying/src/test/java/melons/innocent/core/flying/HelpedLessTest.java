package melons.innocent.core.flying;

import java.util.List;

import melons.innocent.core.free.Solids;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.tick.Tick;
import melons.innocent.core.touch.Hold;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The heavy helicopter flown with less done for whoever flies it. */
class HelpedLessTest {

    private static final int RATE = 120;
    private static final Asked NOTHING = new Asked();
    private static final Asked AHEAD = new Asked(1, 0, 0, 0);
    private static final Helped KEEPS_GOING = new Helped(new KeepsGoing(), new ClimbSpeed(), new AlongItsPath());
    private static final Helped LEAST = new Helped(new LeansSo(), new LiftsSo(), new AlongItsPath());

    private final Scene scene = new Scene().changes().rooted("land", new Plain(new Bounds(new Spot(-1e6, -2_000, -1e6),
            new Spot(1e6, 0, 1e6))), new Frame()).scene();
    private long ticks;

    private Flight told(final Flight from, final Helped helped, final Asked asked, final double seconds) {
        Flight now = from;
        for (int k = 0; k < Math.round(seconds * RATE); k++) {
            now = new Flying().simulated(now.in(new Solids(scene, now.moves().at(), 14, "land"::equals, of -> new
                    Hold(1, 0.1, 0.72, 0.1, 0.015, 0))), new Tick(ticks++, RATE), List.of(asked, helped)).state();
        }
        return now;
    }

    /** Up in the air, standing still. */
    private Flight up() {
        return told(told(new MainAndTailTest().set(), new Helped(), new Asked(0, 0, 1, 0), 8), new Helped(), NOTHING,
                12);
    }

    private double fast(final Flight now) {
        return Math.hypot(now.moves().goes().across(), now.moves().goes().along());
    }

    private double head(final Flight now) {
        return Math.toDegrees(Math.atan2(now.ahead().across(), now.ahead().along()));
    }

    @Test
    void letGoItKeepsGoingAndSlowedToAWalkItStands() {
        final Flight along = told(up(), KEEPS_GOING, AHEAD, 9);
        final Flight on = told(along, KEEPS_GOING, NOTHING, 8);
        final Flight later = told(on, KEEPS_GOING, NOTHING, 8);
        assertTrue(fast(on) > 20 && Math.abs(fast(on) - fast(along)) < 6, () -> fast(along) + ", then " + fast(on));
        assertEquals(fast(on), fast(later), 0.5);
        assertEquals(on.nought().up(), later.nought().up(), 2);
        Flight now = later;
        for (int k = 0; k < 200 && now.moves().goes().dot(now.ahead()) > 1; k++) {
            now = told(now, KEEPS_GOING, new Asked(-0.5, 0, 0, 0), 0.25);
        }
        final Flight stood = told(now, KEEPS_GOING, NOTHING, 12);
        assertEquals(0, fast(stood), 0.2);
    }

    /** Leant to its right going fast it goes round to there, pointing the way it goes, and let go goes on straight. */
    @Test
    void leantAsideGoingFastItGoesRoundWithThat() {
        final Flight along = told(up(), KEEPS_GOING, AHEAD, 14);
        final Flight round = told(along, KEEPS_GOING, new Asked(0, 0.6, 0, 0), 8);
        final Flight after = told(round, KEEPS_GOING, NOTHING, 8);
        final Spot goes = after.moves().goes();
        assertTrue(head(round) > 25, () -> "it points to " + head(round));
        assertEquals(Math.toDegrees(Math.atan2(goes.across(), goes.along())), head(after), 3);
        assertEquals(head(after), head(told(after, KEEPS_GOING, NOTHING, 5)), 1.5);
        assertEquals(1, after.over().up(), 0.03);
        assertTrue(fast(after) > 0.8 * fast(along), () -> "it goes " + fast(after));
    }

    @Test
    void toldOnlyHowToLeanItSlowsLetGoAsTheAirHasItAndStaysUpright() {
        final Flight along = told(up(), LEAST, AHEAD, 14);
        final Flight after = told(along, LEAST, NOTHING, 12);
        assertTrue(fast(along) > 25, () -> "it goes " + fast(along));
        assertTrue(fast(after) < 0.95 * fast(along) && fast(after) > 0.3 * fast(along), () -> fast(along) + ", then "
                + fast(after));
        assertEquals(1, after.over().up(), 0.02);
    }

    /** Whoever flies it, and with however little help, it goes no faster than it is let. */
    @Test
    void itGoesNoFasterThanItIsLet() {
        for (final Helped helped : List.of(KEEPS_GOING, LEAST)) {
            final Flight flat = told(up(), helped, AHEAD, 60);
            final double most = flat.craft().flown().ahead();
            assertTrue(fast(flat) < 1.03 * most && fast(flat) > 0.6 * most, () -> helped + " goes " + fast(flat));
        }
    }
}
