package melons.innocent.earth.lakes;

import melons.innocent.earth.globe.Spot;

/**
 * What is known of a lake besides what a map has of it.
 *
 * @param outlet where its water leaves it, or would
 * @param km     how large it is, in square kilometres
 * @param level  how high its water is, in metres over the sea
 */
public record Known(Spot outlet, double km, double level) {

    /** The radar the levels are from saw no further north. */
    private static final double SEEN = 60;

    /** Whether its level is to be relied on: within some metres, where the radar was, and off by tens beyond. */
    boolean measured() {
        return Math.abs(outlet.north()) < SEEN;
    }
}
