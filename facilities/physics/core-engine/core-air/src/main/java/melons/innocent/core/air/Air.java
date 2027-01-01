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

    /** How fast sound goes by the sea, in metres a second; and how that tells by how thin the air is. */
    private static final double SOUND = 340;
    private static final double COLDER = 0.1175;

    /** How fast sound goes in it, in metres a second: high up, where it is colder and thinner, slower. */
    public double sound() {
        return SOUND * Math.pow(thick / USUAL, COLDER);
    }

    /** By the sea, with no wind. */
    public Air() {
        this(USUAL, new Spot(0, 0, 0));
    }
}
