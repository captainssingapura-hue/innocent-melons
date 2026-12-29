package melons.innocent.grounds.climate;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;
import java.util.OptionalDouble;
import java.util.function.DoubleUnaryOperator;
import java.util.stream.IntStream;

/**
 * A figure that is one thing low down and another high up, in whole numbers: two that are the same everywhere are
 * equal.
 *
 * @param figures it at one height after another, from the lowest there is up
 */
public record ByHeight(List<Integer> figures) implements Scalar {

    private static final double LOWEST = -500;
    private static final double APART = 50;
    private static final int HEIGHTS = 191;

    public ByHeight {
        figures = List.copyOf(figures);
        if (figures.size() != HEIGHTS) {
            throw new IllegalArgumentException("it is said at " + HEIGHTS + " heights, not " + figures.size());
        }
    }

    /** What {@code by} says so many metres over the sea. */
    ByHeight(final DoubleUnaryOperator by) {
        this(IntStream.range(0, HEIGHTS).mapToObj(one -> (int) Math.round(by.applyAsDouble(LOWEST + one * APART)))
                .toList());
    }

    /** It so many metres over the sea. */
    public double at(final double high) {
        final double at = Math.clamp((high - LOWEST) / APART, 0, HEIGHTS - 1);
        final int under = Math.min((int) at, HEIGHTS - 2);
        return figures.get(under) + (at - under) * (figures.get(under + 1) - figures.get(under));
    }

    /** The lowest height at which it is as much as {@code least}; nothing, where it is nowhere. */
    OptionalDouble from(final double least) {
        return IntStream.range(0, HEIGHTS).filter(one -> figures.get(one) >= least).mapToDouble(one -> LOWEST + one
                * APART).findFirst();
    }
}
