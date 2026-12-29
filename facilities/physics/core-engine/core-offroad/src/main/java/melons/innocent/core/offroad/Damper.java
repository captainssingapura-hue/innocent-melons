package melons.innocent.core.offroad;

/**
 * What keeps a wheel's spring from bouncing, in newtons and metres a second.
 *
 * @param rising  how hard it is held back going up, for each metre a second
 * @param falling the same going down
 * @param rubs    how hard its spring rubs, however slowly it goes
 */
public record Damper(double rising, double falling, double rubs) {

    /** How fast a spring goes when it rubs all it can: slower, it rubs less, so that it comes to rest. */
    private static final double RUBS = 0.05;

    /** How hard it holds back a wheel that rises so fast; less than nought, one that falls. */
    double held(final double fast) {
        return fast * (fast > 0 ? rising : falling) + rubs * Math.clamp(fast / RUBS, -1, 1);
    }
}
