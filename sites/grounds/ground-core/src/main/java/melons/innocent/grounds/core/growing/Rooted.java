package melons.innocent.grounds.core.growing;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Grown;

import java.util.List;
import java.util.Optional;

/**
 * What grows on a block's ground: of all that would grow there, whatever has its foot on ground that is the block's and
 * finds what it needs in what that leaves it. It stands on the block's ground, as high as that is. What grows low comes
 * in patches metres wide, and a patch that reaches over ground where it could not grow is not there either.
 *
 * @param wild what would grow there
 * @param its  the ground that is the block's
 */
record Rooted(Wild wild, Its its) implements Grows {

    /** At how many spots across a patch, and along it, it is looked at what is there: its two edges and its middle. */
    private static final int EACH_WAY = 3;

    @Override
    public double over(final double across, final double along) {
        return left(across, along).filter(Left::woods).map(left -> Math.min(wild.over(across, along), left.room()))
                .orElse(0.0);
    }

    @Override
    public List<Grown> standing(final double across, final double along, final double reach) {
        return rooted(wild.standing(across, along, reach));
    }

    @Override
    public List<Grown> low(final double across, final double along, final double reach) {
        return rooted(wild.low(across, along, reach)).stream().filter(this::spreads).toList();
    }

    /** Whether a patch may grow at its corners and its edges' middles too, whoever has the ground there. */
    private boolean spreads(final Grown patch) {
        final double aside = patch.sort().aside() * patch.sized();
        for (int spot = 0; spot < EACH_WAY * EACH_WAY; spot++) {
            final double across = patch.foot().across() + (spot % EACH_WAY - 1) * aside;
            final double along = patch.foot().along() + (spot / EACH_WAY - 1) * aside;
            if (its.grounds().at(across, along, wild.land().natural(across, along)).filter(owned -> !owned.left().lets(
                    patch)).isPresent()) {
                return false;
            }
        }
        return true;
    }

    private Optional<Left> left(final double across, final double along) {
        return its.left(across, along, wild.land().natural(across, along));
    }

    private List<Grown> rooted(final List<Grown> all) {
        return all.stream().flatMap(one -> left(one.foot().across(), one.foot().along()).filter(left -> left.lets(one))
                .map(left -> on(one, left.up())).stream()).toList();
    }

    /** It on ground so high: the very same, where that is the land's. */
    private Grown on(final Grown one, final double up) {
        final Spot foot = one.foot();
        return foot.up() == up ? one : new Grown(new Spot(foot.across(), up, foot.along()), new Spot(0, 1, 0), one
                .turned(), one.sized(), one.sort(), one.look());
    }
}
