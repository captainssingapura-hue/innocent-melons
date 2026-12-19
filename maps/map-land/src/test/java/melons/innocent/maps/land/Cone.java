package melons.innocent.maps.land;

import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;

/**
 * A land made up for the tests: a hill falling 1 m in {@code run} every way from its top, 500 m over the land's nothing
 * and so far east and north of its middle; snow from 400 m up, grass under that.
 */
record Cone(double x, double z, double run) implements Heights {

    static final double TOP = 500;

    @Override
    public double high(final double across, final double along) {
        return 100 * TOP - Math.hypot(across - 100 * x, along - 100 * z) / run;
    }

    @Override
    public Ground cover(final double high, final double upward) {
        return high > 40_000 ? Ground.SNOW : Ground.GRASS;
    }

    /** It, 4 km across and 2 km deep. */
    Relief land() {
        return new Relief(this, 400_000, 200_000, 100_000, 3_125);
    }
}
