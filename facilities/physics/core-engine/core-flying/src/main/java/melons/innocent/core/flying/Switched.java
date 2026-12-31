package melons.innocent.core.flying;

import java.util.List;

import melons.innocent.core.driving.Machine;
import melons.innocent.core.step.Event;

/**
 * What the engine is told of whatever gives an aircraft its power: whether it is to run. Not told, it is let be.
 *
 * @param on     whether it is
 * @param failed which of several have failed all the same, the first nought
 * @param tail   whether a tail rotor is still driven: not, where what lies between has broken
 */
public record Switched(boolean on, List<Integer> failed, boolean tail) implements Event<Machine> {

    public Switched {
        failed = List.copyOf(failed);
    }

    /** Its tail rotor, if it has one, driven. */
    public Switched(final boolean on, final List<Integer> failed) {
        this(on, failed, true);
    }

    /** None of them failed. */
    public Switched(final boolean on) {
        this(on, List.of());
    }
}
