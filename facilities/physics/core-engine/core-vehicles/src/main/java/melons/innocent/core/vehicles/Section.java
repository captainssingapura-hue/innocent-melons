package melons.innocent.core.vehicles;

/**
 * What a wing is seen cut across, by what the air does to it: in radians, and in shares of how hard the air would push
 * a plate as large.
 *
 * @param slope how much more it lifts for each radian the air comes at it steeper, were there no end to the wing
 * @param zero  at what angle it lifts nothing
 * @param stall how far past that the air leaves it
 * @param drag  how much it is held back at the least
 * @param pitch how it is turned about its quarter, nose up, lifting nothing
 */
public record Section(double slope, double zero, double stall, double drag, double pitch) {

    public Section {
        if (!(slope > 0 && stall > 0 && drag >= 0)) {
            throw new IllegalArgumentException("a wing lifts till it stalls: " + slope + ", " + stall + ", " + drag);
        }
    }

}
