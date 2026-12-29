package melons.innocent.grounds.stated;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Grown;
import melons.innocent.grounds.core.Woods;

import java.util.List;
import java.util.function.DoubleBinaryOperator;

/**
 * The woods of a land as many of whose trees stand still as it is stated, and nothing where none does now.
 *
 * @param said  the land
 * @param woods its woods as they are of themselves
 */
record StillStanding(Restated said, Woods woods) implements Woods {

    @Override
    public double over(final double across, final double along) {
        return said.stays(new Spot(across, said.high(across, along), along), true) ? woods.over(across, along) : 0;
    }

    @Override
    public List<Grown> standing(final double across, final double along, final double reach,
                                final DoubleBinaryOperator high) {
        return said.growing(woods.standing(across, along, reach, high));
    }

    @Override
    public List<Grown> low(final double across, final double along, final double reach,
                           final DoubleBinaryOperator high) {
        return said.growing(woods.low(across, along, reach, high));
    }
}
