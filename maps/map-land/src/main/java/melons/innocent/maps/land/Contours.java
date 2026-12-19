package melons.innocent.maps.land;

import java.util.stream.IntStream;

/**
 * A land's contours: the lines along which it is so high, every {@code every} metres, each fifth of them heavier.
 *
 * @param every how many metres higher each is than the one before
 */
record Contours(int every) {

    /** How many of them are gone up by from one heavy one to the next. */
    private static final int HEAVY = 5;
    /** How steep mountains commonly are, and how many points apart contours are to be there at the least. */
    private static final double STEEP = 0.6;
    private static final double APART = 5;
    private static final double LIGHTLY = 1;
    private static final double HEAVILY = 1.9;
    /** How many pixels apart lines run together at, and how many more before they are as dark as they get. */
    private static final double CROWDED = 2;

    /** The contours for a map so many points to a metre: as many as can be told apart on a mountain. */
    Contours(final double scale) {
        this(IntStream.of(10, 20, 50, 100, 200).filter(every -> every * scale >= APART * STEEP).findFirst()
                .orElse(500));
    }

    /** How many metres higher each heavy one is than the one before. */
    int heavy() {
        return HEAVY * every;
    }

    /**
     * How dark a contour is at a pixel, from none to one: where the land is so high and so much higher or lower a pixel
     * further on, {@code fine} pixels to a point.
     */
    double dark(final double metres, final double steep, final double fine) {
        return Math.max(0.75 * line(metres, steep, every, LIGHTLY * fine), line(metres, steep, heavy(), HEAVILY
                * fine));
    }

    private double line(final double metres, final double steep, final int each, final double wide) {
        final double off = Math.abs(metres - each * Math.rint(metres / each));
        if (!(steep > 0)) {
            return 0;
        }
        final double crowded = Math.clamp((each / steep - CROWDED) / CROWDED, 0, 1);
        return crowded * Math.clamp(wide / 2 + 0.5 - off / steep, 0, 1);
    }
}
