package melons.innocent.road.tracing;

/**
 * As many sums as unknowns, solved together: each row a sum's counts of each unknown and, last, what it comes to. An
 * unknown no sum says anything of is nothing.
 *
 * @param rows them, written over as they are solved
 */
record Solved(double[][] rows) {

    /** Each unknown. */
    double[] answers() {
        final int n = rows.length;
        for (int c = 0; c < n; c++) {
            int pivot = c;
            for (int k = c + 1; k < n; k++) {
                pivot = Math.abs(rows[k][c]) > Math.abs(rows[pivot][c]) ? k : pivot;
            }
            final double[] swapped = rows[c];
            rows[c] = rows[pivot];
            rows[pivot] = swapped;
            for (int k = 0; k < n; k++) {
                final double factor = k == c || rows[c][c] == 0 ? 0 : rows[k][c] / rows[c][c];
                for (int j = c; j <= n && factor != 0; j++) {
                    rows[k][j] -= factor * rows[c][j];
                }
            }
        }
        final double[] answers = new double[n];
        for (int k = 0; k < n; k++) {
            answers[k] = rows[k][k] == 0 ? 0 : rows[k][n] / rows[k][k];
        }
        return answers;
    }
}
