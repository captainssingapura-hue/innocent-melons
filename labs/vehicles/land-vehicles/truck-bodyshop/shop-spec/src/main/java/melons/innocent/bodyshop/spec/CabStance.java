package melons.innocent.bodyshop.spec;

import melons.innocent.frame.truck.spec.CabKind;

/**
 * How a cab stands on a truck's frame, and what of its mounts is its own, said as the right one, in centimetres in the
 * truck's frame: up from the ground, along ahead of the front axle. Ahead a foot under each floor rail, on a rubber
 * mount, a bolt up through both; behind a seat on its back, over an air spring, a damper's top bolted beside it. How
 * high the cab stands and how far back it ends are off the reference's side drawing, and the bolt is as published; the
 * rest is chosen.
 *
 * @param under  how high the underside of its floor is
 * @param back   where a day cab's back is, its nought along; a longer one goes on behind that
 * @param foot   the foot ahead
 * @param rubber how far round the rubber under that is
 * @param bolt   how far round the bolt through both is
 * @param seat   the seat behind
 */
public record CabStance(double under, double back, Foot foot, double rubber, double bolt, Seat seat) {

    /**
     * A foot: a plate under the floor rail.
     *
     * @param wide  how wide it is, across
     * @param along how long
     * @param thick how thick
     */
    public record Foot(double wide, double along, double thick) {
    }

    /**
     * A seat: a plate on the cab's back, a shelf from its foot out behind, and a cheek at each end of that, the outer
     * one with a stud out of it.
     *
     * @param low    how high the underside of its shelf is
     * @param top    how high its plate reaches
     * @param in     how far out its inner side is
     * @param out    and its outer one; its stud goes on from the one away from the rail
     * @param behind how far behind the cab its shelf goes
     * @param end    how high its cheeks are at the end of that, over its underside
     * @param stud   how high its stud is, over the same
     */
    public record Seat(double low, double top, double in, double out, double behind, double end, double stud) {
    }

    /** The day cab's. */
    public CabStance() {
        this(CabKind.DAY);
    }

    /** That of a cab of a {@code kind}. */
    public CabStance(final CabKind kind) {
        this(113.2, -192.6, new Foot(10, 12, 1), 5, 0.8, kind == CabKind.DAY
                ? new Seat(110.5, 127.2, 49, 64, 20, 3.5, 6.5) : new Seat(110.5, 127.2, 18, 33, 24, 3.5, 6.5));
    }

    /** Where {@code place}, one in the cab, is in the truck's frame. */
    public Place of(final Place place) {
        return place.plus(new Place(0, under, back));
    }

    /** Where {@code place}, one in the truck's frame, is in the cab. */
    public Place in(final Place place) {
        return place.minus(new Place(0, under, back));
    }
}
