package melons.innocent.core.driving.four;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Locale;
import java.util.function.ToDoubleFunction;
import melons.innocent.core.driving.Open;
import melons.innocent.core.driving.Told;
import org.junit.jupiter.api.Test;

/**
 * A car's body on its springs: it settles at the roll and the pitch its stiffness gives for the forces on it, out of a
 * bend, nose down braking, squatting up a hill and leaning to the low side of a road falling across, overshooting
 * little on the way.
 */
class BodyTest {

    private final Car car = new Car();
    private final Drove drove = new Drove(car);

    /** How far beyond where it settles {@code angle} went, as a share of that. */
    private double overshoot(final List<Drove.Ticked> ticks, final ToDoubleFunction<Why.Worked> angle) {
        final double settled = angle.applyAsDouble(ticks.getLast().why());
        double most = 0;
        for (final Drove.Ticked tick : ticks) {
            most = Math.max(most, angle.applyAsDouble(tick.why()) / settled);
        }
        return most - 1;
    }

    @Test
    void inABendItRollsOutOfItAsItsRollStiffnessSays() {
        final List<Drove.Ticked> ticks = drove.driven(new Open(), 20, new Told(0, 0, 0.8), 5);
        final Why.Worked why = ticks.getLast().why();
        final double expected = -car.mass() * why.across() * car.high() / car.roll();
        System.out.println(String.format(Locale.ROOT, "%.2f g across: rolls %.2f degrees (%.2f a g), %.0f%% over on"
                + " the way", why.across() / Drove.G, Math.toDegrees(why.roll()), Math.toDegrees(why.roll())
                / (why.across() / Drove.G), 100 * overshoot(ticks, Why.Worked::roll)));
        assertTrue(why.roll() < 0, "turning right, it leans out to the left");
        assertEquals(expected, why.roll(), 0.01 * Math.abs(expected));
        assertTrue(overshoot(ticks, Why.Worked::roll) < 0.2, "no wild overshoot");
    }

    @Test
    void brakingItDivesAndUpAHillItSquats() {
        final List<Drove.Ticked> ticks = drove.driven(new Open(), 30, new Told(0, 0.6, 0), 2);
        final Why.Worked braked = ticks.getLast().why();
        final double dives = car.mass() * braked.ahead() * car.high() / car.pitch();
        System.out.println(String.format(Locale.ROOT, "braking at %.2f g: pitches %.2f degrees, %.0f%% over on the way",
                -braked.ahead() / Drove.G, Math.toDegrees(braked.pitch()), 100 * overshoot(ticks,
                        Why.Worked::pitch)));
        assertTrue(braked.pitch() < 0, "nose down");
        assertEquals(dives, braked.pitch(), 0.01 * Math.abs(dives));
        assertTrue(overshoot(ticks, Why.Worked::pitch) < 0.2, "no wild overshoot");
        final Why.Worked hill = drove.driven(new Hill(0.2, 0), 0, new Told(0, 1, 0), 3).getLast().why();
        final double squats = car.mass() * Drove.G * Math.sin(Math.atan(0.2)) * car.high() / car.pitch();
        System.out.println(String.format(Locale.ROOT, "held on a 20%% hill: pitches %.2f degrees from the road",
                Math.toDegrees(hill.pitch())));
        assertEquals(squats, hill.pitch(), 0.01 * squats);
        final Why.Worked tilted = drove.driven(new Hill(0, 0.1), 0, new Told(), 3).getLast().why();
        System.out.println(String.format(Locale.ROOT, "standing on a road falling 0.1 to the right: rolls %.2f"
                + " degrees, to the right", Math.toDegrees(tilted.roll())));
        assertTrue(tilted.roll() > 0, "it leans to the low side");
    }
}
