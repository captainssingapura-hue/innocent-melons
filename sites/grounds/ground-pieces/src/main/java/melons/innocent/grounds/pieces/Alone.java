package melons.innocent.grounds.pieces;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Grown;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Housed;
import melons.innocent.grounds.core.Still;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.DoubleBinaryOperator;

/**
 * A piece's heights as it is shown by itself: the land's, with what is chosen to be on it and nothing else; and a block
 * with a level foot, a little under the lowest of it, as one of a sand table's is, so that it is whole from wherever it
 * is looked at over level.
 *
 * @param land the land
 * @param has  what is on it
 * @param at   how high its foot is, in centimetres
 */
record Alone(Heights land, Set<Has> has, double at) implements Heights {

    /** How far its foot is under the lowest of it, and how far apart it is looked at for that, in centimetres. */
    private static final double UNDER = 300;
    private static final double LOOKED = 500;

    /** {@code land} so far each way about its middle, with {@code has} on it. */
    Alone(final Heights land, final Set<Has> has, final int metres) {
        double least = Double.MAX_VALUE;
        final double half = metres * 100 / 2.0;
        for (double x = -half; x <= half; x += LOOKED) {
            for (double z = -half; z <= half; z += LOOKED) {
                least = Math.min(least, land.high(x, z));
            }
        }
        this(land, has, least - UNDER);
    }

    Alone {
        has = Set.copyOf(has);
    }

    @Override
    public Optional<Double> foot() {
        return Optional.of(at);
    }

    @Override
    public double high(final double across, final double along) {
        return land.high(across, along);
    }

    @Override
    public Ground ofItsRock(final Ground covers) {
        return land.ofItsRock(covers);
    }

    @Override
    public Ground cover(final double high, final double upward) {
        return land.cover(high, upward);
    }

    @Override
    public Ground cover(final double across, final double along, final double high, final double upward) {
        return land.cover(across, along, high, upward);
    }

    @Override
    public boolean underSnow(final double across, final double along, final double high, final double upward) {
        return land.underSnow(across, along, high, upward);
    }

    @Override
    public boolean wet(final double across, final double along, final double high, final double upward) {
        return land.wet(across, along, high, upward);
    }

    @Override
    public double apart(final double usual) {
        return land.apart(usual);
    }

    @Override
    public Optional<Spot> faces(final double across, final double along) {
        return land.faces(across, along);
    }

    @Override
    public List<Still.Lying> waters(final DoubleBinaryOperator high) {
        return has.contains(Has.WATER) ? land.waters(high) : List.of();
    }

    @Override
    public List<Housed> houses(final DoubleBinaryOperator high) {
        return has.contains(Has.HOUSES) ? land.houses(high) : List.of();
    }

    @Override
    public List<Housed> houses(final double across, final double along, final double reach,
                               final DoubleBinaryOperator high) {
        return has.contains(Has.HOUSES) ? land.houses(across, along, reach, high) : List.of();
    }

    @Override
    public boolean grows() {
        return land.grows() && (has.contains(Has.TREES) || has.contains(Has.LOW));
    }

    @Override
    public List<Grown> grown(final DoubleBinaryOperator high) {
        return grows() ? chosen(land.grown(high)) : List.of();
    }

    @Override
    public List<Grown> grown(final double across, final double along, final double reach,
                             final DoubleBinaryOperator high) {
        return grows() ? chosen(land.grown(across, along, reach, high)) : List.of();
    }

    private List<Grown> chosen(final List<Grown> all) {
        return all.stream().filter(one -> has.contains(one.sort().tree() ? Has.TREES : Has.LOW)).toList();
    }
}
