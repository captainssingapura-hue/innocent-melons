package melons.innocent.grounds.core;

import melons.innocent.core.motion.Spot;

import java.util.List;
import java.util.Optional;
import java.util.function.DoubleBinaryOperator;

/**
 * Heights that are another land's but for what whoever makes them says otherwise: everything not said is as it is
 * there.
 */
public interface Overlaid extends Heights {

    /** The heights as they were. */
    Heights land();

    @Override
    default Ground cover(final double high, final double upward) {
        return land().cover(high, upward);
    }

    @Override
    default Ground cover(final double across, final double along, final double high, final double upward) {
        return land().cover(across, along, high, upward);
    }

    @Override
    default boolean underSnow(final double across, final double along, final double high, final double upward) {
        return land().underSnow(across, along, high, upward);
    }

    @Override
    default boolean wet(final double across, final double along, final double high, final double upward) {
        return land().wet(across, along, high, upward);
    }

    @Override
    default Ground ofItsRock(final Ground covers) {
        return land().ofItsRock(covers);
    }

    @Override
    default List<Still.Lying> waters(final DoubleBinaryOperator high) {
        return land().waters(high);
    }

    @Override
    default Optional<Lakes> lakes() {
        return land().lakes();
    }

    @Override
    default List<Housed> houses(final DoubleBinaryOperator high) {
        return land().houses(high);
    }

    @Override
    default List<Housed> houses(final double across, final double along, final double reach,
                                final DoubleBinaryOperator high) {
        return land().houses(across, along, reach, high);
    }

    @Override
    default List<Grown> grown(final DoubleBinaryOperator high) {
        return land().grown(high);
    }

    @Override
    default List<Grown> grown(final double across, final double along, final double reach,
                              final DoubleBinaryOperator high) {
        return land().grown(across, along, reach, high);
    }

    @Override
    default boolean grows() {
        return land().grows();
    }

    @Override
    default Optional<Woods> woods() {
        return land().woods();
    }

    @Override
    default double apart(final double usual) {
        return land().apart(usual);
    }

    @Override
    default Optional<Double> foot() {
        return land().foot();
    }

    @Override
    default Optional<Spot> faces(final double across, final double along) {
        return land().faces(across, along);
    }
}
