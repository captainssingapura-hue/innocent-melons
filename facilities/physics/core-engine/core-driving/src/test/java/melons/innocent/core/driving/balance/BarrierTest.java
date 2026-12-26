package melons.innocent.core.driving.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Locale;
import melons.innocent.core.driving.Facts;
import melons.innocent.core.driving.Pushed;
import melons.innocent.core.driving.Straight;
import melons.innocent.core.driving.Told;
import melons.innocent.core.step.Explaining;
import melons.innocent.core.step.Said;
import melons.innocent.core.tick.Tick;
import org.junit.jupiter.api.Test;

/**
 * A motorcycle sent at the edge of its road at 30, 80 and 150 km an hour, square on and glancing: it never goes
 * beyond it, is never stopped dead by a glance, and is never faster for touching it.
 */
class BarrierTest {

    private static final double HALF = 3.5;

    @Test
    void comingAtTheEdgeSquareOnOrGlancingItIsKeptWithinItAndNeverSpedUp() {
        for (final double kmh : new double[] {30, 80, 150}) {
            for (final double degrees : new double[] {90, 30, 10, 3}) {
                for (final int side : new int[] {-1, 1}) {
                    sent(kmh, side * degrees);
                }
            }
        }
    }

    private void sent(final double kmh, final double degrees) {
        final Bike bike = new Bike();
        final Straight road = new Straight(HALF);
        final double speed = kmh / 3.6;
        final Leant set = new Leant(100, 0, Math.toRadians(degrees), 0, 0, 0, 0);
        Balanced now = new Balanced(bike, road, set.going(road, speed, 0), new Pushed(), new Facts(), set);
        final Balance engine = new Balance(new Explaining(true));
        Tick tick = new Tick(0, 120);
        double after = -1;
        for (int k = 0; k < 1_800; k++) {
            final double before = now.speed();
            final var next = engine.simulated(now, tick, List.of(new Told()));
            now = next.state();
            assertTrue(Math.abs(now.own().aside()) <= HALF - bike.reach() + 1e-9, "beyond the edge");
            assertTrue(now.speed() <= before + 1e-9, "faster for touching the edge");
            for (final Said said : next.said()) {
                if (after < 0 && said instanceof Met met) {
                    after = met.after();
                    assertEquals(degrees > 0, met.right());
                }
            }
            tick = tick.next();
        }
        System.out.println(String.format(Locale.ROOT, "%5.0f km/h at %5.0f degrees: %6.1f km/h along it after",
                kmh, degrees, after * 3.6));
        assertTrue(after >= 0, "it never came to the edge");
        if (Math.abs(degrees) < 45) {
            assertTrue(after > 0.5 * speed, "stopped dead by a glance at " + degrees + " degrees");
        }
    }
}
