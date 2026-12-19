package melons.innocent.maps.land;

import java.util.List;
import java.util.OptionalDouble;

/**
 * How high something is to go along a course, planned roughly: at even slopes from each height to the next, the corners
 * between them not yet rounded. Where two heights are at one place it goes from the one to the other there, winding
 * round in whole turns. It need not begin where the course does, nor end there.
 *
 * @param name   what is planned
 * @param levels the heights it goes by, from its beginning to its end
 * @param turn   how many metres it goes up or down in a turn: nothing, if it never winds round
 */
public record Plan(String name, List<Level> levels, double turn) {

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
            final double on = levels.get(k).gone() - levels.get(k - 1).gone();
            final double up = Math.abs(levels.get(k).metres() - levels.get(k - 1).metres());
            if (on < 0 || on == 0 && !(turn > 0 && up > 0 && Math.abs(Math.IEEEremainder(up, turn)) < 1e-6)) {
                throw new IllegalArgumentException(name + " goes on along its course, or round in whole turns: "
                        + levels.get(k));
            }
        }
    }

    /** A plan that nowhere winds round. */
    public Plan(final String name, final List<Level> levels) {
        this(name, levels, 0);
    }

    /** How many times it winds round on the way to its level {@code k}, counted from nothing: mostly none. */
    public int turns(final int k) {
        final Level from = levels.get(k - 1);
        final Level to = levels.get(k);
        return to.gone() > from.gone() ? 0 : (int) Math.round(Math.abs(to.metres() - from.metres()) / turn);
    }

    /** How high it is so far along the course: nothing, beyond its ends; where it winds, as high as it comes there. */
    public OptionalDouble metres(final double gone) {
        for (int k = 1; k < levels.size(); k++) {
            final Level from = levels.get(k - 1);
            if (turns(k) == 0 && gone >= from.gone() && gone <= levels.get(k).gone()) {
                return OptionalDouble.of(from.metres() + slope(k) * (gone - from.gone()));
            }
        }
        return OptionalDouble.empty();
    }

    /** How steeply it rises to its level {@code k}, if it does not wind there: less than nothing where it falls. */
    public double slope(final int k) {
        final Level from = levels.get(k - 1);
        final Level to = levels.get(k);
        return (to.metres() - from.metres()) / (to.gone() - from.gone());
    }
}
