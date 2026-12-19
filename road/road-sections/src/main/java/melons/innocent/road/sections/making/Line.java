package melons.innocent.road.sections.making;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.ArrayList;
import java.util.List;

/**
 * A line on the map, straight from each of its places to the next. Part of making a specification.
 *
 * @param places the places, in order
 * @param closed whether it goes on from the last to the first
 */
public record Line(List<Corner> places, boolean closed) implements Scalar {

    public Line {
        places = List.copyOf(places);
        if (places.size() < (closed ? 3 : 2)) {
            throw new IllegalArgumentException("a line goes from one place to another: " + places);
        }
    }

    /** The same gone along the other way. */
    public Line back() {
        return new Line(places.reversed(), closed);
    }

    /** The line that runs along it, {@code off} to its right. */
    public Line beside(final double off) {
        final List<Corner> beside = new ArrayList<>();
        for (int k = 0; k < places.size(); k++) {
            final double half = StrictMath.toRadians(turned(k)) / 2;
            final double way = StrictMath.toRadians(!closed && k == 0 ? heading(0) : heading(k - 1)) + half;
            final double far = off / StrictMath.cos(half);
            beside.add(new Corner(places.get(k).x() + far * StrictMath.cos(way), places.get(k).z() - far
                    * StrictMath.sin(way)));
        }
        return new Line(beside, closed);
    }

    /** Its {@code k}th place, counting on round it. */
    Corner place(final int k) {
        return places.get(Math.floorMod(k, places.size()));
    }

    /** How far it turns at its {@code k}th place, to the right, in degrees; nothing, where it begins or ends. */
    double turned(final int k) {
        return !closed && (k == 0 || k == places.size() - 1) ? 0 : Math.IEEEremainder(heading(k) - heading(k - 1), 360);
    }

    /** How far it is from its {@code k}th place to the next, and which way. */
    double far(final int k) {
        return place(k).far(place(k + 1));
    }

    double heading(final int k) {
        return place(k).heading(place(k + 1));
    }
}
