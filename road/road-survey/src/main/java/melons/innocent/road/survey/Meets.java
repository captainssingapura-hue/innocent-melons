package melons.innocent.road.survey;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Separation;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;

/**
 * Finds where streets of a layout meet others on the level, at an angle, whatever is said of it: where one goes across
 * the other, or ends or begins on it. What lies near together is one place.
 *
 * @param layout  the roads
 * @param streets those of them that meet so, by name; what is not one of them leaves others and joins them alongside
 * @param apart   how near one another two such spots are to be one place, in centimetres
 */
public record Meets(Layout layout, Set<String> streets, double apart) implements Scalar {

    private static final double EVERY = 200;
    /** How near another's line a street's end is on it. */
    private static final double ON = 1_200;
    /** Two that turn from each other by less go alongside: the sine of it. */
    private static final double ANGLE = StrictMath.sin(Math.toRadians(40));
    /** How near where one is said to pass over the other they do not meet. */
    private static final double OVER = 10_000;

    /**
     * A place where streets meet.
     *
     * @param x     where its middle is across the map
     * @param z     and along it
     * @param spots how far along each street that meets there it does: from where to where, by its name
     */
    public record Place(double x, double z, Map<String, double[]> spots) implements Scalar {
    }

    /** A spot where two meet, and how far along each. */
    private record Spot(double x, double z, String one, double s, String other, double t) {
    }

    /** The places where any of {@code along} meets another street, in order along the map. */
    public List<Place> places(final Set<String> along) {
        final List<Spot> spots = new ArrayList<>();
        for (final String one : along.stream().sorted().toList()) {
            for (final String other : streets.stream().sorted().toList()) {
                if (!along.contains(other)) {
                    spots.addAll(spots(one, other));
                }
            }
        }
        return gathered(spots).stream().map(this::place).toList();
    }

    private List<Spot> spots(final String one, final String other) {
        final Alignment line = layout.lines().get(one);
        final Alignment across = layout.lines().get(other);
        final List<Spot> spots = new ArrayList<>();
        if (from(line.at(0), across.at(0)) > line.road().length() + across.road().length()) {
            return spots;
        }
        final List<double[]> places = places(line);
        final List<double[]> others = places(across);
        for (int k = 1; k < places.size(); k++) {
            final double[] a = places.get(k - 1);
            for (int j = 1; j < others.size(); j++) {
                final double[] b = others.get(j - 1);
                if (near(a, b) && crosses(a, places.get(k), b, others.get(j))) {
                    met(one, a, other, b, spots);
                }
            }
        }
        for (final double[] end : List.of(others.getFirst(), others.getLast())) {
            on(places, end).ifPresent(place -> met(one, place, other, end, spots));
        }
        for (final double[] end : List.of(places.getFirst(), places.getLast())) {
            on(others, end).ifPresent(place -> met(one, end, other, place, spots));
        }
        return spots;
    }

    private boolean near(final double[] a, final double[] b) {
        return Math.abs(a[1] - b[1]) < 2 * EVERY && Math.abs(a[2] - b[2]) < 2 * EVERY;
    }

    /** The place of {@code places} a street's end is on, if it is on any. */
    private Optional<double[]> on(final List<double[]> places, final double[] end) {
        return places.stream().min(Comparator.comparingDouble(place -> far(place, end))).filter(place -> far(place,
                end) < ON);
    }

    private double far(final double[] a, final double[] b) {
        return StrictMath.hypot(a[1] - b[1], a[2] - b[2]);
    }

    /** They meet so, if it is at an angle and neither is over the other. */
    private void met(final String one, final double[] a, final String other, final double[] b,
                     final List<Spot> spots) {
        if (angled(layout.lines().get(one).at(a[0]), layout.lines().get(other).at(b[0])) && !parted(one, a[0], other,
                b[0])) {
            spots.add(new Spot(b[1], b[2], one, a[0], other, b[0]));
        }
    }

    private List<double[]> places(final Alignment line) {
        final List<double[]> places = new ArrayList<>();
        final double length = line.road().length();
        final int steps = (int) Math.max(1, Math.ceil(length / EVERY));
        for (int k = 0; k <= steps; k++) {
            final Pose at = line.at(length * k / steps);
            places.add(new double[] {length * k / steps, at.x(), at.z()});
        }
        return places;
    }

    private boolean crosses(final double[] a, final double[] b, final double[] c, final double[] d) {
        return side(a, b, c) * side(a, b, d) <= 0 && side(c, d, a) * side(c, d, b) < 0;
    }

    private double side(final double[] a, final double[] b, final double[] c) {
        return (b[1] - a[1]) * (c[2] - a[2]) - (b[2] - a[2]) * (c[1] - a[1]);
    }

    private boolean angled(final Pose one, final Pose other) {
        return Math.abs(StrictMath.sin(Math.toRadians(one.heading() - other.heading()))) > ANGLE;
    }

    /** Whether the one passes over the other there. */
    private boolean parted(final String one, final double s, final String other, final double t) {
        for (final Separation over : layout.network().separations()) {
            if (over.upper().equals(one) && over.lower().equals(other) && Math.abs(over.near().or(s) - s) < OVER
                    || over.upper().equals(other) && over.lower().equals(one) && Math.abs(over.near().or(t) - t)
                            < OVER) {
                return true;
            }
        }
        return false;
    }

    /** {@code spots} parted into those near together, each near some other of its own. */
    private List<List<Spot>> gathered(final List<Spot> spots) {
        final List<List<Spot>> gathered = new ArrayList<>();
        for (final Spot spot : spots) {
            final List<List<Spot>> near = gathered.stream().filter(some -> some.stream().anyMatch(one ->
                    StrictMath.hypot(one.x() - spot.x(), one.z() - spot.z()) < apart)).toList();
            final List<Spot> all = new ArrayList<>(List.of(spot));
            near.forEach(all::addAll);
            gathered.removeAll(near);
            gathered.add(all);
        }
        return gathered;
    }

    private Place place(final List<Spot> spots) {
        final Map<String, double[]> along = new TreeMap<>();
        double west = Double.POSITIVE_INFINITY;
        double east = Double.NEGATIVE_INFINITY;
        double south = Double.POSITIVE_INFINITY;
        double north = Double.NEGATIVE_INFINITY;
        for (final Spot spot : spots) {
            along.merge(spot.one(), new double[] {spot.s(), spot.s()}, this::both);
            along.merge(spot.other(), new double[] {spot.t(), spot.t()}, this::both);
            west = Math.min(west, spot.x());
            east = Math.max(east, spot.x());
            south = Math.min(south, spot.z());
            north = Math.max(north, spot.z());
        }
        return new Place((west + east) / 2, (south + north) / 2, along);
    }

    private double[] both(final double[] one, final double[] other) {
        return new double[] {Math.min(one[0], other[0]), Math.max(one[1], other[1])};
    }

    private double from(final Pose one, final Pose other) {
        return StrictMath.hypot(one.x() - other.x(), one.z() - other.z());
    }
}
