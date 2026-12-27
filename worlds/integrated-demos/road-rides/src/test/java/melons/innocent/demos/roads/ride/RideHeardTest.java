package melons.innocent.demos.roads.ride;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Locale;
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
 * The ride heard with no window and no speakers: the rider riding the road from its start for twenty seconds, a step
 * of the engine's sound to each step of the ride, exactly 400 samples to a step, within full scale and not silent.
 */
class RideHeardTest {

    @Test
    void eachStepOfTheRideMakesExactlyFourHundredSamples() {
        final Ridable ridge = new Ridge().road();
        final Stated.Read read = ridge.read();
        final Rider rider = ridge.rider(read);
        final Balance engine = new Balance(new Explaining(false));
        Balanced now = new Balanced(ridge.bike(), read.sampled(), 200, 0, new Geared(), new Facts());
        final Silence silence = new Silence();
        final int steps = 20 * Ridable.RATE;
        try (Sounding sounding = new Sounding(new MotorcycleAlone().voice().voice(1), now, new Tunings().truly(),
                silence)) {
            for (int s = 0; s < steps; s++) {
                final Tick tick = new Tick(s, Ridable.RATE);
                now = engine.simulated(now, tick, List.of(rider.told(now))).state();
                sounding.stepped(now, tick);
            }
            assertEquals(400L * steps, sounding.samples());
        }
        final double[] heard = silence.heard();
        double most = 0;
        double sum = 0;
        for (final double x : heard) {
            most = Math.max(most, Math.abs(x));
            sum += x * x;
        }
        System.out.println(String.format(Locale.ROOT, "%d steps of the ride, %d samples; at %.0f km/h in gear %s at"
                + " %.0f rpm after 20 s; loudest %.3f, level %.3f", steps, heard.length, now.speed() * 3.6,
                now.drive().gear(), now.drive().rpm(), most, Math.sqrt(sum / heard.length)));
        assertEquals(400 * steps, heard.length);
        assertTrue(most <= 1 && most > 0.05, "heard, within full scale");
    }
}
