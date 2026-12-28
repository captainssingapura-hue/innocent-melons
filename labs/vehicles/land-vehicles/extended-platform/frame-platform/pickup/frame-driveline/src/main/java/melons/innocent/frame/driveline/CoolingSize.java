package melons.innocent.frame.driveline;

import melons.innocent.extended.cooling.FanSize;
import melons.innocent.extended.cooling.RadiatorSize;
import melons.innocent.extended.cooling.SupportSize;
import melons.innocent.frame.pickup.spec.FrameSize;

/**
 * How big what keeps the engine cool is, in a frame of one size or the other.
 *
 * @param size the frame's
 */
record CoolingSize(FrameSize size) {

    /**
     * The radiator. The light one's core is as wide and as high as is sold for a light pickup, 88 cm by 45. The heavy
     * one's is 29.4 inches by 26.5, and an inch thick, its necks an inch and three quarters, as those listed for its
     * truck are; the water comes in high on the left, to be clear of its engine's belts, which is chosen, as the rest.
     */
    RadiatorSize radiator() {
        return switch (size) {
            case LIGHT -> new RadiatorSize(44, 44.7, 3.2, 44, 6.6, 46, 5, 1.905, 9, 1);
            case HEAVY -> new RadiatorSize(37.35, 67.3, 2.6, 66, 6.6, 68.6, 5.4, 2.24, 9, -1);
        };
    }

    /**
     * The one fan that the heavy one's engine turns, on the water pump's pulley, whose belt is {@code belt} ahead. That
     * there is one such fan, and one clutch of thick oil, is from the parts sold for the engine; that they are on the
     * water pump, and every size, is chosen.
     */
    FanSize fan(final double belt) {
        return new FanSize(new FanSize.Clutch(belt, 17.85, 22.5, 27.5, 2.6, 7.4, 8.6, 5), 26, 27, 10, 0.5, 9, 28, 2.6,
                4.4);
    }

    /** What holds it up, all chosen. */
    SupportSize support() {
        return switch (size) {
            case LIGHT -> new SupportSize(4.3, 2.8, 3.4, 5, 3, 56.5);
            case HEAVY -> new SupportSize(4.8, 3.6, 4, 6, 4, 59);
        };
    }
}
