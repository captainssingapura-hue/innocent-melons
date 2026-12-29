package melons.innocent.grounds.climate;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.OptionalDouble;
import java.util.function.DoubleUnaryOperator;

/**
 * What snow lies at every height, on ground that is level: how steep ground must be to shed it is the ground's to say.
 *
 * @param deep how deep it is, in whole centimetres
 */
public record Snow(ByHeight deep) implements Scalar {

    /** How deep it must be to cover the ground, in centimetres. */
    private static final double COVERS = 3;

    /** Snow as deep as {@code by} says so many metres over the sea. */
    Snow(final DoubleUnaryOperator by) {
        this(new ByHeight(by));
    }

    /** How deep it is so many metres over the sea, in centimetres. */
    public double at(final double high) {
        return deep.at(high);
    }

    /** From what height up it covers the ground; nothing, where it does nowhere. */
    public OptionalDouble from() {
        return deep.from(COVERS);
    }

    @Override
    public String toString() {
        return from().isPresent() ? "snow from " + Math.round(from().getAsDouble()) + " m up" : "no snow";
    }
}
