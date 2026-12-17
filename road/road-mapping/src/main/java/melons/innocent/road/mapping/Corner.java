package melons.innocent.road.mapping;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.tracing.Trace;

import java.util.List;

/**
 * How sharply a road turns where it meets another: off it, where it begins there, or onto it, where it ends. One that
 * only turns a little peels away from the other's lanes, or runs into them. One that turns a corner does not: it is at
 * a junction, for all that the map may call it a slip road.
 *
 * @param road     the road
 * @param on       the one it meets
 * @param starting whether it begins there, or ends
 */
record Corner(Chain road, Chain on, boolean starting) implements Scalar {

    /** How far it is turned at a corner, at least, in degrees. */
    private static final double TURNED = 40;
    /** How far from there it is looked at how a road goes, in centimetres: past how it was drawn just there. */
    private static final double ALONG = 1_500;

    /** Whether it turns a corner there. */
    boolean turned() {
        final Trace.Place there = starting ? road.places().getFirst() : road.places().getLast();
        final double own = starting ? onward(road.places(), there) : back(road.places(), there);
        // it goes on from how the other came there, and comes to how the other goes on
        final List<Trace.Place> places = on.places();
        final boolean begins = places.getFirst().equals(there);
        final boolean ends = places.getLast().equals(there);
        final double other = starting && !begins || ends ? back(places, there) : onward(places, there);
        return Math.abs(Math.IEEEremainder(own - other, 360)) > TURNED;
    }

    /** Which way a road goes on from a place of its own, in degrees; and how it came there. */
    private double onward(final List<Trace.Place> places, final Trace.Place there) {
        final int from = places.indexOf(there);
        int to = from + 1;
        while (to < places.size() - 1 && places.get(to).from(there) < ALONG) {
            to++;
        }
        return heading(there, places.get(to));
    }

    private double back(final List<Trace.Place> places, final Trace.Place there) {
        final int to = places.lastIndexOf(there);
        int from = to - 1;
        while (from > 0 && places.get(from).from(there) < ALONG) {
            from--;
        }
        return heading(places.get(from), there);
    }

    private double heading(final Trace.Place from, final Trace.Place to) {
        return Math.toDegrees(Math.atan2(to.x() - from.x(), to.z() - from.z()));
    }
}
