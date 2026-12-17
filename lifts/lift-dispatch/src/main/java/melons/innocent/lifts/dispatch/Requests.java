package melons.innocent.lifts.dispatch;

import java.util.ArrayList;
import java.util.List;

/**
 * The landings a car has been asked to come to or go to and has not yet, in the order they were asked for.
 *
 * @param landings which, each once, from nothing for the lowest
 */
public record Requests(List<Integer> landings) {

    public Requests {
        landings = List.copyOf(landings);
    }

    /** None. */
    public Requests() {
        this(List.of());
    }

    /** These and {@code landing}. */
    public Requests with(final int landing) {
        if (landings.contains(landing)) {
            return this;
        }
        final List<Integer> more = new ArrayList<>(landings);
        more.add(landing);
        return new Requests(more);
    }

    /** These without {@code landing}, which has been come to. */
    public Requests without(final int landing) {
        return landings.contains(landing)
                ? new Requests(landings.stream().filter(one -> one != landing).toList()) : this;
    }
}
