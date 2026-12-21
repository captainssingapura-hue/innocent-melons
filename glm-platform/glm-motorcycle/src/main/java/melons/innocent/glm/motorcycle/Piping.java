package melons.innocent.glm.motorcycle;

/**
 * How a motorcycle's exhaust is piped, as the gas goes through it, for what it sounds like: each header's length along
 * its way from its port to where the two meet, how far round a header is; the collector, from there to the muffler,
 * its length and how far round it is; and the muffler, its length and how far round it is. All taken from the
 * exhaust's own drawing ({@code Exhaust}), so the sound and the picture are of one pipe. In centimetres.
 *
 * <p>And what the drawing does not say, an estimate each, written here as the description's own: how the gas leaves
 * the muffler, by a tailpipe ({@link #tail()}, {@link #tailRound()}); and how the engine breathes in, by an intake
 * from the airbox's mouth through the throttle body to the heads' ports ({@link #intake()}).
 *
 * @param front       the front header's length
 * @param rear        the back header's length
 * @param header      how far round a header is, its radius
 * @param collector   the collector's length
 * @param collecting  how far round it is
 * @param muffler     the muffler's length
 * @param muffling    how far round it is
 */
public record Piping(double front, double rear, double header, double collector, double collecting, double muffler,
                     double muffling) {

    /** The tailpipe out of the muffler: its length and radius, estimates. */
    private static final double TAIL_LONG = 12;
    private static final double TAIL_ROUND = 2.2;
    /** The intake, from the airbox's mouth to the ports: an estimate, as the drawing has no airbox's inside. */
    private static final double INTAKE = 32;

    public Piping {
        if (!(front > 0 && rear > 0 && header > 0 && collector >= 0 && collecting > 0 && muffler > 0
                && muffling > 0)) {
            throw new IllegalArgumentException("an exhaust of some length: " + front + ", " + rear);
        }
    }

    /** The tailpipe's length out of the muffler: an estimate. */
    public double tail() {
        return TAIL_LONG;
    }

    /** How far round the tailpipe is: an estimate. */
    public double tailRound() {
        return TAIL_ROUND;
    }

    /** The intake's length, from the airbox's mouth to the ports: an estimate. */
    public double intake() {
        return INTAKE;
    }

    /** How much room the muffler has, in cubic centimetres. */
    public double room() {
        return Math.PI * muffling * muffling * muffler;
    }
}
