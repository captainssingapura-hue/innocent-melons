package melons.innocent.maps.testroads;

import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;

/** Land that is as high everywhere and all grass: the roads' own height of nothing is its surface. */
public record LevelLand() implements Heights {

    /** How high its surface is over where it begins, in centimetres, so that there is land to dig in. */
    private static final double DEEP = 5_000;
    private static final double SIDE = 1_600_000;
    private static final double LONG = 1_400_000;
    private static final double TILE = 100_000;
    private static final double APART = 1_000;

    @Override
    public double high(final double across, final double along) {
        return DEEP;
    }

    @Override
    public Ground cover(final double high, final double upward) {
        return Ground.GRASS;
    }

    /** It, 16 km by 14. */
    public Relief relief() {
        return new Relief(this, SIDE, LONG, TILE, APART);
    }

    /** How high its own height of nothing is as the roads are told, in centimetres. */
    public double datum() {
        return -DEEP;
    }
}
