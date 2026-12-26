package melons.innocent.demos.resort;

import java.util.function.DoubleBinaryOperator;

/**
 * Heights evened out: a spot's height taken with those so far to its east, west, north and south, the five alike. The
 * measured heights have the tops of trees in them and are no finer than some tens of metres, so a spot's own is a
 * poor guide to which way a slope falls.
 *
 * @param heights the heights as measured
 * @param out     how far to each side, in metres
 */
public record Evened(DoubleBinaryOperator heights, double out) implements DoubleBinaryOperator {

    @Override
    public double applyAsDouble(final double east, final double north) {
        return (heights.applyAsDouble(east, north) + heights.applyAsDouble(east + out, north) + heights
                .applyAsDouble(east - out, north) + heights.applyAsDouble(east, north + out) + heights.applyAsDouble(
                        east, north - out)) / 5;
    }
}
