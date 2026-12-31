package melons.innocent.road.tracing;

/**
 * As many sums as unknowns, solved together, where what each says of another's unknown the other says of its: as it is
 * with those by which a line is moved nearest. It takes a sixth of the work {@link Solved} does.
 *
 * @param rows each sum's counts of each unknown and, last, what it comes to
 */
record Evened(double[][] rows) {

    /** Each unknown. */
    double[] answers() {
        final int n = rows.length;
        final double[][] half = new double[n][];
        final double[] answers = new double[n];
        for (int k = 0; k < n; k++) {
            half[k] = new double[k + 1];
            for (int j = 0; j <= k; j++) {
                double left = rows[k][j];
                for (int i = 0; i < j; i++) {
                    left -= half[k][i] * half[j][i];
                }
                half[k][j] = j < k ? left / half[j][j] : Math.sqrt(Math.max(left, Double.MIN_NORMAL));
            }
        }
        for (int k = 0; k < n; k++) {
            double left = rows[k][n];
            for (int i = 0; i < k; i++) {
                left -= half[k][i] * answers[i];
            }
            answers[k] = left / half[k][k];
        }
        for (int k = n - 1; k >= 0; k--) {
            double left = answers[k];
            for (int i = k + 1; i < n; i++) {
                left -= half[i][k] * answers[i];
            }
            answers[k] = left / half[k][k];
        }
        return answers;
    }
}
