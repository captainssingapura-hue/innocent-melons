package melons.innocent.sound.device;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * The cushion between the run and the speakers, worked by hand with no line and no clock: silent until it is as full
 * as it is to hold, then faded in; faded out as it runs dry and silent while it is, then back as it fills; and, the
 * run getting ahead, faded out, what it has too much of let go, faded back in, never holding more than twice its
 * share. Never a step between two samples heard bigger than a fade's step.
 */
class CushionTest {

    private static final int HOLDS = 1_000;
    private static final int FADE = 100;

    @Test
    void itIsSilentUntilFullThenFadesInAndFadesOutAsItRunsDry() {
        final Cushion cushion = new Cushion(HOLDS, FADE);
        cushion.put(ones(600));
        final double[] heard = new double[300];
        cushion.take(heard);
        assertEquals(0, max(heard), "nothing heard before it is full");
        cushion.put(ones(600));
        final double[] more = new double[1_300];
        cushion.take(more);
        assertEquals(0.01, more[0], 1e-12);
        assertEquals(1, more[400], 1e-12);
        assertTrue(steepest(more) <= 1.0 / FADE + 1e-12, "faded in and out, never a jump");
        assertEquals(0, more[more.length - 1], "dry, silent");
        assertEquals(1, cushion.dry());
        cushion.put(ones(500));
        final double[] waiting = new double[100];
        cushion.take(waiting);
        assertEquals(0, max(waiting), "after running dry, it waits to be full again");
    }

    @Test
    void theRunGettingAheadIsFadedOutLetGoOfAndFadedBackInNeverHoldingWithoutBound() {
        final Cushion cushion = new Cushion(HOLDS, FADE);
        cushion.put(ones(1_000));
        final double[] heard = new double[20_000];
        for (int i = 0; i < 20; i++) {
            cushion.put(ones(1_000));
            cushion.put(ones(300));
            assertTrue(cushion.waiting() <= 2 * HOLDS, "never more than twice its share");
            final double[] piece = new double[1_000];
            cushion.take(piece);
            System.arraycopy(piece, 0, heard, i * 1_000, 1_000);
        }
        assertTrue(cushion.dropped() > 0, "what was too much let go");
        assertTrue(steepest(heard) <= 1.0 / FADE + 1e-12, "faded each time, never a jump");
        assertTrue(cushion.waiting() <= 2 * HOLDS);
    }

    private double[] ones(final int n) {
        final double[] out = new double[n];
        java.util.Arrays.fill(out, 1);
        return out;
    }

    private double max(final double[] s) {
        double most = 0;
        for (final double x : s) {
            most = Math.max(most, Math.abs(x));
        }
        return most;
    }

    private double steepest(final double[] s) {
        double most = 0;
        for (int i = 1; i < s.length; i++) {
            most = Math.max(most, Math.abs(s[i] - s[i - 1]));
        }
        return most;
    }
}
