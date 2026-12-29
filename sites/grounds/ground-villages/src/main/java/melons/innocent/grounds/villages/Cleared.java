package melons.innocent.grounds.villages;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Grown;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Lakes;
import melons.innocent.grounds.core.Still;
import melons.innocent.grounds.core.Woods;

import java.util.List;
import java.util.Optional;
import java.util.function.DoubleBinaryOperator;
import java.util.stream.Stream;

/**
 * A land's heights once its houses are truly there: as they were, but with no stand-ins for houses, and with nothing
 * growing where a house, its plinth or its steps are, nor where ground is kept for something else; a tree a little
 * further off than that, so that none leans through a wall.
 */
record Cleared(Heights heights, Homes homes) implements Heights {

    /** How far from a house a tree's foot is at the least, and how far the largest patch reaches each way. */
    private static final double TREE = 250;
    private static final double PATCH = 500;

    @Override
    public double high(final double across, final double along) {
        return heights.high(across, along);
    }

    @Override
    public Ground ofItsRock(final Ground covers) {
        return heights.ofItsRock(covers);
    }

    @Override
    public Ground cover(final double high, final double upward) {
        return heights.cover(high, upward);
    }

    @Override
    public Ground cover(final double across, final double along, final double high, final double upward) {
        return heights.cover(across, along, high, upward);
    }

    @Override
    public List<Still.Lying> waters(final DoubleBinaryOperator high) {
        return heights.waters(high);
    }

    @Override
    public Optional<Lakes> lakes() {
        return heights.lakes();
    }

    @Override
    public double apart(final double usual) {
        return heights.apart(usual);
    }

    @Override
    public Optional<Spot> faces(final double across, final double along) {
        return heights.faces(across, along);
    }

    @Override
    public boolean grows() {
        return heights.grows();
    }

    @Override
    public List<Grown> grown(final DoubleBinaryOperator high) {
        return clear(heights.grown(high), homes.all());
    }

    @Override
    public List<Grown> grown(final double across, final double along, final double reach,
                             final DoubleBinaryOperator high) {
        final List<Grown> all = heights.grown(across, along, reach, high);
        return all.isEmpty() ? all : clear(all, homes.near(across, along, reach + Homes.REACH + PATCH * 2));
    }

    @Override
    public Optional<Woods> woods() {
        return heights.woods().map(woods -> new Left(this, woods));
    }

    /** What is left of its woods: all but the trees a house or what else is there has no room for. */
    private record Left(Cleared land, Woods woods) implements Woods {

        @Override
        public double over(final double across, final double along) {
            final double over = woods.over(across, along);
            return over > 0 && land.taken(land.homes.near(across, along, Homes.REACH)).stream().anyMatch(ground -> ground
                    .off(new Spot(across, 0, along)) < TREE) ? 0 : over;
        }

        @Override
        public List<Grown> standing(final double across, final double along, final double reach,
                                    final DoubleBinaryOperator high) {
            final List<Grown> all = woods.standing(across, along, reach, high);
            return all.isEmpty() ? all : land.clear(all, land.homes.near(across, along, reach + Homes.REACH + TREE));
        }

        @Override
        public List<Grown> low(final double across, final double along, final double reach,
                               final DoubleBinaryOperator high) {
            final List<Grown> all = woods.low(across, along, reach, high);
            return all.isEmpty() ? all : land.clear(all, land.homes.near(across, along, reach + Homes.REACH + PATCH
                    * 2));
        }
    }

    private List<Oblong> taken(final List<Home> near) {
        return Stream.concat(near.stream().map(Home::ground), homes.kept().stream()).toList();
    }

    private List<Grown> clear(final List<Grown> all, final List<Home> near) {
        final List<Oblong> taken = taken(near);
        return taken.isEmpty() ? all : all.stream().filter(one -> taken.stream().noneMatch(ground -> on(one, ground)))
                .toList();
    }

    /** Whether something grows on a piece of ground, or too near it. */
    private boolean on(final Grown one, final Oblong ground) {
        final double x = one.foot().across() - ground.middle().across();
        final double z = one.foot().along() - ground.middle().along();
        final double most = ground.reach() + 2 * PATCH;
        if (x * x + z * z > most * most) {
            return false;
        }
        // a patch is turned a quarter round or not at all, and is square
        return one.sort().tree() ? ground.off(one.foot()) < TREE : new Oblong(one.foot().across(), one.foot().along(),
                one.sort().aside(), one.sort().aside()).meets(ground, 0);
    }
}
