package melons.innocent.earth.regions;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;

/**
 * How well a spot is on what a border follows: on the greatest river near, or where the ground goes over fastest from
 * plain to mountain the way it does across the border as it is drawn.
 */
final class Following {

    /** How far either side of a spot the ground is compared, in kilometres. */
    private static final double SIDE = 7;
    /** How far either side of a drawn border it is told which side the mountains are on. */
    private static final double[] SIDES = {15, 25, 40};
    private static final int ALONG = 8;
    /** The whole of the difference between plain and mountain, over twice the side. */
    private static final double CLEAR = 0.8;

    private final Ground ground;
    private final float[] drained;
    private final float[] mountain;

    /** What there is to follow on that ground. */
    Following(final Ground ground) {
        this.ground = ground;
        this.drained = new Waters(ground).drained();
        this.mountain = new Rise(ground).mountain();
    }

    /** From how many square kilometres the water comes there. */
    double drained(final int cell) {
        return drained[cell];
    }

    /** One where the mountains are on the left of a border as it goes, less than nothing where on the right. */
    double side(final Border border) {
        double left = 0;
        for (final Leg leg : new Drawn(border.line()).legs()) {
            for (int at = 0; at < ALONG; at++) {
                final Spot spot = leg.at((at + 0.5) / ALONG);
                for (final double side : SIDES) {
                    left += leg.km() * (mountain(leg.left(spot, side)) - mountain(leg.left(spot, -side)));
                }
            }
        }
        return Math.signum(left);
    }

    private double mountain(final Spot spot) {
        return mountain[ground.cell(spot)];
    }

    /**
     * How sharply the ground goes over from plain to mountain at a spot, across a leg: one is plain to see, and more is
     * plainer still.
     */
    double foot(final Spot spot, final Leg leg, final double side) {
        return Math.max(0, side * (mountain(leg.left(spot, SIDE)) - mountain(leg.left(spot, -SIDE))) / CLEAR);
    }

    /** Whether a border follows something that can be found on the ground. */
    boolean found(final Border border) {
        return border.follows() == Follows.RIVER || border.follows() == Follows.FOOT;
    }
}
