package melons.innocent.signs.lettering;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * One closed outline of a letter, its points in order round it, the last joined to the first: the outside of a
 * stroke, or the inside of a hole in one, as an "O" has.
 *
 * @param points its points in order
 */
public record Ring(List<Flat> points) {

    public Ring {
        points = List.copyOf(points);
    }

    /** How much it holds, more than nothing where it goes round against the clock. */
    public double area() {
        double twice = 0;
        for (int at = 0; at < points.size(); at++) {
            final Flat one = points.get(at);
            final Flat next = points.get((at + 1) % points.size());
            twice += one.x() * next.y() - next.x() * one.y();
        }
        return twice / 2;
    }

    /** The same ring gone round the other way. */
    Ring reversed() {
        final List<Flat> back = new ArrayList<>(points);
        Collections.reverse(back);
        return new Ring(back);
    }

    /** Whether {@code spot} is inside it, by counting how often a line from it to the right crosses it. */
    boolean holds(final Flat spot) {
        boolean inside = false;
        for (int at = 0, before = points.size() - 1; at < points.size(); before = at++) {
            final Flat one = points.get(at);
            final Flat other = points.get(before);
            if ((one.y() > spot.y()) != (other.y() > spot.y()) && spot.x() < (other.x() - one.x())
                    * (spot.y() - one.y()) / (other.y() - one.y()) + one.x()) {
                inside = !inside;
            }
        }
        return inside;
    }

    /** Its pieces in order round it. */
    public List<Edge> edges() {
        final List<Edge> all = new ArrayList<>();
        for (int at = 0; at < points.size(); at++) {
            all.add(new Edge(points.get(at), points.get((at + 1) % points.size())));
        }
        return all;
    }
}
