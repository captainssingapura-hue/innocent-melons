package melons.innocent.extended.travel;

import java.util.function.DoubleUnaryOperator;

/**
 * A length that changes as a wheel goes up and down, looked up rather than worked out afresh: taken once at every
 * centimetre of its travel, straight between them, and going on straight past either end.
 */
public final class Tabled {

    private final double[] at;
    private final int reach;

    /** {@code length} by how far up the wheel is, from {@code reach} centimetres down to as far up. */
    public Tabled(final DoubleUnaryOperator length, final int reach) {
        this.reach = reach;
        this.at = new double[2 * reach + 1];
        for (int k = 0; k < at.length; k++) {
            at[k] = length.applyAsDouble(k - reach);
        }
    }

    /** How long it is with the wheel {@code up}. */
    public double of(final double up) {
        final int k = Math.clamp((int) Math.floor(up) + reach, 0, at.length - 2);
        return at[k] + (at[k + 1] - at[k]) * (up + reach - k);
    }

    /** How much longer it gets for each centimetre the wheel goes up from there. */
    public double grows(final double up) {
        final double within = Math.clamp(up, 1 - reach, reach - 1);
        return (of(within + 1) - of(within - 1)) / 2;
    }
}
