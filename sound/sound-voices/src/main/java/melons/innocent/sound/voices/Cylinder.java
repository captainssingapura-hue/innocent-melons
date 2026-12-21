package melons.innocent.sound.voices;

/**
 * One of an engine's cylinders as its voice hears it: how far through the cycle it fires, the pipe from its exhaust
 * port to where the pipes meet, and how strongly it fires against the others, as no two cylinders quite alike do.
 *
 * @param fires    how far through the cycle it fires, in degrees of crank from the cycle's start
 * @param pipe     its exhaust pipe, from the port to where the pipes meet
 * @param strength how strongly it fires, one the usual
 */
public record Cylinder(double fires, Tube pipe, double strength) {

    public Cylinder {
        if (!(fires >= 0 && strength > 0 && strength <= 2)) {
            throw new IllegalArgumentException("a cylinder firing somewhere in its cycle, with some strength: " + fires
                    + ", " + strength);
        }
    }
}
