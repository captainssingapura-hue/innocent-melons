package melons.innocent.demos.roads.ride;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.fxsuite.vulkan.bench.play.Step;
import java.util.List;
import java.util.Set;
import melons.innocent.core.driving.four.Grip;
import melons.innocent.core.driving.four.Gripped;
import melons.innocent.core.tick.Tick;
import org.junit.jupiter.api.Test;

/**
 * The car's front wheels as they are drawn: turned as its driver steers and by nothing else, at a stand too, and the
 * less the faster it goes.
 */
class CarSteeredTest {

    private static final double SECONDS = 1.0 / Ridable.RATE;

    private final Grip engine = new Grip();
    private Gripped now = new CarRiding(new Ridge().road()).first(100);
    private CarKeys keys = new CarKeys();
    private long count;

    /** {@code seconds} with {@code held} held; the furthest its wheels were turned, to either side. */
    private double driven(final double seconds, final String... held) {
        double most = 0;
        for (int each = 0; each < seconds * Ridable.RATE; each++) {
            keys = keys.stepped(new Step(Set.of(held), List.of(), 0, 0, false, 0, 0, false), SECONDS, now);
            now = engine.simulated(now, new Tick(count++, Ridable.RATE), List.of(keys.told())).state();
            most = Math.max(most, Math.abs(pointed()));
        }
        return most;
    }

    private double pointed() {
        return new CarBlended(now, now, keys, keys).shown(1).steer();
    }

    @Test
    void notSteeredTheyStayStraightWhateverTheRoadDoesBrakedToAStandToo() {
        assertEquals(0, driven(8, "W"), 1e-9);
        assertEquals(0, driven(7, "S"), 1e-9);
        assertEquals(0, now.speed(), 1e-9, "at a stand");
    }

    @Test
    void theyTurnAtAStandAndLessTheFasterItGoes() {
        driven(1, "D");
        final double standing = pointed();
        assertTrue(standing > 15 && standing <= Math.toDegrees(now.car().lock()), "standing, to the right " + standing);
        driven(1, "A");
        assertTrue(pointed() < -15 && pointed() >= -Math.toDegrees(now.car().lock()) - 1e-9, "left " + pointed());
        driven(6, "W");
        final double fast = driven(0.8, "W", "D");
        assertTrue(fast > 0.2 && fast < 4, "at " + now.speed() + " m/s, " + fast);
    }
}
