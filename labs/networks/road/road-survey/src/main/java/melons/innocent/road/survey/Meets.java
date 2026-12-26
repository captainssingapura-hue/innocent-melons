package melons.innocent.road.survey;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Separation;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
    /** How wide a square the places along streets are sorted into: no less than an end may be from what it is on. */
    private static final double SQUARE = 1_500;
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

        /** It and {@code other} as one place. */
        Place with(final Place other) {
            final Map<String, double[]> both = new TreeMap<>(spots);
            other.spots.forEach((road, along) -> both.merge(road, along, (a, b) -> new double[] {Math.min(a[0], b[0]),
                Math.max(a[1], b[1])}));
            return new Place((x + other.x) / 2, (z + other.z) / 2, both);
        }
    }

    /** A spot where two meet, and how far along each. */
    private record Spot(double x, double z, String one, double s, String other, double t) {
    }

    /** The places where any of {@code along} meets another street, in order along the map. */
    public List<Place> places(final Set<String> along) {
        final Map<String, List<double[]>> places = new TreeMap<>();
        streets.forEach(street -> places.put(street, places(layout.lines().get(street))));
        final Map<Long, List<Step>> squares = new HashMap<>();
        places.forEach((street, all) -> {
            for (int k = 0; k < all.size(); k++) {
                squares.computeIfAbsent(square(all.get(k), 0, 0), square -> new ArrayList<>()).add(new Step(street, k));
            }
        });
        final List<Spot> spots = new ArrayList<>();
        places.forEach((street, all) -> {
            for (int k = 0; k < all.size(); k++) {
                final Step step = new Step(street, k);
                final List<Step> near = near(squares, all.get(k)).stream().filter(other -> !other.street().equals(
                        street) && (along.contains(street) || along.contains(other.street()))).toList();
                near.stream().filter(other -> street.compareTo(other.street()) < 0).forEach(other ->
                        crossed(places, step, other, spots));
                // an end at a junction there is already meets nothing more
                if ((k == 0 || k == all.size() - 1) && !junction(street, k == 0)) {
                    ended(places, step, near, spots);
                }
            }
        });
        return gathered(spots).stream().map(this::place).sorted(Comparator.comparingDouble(Place::x)
                .thenComparingDouble(Place::z)).toList();
    }

    /** A step along a street: the so many-eth place of it. */
    private record Step(String street, int k) implements Scalar {
    }

    private long square(final double[] place, final int i, final int j) {
        return (long) Math.floor(place[1] / SQUARE) + i << 32 ^ (long) Math.floor(place[2] / SQUARE) + j & 0xFFFFFFFFL;
    }

    private List<Step> near(final Map<Long, List<Step>> squares, final double[] place) {
        final List<Step> near = new ArrayList<>();
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                near.addAll(squares.getOrDefault(square(place, i, j), List.of()));
            }
        }
        return near;
    }

    /** They meet there, if the one's way on from there goes over the other's. */
    private void crossed(final Map<String, List<double[]>> places, final Step one, final Step other,
                         final List<Spot> spots) {
        final List<double[]> a = places.get(one.street());
        final List<double[]> b = places.get(other.street());
        if (one.k() < a.size() - 1 && other.k() < b.size() - 1 && crosses(a.get(one.k()), a.get(one.k() + 1),
                b.get(other.k()), b.get(other.k() + 1))) {
            met(one.street(), a.get(one.k()), other.street(), b.get(other.k()), spots);
        }
    }

    /** They meet where the one ends or begins, if that is on another. */
    private void ended(final Map<String, List<double[]>> places, final Step end, final List<Step> near,
                       final List<Spot> spots) {
        final double[] at = places.get(end.street()).get(end.k());
        final Map<String, double[]> nearest = new TreeMap<>();
        near.forEach(step -> nearest.merge(step.street(), places.get(step.street()).get(step.k()), (was, now) ->
                far(now, at) < far(was, at) ? now : was));
        nearest.forEach((other, place) -> {
            if (far(place, at) < ON) {
                met(end.street(), at, other, place, spots);
            }
        });
    }

    /** Whether {@code street} begins, or ends, at a junction's mouth. */
    private boolean junction(final String street, final boolean starts) {
        final Road road = layout.network().road(street).orElseThrow();
        return (starts ? road.start() : road.finish()) instanceof End.Gate(final String piece, final String gate)
                && layout.network().junction(piece).isPresent();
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

    /** {@code spots} parted into those near together, each near some other of its own with no expressway between. */
    private List<List<Spot>> gathered(final List<Spot> spots) {
        final Parting parting = new Parting(layout);
        final List<List<Spot>> gathered = new ArrayList<>();
        for (final Spot spot : spots) {
            final List<List<Spot>> near = gathered.stream().filter(some -> some.stream().anyMatch(one ->
                    StrictMath.hypot(one.x() - spot.x(), one.z() - spot.z()) < apart && !parting.between(one.x(), one
                            .z(), spot.x(), spot.z()))).toList();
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

}
