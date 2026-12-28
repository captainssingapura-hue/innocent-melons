package melons.innocent.demos.roads.ride;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.List;
import melons.innocent.core.driving.Facts;
import melons.innocent.core.driving.balance.Balance;
import melons.innocent.core.driving.balance.Balanced;
import melons.innocent.core.driving.rider.Rider;
import melons.innocent.core.step.Explaining;
import melons.innocent.core.tick.Tick;
import melons.innocent.glm.running.MotorcycleAlone;
import melons.innocent.sound.core.Tunings;
import melons.innocent.sound.device.Silence;
import org.junit.jupiter.api.Test;

/**
 * The motorcycle's ride sounds bit for bit as it last was meant to: the rider riding the road from its
 * start for ten seconds, every sample heard hashed, against the hash it had before.
 */
class TheRideSoundsAsItDidTest {

    /** The hash of the ride's samples, worked out once a shut throttle no longer made it bang. */
    private static final int BEFORE = -1_164_680_628;

    @Test
    void theRidesSamplesAreBitForBitAsTheyWereBeforeTheCarsWereHeard() {
        final Ridable ridge = new Ridge().road();
        final Stated.Read read = ridge.read();
        final Rider rider = ridge.rider(read);
        final Balance engine = new Balance(new Explaining(false));
        Balanced now = new Balanced(ridge.bike(), read.sampled(), 200, 0, new Geared(), new Facts());
        final Silence silence = new Silence();
        try (Sounding sounding = new Sounding(new MotorcycleAlone().voice().voice(1), now, new Tunings().truly(),
                silence)) {
            for (int s = 0; s < 10 * Ridable.RATE; s++) {
                final Tick tick = new Tick(s, Ridable.RATE);
                now = engine.simulated(now, tick, List.of(rider.told(now))).state();
                sounding.stepped(now, tick);
            }
        }
        final int hash = Arrays.hashCode(silence.heard());
        System.out.println("the ride's samples hash to " + hash);
        assertEquals(BEFORE, hash, "the ride's samples, bit for bit");
    }
}
