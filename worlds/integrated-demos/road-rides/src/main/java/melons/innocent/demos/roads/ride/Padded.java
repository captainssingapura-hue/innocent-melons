package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.bench.play.Step;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

/**
 * A step with a controller in hand, as the figure on foot is told it, which knows only keys and the mouse: walked by
 * the left stick and turned by the right; A jumps, Y puts its jets on or off, and the right stick pressed puts the
 * camera behind it again.
 *
 * @param step the step
 */
record Padded(Step step) {

    /** How far a stick is pushed for the figure to walk that way. */
    private static final double PUSHED = 0.35;
    /** How far it turns, and looks up or down, in a step, a stick pushed all the way, in degrees. */
    private static final double TURNS = 1.5;
    private static final double TILTS = 0.8;

    /** The same in keys. */
    Step keyed() {
        final Set<String> held = new HashSet<>(step.held());
        key(held, "W", step.sticks().leftUp());
        key(held, "S", -step.sticks().leftUp());
        key(held, "D", step.sticks().leftAcross());
        key(held, "A", -step.sticks().leftAcross());
        if (held.contains("PAD-A")) {
            held.add("SPACE");
        }
        final boolean jets = step.pressed().contains("PAD-Y");
        final List<String> pressed = Stream.concat(step.pressed().stream(), jets ? Stream.of("F") : Stream.empty())
                .toList();
        return new Step(held, pressed, step.turn() + TURNS * step.sticks().rightAcross(), step.tilt() + TILTS * step
                .sticks().rightUp(), step.flies() || jets, step.circling(), step.scrolled(), step.behind() || pressed
                        .contains("PAD-RIGHT_STICK"), step.sticks());
    }

    private void key(final Set<String> held, final String key, final double pushed) {
        if (pushed > PUSHED) {
            held.add(key);
        }
    }
}
