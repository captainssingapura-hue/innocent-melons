package melons.innocent.bodyshop.spec;

/**
 * What a truck's seat stands on, said as figures from its middle and from where the hips are of who sits in it, in
 * centimetres: a base on the floor, a frame over it, and between them two arms on either side, one behind the other and
 * always side by side, so that the frame stays level; an air spring and a damper. Such stands are sold with arms
 * 8.5 in apart and 6 in of travel; the rest is chosen.
 *
 * @param plate   where its plates' sides and ends are
 * @param frame   how far under the hips the underside of the frame's plate is
 * @param arm     its arms
 * @param spring  its spring
 * @param track   how far off the middle its tracks are, how wide they are and how high their tops under the hips
 * @param bearer  what it is bolted down to under the floor, one on either side
 */
public record SeatStand(Sides plate, double frame, Arm arm, Spring spring, Track track, Bearer bearer) {

    /**
     * Two sides, and two ends.
     *
     * @param half  how far off the middle its sides are
     * @param back  how far along it begins, from the hips
     * @param front and where it ends
     */
    public record Sides(double half, double back, double front) {
    }

    /**
     * Its arms.
     *
     * @param front  how far ahead of the hips the pin is that the front arm turns on in the base
     * @param rear   and the rear one
     * @param low    how high over the floor those are
     * @param high   how far under the hips the pins in the frame are
     * @param length how far an arm's two pins are apart
     * @param half   how far off the middle its inner sides are
     * @param broad  how broad it is
     */
    public record Arm(double front, double rear, double low, double high, double length, double half, double broad) {
    }

    /**
     * Its spring.
     *
     * @param ahead how far ahead of the hips it is
     * @param round how far round it is at its middle
     * @param end   and at its ends
     */
    public record Spring(double ahead, double round, double end) {
    }

    /**
     * Its tracks.
     *
     * @param half  how far off the middle they are
     * @param wide  how wide
     * @param under how far under the hips their tops are
     */
    public record Track(double half, double wide, double under) {
    }

    /**
     * A box under the floor.
     *
     * @param half how far off the middle it is
     * @param wide how wide
     */
    public record Bearer(double half, double wide) {
    }

    /** How high the hips are over the floor, halfway up. */
    private static final double HIGH = 48.25;

    /** The day cab's and the sleeper's. */
    public SeatStand() {
        this(new Sides(18, -10.1, 34.9), 24.6, new Arm(29.4, 15.4, 7.15, 30.6, 22.6, 11.5, 3.2),
                new Spring(14.9, 6, 4.6), new Track(15, 3, 22), new Bearer(15, 6));
    }

    /** How far behind its pin in the base an arm's other pin is, that {@code risen}. */
    public double back(final double risen) {
        final double rise = HIGH - arm.high() - arm.low() + risen;
        return Math.sqrt(arm.length() * arm.length() - rise * rise);
    }
}
