package melons.innocent.glm.rider;

/**
 * A few equations in as many unknowns solved at once, as the normal equations of a least-squares step are: by
 * elimination, the largest left in each column taken to eliminate with.
 */
final class Normal {

    private static final double NOTHING = 1e-12;

    /** The {@code x} that makes {@code a} times it {@code b}; {@code a} square, every equation its own. */
    double[] solved(final double[][] a, final double[] b) {
        final int n = b.length;
        final double[][] m = new double[n][];
        for (int r = 0; r < n; r++) {
            m[r] = new double[n + 1];
            System.arraycopy(a[r], 0, m[r], 0, n);
            m[r][n] = b[r];
        }
        for (int c = 0; c < n; c++) {
            int largest = c;
            for (int r = c + 1; r < n; r++) {
                largest = Math.abs(m[r][c]) > Math.abs(m[largest][c]) ? r : largest;
            }
            final double[] row = m[c];
            m[c] = m[largest];
            m[largest] = row;
            if (Math.abs(m[c][c]) < NOTHING) {
                throw new IllegalArgumentException("the equations do not tell column " + c + " apart");
            }
            for (int r = c + 1; r < n; r++) {
                final double f = m[r][c] / m[c][c];
                for (int k = c; k <= n; k++) {
                    m[r][k] -= f * m[c][k];
                }
            }
        }
        final double[] x = new double[n];
        for (int r = n - 1; r >= 0; r--) {
            double sum = m[r][n];
            for (int k = r + 1; k < n; k++) {
                sum -= m[r][k] * x[k];
            }
            x[r] = sum / m[r][r];
        }
        return x;
    }
}
