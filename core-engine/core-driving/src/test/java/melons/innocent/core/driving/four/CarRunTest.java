package melons.innocent.core.driving.four;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Locale;
import melons.innocent.core.driving.Pushed;
import melons.innocent.core.driving.Told;
import melons.innocent.core.step.Explaining;
import melons.innocent.core.tick.Tick;
import org.junit.jupiter.api.Test;

/** The car's engine is quick, and the same run twice comes out the same, tick for tick. */
class CarRunTest {

    private Told told(final Gripped now) {
        final double t = now.going().rolled() / 100;
        return new Told(0.6, t % 300 > 250 ? 0.5 : 0, Math.sin(t / 40));
    }

    @Test
    void theSameRunTwiceGivesTheSameStates() {
        final Drove drove = new Drove(new Car());
        final Gripped set = drove.set(new Hill(0.05, 0.03), 100, 10, new Pushed(0, 2, 0));
        final List<Drove.Ticked> one = drove.driven(set, this::told, 30);
        final List<Drove.Ticked> other = drove.driven(set, this::told, 30);
        assertEquals(one.size(), other.size());
        for (int k = 0; k < one.size(); k++) {
            assertEquals(one.get(k).car(), other.get(k).car(), "tick " + k);
        }
    }

    @Test
    void aStepTakesAFewMicroseconds() {
        final Drove drove = new Drove(new Car());
        final Grip engine = new Grip(new Explaining(false));
        Gripped now = drove.set(new Hill(0.05, 0.03), 100, 10, new Pushed(0, 2, 0));
        Tick tick = new Tick(0, 120);
        final int steps = 200_000;
        long took = 0;
        for (int round = 0; round < 2; round++) {
            now = drove.set(new Hill(0.05, 0.03), 100, 10, new Pushed(0, 2, 0));
            final long began = System.nanoTime();
            for (int k = 0; k < steps; k++) {
                now = engine.simulated(now, tick, List.of(told(now))).state();
                tick = tick.next();
            }
            took = System.nanoTime() - began;
        }
        System.out.println(String.format(Locale.ROOT, "a step of the car's engine: %.2f microseconds", took / 1e3
                / steps));
        assertTrue(took / 1e3 / steps < 50);
    }
}
