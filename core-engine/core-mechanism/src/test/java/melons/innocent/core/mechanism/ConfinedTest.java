package melons.innocent.core.mechanism;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A body confined to a shaft, moved with numbers alone: where it comes to, how fast it goes, and what weight does. */
class ConfinedTest {

    private static final double TICK = 1.0 / 120;
    private final Confined car = new Confined(new Carriage(270, 900, 1_300), new Drive(8_000, 250, 110), 5_270, 1);

    /** How many ticks {@code engine} takes from the one end to {@code to}, {@code load} in it. */
    private int ticks(final Confined engine, final double from, final double to, final double load) {
        Along now = new Along(from, 0);
        int ticks = 0;
        while (!now.equals(new Along(to, 0)) && ticks < 100_000) {
            final Along next = engine.stepped(now, to, load, false, TICK);
            assertTrue(Math.abs(next.going()) <= 250 + 1e-9 && next.far() >= 0 && next.far() <= engine.most(),
                    next + "");
            assertTrue(Math.abs(next.going() - now.going()) <= 3 * engine.drive().gathers() * TICK,
                    "gently: " + now + ", " + next);
            now = next;
            ticks++;
        }
        return ticks;
    }

    @Test
    void itComesExactlyToWhereItIsToGoAndStandsThere() {
        assertEquals(5_000, car.most());
        assertTrue(ticks(car, 0, 5_000, 0) < 25 / TICK);
        assertTrue(ticks(car, 5_000, 1_234.5, 600) < 25 / TICK);
    }

    @Test
    void theMoreThereIsInItTheMoreSlowlyItStartsUpAndTooMuchItDoesNotLift() {
        final Confined bare = new Confined(new Carriage(20, 400, 0), new Drive(6_000, 150, 400), 420, 1);
        assertTrue(ticks(bare, 0, 400, 150) > ticks(bare, 0, 400, 0));
        assertTrue(bare.carries(150));
        assertFalse(bare.carries(300));
        assertEquals(new Along(0, 0), bare.stepped(new Along(0, 0), 400, 300, false, TICK));
    }

    @Test
    void withSomethingInItsWayItStandsWhereItIs() {
        assertEquals(new Along(700, 0), car.stepped(new Along(700, 250), 5_000, 0, true, TICK));
    }

    @Test
    void aRoundTableComesToItsSpeedMoreSlowlyWithSomebodyAtItsEdge() {
        final Spun table = new Spun(500, 180, 900, 40);
        final double empty = table.stepped(new Swung(), 30, 0, false, TICK).turning();
        assertTrue(empty > table.stepped(new Swung(), 30, 90, false, TICK).turning());
        assertEquals(new Swung(5, 0), table.stepped(new Swung(5, 30), 30, 0, true, TICK));
    }
}
