package melons.innocent.frame.spec;

/**
 * What a truck's trailer coupling is carried by: along each rail outside, flush with its top, an angle bolted to its
 * web; and on the two of them and the rails a plate across. In centimetres.
 *
 * <p>So the maker of such a truck shows it, on the frame over the two driven axles. A coupling's maker lists the angles
 * as 4 in by 4 and 36 long, the plate as 1016 mm by 469, and the whole as 7 in high, among others. Chosen: the angles
 * 2 in shorter, for there is no more room between what the axles' dampers and springs hang from; and with that where
 * along the frame it is, 35 ahead of the middle of the two axles, so that some of the trailer's weight is on the front
 * one.
 *
 * @param along  where its middle is, and so the trailer's pin
 * @param length how long the angles are
 * @param leg    how wide each of their legs is
 * @param wide   how wide the plate is, across the frame
 * @param broad  how broad it is along that
 * @param open   how wide it is cut out in its middle, and how broad
 * @param high   how high the coupling's top is over the rails'
 */
public record CouplingMounts(double along, double length, double leg, double wide, double broad, Opening open,
                             double high) {

    /** What its parts are called. */
    public static final String ANGLE = "coupling angle";
    public static final String PLATE = "coupling plate";
    private static final double INCH = 2.54;
    /** How far behind the first driven axle its middle is. */
    private static final double BEHIND = 29.75;

    /** The one over two driven axles, the first at {@code first}. */
    public CouplingMounts(final double first) {
        this(first - BEHIND, 34 * INCH, 4 * INCH, 101.6, 46.9, new Opening(52, 27), 7 * INCH);
    }

    /** What is cut out of the plate's middle. */
    public record Opening(double wide, double broad) {
    }
}
