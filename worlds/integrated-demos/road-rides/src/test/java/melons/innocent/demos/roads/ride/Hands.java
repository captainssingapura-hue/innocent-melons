package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.space.Vec3;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Hands at the keys of a run of several in a test: so many steps with keys held, a key pressed once, the figure
 * walked to a spot, a machine braked to a stand; each step taken at once, and what was in hand at each kept.
 *
 * @param run     the run
 * @param steered where its steps come from
 * @param inHand  what was in hand after each step taken, in order
 */
record Hands(Together run, Steered steered, List<String> inHand) {

    private static final double STEP = 1.0 / Ridable.RATE;
    /** How far the figure turns in a step at most as it is walked somewhere, in degrees. */
    private static final double TURNS = 6;

    Hands(final Together run, final Steered steered) {
        this(run, steered, new ArrayList<>());
    }

    /** {@code steps} steps with {@code keys} held. */
    Hands held(final int steps, final String... keys) {
        steered.by(step -> new Step(Set.of(keys), List.of(), 0, 0, false, 0, 0, false));
        for (int each = 0; each < steps; each++) {
            taken();
        }
        return this;
    }

    /** A step in which F is pressed once, as the keys have it: the jets asked on, or off. */
    Hands jets() {
        steered.by(step -> new Step(Set.of(), List.of("F"), 0, 0, true, 0, 0, false));
        taken();
        return this;
    }

    /** A step in which {@code key} is pressed once. */
    Hands pressed(final String key) {
        steered.by(step -> new Step(Set.of(), List.of(key), 0, 0, false, 0, 0, false));
        taken();
        return this;
    }

    /** The figure walked, turned toward {@code to} each step, until it is within {@code within}; how many steps. */
    int walked(final Vec3 to, final double within, final int most) {
        int steps = 0;
        while (steps < most && off(to) > within) {
            final Vec3 feet = run.figure().feet();
            final double toward = Math.toDegrees(Math.atan2(to.x() - feet.x(), to.z() - feet.z()));
            final double turn = Math.clamp(Math.IEEEremainder(toward - run.figure().flown().yaw(1), 360), -TURNS,
                    TURNS);
            steered.by(step -> new Step(Set.of("W"), List.of(), turn, 0, false, 0, 0, false));
            taken();
            steps++;
        }
        return steps;
    }

    /** The machine in hand braked until it is all but still; how many steps it took. */
    int stopped(final Mount mount, final int most) {
        int steps = 0;
        while (steps < most && mount.speed() > 10) {
            held(1, "S");
            steps++;
        }
        return steps;
    }

    /** How far the figure's feet are from {@code to}, across and along, in centimetres. */
    double off(final Vec3 to) {
        final Vec3 feet = run.figure().feet();
        return Math.hypot(to.x() - feet.x(), to.z() - feet.z());
    }

    private void taken() {
        run.stepped(STEP);
        inHand.add(run.inHand());
    }
}
