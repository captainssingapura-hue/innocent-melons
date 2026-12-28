package melons.innocent.frame.truck.spec;

/**
 * How big an open channel is outside: an upright web, and a flange in from its top and from its bottom. How thick it is
 * is said apart. In centimetres.
 *
 * @param high   how high it is
 * @param flange how wide its flanges are, from its web's back
 * @param bend   how round its corners are inside
 */
public record ChannelSize(double high, double flange, double bend) {

    public ChannelSize {
        if (bend <= 0 || flange <= bend || high <= 2 * bend) {
            throw new IllegalArgumentException("a channel with flats between its bends: " + high + " by " + flange);
        }
    }
}
