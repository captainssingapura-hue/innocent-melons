package melons.innocent.bodyshop.spec;

/**
 * A truck's seat said as figures, the right one, in the cab's own frame, in centimetres, from where the hips are of who
 * sits in it. As wide as a maker of such seats has its narrower one, 20 in, its back 30 in over the cushion, its arm
 * rests 18 in long; the rest is chosen.
 *
 * @param hip     where the hips are, halfway along the tracks and halfway up what it rides
 * @param cushion what is sat on
 * @param back    what is leant against
 * @param rest    an arm rest
 * @param stand   what it stands on
 * @param slid    how far ahead of the middle of its tracks it is
 * @param risen   how far over the middle of what it rides
 */
public record SeatLines(Place hip, Cushion cushion, Back back, Rest rest, SeatStand stand, double slid,
                        double risen) {

    /**
     * What is sat on.
     *
     * @param wide   how wide it is
     * @param length how long
     * @param thick  how thick, but for its sides
     * @param behind how far behind the hips it begins
     * @param under  how far under them its underside does
     * @param rake   how much that rises ahead, in degrees
     */
    public record Cushion(double wide, double length, double thick, double behind, double under, double rake) {
    }

    /**
     * What is leant against.
     *
     * @param high   how high its frame is, along itself
     * @param wide   how wide that is, up to the shoulders
     * @param head   and at its top
     * @param from   how far up that it begins to narrow
     * @param thick  how thick its cushion is
     * @param lean   how far it leans back, in degrees
     * @param behind how far behind the hips its frame's foot is
     * @param under  and how far under them
     */
    public record Back(double high, double wide, double head, double from, double thick, double lean, double behind,
                       double under) {
    }

    /**
     * An arm rest.
     *
     * @param up     how far up the back its pin is
     * @param out    how far off the seat's middle its middle is
     * @param length how long it is
     * @param wide   how wide
     * @param deep   how deep
     */
    public record Rest(double up, double out, double length, double wide, double deep) {
    }

    /** That for who has their hips at {@code hip}. */
    public SeatLines(final Place hip) {
        this(hip, new Cushion(50.8, 46, 9.8, 9.6, 18.1, 6), new Back(88, 47, 25, 64, 10, 12, 19.6, 16.6),
                new Rest(30, 28.6, 45.7, 5, 5), new SeatStand(), 0, 0);
    }

    /** The same moved along its tracks and up on its spring. */
    public SeatLines moved(final double along, final double up) {
        return new SeatLines(hip, cushion, back, rest, stand, along, up);
    }

    /** Where the hips are as it is moved: what slides on the tracks goes with them. */
    public Place sat() {
        return carried().plus(new Place(0, 0, slid));
    }

    /** Where they are but for that: what the tracks are on goes with them. */
    public Place carried() {
        return hip.plus(new Place(0, risen, stand.back(0) - stand.back(risen)));
    }

    /** A place on the cushion's underside, {@code on} along it from its back end, {@code over} it. */
    public Place cushioned(final double on, final double over) {
        final double turn = Math.toRadians(cushion.rake());
        return sat().plus(new Place(0, -cushion.under() + on * Math.sin(turn) + over * Math.cos(turn),
                -cushion.behind() + on * Math.cos(turn) - over * Math.sin(turn)));
    }

    /** A place on the front of the back's frame, {@code up} along it from its foot, {@code ahead} of it. */
    public Place leant(final double up, final double ahead) {
        final double turn = Math.toRadians(back.lean());
        return sat().plus(new Place(0, -back.under() + up * Math.cos(turn) + ahead * Math.sin(turn),
                -back.behind() - up * Math.sin(turn) + ahead * Math.cos(turn)));
    }
}
