package melons.innocent.grounds.roads.finding;

import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;

/**
 * A land as the roads that are under some road leave it, for what is to be under that one to be found on.
 *
 * @param land   the land as it lies
 * @param others the roads, as that one has to know of them
 */
record Left(Relief land, Others.Of others) implements Heights {

    /** How far apart the points of its surface are, in centimetres: finer than a land's own, since a cutting is. */
    private static final double APART = 200;

    Relief relief() {
        return new Relief(this, land.side(), land.deep(), land.tile(), APART);
    }

    @Override
    public double high(final double across, final double along) {
        return others.left(across, along);
    }

    @Override
    public Ground ofItsRock(final Ground covers) {
        return land.ofItsRock(covers);
    }

    @Override
    public Ground cover(final double high, final double upward) {
        return land.cover(high, upward);
    }
}
