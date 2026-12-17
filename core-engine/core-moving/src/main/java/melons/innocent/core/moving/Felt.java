package melons.innocent.core.moving;

import java.util.Map;
import java.util.Set;

/**
 * What a motion is told at a tick of all that is round what it moves, which is not its own to know: which of its parts
 * have something in their way, and how much weight each bears. It is never told what that is.
 *
 * @param barred the parts with something in their way
 * @param loads  the weight on each part that bears any, in kilograms
 */
public record Felt(Set<String> barred, Map<String, Double> loads) {

    public Felt {
        barred = Set.copyOf(barred);
        loads = Map.copyOf(loads);
    }

    /** The weight on the part called {@code part}. */
    public double load(final String part) {
        return loads.getOrDefault(part, 0.0);
    }
}
