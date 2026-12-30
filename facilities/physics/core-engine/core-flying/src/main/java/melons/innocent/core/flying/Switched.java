package melons.innocent.core.flying;

import java.util.List;

import melons.innocent.core.driving.Machine;
import melons.innocent.core.step.Event;

/**
 * What the engine is told of whatever gives an aircraft its power: whether it is to run. Not told, it is let be.
 *
 * @param on     whether it is
 * @param failed which of several have failed all the same, the first nought
 */
public record Switched(boolean on, List<Integer> failed) implements Event<Machine> {

    public Switched {
        failed = List.copyOf(failed);
    }

    /** None of them failed. */
    public Switched(final boolean on) {
        this(on, List.of());
    }
}
