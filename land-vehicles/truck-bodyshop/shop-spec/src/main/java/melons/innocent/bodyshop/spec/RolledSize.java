package melons.innocent.bodyshop.spec;

/**
 * How big a rolled channel or I-beam is outside, and how thick its flanges are; how thick its web is, is said apart. In
 * centimetres.
 *
 * @param high   how high it is
 * @param wide   how wide its flanges are
 * @param flange how thick they are
 */
public record RolledSize(double high, double wide, double flange) {

    public RolledSize {
        if (flange <= 0 || high <= 2 * flange || wide <= 0) {
            throw new IllegalArgumentException("a web between two flanges: " + high + " by " + wide);
        }
    }
}
