package melons.innocent.earth.globe;

/**
 * Where the globe is looked at from.
 *
 * @param at   the spot looked at, in the middle of the picture
 * @param far  how far the eye is from it, in radii of the Earth
 * @param lean how far the eye is from straight above it, in degrees: more is lower
 * @param turn the way that is up in the picture, in degrees from north by east
 */
public record Eye(Spot at, double far, double lean, double turn) {

    /** The nearest and the furthest it is let: some 60 km, and where the globe is small in the picture. */
    public static final double NEAREST = 0.01;
    public static final double FURTHEST = 12;

    /** The lowest it is let, where the edge of the Earth is well in the picture. */
    public static final double LOWEST = 75;

    /** Nearer than this to a pole there is no telling which way is north. */
    private static final double POLE = 89.5;

    public Eye {
        at = new Spot(Math.clamp(at.north(), -POLE, POLE), Math.IEEEremainder(at.east(), 360));
        far = Math.clamp(far, NEAREST, FURTHEST);
        lean = Math.clamp(lean, 0, LOWEST);
        turn = Math.IEEEremainder(turn, 360);
    }

    /** North along the ground from the spot. */
    private Point north() {
        final Point up = at.point();
        return new Point(0, 0, 1).minus(up.times(up.z())).one();
    }

    /** The way along the ground that is up in the picture. */
    Point ahead() {
        final double round = Math.toRadians(turn);
        final Point east = north().cross(at.point());
        return north().times(Math.cos(round)).plus(east.times(Math.sin(round)));
    }

    /** Where the eye is. */
    public Point point() {
        final double over = Math.toRadians(lean);
        final Point up = at.point();
        return up.plus(up.times(far * Math.cos(over))).minus(ahead().times(far * Math.sin(over)));
    }

    /** The way it looks. */
    public Point forward() {
        return at.point().minus(point()).one();
    }

    /** The way that is up in the picture, square to the way it looks. */
    public Point up() {
        return right().cross(forward());
    }

    /** The way that is right in the picture. */
    public Point right() {
        final double over = Math.toRadians(lean);
        final Point top = ahead().times(Math.cos(over)).plus(at.point().times(Math.sin(over)));
        return forward().cross(top).one();
    }

    /** Dragged over the ground so many radii to the right and up in the picture: the ground goes with the hand. */
    public Eye dragged(final double right, final double up) {
        final Point to = at.point().minus(right().times(right)).minus(ahead().times(up));
        return new Eye(to.one().spot(), far, lean, turn);
    }

    /** So many times as far. */
    public Eye away(final double times) {
        return new Eye(at, far * times, lean, turn);
    }

    /** So much lower, and turned so much, in degrees. */
    public Eye swung(final double lower, final double round) {
        return new Eye(at, far, lean + lower, turn + round);
    }
}
