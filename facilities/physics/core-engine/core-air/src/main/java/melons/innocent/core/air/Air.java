package melons.innocent.core.air;

import melons.innocent.core.motion.Spot;

/**
 * The air where something is.
 *
 * @param thick how heavy a cubic metre of it is, in kilograms
 * @param goes  how fast it goes over the ground, and which way, in metres a second
 */
public record Air(double thick, Spot goes) {

    /** How heavy a cubic metre is by the sea on a mild day. */
    public static final double USUAL = 1.2;

    public Air {
        if (!(thick > 0)) {
            throw new IllegalArgumentException("some air, not " + thick);
        }
    }

    /** By the sea, with no wind. */
    public Air() {
        this(USUAL, new Spot(0, 0, 0));
    }
}
