package melons.innocent.bodyshop.spec;

/**
 * A cab's mirror said as figures, the right one, in the cab's own frame, in centimetres: a housing beside the front of
 * the door's window, turned in toward the driver, a flat glass in it and under that a bulging one, on an arm out from
 * the door under its window. The law asks a flat glass of 323 square centimetres each side; what long tractors have had
 * is 7 in by 16, over twice that; and no more is published of the reference's. So all of it is chosen, but where the
 * driver's eyes are ({@link DriverPlace}).
 *
 * @param foot  the arm's foot on the door, along and up
 * @param arm   the arm
 * @param head  the middle of the housing's opening
 * @param half  half as wide as that is, and half as high
 * @param deep  how deep the housing is
 * @param round how round its corners are
 * @param turn  how far it is turned in from facing straight back, in degrees
 * @param flat  the flat glass
 * @param wide  the bulging one
 * @param eye   where the driver's eyes are, how far off the cab's middle
 */
public record MirrorLines(Traced foot, Arm arm, Place head, Place half, double deep, double round, double turn,
                          Glass flat, Glass wide, Place eye) {

    /**
     * An arm: a pipe straight out from its foot, and up to a plate under the housing.
     *
     * @param round how far round it is
     * @param bent  how round its bends are
     * @param out   how far out from the door it goes level
     * @param plate how long and how wide the plate at its end is
     * @param into  how far in from the housing's opening the middle of that is
     */
    public record Arm(double round, double bent, double out, double plate, double into) {
    }

    /**
     * A glass.
     *
     * @param up    how high its middle is over the housing's
     * @param wide  how wide it is
     * @param high  how high
     * @param bulge how far round the ball is that it is cut from; nought, and it is flat
     */
    public record Glass(double up, double wide, double high, double bulge) {

        /** How big it is, in square centimetres. */
        public double area() {
            return wide * high;
        }
    }

    /** The day cab's and the sleeper's. */
    public MirrorLines() {
        this(new Traced(119.5, 132, 70.5, 86).rounded(2), new Arm(2.2, 5, 11, 6, 4), new Place(131, 122, 121),
                new Place(12.5, 34, 0), 13, 4, 30, new Glass(11, 20, 41, 0), new Glass(-22, 20, 19, 60),
                new DriverPlace(new SafetyCell()).eye());
    }

    /**
     * How far a glass is turned in from facing straight back for the driver to see straight back in it: as far as
     * halfway round to their eyes. The one on the driver's own side less than the {@code far} one.
     */
    public double aimed(final boolean far) {
        final double across = head.across() + (far ? eye.across() : -eye.across());
        return Math.toDegrees(Math.atan2(across, head.along() - eye.along())) / 2;
    }
}
