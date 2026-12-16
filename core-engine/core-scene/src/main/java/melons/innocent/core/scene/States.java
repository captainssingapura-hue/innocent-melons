package melons.innocent.core.scene;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * How a thing is otherwise than its design, as a tree whose branches are called what its parts are called. Only what
 * differs is in it: a part that is not there is as it was designed, and so is all beneath it. It never changes; one
 * with another state somewhere is made anew only over that, and shares the rest.
 *
 * @param own   the state of the thing or the part itself, where it has one
 * @param parts its parts that have a state, or have a part that has
 */
public record States(Optional<State> own, SortedMap<String, States> parts) {

    public States {
        parts = Collections.unmodifiableSortedMap(new TreeMap<>(parts));
    }

    /** All as designed. */
    public States() {
        this(Optional.empty(), new TreeMap<>());
    }

    /** Whether all of it is as designed. */
    public boolean none() {
        return own.isEmpty() && parts.isEmpty();
    }

    /** How the part called {@code name} is, and all beneath it. */
    public States down(final String name) {
        if (none()) {
            return this;
        }
        final States there = parts.get(name);
        return there == null ? new States() : there;
    }

    /** {@code design} as it is, its own state being this one's. */
    Umbrella of(final Umbrella design) {
        return own.map(design::as).orElse(design);
    }

    /** The same but for the part that {@code way} leads down to, which is in {@code state}, or as it was designed. */
    States with(final List<String> way, final Optional<State> state) {
        if (way.isEmpty()) {
            return new States(state, parts);
        }
        final SortedMap<String, States> other = new TreeMap<>(parts);
        final States under = down(way.getFirst()).with(way.subList(1, way.size()), state);
        if (under.none()) {
            other.remove(way.getFirst());
        } else {
            other.put(way.getFirst(), under);
        }
        return new States(own, other);
    }

    /** Everything at {@code path} and beneath it that has a state of its own, the outer before the inner. */
    List<Path> stated(final Path path) {
        final List<Path> all = new ArrayList<>();
        own.ifPresent(any -> all.add(path));
        parts.forEach((name, part) -> all.addAll(part.stated(path.down(name))));
        return all;
    }
}
