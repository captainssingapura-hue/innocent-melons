package com.example.fxsuite.vulkan.onfoot;

import melons.innocent.core.walk.Wish;

import java.util.List;
import java.util.Set;

/**
 * Keys turned into what a walker is asked: the one place it is done, outside the core, which never sees a key. W
 * and S are ahead and back, A and D aside; it runs unless Shift is held, as the walks' avatar always has; and while
 * Space is down a jump is asked, which the walker gathers until the key is let go. Its jets are turned on and off
 * by the step's own word for that, which is F; flying, Space climbs and Control sinks, and Shift with an arrow
 * shifts a gear.
 *
 * @param held    the keys held at a step
 * @param pressed the keys pressed at it
 */
public record Keyed(Set<String> held, List<String> pressed) {

    /** What a walker is asked at this step, turning so many degrees toward the right, and nothing of its jets. */
    public Wish wish(final double turn) {
        return wish(turn, false);
    }

    /**
     * The same, its jets turned on or off where {@code flies}; flying, Space climbs and Control sinks, and Shift
     * with the up or the down arrow shifts its jets a gear.
     */
    public Wish wish(final double turn, final boolean flies) {
        final boolean shifting = held.contains("SHIFT");
        return new Wish((held.contains("W") ? 1 : 0) - (held.contains("S") ? 1 : 0),
                (held.contains("D") ? 1 : 0) - (held.contains("A") ? 1 : 0), turn, !shifting,
                held.contains("SPACE") || pressed.contains("SPACE"), flies,
                (held.contains("SPACE") ? 1 : 0) - (held.contains("CONTROL") ? 1 : 0),
                shifting ? (pressed.contains("UP") ? 1 : 0) - (pressed.contains("DOWN") ? 1 : 0) : 0);
    }
}
