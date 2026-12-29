package melons.innocent.grounds.real;

import melons.innocent.grounds.core.Grown;
import melons.innocent.grounds.core.Woods;

import java.util.List;
import java.util.function.DoubleBinaryOperator;

/** The woods of a place whose tree heights are known: as high as those are, and as close as its kind of woods is. */
record MappedWoods(Canopy canopy, Fields fields) implements Woods {

    @Override
    public double over(final double across, final double along) {
        return canopy.over(across, along);
    }

    @Override
    public List<Grown> standing(final double across, final double along, final double reach,
                                final DoubleBinaryOperator high) {
        return fields.trees(across, along, reach, high);
    }

    @Override
    public List<Grown> low(final double across, final double along, final double reach,
                           final DoubleBinaryOperator high) {
        return fields.low(across, along, reach, high);
    }
}
