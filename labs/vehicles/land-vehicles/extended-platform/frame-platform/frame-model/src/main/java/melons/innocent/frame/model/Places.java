package melons.innocent.frame.model;

import java.util.List;
import java.util.TreeSet;

/**
 * The places along a pressing it is drawn between: its two ends, so many between, and one each side of every hole, none
 * across a hole.
 *
 * @param from  its one end
 * @param to    its other, further on
 * @param apart how far apart they are, at most, but for a hole
 * @param holes where the holes are
 */
public record Places(double from, double to, double apart, List<Span> holes) {

    /** How much sheet is left whole each side of a hole. */
    private static final double BESIDE = 0.4;

    /** A hole: where its middle is, and how long it is. */
    public record Span(double middle, double length) {

        private double reach() {
            return length / 2 + BESIDE;
        }
    }

    /** They, in order. */
    public List<Double> all() {
        final TreeSet<Double> all = new TreeSet<>(List.of(from, to));
        final int steps = Math.max(1, (int) Math.ceil((to - from) / apart - 1e-9));
        for (int k = 1; k < steps; k++) {
            all.add(from + (to - from) * k / steps);
        }
        holes.forEach(h -> all.addAll(List.of(h.middle() + h.reach(), h.middle() - h.reach())));
        all.removeIf(a -> holes.stream().anyMatch(h -> Math.abs(a - h.middle()) < h.reach() - 1e-9));
        return List.copyOf(all);
    }
}
