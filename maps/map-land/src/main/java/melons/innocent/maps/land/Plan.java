package melons.innocent.maps.land;

import java.util.List;
import java.util.OptionalDouble;

/**
 * How high something is to go along a course, planned roughly: at even slopes from each height to the next, the corners
 * between them not yet rounded. It need not begin where the course does, nor end there.
 *
 * @param name   what is planned
 * @param levels the heights it goes by, from its beginning to its end
 */
public record Plan(String name, List<Level> levels) {

    /**
     * A height gone by.
     *
     * @param gone   how far along the course, in metres
     * @param metres how high over the sea
     */
    public record Level(double gone, double metres) {
    }

    public Plan {
        levels = List.copyOf(levels);
        if (levels.size() < 2) {
            throw new IllegalArgumentException(name + " goes from one height to another");
        }
        for (int k = 1; k < levels.size(); k++) {
            if (levels.get(k).gone() <= levels.get(k - 1).gone()) {
                throw new IllegalArgumentException(name + " goes on along its course, " + levels.get(k));
            }
        }
    }

    /** How high it is so far along the course: nothing, before it begins and after it ends. */
    public OptionalDouble metres(final double gone) {
        for (int k = 1; k < levels.size(); k++) {
            final Level from = levels.get(k - 1);
            if (gone >= from.gone() && gone <= levels.get(k).gone()) {
                return OptionalDouble.of(from.metres() + slope(k) * (gone - from.gone()));
            }
        }
        return OptionalDouble.empty();
    }

    /** How steeply it rises to its level {@code k}, counted from nothing: less than nothing where it falls. */
    public double slope(final int k) {
        final Level from = levels.get(k - 1);
        final Level to = levels.get(k);
        return (to.metres() - from.metres()) / (to.gone() - from.gone());
    }
}
