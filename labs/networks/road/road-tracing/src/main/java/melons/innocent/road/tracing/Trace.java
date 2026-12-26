package melons.innocent.road.tracing;

import hue.captains.singapura.tao.ontology.Scalar;
import hue.captains.singapura.tao.ontology.Vector;

import java.util.ArrayList;
import java.util.List;

/**
 * A road as a map has it: places along its line, in order, and nothing of what the line does between them. In
 * centimetres.
 *
 * @param places them
 */
public record Trace(List<Place> places) implements Vector<Trace.Place> {

    /**
     * A place on the map.
     *
     * @param x across it
     * @param z along it
     */
    public record Place(double x, double z) implements Scalar {

        /** How far it is from {@code other}. */
        public double from(final Place other) {
            return Math.hypot(x - other.x, z - other.z);
        }
    }

    public Trace {
        final List<Place> apart = new ArrayList<>();
        for (final Place place : places) {
            if (apart.isEmpty() || place.from(apart.getLast()) > 1) {
                apart.add(place);
            }
        }
        places = List.copyOf(apart);
        if (places.size() < 2) {
            throw new IllegalArgumentException("a road goes from one place to another");
        }
    }

    /** How far along it each place is, straight from one to the next. */
    public double[] stations() {
        final double[] stations = new double[places.size()];
        for (int k = 1; k < stations.length; k++) {
            stations[k] = stations[k - 1] + places.get(k).from(places.get(k - 1));
        }
        return stations;
    }

    /** How long it is, straight from place to place. */
    public double length() {
        return stations()[places.size() - 1];
    }

    /** Which way it heads from each place to the next, in radians, turning on from one to another without a jump. */
    public double[] headings() {
        final double[] headings = new double[places.size() - 1];
        for (int k = 0; k < headings.length; k++) {
            final Place from = places.get(k);
            final Place to = places.get(k + 1);
            final double heading = Math.atan2(to.x() - from.x(), to.z() - from.z());
            headings[k] = k == 0 ? heading : headings[k - 1] + Math.IEEEremainder(heading - headings[k - 1],
                    2 * Math.PI);
        }
        return headings;
    }

    /** It moved {@code by} to its right, all along it. */
    public Trace beside(final double by) {
        final double[] headings = headings();
        final List<Place> moved = new ArrayList<>();
        for (int k = 0; k < places.size(); k++) {
            final double before = headings[Math.max(0, k - 1)];
            final double after = headings[Math.min(headings.length - 1, k)];
            final double heading = (before + after) / 2;
            final double out = by / Math.max(0.5, Math.cos((after - before) / 2));
            moved.add(new Place(places.get(k).x() + out * Math.cos(heading), places.get(k).z()
                    - out * Math.sin(heading)));
        }
        return new Trace(moved);
    }

    /** The part of it from place {@code from} to place {@code to}, both with it. */
    Trace part(final int from, final int to) {
        return new Trace(places.subList(from, to + 1));
    }
}
