package melons.innocent.frame.truck.spec;

/**
 * The crossmember that closes a truck's frame at its very back: an open channel lying across, its web behind, its
 * flanges broad at the rails and narrow in the middle, an arch seen from above. In centimetres.
 *
 * @param back   where its web's back is along the frame
 * @param high   how high it is
 * @param bend   how round its corners are inside
 * @param broad  how wide its flanges are at the rails
 * @param narrow how wide they are in the middle
 */
public record EndBar(double back, double high, double bend, double broad, double narrow) {

    /** What it is called. */
    public static final String NAME = "end crossmember";

    public EndBar {
        if (narrow <= bend || broad < narrow) {
            throw new IllegalArgumentException("broadest at the rails: " + broad + ", " + narrow);
        }
    }

    /** How wide its flanges are {@code out} from the middle, which are {@code reach} out at the rails. */
    public double flange(final double out, final double reach) {
        final double share = out / reach;
        return narrow + (broad - narrow) * share * share;
    }
}
