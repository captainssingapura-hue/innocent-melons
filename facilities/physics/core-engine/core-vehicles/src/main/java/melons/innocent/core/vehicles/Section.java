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
 * @param breaks how fast the air may come at it, as a share of how fast sound goes, till it breaks up over it and holds
 *               it back sharply more, it lifting nothing
 * @param slats  how much steeper the air may come at it once what is before it is let out, which that is with the
 * flaps, in
 *               radians; nought, with nothing there
 */
public record Section(double slope, double zero, double stall, double drag, double pitch, double breaks,
                      double slats) {

    /** What is usual. */
    private static final double USUAL = 0.74;

    /** One whose air breaks up over it when that of most does. */
    public Section(final double slope, final double zero, final double stall, final double drag, final double pitch) {
        this(slope, zero, stall, drag, pitch, USUAL, 0);
    }

    public Section {
        if (!(slope > 0 && stall > 0 && drag >= 0 && breaks > 0 && slats >= 0)) {
            throw new IllegalArgumentException("a wing lifts till it stalls: " + slope + ", " + stall + ", " + drag);
        }
    }
}
