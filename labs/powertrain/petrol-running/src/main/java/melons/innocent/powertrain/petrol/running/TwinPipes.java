package melons.innocent.powertrain.petrol.running;

/**
 * A twin's exhaust and its way in, as what is heard of them depends on: a header from each cylinder to where the two
 * meet, a collector from there to the muffler, and a tailpipe out of that. In centimetres, and the muffler's room in
 * cubic metres.
 *
 * @param front     the front cylinder's header's length
 * @param rear      the back cylinder's
 * @param collector the collector's
 * @param muffler   the muffler's
 * @param tail      the tailpipe's
 * @param round     how far round the tailpipe is, its radius
 * @param room      how much room the muffler has
 * @param intake    how long its way in is
 */
public record TwinPipes(double front, double rear, double collector, double muffler, double tail, double round,
                        double room, double intake) {

    private static final double METRE = 100;

    public TwinPipes {
        if (!(front > 0 && rear > 0 && collector >= 0 && muffler > 0 && tail > 0 && round > 0 && room > 0
                && intake > 0)) {
            throw new IllegalArgumentException("an exhaust of some length: " + front + ", " + rear);
        }
    }

    /** How wide the tailpipe is inside, its area in square metres. */
    double neck() {
        return Math.PI * round * round / (METRE * METRE);
    }

    /** All of its way from where the headers meet out to the open air. */
    double out() {
        return collector + muffler + tail;
    }
}
