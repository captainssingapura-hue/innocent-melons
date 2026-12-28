package melons.innocent.demos.roads.ride;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.fxsuite.vulkan.bench.play.Step;
import java.util.List;
import java.util.Locale;
import java.util.NavigableMap;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Stream;
import melons.innocent.core.driving.Course;
import melons.innocent.core.driving.Facts;
import melons.innocent.core.driving.Lie;
import melons.innocent.core.driving.four.Grip;
import melons.innocent.core.driving.four.Gripped;
import melons.innocent.core.driving.four.Held;
import melons.innocent.core.tick.Tick;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Braked with a steering key held, a vehicle turns as tightly as it does rolling as fast, tighter and tighter as it
 * slows. It once turned little more than half as tightly, its brakes having taken what its back tyres held.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class BrakesInTurnTest {

    private static final double SECONDS = 1.0 / Ridable.RATE;
    private static final double KMH = 3.6;
    private static final double FROM = 80 / KMH;

    /** Level ground with no edge near. */
    private record Field() implements Course {

        @Override
        public double length() {
            return 1e6;
        }

        @Override
        public Lie at(final double along) {
            return new Lie(0, along, 0, 0, 0, 0, 0, 1e5, 1e5);
        }
    }

    private Stream<CarOnRoad> vehicles() {
        return Stream.of(new Tractor(), new GlmCar(false), new GlmCar(true));
    }

    /** How sharply it bends at each speed it comes to from {@code speed}, one over metres, {@code held} held. */
    private NavigableMap<Double, Double> bends(final CarOnRoad of, final double speed, final double seconds,
                                               final String... held) {
        final Held set = new Held(1_000, 0);
        final Course field = new Field();
        Gripped now = new Gripped(of.car(), field, set.going(field, speed, 0), of.drive(), new Facts(), set);
        CarKeys keys = new CarKeys();
        final NavigableMap<Double, Double> all = new TreeMap<>();
        for (int k = 0; k < seconds / SECONDS && now.speed() > 1; k++) {
            keys = keys.stepped(new Step(Set.of(held), List.of(), 0, 0, false, 0, 0, false), SECONDS, now);
            now = new Grip().simulated(now, new Tick(k, Ridable.RATE), List.of(keys.told())).state();
            all.put(now.speed(), now.own().yaw() / now.speed());
        }
        return all;
    }

    @ParameterizedTest
    @MethodSource("vehicles")
    void brakedItTurnsAsTightlyAsRollingAsFast(final CarOnRoad vehicle) {
        final NavigableMap<Double, Double> braked = bends(vehicle, FROM, 10, "S", "D");
        double before = 0;
        for (final double speed : new double[] {60, 50, 40, 30, 22}) {
            final double bend = braked.ceilingEntry(speed / KMH).getValue();
            final double rolling = bends(vehicle, speed / KMH + 1, 1.5, "D").ceilingEntry(speed / KMH).getValue();
            System.out.println(String.format(Locale.ROOT, "%.0f kg at %.0f km/h: a bend of %.0f m braked, %.0f m"
                    + " rolling", vehicle.car().mass(), speed, 1 / bend, 1 / rolling));
            assertTrue(bend > 0.8 * rolling, speed + ": " + 1 / bend + " m, rolling " + 1 / rolling);
            assertTrue(bend > 1.2 * before, "tighter as it slows");
            before = bend;
        }
    }

    /** Never on harder than the pedal is, no less for a car not steered, and never all at once less for one that is. */
    @Test
    void theLessItIsSteeredTheMoreTheyAreItsDrivers() {
        vehicles().forEach(vehicle -> {
            final BrakesInTurn brakes = new BrakesInTurn(vehicle.car(), 9.81);
            for (final double pedal : new double[] {0, 0.3, 1}) {
                double last = brakes.on(pedal, 0);
                assertEquals(pedal, last);
                for (double across = 0.02; across < 5.4; across += 0.02) {
                    final double on = brakes.on(pedal, across);
                    assertTrue(on <= last + 1e-3 && on > last - 0.02 && on >= 0, across + ": " + on);
                    last = on;
                }
                assertTrue(last >= 0.2 * pedal, "still braked: " + last);
            }
        });
    }
}
