package melons.innocent.demos.roads.ride;

import java.util.Locale;
import java.util.OptionalDouble;

/**
 * Which way something points, on a scale of the ways there are that slides past the middle, tens of degrees written
 * out.
 *
 * @param x    its middle, across the picture
 * @param y    its line, up that
 * @param half how far it goes to either side
 */
record Compass(double x, double y, double half) {

    /** How many degrees are seen to either side. */
    private static final int SEEN = 32;
    private static final double LINE = 0.018;

    /**
     * It pointing {@code heading}, in radians to the right of the north, and going over the ground the way
     * {@code track}; {@code held} being the way that is held, if one is.
     */
    void drawn(final Pen pen, final double heading, final double track, final OptionalDouble held) {
        final double now = Math.toDegrees(heading);
        pen.line(x - half, y, x + half, y, Pen.THIN, pen.dim());
        for (int mark = (int) Math.ceil((now - SEEN) / 5); 5 * mark <= now + SEEN; mark++) {
            final double at = x + half * (5 * mark - now) / SEEN;
            pen.line(at, y, at, y - (mark % 2 == 0 ? LINE : LINE / 2), Pen.THIN, pen.light());
            if (mark % 2 == 0) {
                pen.middle(String.format(Locale.ROOT, "%02d", Math.floorMod(mark / 2, 36)), at, y - LINE - 0.7
                        * Pen.LETTER, mark % 6 == 0 ? pen.light() : pen.dim());
            }
        }
        pen.line(x, y, x, y + LINE, Pen.THICK, pen.amber());
        pen.diamond(at(track, heading), y + 0.4 * LINE, 0.4 * LINE, pen.green());
        held.ifPresent(way -> pen.line(at(way, heading) - LINE / 2, y + LINE / 3, at(way, heading) + LINE / 2, y + LINE
                / 3, 1.6 * Pen.THICK, pen.held()));
    }

    private double at(final double way, final double heading) {
        return x + half * Math.clamp(Math.toDegrees(Math.IEEEremainder(way - heading, 2 * Math.PI)) / SEEN, -1, 1);
    }
}
