package melons.innocent.bodyshop.strength;

/**
 * So many equations, as many unknowns, each telling on the others as they on it: solved by taking out one at a time.
 *
 * @param sides what each unknown counts for in each; changed as it is solved
 */
record Solved(double[][] sides) {

    /** The unknowns that make the equations come to {@code wanted}. */
    double[] of(final double[] wanted) {
        final int many = sides.length;
        final double[] known = wanted.clone();
        for (int k = 0; k < many; k++) {
            final double[] row = sides[k];
            if (!(row[k] > 0)) {
                throw new IllegalStateException("nothing holds it the way " + k);
            }
            for (int i = k + 1; i < many; i++) {
                final double share = row[i] / row[k];
                if (share != 0) {
                    final double[] other = sides[i];
                    for (int j = i; j < many; j++) {
                        other[j] -= share * row[j];
                    }
                    known[i] -= share * known[k];
                }
            }
        }
        for (int k = many - 1; k >= 0; k--) {
            for (int j = k + 1; j < many; j++) {
                known[k] -= sides[k][j] * known[j];
            }
            known[k] /= sides[k][k];
        }
        return known;
    }
}
