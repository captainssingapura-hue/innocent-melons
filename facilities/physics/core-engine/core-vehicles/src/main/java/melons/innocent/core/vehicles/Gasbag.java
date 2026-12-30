package melons.innocent.core.vehicles;

import melons.innocent.core.motion.Spot;

/**
 * What holds an airship up: a long round bag of gas lighter than the air it stands in place of, and in it, bags of air
 * let out as the gas grows. In metres and kilograms.
 *
 * @param middle where its middle is, from the airship's own nought
 * @param length how long it is
 * @param reach  how far it reaches from the line down its middle, where it is thickest
 * @param lifts  how heavy the air is that it stands in place of, by the sea
 * @param till   how thin the air may be, of what it is by the sea, before gas has to be let out
 */
public record Gasbag(Spot middle, double length, double reach, double lifts, double till) {

    public Gasbag {
        if (!(length > 2 * reach && reach > 0 && lifts > 0 && till > 0 && till <= 1)) {
            throw new IllegalArgumentException("it is longer than it is thick, and lifts something: " + length + ", "
                    + reach + ", " + lifts);
        }
    }

    /** How far it reaches from its middle line, so far ahead of its middle. */
    public double reach(final double along) {
        final double share = 2 * along / length;
        return reach * Math.sqrt(Math.max(0, 1 - share * share));
    }

    /** The same seen from {@code from}. */
    public Gasbag from(final Spot from) {
        return new Gasbag(middle.minus(from), length, reach, lifts, till);
    }
}
