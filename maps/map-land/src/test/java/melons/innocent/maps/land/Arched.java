package melons.innocent.maps.land;

import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;

/**
 * A land made up for the tests: one ridge, bent north in the middle, with a saddle halfway along it; its flanks fall
 * 1 m in 2 to either side.
 */
record Arched() implements Heights {

    static final double SADDLE = 420;

    /** How far north the ridge is, so far east. */
    double ridge(final double east) {
        return 600 * Math.cos(east / 1_500 * Math.PI / 2);
    }

    @Override
    public double high(final double across, final double along) {
        final double east = across / 100;
        final double top = SADDLE + 80 * Math.pow(Math.sin(east / 1_500 * Math.PI), 2);
        return 100 * (top - 0.5 * Math.abs(along / 100 - ridge(east)));
    }

    @Override
    public Ground cover(final double high, final double upward) {
        return Ground.GRASS;
    }

    /** It, 4 km across and 2 km deep, known every 25 m. */
    Relief land() {
        return new Relief(this, 400_000, 200_000, 100_000, 2_500);
    }
}
