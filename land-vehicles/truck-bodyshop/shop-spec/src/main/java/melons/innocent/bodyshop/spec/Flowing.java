package melons.innocent.bodyshop.spec;

import java.util.List;

/**
 * A smooth line through some places, never going past one before it turns back: between two of them it stays between
 * those (a cubic on each stretch, its slopes held down as Fritsch and Carlson do). Beyond its ends, as it is there.
 *
 * @param at  where the places are, each further on than the last
 * @param how high it is at each
 */
public record Flowing(List<Double> at, List<Double> how) {

    public Flowing {
        at = List.copyOf(at);
        how = List.copyOf(how);
        if (at.size() < 2 || at.size() != how.size()) {
            throw new IllegalArgumentException("two places or more, each of a height");
        }
        for (int k = 1; k < at.size(); k++) {
            if (at.get(k) <= at.get(k - 1)) {
                throw new IllegalArgumentException("each further on than the last: " + at);
            }
        }
    }

    /** How high it is at {@code x}. */
    public double of(final double x) {
        final int last = at.size() - 1;
        if (x <= at.getFirst()) {
            return how.getFirst();
        }
        if (x >= at.get(last)) {
            return how.get(last);
        }
        int k = 0;
        while (x > at.get(k + 1)) {
            k++;
        }
        final double wide = at.get(k + 1) - at.get(k);
        final double t = (x - at.get(k)) / wide;
        final double a = slope(k) * wide;
        final double b = slope(k + 1) * wide;
        return how.get(k) * (1 + 2 * t) * (1 - t) * (1 - t) + a * t * (1 - t) * (1 - t)
                + how.get(k + 1) * t * t * (3 - 2 * t) - b * t * t * (1 - t);
    }

    /** How steep it is at place {@code k}: level where it turns, and at most what keeps it between the two. */
    private double slope(final int k) {
        if (k == 0 || k == at.size() - 1) {
            return k == 0 ? steep(0) : steep(k - 1);
        }
        final double before = steep(k - 1);
        final double after = steep(k);
        return before * after <= 0 ? 0 : 2 * before * after / (before + after);
    }

    private double steep(final int k) {
        return (how.get(k + 1) - how.get(k)) / (at.get(k + 1) - at.get(k));
    }
}
