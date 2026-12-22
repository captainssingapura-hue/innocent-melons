package melons.innocent.demos.roads.ride;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.fxsuite.vulkan.bench.play.Step;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import melons.innocent.core.driving.Steering;
import melons.innocent.core.tick.Tick;
import melons.innocent.maps.testroads.TestRoads;
import melons.innocent.road.sections.MapWorks;
import org.junit.jupiter.api.Test;

/**
 * The motorcycle turned from the keys: steered, a key held leans it as far as balances the bend the key asks at its
 * speed, short of all it may lean; told to lean as at first, a key held asks all it may.
 */
class KeysTest {

    private final TestRoads roads = new TestRoads();
    private final MapWorks map = new MapWorks(roads.map());
    private final Riding tour = new Riding(new Ridable(map, roads.tour(map), new Works(roads.works()), 0, 80));

    /** The keys and the machine after D is held a second and a half, having come up to speed by the rider. */
    private Rolling turned(final Keys[] keys) {
        final Rolling rolling = new Rolling(tour, tour.first(4_000));
        long tick = 0;
        for (int k = 0; k < 12 * Ridable.RATE; k++) {
            rolling.stepped(new Keys(0, 0, 0, false, 0, true, false), false, new Tick(tick++, Ridable.RATE));
        }
        final Step held = new Step(Set.of("D"), List.of(), 0, 0, false, 0, 0, false);
        keys[0] = new Keys(0, 0, 0, false, 0, false, false);
        for (int k = 0; k < 1.5 * Ridable.RATE; k++) {
            keys[0] = keys[0].stepped(held, 1.0 / Ridable.RATE, rolling.now());
            rolling.stepped(keys[0], false, new Tick(tick++, Ridable.RATE));
        }
        return rolling;
    }

    @Test
    void steeredAKeyHeldLeansItAsTheBendItAsksWantsAndNotAllItMay() {
        final Keys[] keys = new Keys[1];
        final Rolling rolling = turned(keys);
        final double speed = rolling.now().speed();
        final double leans = rolling.now().leanOnTheRoad();
        System.out.println(String.format(Locale.ROOT, "steered at %.0f km/h, D held 1.5 s: told %.2f of all it may"
                + " lean, leaning %.1f degrees", speed * 3.6, keys[0].steer(), Math.toDegrees(leans)));
        assertEquals(1, keys[0].turned(), 1e-9, "the key is all the way over");
        assertTrue(keys[0].steer() > 0.3 && keys[0].steer() < 0.95, "and asks less than all it may lean");
        // still gathering its lean after a second and a half; settled, it balances the bend (the core holds that)
        final double balanced = new Steering().lean(1, speed);
        assertTrue(rolling.now().own().lean() > 0.6 * balanced && rolling.now().own().lean() < balanced + 0.02);
    }

    @Test
    void toldToLeanAsAtFirstAKeyHeldAsksAllItMay() {
        System.setProperty("ride.control", "lean");
        try {
            final Keys[] keys = new Keys[1];
            turned(keys);
            assertEquals(1, keys[0].steer(), 1e-9);
        } finally {
            System.clearProperty("ride.control");
        }
    }
}
