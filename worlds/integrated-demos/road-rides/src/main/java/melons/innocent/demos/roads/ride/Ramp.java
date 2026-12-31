package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.bench.play.Step;
import melons.innocent.core.flying.Flight;

/**
 * What an aeroplane lets down behind, and up over that, for vehicles to be driven in: told by a key or a controller's
 * button to open, and to shut. Standing it is let down to the ground; rolling or flying, no further than level. Too
 * fast
 * for it, it is shut.
 *
 * @param told whether it is to be open
 * @param open how far it is, from nought to one, on the ground
 */
record Ramp(boolean told, double open) {

    /** How long it takes, in seconds, and how far open it is level. */
    private static final double TAKES = 9;
    private static final double LEVEL = 0.65;
    /** Slower than this on its wheels it stands; faster than that nothing may be open, both in metres a second. */
    private static final double STANDS = 0.5;
    private static final double FASTEST = 77;

    /** Shut. */
    Ramp() {
        this(false, 0);
    }

    Ramp stepped(final Step step, final Flight now, final double seconds) {
        final boolean pressed = step.pressed().contains(Flier.HOOK) || step.pressed().contains(Flier.HOOKS);
        final double fast = now.moves().goes().length();
        final boolean next = told != pressed && fast < FASTEST;
        final boolean stands = fast < STANDS && now.rolls().stream().anyMatch(wheel -> wheel.in() > 0);
        final double to = !next ? 0 : stands ? 1 : LEVEL;
        return new Ramp(next, open + Math.clamp(to - open, -seconds / TAKES, seconds / TAKES));
    }

    /** In a word or two. */
    String said() {
        return open == 0 ? "Ramp shut" : told ? open < LEVEL ? "Ramp opening" : "Ramp open" : "Ramp shutting";
    }
}
