package melons.innocent.maps.land;

import melons.innocent.grounds.core.Relief;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * How a land goes up and down along a course over it: its height at places one after another, the same way apart, and
 * the named places the course goes by.
 *
 * @param name   what the course is called
 * @param stops  the places, from its beginning to its end
 * @param passed the named places it goes by
 */
public record Profile(String name, List<Stop> stops, List<Passed> passed) {

    private static final double METRE = 100;

    /**
     * A place along a course.
     *
     * @param gone   how far along it, in metres
     * @param at     where it is
     * @param metres how high the land is there, over the sea
     */
    public record Stop(double gone, Course.Point at, double metres) {
    }

    /** A named place a course goes by, and where along it that is. */
    public record Passed(String name, Stop stop) {
    }

    public Profile {
        stops = List.copyOf(stops);
        passed = List.copyOf(passed);
    }

    /**
     * The profile of {@code land} along {@code course}, asked for its height every {@code apart} metres.
     *
     * @param datum how high over the sea the land's height of nothing is, in centimetres
     * @param named the places that have a name
     * @param near  how many metres off one may be and still be gone by
     */
    public Profile(final Relief land, final double datum, final Course course, final double apart,
                   final List<Spot> named, final double near) {
        this(new Gone(land, datum, course, apart, named, near));
    }

    private Profile(final Gone gone) {
        this(gone.name, gone.stops, gone.passed);
    }

    /** A course gone along once. */
    private static final class Gone {

        private final String name;
        private final List<Stop> stops = new ArrayList<>();
        private final List<Passed> passed = new ArrayList<>();

        Gone(final Relief land, final double datum, final Course course, final double apart, final List<Spot> named,
             final double near) {
            name = course.name();
            for (final Course.Point at : course.every(apart)) {
                stops.add(new Stop(stops.size() * apart, at, (land.high(METRE * at.x(), METRE * at.z()) + datum)
                        / METRE));
            }
            for (final Spot spot : named) {
                final Course.Point where = new Course.Point(spot.x(), spot.z());
                final Stop nearest = stops.stream().min(Comparator.comparingDouble(stop -> stop.at().off(where)))
                        .orElseThrow();
                if (nearest.at().off(where) <= near) {
                    passed.add(new Passed(spot.name(), nearest));
                }
            }
            passed.sort(Comparator.comparingDouble(one -> one.stop().gone()));
        }
    }

    /** How long it is, in metres as the map has them. */
    public double length() {
        return stops.getLast().gone();
    }

    public Stop highest() {
        return stops.stream().max(Comparator.comparingDouble(Stop::metres)).orElseThrow();
    }

    public Stop lowest() {
        return stops.stream().min(Comparator.comparingDouble(Stop::metres)).orElseThrow();
    }

    /** The place nearest to being so far along it. */
    public Stop at(final double gone) {
        final double apart = length() / Math.max(1, stops.size() - 1);
        return stops.get((int) Math.clamp(Math.round(gone / apart), 0, stops.size() - 1));
    }

    /** How steeply the land rises along it there, over so many metres: less than nothing where it falls. */
    public double steep(final double gone, final double over) {
        final Stop before = at(gone - over / 2);
        final Stop after = at(gone + over / 2);
        return after.gone() > before.gone() ? (after.metres() - before.metres()) / (after.gone() - before.gone()) : 0;
    }

    /** Its dips: each place from which it rises at least {@code deep} metres either way before it is as low again. */
    public List<Stop> dips(final double deep) {
        final List<Stop> dips = new ArrayList<>();
        Stop low = null;
        Stop high = stops.getFirst();
        for (final Stop stop : stops) {
            if (low == null) {
                high = stop.metres() > high.metres() ? stop : high;
                low = high.metres() - stop.metres() >= deep ? stop : null;
            } else if (stop.metres() < low.metres()) {
                low = stop;
            } else if (stop.metres() - low.metres() >= deep) {
                dips.add(low);
                low = null;
                high = stop;
            }
        }
        return dips;
    }
}
