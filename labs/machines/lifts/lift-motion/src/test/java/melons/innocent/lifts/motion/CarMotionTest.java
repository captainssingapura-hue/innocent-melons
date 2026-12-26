package melons.innocent.lifts.motion;

import melons.innocent.core.mechanism.Carriage;
import melons.innocent.core.mechanism.Drive;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.OptionalInt;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A car moved with numbers alone: its runs, its doors, and that nothing it is told makes it unsafe. */
class CarMotionTest {

    private static final double TICK = 1.0 / 120;
    private final CarMotion motion = new CarMotion(new Carriage(255, 1_900, 3_000), new Drive(60_000, 800, 100), 120,
            28_255, List.of(0.0, 465.0, 930.0, 14_000.0, 28_000.0), 2_200, 1.8, 4);

    private Wanted to(final int at) {
        return new Wanted(OptionalInt.of(at), false, 0, false, false);
    }

    @Test
    void aRunIsEvenAndGentleAndEndsJustWhereItIsTo() {
        for (final double far : new double[] {1, 30, 465, 2_000, 28_000}) {
            final Run run = new Run(1_000, 1_000 - far, 800, 100, 120);
            assertEquals(1_000 - far, run.at(run.seconds() + 1));
            assertEquals(1_000 - far, run.at(run.seconds() - 1e-6), 1e-4);
            assertEquals(1_000 - far / 2, run.at(run.seconds() / 2), 1e-6, "half way at half time");
            double before = 1_000;
            double going = 0;
            double gathers = 0;
            for (double t = TICK; t < run.seconds(); t += TICK) {
                final double now = run.at(t);
                final double goes = (before - now) / TICK;
                final double gathered = (goes - going) / TICK;
                assertTrue(goes > -1e-6 && goes <= 800 + 1e-6, far + " at " + t + ": " + goes);
                assertTrue(Math.abs(gathered) < 100.1, far + " at " + t + ": " + gathered);
                assertTrue(Math.abs(gathered - gathers) / TICK < 121, far + " at " + t);
                before = now;
                going = goes;
                gathers = gathered;
            }
        }
    }

    @Test
    void theMoreThereIsInItTheLongerItTakesWhereItsMotorIsWeak() {
        final CarMotion weak = new CarMotion(new Carriage(255, 1_900, 1_900), new Drive(13_500, 800, 100), 120, 28_255,
                motion.landings(), 2_200, 1.8, 4);
        assertTrue(ticks(weak, 1_000) > ticks(weak, 0));
    }

    private int ticks(final CarMotion by, final double load) {
        Going now = new Going.Standing(0);
        int ticks = 0;
        do {
            now = by.stepped(now, new Wanted(OptionalInt.of(4), false, load, false, false), TICK);
            ticks++;
        } while (now instanceof Going.Running);
        assertEquals(new Going.Standing(4, 0, false, 0), now);
        return ticks;
    }

    @Test
    void itsDoorsOpenAWhileAndOpenAgainForWhateverIsBetweenThem() {
        Going now = new Going.Standing(1, 0, false, 0);
        int ticks = 0;
        while (!now.equals(new Going.Standing(1))) {
            now = motion.stepped(now, to(2), TICK);
            ticks++;
            assertTrue(now instanceof Going.Standing, "its doors shut first");
        }
        assertEquals(1.8 + 4 + 1.8, ticks * TICK, 0.05);
        final Going shutting = new Going.Standing(1, 0.5, true, 0);
        assertTrue(((Going.Standing) motion.stepped(shutting, new Wanted(OptionalInt.empty(), false, 0, false, true),
                TICK)).open() > 0.5);
        final Going full = motion.stepped(new Going.Standing(1), new Wanted(OptionalInt.of(3), false, 2_500, false,
                false), TICK);
        assertTrue(((Going.Standing) full).open() > 0, "too much in it, it opens and does not go");
    }

    @Test
    void whateverItIsToldItGoesOnlyWithItsDoorsShutAndStaysInItsShaft() {
        final Random chance = new Random(27);
        Going now = new Going.Standing(0);
        double far = 0;
        for (int tick = 0; tick < 300_000; tick++) {
            final Going next = motion.stepped(now, new Wanted(chance.nextInt(3) == 0 ? OptionalInt.empty()
                    : OptionalInt.of(chance.nextInt(5)), chance.nextInt(900) == 0, chance.nextInt(2_600),
                    chance.nextInt(500) == 0, chance.nextInt(400) == 0), TICK);
            final double on = motion.far(next, TICK);
            assertTrue(on >= -1e-9 && on <= 28_000 + 1e-9);
            if (next instanceof Going.Standing standing && standing.open() > 0) {
                assertEquals(motion.landings().get(standing.at()), on, 1e-9);
                assertEquals(far, on, 0.2, "it has not moved with them open");
            }
            assertTrue(Math.abs(on - far) <= 800 * TICK + 1e-6);
            now = next;
            far = on;
        }
    }
}
