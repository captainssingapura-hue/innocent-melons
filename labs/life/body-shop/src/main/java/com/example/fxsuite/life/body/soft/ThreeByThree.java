package com.example.fxsuite.life.body.soft;

/** Sums with matrices of three rows and three columns, each its nine numbers by rows. */
final class ThreeByThree {

    /** {@code a} times {@code b}. */
    double[] times(final double[] a, final double[] b) {
        final double[] m = new double[9];
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                m[3 * r + c] = a[3 * r] * b[c] + a[3 * r + 1] * b[3 + c] + a[3 * r + 2] * b[6 + c];
            }
        }
        return m;
    }

    /** The determinant of {@code m}: how many times as much room what it carries takes. */
    double det(final double[] m) {
        return m[0] * (m[4] * m[8] - m[5] * m[7]) - m[1] * (m[3] * m[8] - m[5] * m[6])
                + m[2] * (m[3] * m[7] - m[4] * m[6]);
    }

    /** Into {@code p}, how {@code f}'s determinant changes with each of its numbers: its cofactors, by rows. */
    void cofactor(final double[] f, final double[] p) {
        p[0] = f[4] * f[8] - f[5] * f[7];
        p[1] = f[5] * f[6] - f[3] * f[8];
        p[2] = f[3] * f[7] - f[4] * f[6];
        p[3] = f[2] * f[7] - f[1] * f[8];
        p[4] = f[0] * f[8] - f[2] * f[6];
        p[5] = f[1] * f[6] - f[0] * f[7];
        p[6] = f[1] * f[5] - f[2] * f[4];
        p[7] = f[2] * f[3] - f[0] * f[5];
        p[8] = f[0] * f[4] - f[1] * f[3];
    }

    /** Into {@code r}, by rows, the turn of the quaternion {@code w}, {@code x}, {@code y}, {@code z}. */
    void rotation(final double w, final double x, final double y, final double z, final double[] r) {
        r[0] = 1 - 2 * (y * y + z * z);
        r[1] = 2 * (x * y - w * z);
        r[2] = 2 * (x * z + w * y);
        r[3] = 2 * (x * y + w * z);
        r[4] = 1 - 2 * (x * x + z * z);
        r[5] = 2 * (y * z - w * x);
        r[6] = 2 * (x * z - w * y);
        r[7] = 2 * (y * z + w * x);
        r[8] = 1 - 2 * (x * x + y * y);
    }
}
