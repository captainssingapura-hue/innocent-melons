package melons.innocent.vehicles.mocks;

import java.util.Arrays;
import java.util.List;

/**
 * A figure that changes along a vehicle: straight from each of its knots to the next, and level past the last.
 *
 * @param knots where it is so much, and how much, from the hindmost to the foremost
 */
record Line(List<double[]> knots) {

    Line(final double[]... knots) {
        this(List.of(knots));
    }

    /** The same all along. */
    Line(final double same) {
        this(new double[] {0, same});
    }

    /** How much it is so far {@code along}. */
    double at(final double along) {
        double[] before = knots.getFirst();
        for (final double[] knot : knots) {
            if (along <= knot[0]) {
                return knot[0] == before[0] ? knot[1] : before[1] + (knot[1] - before[1]) * (along - before[0])
                        / (knot[0] - before[0]);
            }
            before = knot;
        }
        return before[1];
    }

    /** Where its knots are. */
    double[] places() {
        return knots.stream().flatMapToDouble(knot -> Arrays.stream(knot, 0, 1)).toArray();
    }
}
