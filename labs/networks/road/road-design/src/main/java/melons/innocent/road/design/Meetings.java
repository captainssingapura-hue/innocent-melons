package melons.innocent.road.design;

import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Side;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Finds where any two roads of a layout are within some room of each other, whatever is said of them. */
final class Meetings {

    /** How far apart along a road it is looked at, and how wide a square the places are sorted into. */
    private static final double EVERY = 1_000;
    private static final double SQUARE = 4_000;
    /** How much further on than the other one of two places may be and they be abreast. */
    private static final double ABREAST = 0.6 * EVERY;
    /** How far on from where two are near each other they may be again, along either, and it be one meeting. */
    private static final double ON = 3_000;

    private final Layout layout;
    private final double room;

    /** Two that turn from each other by no more than this are looked at straight across, from edge to edge. */
    private static final double ALONG = 0.5;

    /** A place along a road: its middle, half as wide as it is, the way it goes, and the middle of the next place. */
    private record Place(String road, double s, double x, double z, double half, double wayX, double wayZ,
                         double nextX, double nextZ) {

        /** How far across from its middle a place is, and how far on from it: to the right, and the way it goes. */
        double across(final double px, final double pz) {
            return (px - x) * wayZ - (pz - z) * wayX;
        }

        double ahead(final double px, final double pz) {
            return (px - x) * wayX + (pz - z) * wayZ;
        }

        /** How near an edge of {@code other}'s there is to one of its own, or how far in; far off, if not abreast. */
        double near(final Place other) {
            double near = Double.POSITIVE_INFINITY;
            for (final double out : new double[] {-other.half, other.half}) {
                final double px = other.x + out * other.wayZ;
                final double pz = other.z - out * other.wayX;
                if (Math.abs(ahead(px, pz)) <= ABREAST) {
                    near = Math.min(near, Math.abs(across(px, pz)) - half);
                }
            }
            return near;
        }

        /** Whether the way on to its next place goes over that of {@code other} to its. */
        boolean meets(final Place other) {
            return side(x, z, nextX, nextZ, other.x, other.z) != side(x, z, nextX, nextZ, other.nextX, other.nextZ)
                    && side(other.x, other.z, other.nextX, other.nextZ, x, z) != side(other.x, other.z, other.nextX,
                            other.nextZ, nextX, nextZ);
        }

        private boolean side(final double ax, final double az, final double bx, final double bz, final double px,
                             final double pz) {
            return (bx - ax) * (pz - az) - (bz - az) * (px - ax) > 0;
        }

        long square(final int i, final int j) {
            return (long) (Math.floor(x / SQUARE) + i) << 32 ^ (long) (Math.floor(z / SQUARE) + j) & 0xFFFFFFFFL;
        }
    }

    /** Within {@code room} of each other, edge to edge. */
    Meetings(final Layout layout, final double room) {
        this.layout = layout;
        this.room = room;
    }

    /** Them all, by the names of the two roads and then in order along the first. */
    List<Meeting> all() {
        final Map<Long, List<Place>> squares = new HashMap<>();
        final Map<String, List<Meeting.Spot>> near = new TreeMap<>();
        final Map<String, String[]> names = new HashMap<>();
        layout.lines().forEach((road, line) -> {
            final List<Place> along = along(road, line);
            for (final Place place : along) {
                for (int i = -1; i <= 1; i++) {
                    for (int j = -1; j <= 1; j++) {
                        for (final Place other : squares.getOrDefault(place.square(i, j), List.of())) {
                            final Meeting.Spot spot = spot(place, other);
                            if (spot.gap() < room || spot.meets()) {
                                final String both = road + "/" + other.road();
                                names.putIfAbsent(both, new String[] {road, other.road()});
                                near.computeIfAbsent(both, pair -> new ArrayList<>()).add(spot);
                            }
                        }
                    }
                }
            }
            along.forEach(place -> squares.computeIfAbsent(place.square(0, 0), square -> new ArrayList<>()).add(place));
        });
        final List<Meeting> all = new ArrayList<>();
        near.forEach((both, spots) -> parted(spots).forEach(run -> all.add(new Meeting(names.get(both)[0],
                names.get(both)[1], run))));
        return all;
    }

    private List<Place> along(final String road, final Alignment line) {
        final double length = line.road().length();
        final int steps = (int) Math.max(1, Math.ceil(length / EVERY));
        final List<double[]> middles = new ArrayList<>();
        for (int k = 0; k <= steps; k++) {
            final double s = length * k / steps;
            final Pose at = line.at(s);
            final double heading = Math.toRadians(at.heading());
            final double left = line.road().edge(Side.LEFT, s);
            final double right = line.road().edge(Side.RIGHT, s);
            final double across = (right - left) / 2;
            middles.add(new double[] {s, at.x() + across * StrictMath.cos(heading), at.z() - across
                    * StrictMath.sin(heading), (left + right) / 2, StrictMath.sin(heading), StrictMath.cos(heading)});
        }
        final List<Place> along = new ArrayList<>();
        for (int k = 0; k <= steps; k++) {
            final double[] at = middles.get(k);
            final double[] next = middles.get(Math.min(steps, k + 1));
            along.add(new Place(road, at[0], at[1], at[2], at[3], at[4], at[5], next[1], next[2]));
        }
        return along;
    }

    private Meeting.Spot spot(final Place one, final Place other) {
        final double turned = Math.abs(one.wayX() * other.wayZ() - one.wayZ() * other.wayX());
        final double gap = turned > ALONG ? Math.min(one.near(other), other.near(one))
                : Math.abs(one.ahead(other.x(), other.z())) > ABREAST ? Double.POSITIVE_INFINITY
                : Math.abs(one.across(other.x(), other.z())) - one.half() - other.half();
        return new Meeting.Spot(one.s(), other.s(), gap, turned, one.meets(other));
    }

    /** {@code spots} parted where the roads leave each other and meet again. */
    private List<List<Meeting.Spot>> parted(final List<Meeting.Spot> spots) {
        final List<List<Meeting.Spot>> runs = new ArrayList<>();
        spots.stream().sorted(Comparator.comparingDouble(Meeting.Spot::s)).forEach(spot -> runs.stream().filter(run ->
                run.reversed().stream().takeWhile(last -> spot.s() - last.s() <= ON).anyMatch(last ->
                        Math.abs(spot.t() - last.t()) <= ON)).findFirst().orElseGet(() -> {
                            runs.add(new ArrayList<>());
                            return runs.getLast();
                        }).add(spot));
        return runs;
    }
}
