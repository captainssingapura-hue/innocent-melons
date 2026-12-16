package melons.innocent.core.scene;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The name of a thing of the scene or of a part of one, by the way down to it: "the house / ground floor / front
 * wall". A part is the thing's own and shared by every thing made alike, so it has no name of its own in the world; the
 * thing's name and the way down to it say which is meant.
 *
 * @param thing the thing's name
 * @param parts the way down within it, the outermost first; none, for the thing itself
 */
public record Path(String thing, List<String> parts) implements Comparable<Path> {

    public Path {
        parts = List.copyOf(parts);
    }

    /** The thing itself, or the part of it {@code parts} lead down to. */
    public Path(final String thing, final String... parts) {
        this(thing, List.of(parts));
    }

    /** The part of this one called {@code part}. */
    public Path down(final String part) {
        final List<String> longer = new ArrayList<>(parts);
        longer.add(part);
        return new Path(thing, longer);
    }

    /** What this is a part of; nothing, for a thing itself. */
    public Optional<Path> up() {
        return parts.isEmpty() ? Optional.empty()
                : Optional.of(new Path(thing, parts.subList(0, parts.size() - 1)));
    }

    @Override
    public int compareTo(final Path other) {
        return toString().compareTo(other.toString());
    }

    @Override
    public String toString() {
        return parts.isEmpty() ? thing : thing + " / " + String.join(" / ", parts);
    }
}
