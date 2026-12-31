package melons.innocent.vehicles.driven;

import melons.innocent.core.flying.Switched;
import melons.innocent.core.vehicles.Electric;
import melons.innocent.powertrain.mocks.UsualUnit;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** An engine, a generator and a battery feeding an aircraft's motors. */
class GeneratingTest {

    private static final double STEP = 1.0 / 480;
    private static final double HOVERS = 47_000;

    private final Electric by = new Electric(7.2e6, 52_000, 90_000, 15_000, 0.94, 0.93, 22);
    private final Generating full = new Generating(UsualUnit.MULTICOPTER.unit().engine().motor(), by);

    private Generating after(final Generating from, final double watts, final double seconds) {
        Generating now = from;
        for (int k = 0; k < Math.round(seconds / STEP); k++) {
            now = now.given(watts, STEP);
        }
        return now;
    }

    @Test
    void theEngineComesUpBehindWhatIsAskedAndTheBatteryIsFilledAgain() {
        final Generating first = after(full, HOVERS, 0.3);
        assertTrue(first.gives() < 0.5 * first.draws(), "the battery gives most of it at once");
        final Generating later = after(first, HOVERS, 90);
        assertTrue(later.gives() >= 0.99 * later.draws(), () -> later.gives() + " W for " + later.draws());
        assertTrue(later.share() > 0.98 && later.share() >= first.share() - 0.02, () -> "full to " + later.share());
    }

    /** What the generator has given and what the motors have drawn is what is in the battery, less some lost in it. */
    @Test
    void theChargeAddsUp() {
        Generating now = full.with(0.5 * by.holds(), by.fuel());
        double over = 0;
        double lost = 0;
        for (int k = 0; k < 40 / STEP; k++) {
            now = now.given(k % 4_800 < 2_400 ? 80_000 : 20_000, STEP);
            final double more = (now.gives() - now.draws()) * STEP;
            over += more;
            lost += 0.05 * Math.max(0, more);
        }
        final double gained = now.charge() - 0.5 * by.holds();
        assertTrue(gained <= over + 1 && gained >= over - lost - 1, gained + " J of " + over);
    }

    @Test
    void itsEngineFailedTheBatteryLastsAboutTwoMinutes() {
        final Generating failed = after(after(full, HOVERS, 20), HOVERS, 0).switched(new Switched(false));
        final Generating later = after(failed, HOVERS, 100);
        assertFalse(later.runs());
        assertEquals(0, later.stood().engine().revs(), 1);
        assertTrue(later.steady() >= HOVERS, "it stands in the air yet");
        assertEquals(40, later.lasts(), 10);
        assertEquals(0, after(later, HOVERS, 60).most(), 1);
    }

    @Test
    void startedAgainItRunsAndCharges() {
        final Generating stopped = after(full.with(0.4 * by.holds(), by.fuel()).switched(new Switched(false)), 0, 10);
        assertFalse(stopped.runs());
        final Generating again = after(stopped.switched(new Switched(true)), HOVERS, 20);
        assertTrue(again.runs() && again.gives() > again.draws());
    }

    @Test
    void standingItIdles() {
        final Generating idling = after(full, 0, 10);
        assertEquals(full.motor().idle(), idling.rpm(), 0.1 * full.motor().idle());
    }

    @Test
    void itBurnsWhatSuchAnEngineDoesAndWithNoneLeftStops() {
        final double burnt = full.fuel() - after(full, HOVERS, 60).fuel();
        assertTrue(burnt * 60 > 12 && burnt * 60 < 22, () -> burnt * 60 + " kg an hour");
        assertFalse(after(full.with(by.holds(), 0.01), HOVERS, 10).runs());
    }
}
