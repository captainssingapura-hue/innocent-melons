package melons.innocent.extended.seats;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * Any seat said as figures, in centimetres, from where the hips are of who sits in it, in the frame of the vehicle it
 * is in: across to the right, up and ahead. What it stands on is a car's own or a truck's ({@link CarSeatLines},
 * {@link TruckSeatLines}).
 *
 * @param hip     where the hips are, the seat in the middle of what it can be moved
 * @param cushion what is sat on
 * @param back    what is leant against
 * @param moved   how far the seat has been moved from there
 */
public record SeatLines(Vec3 hip, Cushion cushion, Back back, Vec3 moved) {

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

        /** The place {@code up} along it from its foot and {@code ahead} of it, the hips at {@code hip}. */
        Vec3 at(final Vec3 hip, final double up, final double ahead) {
            final double turn = Math.toRadians(lean);
            return hip.plus(new Vec3(0, -under + up * Math.cos(turn) + ahead * Math.sin(turn),
                    -behind - up * Math.sin(turn) + ahead * Math.cos(turn)));
        }
    }

    /**
     * The two tracks a seat slides along.
     *
     * @param half  how far off the seat's middle they are
     * @param wide  how wide
     * @param under how far under the hips their tops are
     */
    public record Track(double half, double wide, double under) {
    }

    /** One not moved. */
    public SeatLines(final Vec3 hip, final Cushion cushion, final Back back) {
        this(hip, cushion, back, new Vec3(0, 0, 0));
    }

    /** The same moved so far from the middle of what it can be. */
    public SeatLines moved(final Vec3 by) {
        return new SeatLines(hip, cushion, back, by);
    }

    /** The same with another back. */
    SeatLines with(final Back other) {
        return new SeatLines(hip, cushion, other, moved);
    }

    /** Where the hips are as it is moved. */
    public Vec3 sat() {
        return hip.plus(moved);
    }

    /** A place on the cushion's underside, {@code on} along it from its back end, {@code over} it. */
    public Vec3 cushioned(final double on, final double over) {
        final double turn = Math.toRadians(cushion.rake());
        return sat().plus(new Vec3(0, -cushion.under() + on * Math.sin(turn) + over * Math.cos(turn),
                -cushion.behind() + on * Math.cos(turn) - over * Math.sin(turn)));
    }

    /** A place on the front of the back's frame, {@code up} along it from its foot, {@code ahead} of it. */
    public Vec3 leant(final double up, final double ahead) {
        return back.at(sat(), up, ahead);
    }

    /** Ahead along the cushion. */
    Vec3 way() {
        return cushioned(1, 0).minus(cushioned(0, 0));
    }

    /** Up along the back, and ahead square to that. */
    Vec3 up() {
        return leant(1, 0).minus(leant(0, 0));
    }

    Vec3 ahead() {
        return leant(0, 1).minus(leant(0, 0));
    }
}
