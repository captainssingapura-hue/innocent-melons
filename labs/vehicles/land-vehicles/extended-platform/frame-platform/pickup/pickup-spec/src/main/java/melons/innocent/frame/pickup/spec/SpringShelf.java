package melons.innocent.frame.pickup.spec;

/**
 * The shelf out from a rail's side which a rear spring pushes up against: sheet bent over in a low arch along the
 * frame, welded to the rail's outer side, its two edges turned down and cut away toward their feet. In centimetres, on
 * the right.
 *
 * @param along where the spring's middle is along the frame, ahead of the front axle
 * @param out   how far out the spring's middle is
 * @param up    how high the spring's top is over the ground
 * @param wide  how wide it is, along the frame
 * @param round how round its bends are
 * @param reach how far out it reaches
 * @param deep  how far its edges are turned down
 * @param foot  how far out from the rail they reach at their feet
 */
public record SpringShelf(double along, double out, double up, double wide, double round, double reach, double deep,
                          double foot) {

    /** What the rail calls where it stands. */
    public static final String NAME = "rear spring shelf";

    public SpringShelf {
        if (reach <= out || wide <= 2 * round || deep <= round) {
            throw new IllegalArgumentException("a shelf over its spring: " + out + ", " + reach + ", " + wide);
        }
    }
}
