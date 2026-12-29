package melons.innocent.core.offroad;

import melons.innocent.core.touch.Hold;

/**
 * How what a tyre holds goes as it slips, on what holds so: up to the most at its slip, and then down to what is left.
 *
 * @param bends how much it falls off past the most
 * @param rises how fast it comes to it
 * @param along how much a tyre slips at the most, as a share of its speed, turning faster or slower than it goes
 * @param aside and going sideways
 */
record Curve(double bends, double rises, double along, double aside) {

    /** How much more a tyre slips at the most sideways than along. */
    private static final double SIDEWAYS = 1.4;
    /** It always falls off a little, or there would be no most. */
    private static final double LEAST = 1.05;

    Curve(final Hold hold) {
        final double bends = Math.max(LEAST, 2 / Math.PI * (Math.PI - Math.asin(hold.left())));
        this(bends, Math.tan(Math.PI / (2 * bends)), hold.slip(), hold.slip() * SIDEWAYS);
    }

    /** How much of what it slips at the most it slips to hold {@code share} of that, on its way up to it. */
    double slips(final double share) {
        return Math.tan(Math.asin(share) / bends) / rises;
    }

    /** What share of the most it holds, slipping {@code much} of what it slips there. */
    double holds(final double much) {
        return Math.sin(bends * Math.atan(rises * much));
    }
}
