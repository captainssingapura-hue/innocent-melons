package melons.innocent.grounds.stated;

import java.util.Map;
import java.util.Optional;

/**
 * How it goes with a land being stated: what has come of what was stated last, and how long it took.
 *
 * @param parts  what is to be said of each part of it
 * @param sea    what is to be said of its sea
 * @param toMake how many pieces of its ground are still to be made for what is in view
 * @param ground how long its ground took to be covered as last stated, in seconds; nothing, before any was
 * @param shares how much of it is what; nothing, until that is worked out
 */
public record Came(Map<Part, String> parts, String sea, int toMake, Optional<Double> ground, Optional<Shares> shares) {

    public Came {
        parts = Map.copyOf(parts);
    }

    /** Nothing yet. */
    public Came() {
        this(Map.of(), "", 0, Optional.empty(), Optional.empty());
    }
}
