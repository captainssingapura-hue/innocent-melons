package melons.innocent.demos.roads.ride;

import java.util.List;

import com.example.fxsuite.vulkan.bench.play.Step;
import melons.innocent.core.driving.Easing;
import melons.innocent.core.flying.Asked;
import melons.innocent.core.onboard.Moved;

/**
 * The keys made into how an aircraft that stands in the air is to go: W up and S down; A and D round to its left and
 * its right; the arrows ahead, back and to either side. Each comes on as it is held and goes as it is let go. All let
 * go, it is told to stand still.
 *
 * @param ahead  how fast ahead, of its most
 * @param aside  and to its right
 * @param climbs and up
 * @param turns  and round to its right
 */
record AirKeys(double ahead, double aside, double climbs, double turns) {

    private static final List<String> KEYS = List.of("W", "S", "A", "D", "UP", "DOWN", "LEFT", "RIGHT");

    AirKeys() {
        this(0, 0, 0, 0);
    }

    /** What they come to a step of {@code seconds} on. */
    AirKeys stepped(final Step step, final double seconds) {
        final Easing going = new Easing(0.7, 1.5);
        final Easing turning = new Easing(2.5, 4);
        return new AirKeys(going.eased(ahead, held(step, "DOWN"), held(step, "UP"), seconds), going.eased(aside, held(
                step, "LEFT"), held(step, "RIGHT"), seconds), turning.eased(climbs, held(step, "S"), held(step, "W"),
                        seconds), turning.eased(turns, held(step, "A"), held(step, "D"), seconds));
    }

    /** Whether any of them is held. */
    boolean touched(final Step step) {
        return KEYS.stream().anyMatch(step.held()::contains);
    }

    private boolean held(final Step step, final String key) {
        return step.held().contains(key);
    }

    /** What they do in an aeroplane: up and down, round either way, and by the arrows faster and slower. */
    Moved moved() {
        return new Moved(climbs, Math.clamp(aside + turns, -1, 1), 0, ahead);
    }

    /** What the engine is told. */
    Asked asked() {
        return new Asked(ahead, aside, climbs, turns);
    }
}
