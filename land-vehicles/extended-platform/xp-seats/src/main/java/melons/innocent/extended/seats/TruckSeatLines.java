package melons.innocent.extended.seats;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * A truck's seat said as figures, the right one. As wide as a maker of such seats has its narrower one, 20 in, its back
 * 30 in over the cushion, its arm rests 18 in long; the rest is chosen.
 *
 * @param rested what any seat has, that in the middle of its tracks and of what it rides
 * @param rest   an arm rest
 * @param stand  what it stands on
 * @param slid   how far ahead of the middle of its tracks it is
 * @param risen  how far over the middle of what it rides
 */
public record TruckSeatLines(SeatLines rested, Rest rest, TruckSeatStand stand, double slid, double risen) {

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
    public TruckSeatLines(final Vec3 hip) {
        this(new SeatLines(hip, new SeatLines.Cushion(50.8, 46, 9.8, 9.6, 18.1, 6),
                new SeatLines.Back(88, 47, 25, 64, 10, 12, 19.6, 16.6)), new Rest(30, 28.6, 45.7, 5, 5),
                new TruckSeatStand(), 0, 0);
    }

    /** The same moved along its tracks and up on its spring. */
    public TruckSeatLines moved(final double along, final double up) {
        return new TruckSeatLines(rested, rest, stand, along, up);
    }

    /** Where the hips are at rest. */
    public Vec3 hip() {
        return rested.hip();
    }

    /** Where they are as it rides, but for the tracks: what those are on goes with them. */
    public Vec3 carried() {
        return hip().plus(ridden());
    }

    /** What any seat has, where this one has been moved to. */
    SeatLines seat() {
        return rested.moved(ridden().plus(new Vec3(0, 0, slid)));
    }

    private Vec3 ridden() {
        return new Vec3(0, risen, stand.back(0) - stand.back(risen));
    }
}
