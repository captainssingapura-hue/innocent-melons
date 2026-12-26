package melons.innocent.extended.seats;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * A car's front seat said as figures, the right one: low, on tracks on the floor's own members, its back leaning
 * further than a truck's and set to lean as whoever sits there likes, a head rest over that. Its cushion is no longer
 * than one short in the thigh can sit on with their back against the back, and its head rest's top as high over the
 * hips as the American rule wants a front seat's, 80 cm along the back; the rest is chosen.
 *
 * @param rested   what any seat has, that in the middle of its tracks, its back as it comes
 * @param room     what it is bolted to
 * @param rest     its head rest
 * @param turn     what its back turns about
 * @param slid     how far ahead of the middle of its tracks it is
 * @param reclined how much further back than it comes its back leans, in degrees
 */
public record CarSeatLines(SeatLines rested, CarSeatRoom room, Rest rest, Turn turn, double slid, double reclined) {

    /** How high its tracks are; how far off its middle, and how wide; how far on beyond what they are bolted to. */
    private static final double HIGH = 2.3;
    private static final double HALF = 17;
    private static final double WIDE = 3;
    private static final double BEYOND = 3;
    /** Where the eyes are of who sits in it, from their hips: an estimate, of someone of middling height. */
    private static final Vec3 EYES = new Vec3(0, 64, -5);

    /**
     * A head rest.
     *
     * @param low   how far up along the back it begins
     * @param high  and how far it ends
     * @param wide  how wide it is
     * @param deep  how deep
     * @param ahead how far ahead of the back's frame its middle is
     * @param apart how far apart its posts are
     * @param post  and how far ahead of the frame
     */
    public record Rest(double low, double high, double wide, double deep, double ahead, double apart, double post) {
    }

    /**
     * What a back turns about.
     *
     * @param up    how far up along the back from its frame's foot
     * @param ahead how far ahead of that
     */
    public record Turn(double up, double ahead) {
    }

    /** That for who has their hips at {@code hip}, halfway along the tracks. */
    public CarSeatLines(final Vec3 hip, final CarSeatRoom room) {
        this(new SeatLines(hip, new SeatLines.Cushion(50, 45, 9, 10, 18.4, 12),
                new SeatLines.Back(62, 47, 34, 44, 11, 24, 20, 13)), room, new Rest(67, 84, 26, 9, 5.5, 12, 3),
                new Turn(-1.5, 3), 0, 0);
    }

    /** The same moved along its tracks. */
    public CarSeatLines slid(final double along) {
        return new CarSeatLines(rested, room, rest, turn, along, reclined);
    }

    /** The same, its back leaning so much further back than it comes, or less. */
    public CarSeatLines reclined(final double by) {
        return new CarSeatLines(rested, room, rest, turn, slid, by);
    }

    /** What any seat has, where this one has been moved to, its back as it leans. */
    public SeatLines seat() {
        final SeatLines.Back back = rested.back();
        final Vec3 pin = rested.leant(turn.up(), turn.ahead()).minus(rested.sat());
        final double lean = Math.toRadians(back.lean() + reclined);
        final double under = -pin.y() + turn.up() * Math.cos(lean) + turn.ahead() * Math.sin(lean);
        final double behind = -pin.z() - turn.up() * Math.sin(lean) + turn.ahead() * Math.cos(lean);
        return rested.with(new SeatLines.Back(back.high(), back.wide(), back.head(), back.from(), back.thick(),
                back.lean() + reclined, behind, under)).moved(new Vec3(0, 0, slid));
    }

    /** Between the eyes of who sits in it, wherever along its tracks it is. */
    public Vec3 eyes() {
        return seat().sat().plus(EYES);
    }

    /** The tracks it slides along. */
    SeatLines.Track track() {
        return new SeatLines.Track(HALF, WIDE, rested.hip().y() - room.top() - HIGH);
    }

    /** Where along those begin and end. */
    double back() {
        return room.back() - BEYOND;
    }

    double front() {
        return room.front() + BEYOND;
    }
}
