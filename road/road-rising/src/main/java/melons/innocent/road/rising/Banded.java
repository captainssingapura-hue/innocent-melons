package melons.innocent.road.rising;

import java.util.List;

/**
 * How each road pulls on its own places, the pull between roads left out but for what it does to each place alone: a
 * place pulls on the two either side of it and no further, so each road is solved straight through, from one end to the
 * other and back.
 */
final class Banded {

    private static final int REACH = 2;

    /** For each place, itself and the two before it, parted into a lower half and its turned copy. */
    private final double[][] lower;

    Banded(final Wishes wishes, final boolean[] counted, final int[] firsts) {
        final int n = wishes.count();
        this.lower = new double[REACH + 1][n];
        final int[] road = new int[n];
        for (int r = 0; r < firsts.length; r++) {
            for (int i = firsts[r]; i < (r + 1 < firsts.length ? firsts[r + 1] : n); i++) {
                road[i] = r;
            }
        }
        final List<Wishes.Wish> all = wishes.all();
        for (int k = 0; k < counted.length; k++) {
            if (counted[k]) {
                laid(all.get(k), road);
            }
        }
        parted(n);
    }

    private void laid(final Wishes.Wish wish, final int[] road) {
        for (int a = 0; a < wish.places().length; a++) {
            for (int b = 0; b < wish.places().length; b++) {
                final int i = wish.places()[a];
                final int back = i - wish.places()[b];
                // across two roads only what it does to each place alone
                final boolean own = road[wish.places()[0]] == road[wish.places()[wish.places().length - 1]];
                if (back >= 0 && back <= REACH && (back == 0 || own)) {
                    lower[back][i] += wish.care() * wish.times()[a] * wish.times()[b];
                }
            }
        }
    }

    private void parted(final int n) {
        for (int i = 0; i < n; i++) {
            for (int back = Math.min(REACH, i); back >= 0; back--) {
                double sum = lower[back][i];
                for (int k = back + 1; k <= REACH && k <= i; k++) {
                    sum -= lower[k][i] * lower[k - back][i - back];
                }
                lower[back][i] = back == 0 ? Math.sqrt(Math.max(sum, 1e-12)) : sum / lower[0][i - back];
            }
        }
    }

    /** What, pulled on so, comes to {@code pulled}. */
    double[] solved(final double[] pulled) {
        final double[] x = pulled.clone();
        for (int i = 0; i < x.length; i++) {
            for (int k = 1; k <= REACH && k <= i; k++) {
                x[i] -= lower[k][i] * x[i - k];
            }
            x[i] /= lower[0][i];
        }
        for (int i = x.length - 1; i >= 0; i--) {
            for (int k = 1; k <= REACH && i + k < x.length; k++) {
                x[i] -= lower[k][i + k] * x[i + k];
            }
            x[i] /= lower[0][i];
        }
        return x;
    }
}
