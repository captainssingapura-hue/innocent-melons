package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.bench.play.Step;
import java.util.List;
import melons.innocent.core.flying.Asked;
import melons.innocent.core.flying.Helped;

/**
 * Who flies an aircraft: whoever touched what they fly it by last, the keys or a controller. Either takes it from the
 * other as soon as it is touched; let go, it is still theirs.
 *
 * @param keys   what the keys have come to
 * @param sticks what the controller asks
 * @param pad    whether it is flown by that
 * @param helped how much is done for whoever flies it
 */
record Flier(AirKeys keys, Asked sticks, boolean pad, Helped helped) {

    private static final List<String> KEYS = List.of("W", "S", "A", "D", "UP", "DOWN", "LEFT", "RIGHT");

    /** By the keys, none held. */
    Flier() {
        this(new AirKeys(), new Asked(), false, new Helped());
    }

    /** As a step of {@code seconds} has it. */
    Flier stepped(final Step step, final double seconds) {
        final Asked asks = new AirSticks(step).asked();
        final boolean typed = KEYS.stream().anyMatch(step.held()::contains);
        final boolean now = !typed && (pad || !asks.equals(new Asked()));
        return new Flier(keys.stepped(step, seconds), asks, now, new Help(step).helped(now));
    }

    /** What the engine is told. */
    Asked asked() {
        return pad ? sticks : keys.asked();
    }

    /** Who that is, in words. */
    String said() {
        return pad ? "Flown by the controller" : "Flown by the keys";
    }
}
