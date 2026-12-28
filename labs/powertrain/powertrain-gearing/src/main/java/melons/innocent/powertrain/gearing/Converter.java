package melons.innocent.powertrain.gearing;

/**
 * A torque converter: oil flung by a wheel the engine turns drives another, the gearbox's; the more of it the faster
 * the one turns than the other, and harder than the engine pulls while the other is slow. A clutch in it locks both
 * together.
 *
 * @param factor how many turns a minute the engine makes against it, its other wheel standing, for each root of a
 *               newton metre it pulls
 * @param most   how many times as hard it turns the other wheel while that stands
 * @param even   the share of the engine's speed the other turns at by when it is turned no harder than the engine pulls
 * @param grip   how hard its clutch holds while it is closing, in newton metres
 * @param heavy  how hard its other wheel is to speed up, with what turns with it, in kilogram square metres
 */
public record Converter(double factor, double most, double even, double grip, double heavy) {

    /** The engine this much the slower than the gearbox, coasting, is turned by it only so much as readily. */
    private static final double BACK = 0.6;
    private static final int STEEP = 5;

    public Converter {
        if (!(factor > 0 && most >= 1 && even > 0 && even < 1 && grip > 0 && heavy > 0)) {
            throw new IllegalArgumentException("a converter that turns something: " + factor + ", " + most);
        }
    }

    /**
     * What it takes from the engine and what it gives the gearbox, in newton metres; both less than nought where the
     * gearbox turns the engine.
     */
    public record Passed(double taken, double given) {
    }

    /** What passes with the engine at {@code revs} and the gearbox at {@code turned}, in turns a minute. */
    public Passed passed(final double revs, final double turned) {
        if (turned > revs) {
            final double back = -BACK * flung(turned) * less(Math.max(0, revs) / turned);
            return new Passed(back, back);
        }
        if (revs <= 0) {
            return new Passed(0, 0);
        }
        final double share = Math.max(0, turned / revs);
        final double taken = flung(revs) * less(share);
        return new Passed(taken, taken * Math.max(1, most - (most - 1) * share / even));
    }

    private double flung(final double revs) {
        return revs / factor * (revs / factor);
    }

    private double less(final double share) {
        return 1 - Math.pow(share, STEEP);
    }
}
