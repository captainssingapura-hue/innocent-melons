package melons.innocent.core.flying;

import melons.innocent.core.step.Event;
import melons.innocent.core.driving.Machine;

/**
 * What whoever flies an aircraft tells its hook, once: to take what lies within reach of its rope, or to let go.
 *
 * @param on whether it is to take it
 */
public record Hooked(boolean on) implements Event<Machine> {
}
