package melons.innocent.extended.travel;

import java.util.function.UnaryOperator;

/**
 * As many figures as there are things that must come to nought, found by going downhill from where they are: how each
 * thing changes with each figure is measured, and the figures moved to where that says all are nought, again and again.
 *
 * @param off how far off each thing is, by the figures; as many as there are figures
 */
public record Solved(UnaryOperator<double[]> off) {

    private static final int TIMES = 40;
    private static final double NEAR = 1e-10;
    private static final double STEP = 1e-6;

    /** The figures at which all are nought, looked for from {@code from}. */
    public double[] from(final double[] from) {
        double[] at = from.clone();
        for (int k = 0; k < TIMES; k++) {
            final double[] now = off.apply(at);
            if (most(now) < NEAR) {
                return at;
            }
            at = moved(at, now);
        }
        throw new IllegalArgumentException("they do not come to nought");
    }

    private double most(final double[] all) {
        double most = 0;
        for (final double one : all) {
            most = Math.max(most, Math.abs(one));
        }
        return most;
    }

    /** Where the way each thing changes at {@code at} says all are nought. */
    private double[] moved(final double[] at, final double[] now) {
        final int n = at.length;
        final double[][] rows = new double[n][n + 1];
        for (int j = 0; j < n; j++) {
            final double[] nudged = at.clone();
            nudged[j] += STEP;
            final double[] then = off.apply(nudged);
            for (int i = 0; i < n; i++) {
                rows[i][j] = (then[i] - now[i]) / STEP;
            }
        }
        for (int i = 0; i < n; i++) {
            rows[i][n] = -now[i];
        }
        cleared(rows);
        final double[] next = at.clone();
        for (int i = 0; i < n; i++) {
            next[i] += rows[i][n] / rows[i][i];
        }
        return next;
    }

    /** Each figure left in one row alone, the largest taken first. */
    private void cleared(final double[][] rows) {
        final int n = rows.length;
        for (int i = 0; i < n; i++) {
            int best = i;
            for (int k = i + 1; k < n; k++) {
                best = Math.abs(rows[k][i]) > Math.abs(rows[best][i]) ? k : best;
            }
            final double[] held = rows[i];
            rows[i] = rows[best];
            rows[best] = held;
            for (int k = 0; k < n; k++) {
                final double share = k == i ? 0 : rows[k][i] / rows[i][i];
                for (int j = i; j <= n && share != 0; j++) {
                    rows[k][j] -= share * rows[i][j];
                }
            }
        }
    }
}
