package melons.innocent.signs.lettering;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/**
 * The face of a letter cut into flat triangles, from its rings alone, by slicing it across at the height of every
 * point any ring has: between two such heights no piece of outline begins, ends or bends, so the pieces crossing that
 * slice, taken in order across, bound the letter in pairs, each pair a trapezoid exactly. A trapezoid is carried up
 * through every slice its two pieces both cross, so a long straight stroke is one. Holes and strokes that touch need
 * nothing of their own, and the triangles cover exactly what the rings hold.
 */
record Trapezoids() {

    /** How thin a slice or a triangle may be and still count. */
    private static final double THIN = 1e-9;

    /** The triangles covering what {@code rings} hold. */
    List<Triangle> of(final List<Ring> rings) {
        final List<Edge> edges = new ArrayList<>();
        final TreeSet<Double> heights = new TreeSet<>();
        for (final Ring ring : rings) {
            for (final Edge edge : ring.edges()) {
                heights.add(edge.from().y());
                if (Math.abs(edge.from().y() - edge.to().y()) > THIN) {
                    edges.add(edge);
                }
            }
        }
        final List<Triangle> all = new ArrayList<>();
        Map<Long, Double> open = new LinkedHashMap<>();
        Double low = null;
        for (final Double high : heights) {
            if (low != null && high - low > THIN) {
                final double middle = (low + high) / 2;
                final Map<Long, Double> now = new LinkedHashMap<>();
                final List<Integer> crossing = crossing(edges, middle);
                for (int pair = 0; pair + 1 < crossing.size(); pair += 2) {
                    final long key = (long) crossing.get(pair) * edges.size() + crossing.get(pair + 1);
                    now.put(key, open.getOrDefault(key, low));
                }
                for (final Map.Entry<Long, Double> was : open.entrySet()) {
                    if (!now.containsKey(was.getKey())) {
                        closed(all, edges, was.getKey(), was.getValue(), low);
                    }
                }
                open = now;
            }
            low = high;
        }
        for (final Map.Entry<Long, Double> was : open.entrySet()) {
            closed(all, edges, was.getKey(), was.getValue(), low);
        }
        return all;
    }

    /** Which pieces cross the height {@code y}, in order across. */
    private List<Integer> crossing(final List<Edge> edges, final double y) {
        final List<Integer> all = new ArrayList<>();
        for (int at = 0; at < edges.size(); at++) {
            final Edge edge = edges.get(at);
            if (Math.min(edge.from().y(), edge.to().y()) < y && Math.max(edge.from().y(), edge.to().y()) > y) {
                all.add(at);
            }
        }
        all.sort(Comparator.comparingDouble(at -> x(edges.get(at), y)));
        return all;
    }

    /** The trapezoid between two pieces from {@code low} to {@code high}, as two triangles. */
    private void closed(final List<Triangle> all, final List<Edge> edges, final long key, final double low,
                        final double high) {
        final Edge left = edges.get((int) (key / edges.size()));
        final Edge right = edges.get((int) (key % edges.size()));
        final Flat a = new Flat(x(left, low), low);
        final Flat b = new Flat(x(right, low), low);
        final Flat c = new Flat(x(right, high), high);
        final Flat d = new Flat(x(left, high), high);
        kept(all, new Triangle(a, b, c));
        kept(all, new Triangle(a, c, d));
    }

    private void kept(final List<Triangle> all, final Triangle triangle) {
        if (triangle.area() > THIN) {
            all.add(triangle);
        }
    }

    /** Where {@code edge} is across at the height {@code y}. */
    private double x(final Edge edge, final double y) {
        final double share = (y - edge.from().y()) / (edge.to().y() - edge.from().y());
        return edge.from().x() + share * (edge.to().x() - edge.from().x());
    }
}
