package melons.innocent.maps.offroad;

import melons.innocent.grounds.core.Ground;

/**
 * A level strip of one kind of ground, long enough to get up to speed on and to stop on again, and wide enough to turn
 * a little; the next one beginning where it ends, so that a car may have two wheels on either.
 *
 * @param called what it is called
 * @param ground what it is made of
 * @param west   how far across it begins, in metres
 */
record Strip(String called, Ground ground, double west) implements Piece {

    /** How wide it is, and how far each way along from the park's middle it goes, in metres. */
    static final double WIDE = 20;
    private static final double LONG = 100;

    @Override
    public double high(final double across, final double along) {
        return 0;
    }

    @Override
    public Plot plot() {
        return new Plot(west, -LONG, west + WIDE, LONG);
    }
}
