package melons.innocent.core.driving.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import melons.innocent.core.driving.Steering;
import melons.innocent.core.driving.Told;
import melons.innocent.core.step.Explaining;
import melons.innocent.core.tick.Tick;
import org.junit.jupiter.api.Test;

/**
 * A motorcycle steered by two keys ({@link Steering}): a key held is a bend that pulls across what the key asks at
 * that speed, the machine leaning as that pull wants; gentler the faster; a tap a gentle bend; let go, upright again.
 */
class SteeredByKeysTest {

    private static final double G = 9.81;

    /** Its states with the right key held {@code held} seconds and then let go, {@code seconds} in all. */
    private List<Balanced> keyed(final double speed, final double held, final double seconds) {
        final Steering steering = new Steering();
        final Trial trial = new Trial(120);
        final Balance engine = new Balance(new Explaining(false));
        Balanced now = trial.ridden(speed, new Told(0, 0, 0), 1.0 / 120).getLast();
        final List<Balanced> states = new ArrayList<>();
        double turned = 0;
        Tick tick = new Tick(1, 120);
        for (int k = 0; k < Math.round(seconds * 120); k++) {
            turned = steering.turned(turned, false, k < held * 120, now.speed(), 1.0 / 120);
            final double most = now.bike().most(now.speed(), G);
            final Told told = new Told(0, 0, steering.told(turned, now.speed(), most, Math.atan(now.lie().tilt())));
            now = engine.simulated(now, tick, List.of(told)).state();
            states.add(now);
            tick = tick.next();
        }
        return states;
    }

    @Test
    void aKeyHeldIsABendThatPullsWhatTheKeyAsksAndTheLeanMatchesIt() {
        for (final double speed : new double[] {12, 20, 28, 40}) {
            final Balanced settled = keyed(speed, 6, 6).getLast();
            final double pulls = settled.speed() * settled.own().yaw() / G;
            final double asks = new Steering().asks(settled.speed());
            System.out.println(String.format(Locale.ROOT, "%4.0f km/h, a key held: leans %4.1f degrees, pulls %.2f g"
                    + " across (asked %.2f), a bend of %4.0f m", speed * 3.6, Math.toDegrees(settled.own().lean()),
                    pulls, asks, settled.speed() / settled.own().yaw()));
            assertEquals(asks, pulls, 0.03, "the bend pulls what the key asks");
            assertEquals(Math.atan(asks), settled.own().lean(), Math.toRadians(1.5), "and the lean matches");
            assertTrue(settled.own().lean() < 0.9 * settled.bike().most(settled.speed(), G), "short of all it may");
        }
    }

    @Test
    void theFasterItGoesTheGentlerAKeyIsAndTheLongerItTakes() {
        final Steering steering = new Steering();
        assertTrue(steering.asks(40) < steering.asks(10));
        assertTrue(steering.turnIn(40) > steering.turnIn(10));
    }

    @Test
    void aKeyTappedIsAGentleBendAndLetGoItComesUprightAgain() {
        final List<Balanced> states = keyed(25, 0.15, 5);
        double most = 0;
        for (final Balanced one : states) {
            most = Math.max(most, Math.abs(one.own().lean()));
        }
        System.out.println(String.format(Locale.ROOT, "90 km/h, a key tapped for 0.15 s: leans %.1f degrees at most",
                Math.toDegrees(most)));
        assertTrue(most > Math.toRadians(0.5) && most < Math.toRadians(8), "a gentle bend");
        assertEquals(0, states.getLast().own().lean(), Math.toRadians(0.2), "upright again");
    }
}
