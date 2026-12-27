package melons.innocent.extended.running;

import melons.innocent.powertrain.running.Motor;
import melons.innocent.powertrain.running.Pulling;
import melons.innocent.powertrain.running.Retarder;
import melons.innocent.powertrain.running.Starter;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** An engine on the test stand: what the stand reads is what the engine makes, pulling, dragging and braked. */
class EngineStandTest {

    private static final double STEP = 1.0 / 120;
    private final Motor motor = new Motor("one", new Pulling(List.of(new Pulling.At(600, 1_400),
            new Pulling.At(1_000, 2_500), new Pulling.At(1_400, 2_500), new Pulling.At(2_100, 1_150))), 600, 2_100, 110,
            0.07, 4, new Starter(380, 200, 150));
    private final EngineStand stand = new EngineStand(motor, Optional.of(new Retarder(new Pulling(List.of(
            new Pulling.At(900, 300), new Pulling.At(2_100, 800))), 900)));

    private Stood run(final Stood from, final StandAsked asked, final double seconds) {
        Stood now = from;
        for (int k = 0; k < Math.round(seconds / STEP); k++) {
            now = stand.stepped(now, asked, STEP);
        }
        return now;
    }

    private Stood idling() {
        return run(new Stood(), new StandAsked(true, 0, 0, new StandLoad()), 4);
    }

    private StandLoad held(final double revs) {
        return new StandLoad(StandLoad.Way.HELD, revs);
    }

    @Test
    void itStartsIdlesAndStops() {
        assertTrue(idling().engine().fires());
        assertEquals(600, idling().engine().revs(), 5);
        assertEquals(0, idling().taken());
        final Stood off = run(idling(), new StandAsked(), 10);
        assertFalse(off.engine().fires());
        assertEquals(0, off.engine().revs());
    }

    @Test
    void heldItReadsWhatItIsSaidToPull() {
        for (final double revs : new double[] {800, 1_200, 1_700, 2_000}) {
            final Stood now = run(idling(), new StandAsked(true, 1, 0, held(revs)), 4);
            assertEquals(revs, now.engine().revs(), 1e-6);
            assertEquals(motor.pulling().pull(revs), now.taken(), 1e-6);
            assertEquals(now.taken() * revs * Math.PI / 30 / 1_000, now.kilowatts(), 1e-6);
            assertEquals(1, now.engine().works(), 1e-9);
        }
    }

    /** Its throttle shut, the stand turns it: against its own drag, and against its brake too, half on and all on. */
    @Test
    void turnedItReadsItsDragAndItsBrake() {
        assertEquals(-motor.drag(1_500), run(idling(), new StandAsked(true, 0, 0, held(1_500)), 4).taken(), 1e-6);
        assertEquals(-motor.drag(1_500) - 275, run(idling(), new StandAsked(true, 0, 0.5, held(1_500)), 4).taken(),
                1e-6);
        assertEquals(-motor.drag(1_500) - 550, run(idling(), new StandAsked(true, 0, 1, held(1_500)), 4).taken(),
                1e-6);
        assertEquals(0, run(idling(), new StandAsked(true, 0.3, 1, held(1_500)), 4).braking(), "not under throttle");
        assertEquals(0, run(idling(), new StandAsked(true, 0, 1, held(700)), 4).braking(), "nor so slow");
    }

    /** A water brake lets it settle where what it makes is what that takes, and further on with less of it. */
    @Test
    void againstAWaterBrakeItSettles() {
        final Stood hard = run(idling(), new StandAsked(true, 1, 0, new StandLoad(StandLoad.Way.WATER, 5_000)), 20);
        assertEquals(hard.makes(), hard.taken(), 1);
        assertEquals(5_000 * Math.pow(hard.engine().revs() / 2_100, 2), hard.taken(), 1);
        final Stood light = run(idling(), new StandAsked(true, 1, 0, new StandLoad(StandLoad.Way.WATER, 2_500)), 20);
        assertTrue(light.engine().revs() > hard.engine().revs() + 100);
    }

    @Test
    void freeItIsKeptToItsLimitAndItsCrankTurnsAsFastAsItSays() {
        final Stood free = run(idling(), new StandAsked(true, 1, 0, new StandLoad()), 4);
        assertEquals(2_100, free.engine().revs(), 60);
        final Stood at = run(idling(), new StandAsked(true, 0.5, 0, held(1_000)), 4);
        assertEquals(6 * 1_000, run(at, new StandAsked(true, 0.5, 0, held(1_000)), 1).turned() - at.turned(), 1e-6);
    }
}
