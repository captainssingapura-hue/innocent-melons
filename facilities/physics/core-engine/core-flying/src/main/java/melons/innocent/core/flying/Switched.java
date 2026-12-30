package melons.innocent.core.flying;

import melons.innocent.core.driving.Machine;
import melons.innocent.core.step.Event;

/**
 * What the engine is told of whatever gives an aircraft its power: whether it is to run. Not told, it is let be.
 *
 * @param on whether it is
 */
public record Switched(boolean on) implements Event<Machine> {
}
