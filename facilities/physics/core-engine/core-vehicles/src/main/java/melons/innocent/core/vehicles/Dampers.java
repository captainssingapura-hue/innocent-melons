package melons.innocent.core.vehicles;

/**
 * How an axle's springs are kept from bouncing. A damper is as a rule set to give more easily as its wheel goes up than
 * as it comes down again; and a spring of leaves rubs, leaf on leaf, which no damper does: it holds still what pushes
 * it less than that.
 *
 * @param rising  how well a wheel going up is damped, one being just enough never to overshoot
 * @param falling the same going down
 * @param rubs    how hard its springs rub, as a share of what they carry standing
 */
public record Dampers(double rising, double falling, double rubs) {

    public Dampers {
        if (!(rising >= 0 && falling >= 0 && rubs >= 0 && rubs < 1)) {
            throw new IllegalArgumentException("dampers hold back, and springs carry more than they rub: " + rising
                    + ", " + falling + ", " + rubs);
        }
    }

    /** Of springs that do not rub. */
    public Dampers(final double rising, final double falling) {
        this(rising, falling, 0);
    }
}
