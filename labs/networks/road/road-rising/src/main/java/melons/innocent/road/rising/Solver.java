package melons.innocent.road.rising;

import java.util.List;

/**
 * Finds the heights that miss what is wished of them by least, each miss counted as its square. Those wishes that more
 * will do for count only while they are short, so it is solved again and again, each time with those that were short
 * the last, until nothing moves that matters; and each time a little nearer and nearer, each step set right for
 * how stiff a road is along itself ({@link Banded}).
 */
final class Solver {

    private static final int ROUNDS = 80;
    private static final int STEPS = 4_000;
    /** How near nothing what is left to do is, beside what there was, to be done. */
    private static final double NEAR = 1e-6;
    /** How little the heights move, in metres, for it to be over. */
    private static final double STILL = 5e-4;

    private final Wishes wishes;
    private final int[] firsts;

    /** Of {@code wishes}, the places of each road beginning at {@code firsts}. */
    Solver(final Wishes wishes, final int[] firsts) {
        this.wishes = wishes;
        this.firsts = firsts;
    }

    /** The heights, looked for from {@code began}. */
    double[] heights(final double[] began) {
        double[] heights = began.clone();
        for (int round = 0; round < ROUNDS; round++) {
            final double[] before = heights;
            heights = solved(before, counted(before));
            double moved = 0;
            for (int i = 0; i < heights.length; i++) {
                moved = Math.max(moved, Math.abs(heights[i] - before[i]));
            }
            if (moved < STILL) {
                return heights;
            }
        }
        return heights;
    }

    private boolean[] counted(final double[] heights) {
        final List<Wishes.Wish> all = wishes.all();
        final boolean[] counted = new boolean[all.size()];
        for (int k = 0; k < counted.length; k++) {
            counted[k] = !all.get(k).least() || all.get(k).missed(heights) < 0;
        }
        return counted;
    }

    /** The best heights if only those {@code counted} count: by conjugate steps. */
    private double[] solved(final double[] from, final boolean[] counted) {
        final int n = wishes.count();
        final double[] x = from.clone();
        final double[] left = new double[n];
        for (int k = 0; k < counted.length; k++) {
            if (counted[k]) {
                final Wishes.Wish wish = wishes.all().get(k);
                spread(wish, -wish.care() * wish.missed(x), left);
            }
        }
        final Banded stiff = new Banded(wishes, counted, firsts);
        double[] eased = stiff.solved(left);
        double[] way = eased.clone();
        double size = times(left, eased);
        final double enough = NEAR * NEAR * Math.max(1, size);
        for (int step = 0; step < STEPS && size > enough; step++) {
            final double[] pulled = pulled(way, counted);
            final double far = size / times(way, pulled);
            for (int i = 0; i < n; i++) {
                x[i] += far * way[i];
                left[i] -= far * pulled[i];
            }
            eased = stiff.solved(left);
            final double next = times(left, eased);
            final double kept = next / size;
            size = next;
            for (int i = 0; i < n; i++) {
                way[i] = eased[i] + kept * way[i];
            }
        }
        return x;
    }

    private double[] pulled(final double[] way, final boolean[] counted) {
        final double[] pulled = new double[way.length];
        for (int k = 0; k < counted.length; k++) {
            if (counted[k]) {
                final Wishes.Wish wish = wishes.all().get(k);
                spread(wish, wish.care() * (wish.missed(way) + wish.amount()), pulled);
            }
        }
        return pulled;
    }

    private void spread(final Wishes.Wish wish, final double amount, final double[] over) {
        for (int k = 0; k < wish.places().length; k++) {
            over[wish.places()[k]] += wish.times()[k] * amount;
        }
    }

    private double times(final double[] a, final double[] b) {
        double sum = 0;
        for (int i = 0; i < a.length; i++) {
            sum += a[i] * b[i];
        }
        return sum;
    }
}
