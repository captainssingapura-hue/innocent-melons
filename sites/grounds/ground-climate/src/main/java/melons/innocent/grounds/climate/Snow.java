package melons.innocent.grounds.climate;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;
import java.util.OptionalDouble;
import java.util.function.DoubleUnaryOperator;
import java.util.stream.IntStream;

/**
 * What snow lies at every height, on ground that is level: how steep ground must be to shed it is the ground's to say.
 *
 * @param deep how deep it is at one height after another, from the lowest there is up, in whole centimetres
 */
public record Snow(List<Integer> deep) implements Scalar {

    private static final double LOWEST = -500;
    private static final double APART = 50;
    private static final int HEIGHTS = 191;
    /** How deep it must be to cover the ground, in centimetres. */
    private static final double COVERS = 3;

    public Snow {
        deep = List.copyOf(deep);
        if (deep.size() != HEIGHTS) {
            throw new IllegalArgumentException("snow is said at " + HEIGHTS + " heights, not " + deep.size());
        }
    }

    /** Snow as deep as {@code by} says so many metres over the sea. */
    Snow(final DoubleUnaryOperator by) {
        this(IntStream.range(0, HEIGHTS).mapToObj(one -> (int) Math.round(by.applyAsDouble(LOWEST + one * APART)))
                .toList());
    }

    /** How deep it is so many metres over the sea, in centimetres. */
    public double at(final double high) {
        final double at = Math.clamp((high - LOWEST) / APART, 0, HEIGHTS - 1);
        final int under = Math.min((int) at, HEIGHTS - 2);
        return deep.get(under) + (at - under) * (deep.get(under + 1) - deep.get(under));
    }

    /** From what height up it covers the ground; nothing, where it does nowhere. */
    public OptionalDouble from() {
        return IntStream.range(0, HEIGHTS).filter(one -> deep.get(one) >= COVERS).mapToDouble(one -> LOWEST + one
                * APART).findFirst();
    }

    @Override
    public String toString() {
        return from().isPresent() ? "snow from " + Math.round(from().getAsDouble()) + " m up" : "no snow";
    }
}
