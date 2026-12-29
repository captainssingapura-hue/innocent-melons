package melons.innocent.grounds.walk;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Growing;
import melons.innocent.grounds.core.Grown;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Woods;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.DoubleBinaryOperator;

/**
 * A made-up slope with a wood fifteen metres high over everything west of its middle line, a tree at each ten metres,
 * and grass everywhere, a patch at each ten; drawn down to points three metres apart. It knows how high its woods are,
 * and has no list of all its trees.
 *
 * @param wooded whether it says anything of its woods
 */
record Grove(boolean wooded) implements Heights, Woods {

    static final double TALL = 1_500;
    private static final double APART = 1_000;

    @Override
    public double high(final double across, final double along) {
        return 15_000 + across / 20 + along / 4;
    }

    @Override
    public Ground cover(final double high, final double upward) {
        return Ground.GRASS;
    }

    @Override
    public Ground cover(final double across, final double along, final double high, final double upward) {
        return across < 0 ? Ground.FOREST : Ground.GRASS;
    }

    @Override
    public double apart(final double usual) {
        return usual / 8;
    }

    @Override
    public Optional<Woods> woods() {
        return wooded ? Optional.of(this) : Optional.empty();
    }

    @Override
    public double over(final double across, final double along) {
        return across < 0 ? TALL : 0;
    }

    @Override
    public List<Grown> standing(final double across, final double along, final double reach,
                                final DoubleBinaryOperator high) {
        final List<Grown> near = new ArrayList<>();
        for (double x = Math.ceil((across - reach) / APART) * APART; x <= across + reach; x += APART) {
            for (double z = Math.ceil((along - reach) / APART) * APART; z <= along + reach; z += APART) {
                if (x < 0) {
                    near.add(new Grown(new Spot(x, high.applyAsDouble(x, z), z), new Spot(0, 1, 0), 0, 1,
                            Growing.BROADLEAF));
                }
            }
        }
        return near;
    }

    @Override
    public List<Grown> low(final double across, final double along, final double reach,
                           final DoubleBinaryOperator high) {
        final List<Grown> near = new ArrayList<>();
        for (double x = Math.ceil((across - reach) / APART) * APART; x <= across + reach; x += APART) {
            for (double z = Math.ceil((along - reach) / APART) * APART; z <= along + reach; z += APART) {
                near.add(new Grown(new Spot(x, high.applyAsDouble(x, z), z), new Spot(0, 1, 0), 0, 1, Growing.GRASS));
            }
        }
        return near;
    }
}
