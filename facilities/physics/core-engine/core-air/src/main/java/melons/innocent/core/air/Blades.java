package melons.innocent.core.air;

/**
 * The blades of a rotor, in metres and radians.
 *
 * @param reach how far one reaches from the hub
 * @param width how wide all of them are together
 * @param pitch how far they are turned up against the way they go
 */
public record Blades(double reach, double width, double pitch) {

    public Blades {
        if (!(reach > 0 && width > 0)) {
            throw new IllegalArgumentException("blades reach some way and have some width: " + reach + ", " + width);
        }
    }
}
