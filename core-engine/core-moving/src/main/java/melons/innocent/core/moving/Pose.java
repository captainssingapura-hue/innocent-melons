package melons.innocent.core.moving;

import java.util.Collections;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * How far each of a thing's parts has moved, by its name: in centimetres slid, or in degrees turned. A part that is not
 * in it has not moved. It is a state by itself, for a thing that is set so by hand and has no motion.
 *
 * @param far how far, by the part's name
 */
public record Pose(SortedMap<String, Double> far) implements Posing {

    /** What stands between the name of a part and that of a part of it. */
    static final String IN = "/";

    public Pose {
        far = Collections.unmodifiableSortedMap(new TreeMap<>(far));
    }

    /** One with so many parts moved so far. */
    public Pose(final Map<String, Double> far) {
        this(new TreeMap<>(far));
    }

    /** How far the part called {@code part} has moved. */
    public double of(final String part) {
        return far.getOrDefault(part, 0.0);
    }

    /**
     * How far the parts of the part called {@code part} have moved in it, which are named after it: "car/left leaf".
     */
    public Pose under(final String part) {
        final SortedMap<String, Double> its = new TreeMap<>();
        far.tailMap(part + IN).forEach((name, by) -> {
            if (name.startsWith(part + IN)) {
                its.put(name.substring(part.length() + IN.length()), by);
            }
        });
        return new Pose(its);
    }

    /** The same but for the part called {@code part}, which has moved {@code by}. */
    public Pose with(final String part, final double by) {
        final SortedMap<String, Double> other = new TreeMap<>(far);
        other.put(part, by);
        return new Pose(other);
    }

    @Override
    public Pose pose() {
        return this;
    }
}
