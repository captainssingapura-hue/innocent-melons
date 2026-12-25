package melons.innocent.extended.travel;

/**
 * What ends a wheel's travel: a rubber stop above, stiffer the more it is squeezed, and below, its damper pulled out as
 * far as it goes. How stiff either is, is an estimate.
 *
 * @param up    how far up the wheel is when it meets the rubber, in centimetres
 * @param down  how far down it is when the damper is all out
 * @param times how many times as stiff both are as a car's
 */
public record Stops(double up, double down, double times) {

    /** Newtons for the first centimetre squeezed, and more for each one after; and for each the damper is pulled. */
    private static final double RUBBER = 2_500;
    private static final double HARDER = 800;
    private static final double PULLED = 15_000;

    /** A car's or a pickup's. */
    public Stops(final double up, final double down) {
        this(up, down, 1);
    }

    /** How hard they push a wheel {@code at} down, in newtons; less than nought where the damper holds it up. */
    public double push(final double at) {
        final double squeezed = Math.max(0, at - up);
        return times * (squeezed * (RUBBER + HARDER * squeezed) - Math.max(0, -at - down) * PULLED);
    }
}
