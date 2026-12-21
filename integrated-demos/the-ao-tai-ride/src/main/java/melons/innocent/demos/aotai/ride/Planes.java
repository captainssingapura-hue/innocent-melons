package melons.innocent.demos.aotai.ride;

/**
 * The plane nearest a few spots, by least squares: {@code z} as {@code a + b x + c y}, the sum of the squares of how
 * far each spot is from it, up and down, the least it can be.
 */
final class Planes {

    /** {@code a}, {@code b} and {@code c} of the plane nearest {@code spots}, each spot its x, y and z. */
    double[] fitted(final double[][] spots) {
        final double[][] m = new double[3][4];
        for (final double[] s : spots) {
            final double[] row = {1, s[0], s[1]};
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {
                    m[r][c] += row[r] * row[c];
                }
                m[r][3] += row[r] * s[2];
            }
        }
        for (int c = 0; c < 3; c++) {
            for (int r = c + 1; r < 3; r++) {
                final double f = m[r][c] / m[c][c];
                for (int k = c; k < 4; k++) {
                    m[r][k] -= f * m[c][k];
                }
            }
        }
        final double[] x = new double[3];
        for (int r = 2; r >= 0; r--) {
            double sum = m[r][3];
            for (int k = r + 1; k < 3; k++) {
                sum -= m[r][k] * x[k];
            }
            x[r] = sum / m[r][r];
        }
        return x;
    }
}
