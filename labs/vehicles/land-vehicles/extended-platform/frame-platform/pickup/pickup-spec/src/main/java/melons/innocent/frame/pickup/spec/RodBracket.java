package melons.innocent.frame.pickup.spec;

/**
 * What the rod that keeps a live axle from moving sideways is hinged in, on one rail only: two cheeks hung from the
 * rail's bottom, a bolt through them along the frame, and a plate between them on the side away from the rod. In
 * centimetres, on the left.
 *
 * @param name    what it is called
 * @param along   where the middle of the bolt is along the frame, ahead of the front axle
 * @param out     how far out to the left the bolt is
 * @param up      how high it is over the ground
 * @param between how far apart its cheeks are, inside
 * @param round   how much cheek there is round the bolt
 * @param wide    how wide its cheeks are across the frame, at the rail
 * @param bolt    how big the bolt's hole is
 */
public record RodBracket(String name, double along, double out, double up, double between, double round, double wide,
                         double bolt) {

    public RodBracket {
        if (bolt >= 2 * round || wide < 2 * round || between <= 0) {
            throw new IllegalArgumentException(name + ": cheeks round its bolt");
        }
    }
}
