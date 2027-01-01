package melons.innocent.core.wing;

/**
 * How far what turns an aircraft's surfaces is moved, of all the way.
 *
 * @param pitch the stick back, one, or forward, less one
 * @param roll  to the right, or the left
 * @param yaw   the right pedal, or the left
 * @param flaps how far the flaps are down, from nought to one
 * @param tail  how far the whole of its tail is turned, where that turns: as the stick back would have it, one, or
 *              forward, less one
 */
public record Levers(double pitch, double roll, double yaw, double flaps, double tail,
                     double spoils) {

    /** With its tail as it was made. */
    public Levers(final double pitch, final double roll, final double yaw, final double flaps) {
        this(pitch, roll, yaw, flaps, 0);
    }

    /** With its spoilers shut. */
    public Levers(final double pitch, final double roll, final double yaw, final double flaps, final double tail) {
        this(pitch, roll, yaw, flaps, tail, 0);
    }

    /** How far what turns {@code strip}'s hinge moves it, more lift being more. */
    double moved(final Strip strip) {
        return switch (strip.hinged().by()) {
            case NOTHING -> 0;
            case FLAPS -> flaps;
            // each side the other way
            case ROLL -> strip.at().across() > 0 ? -roll : roll;
            case PITCH -> strip.at().along() < 0 ? -pitch : pitch;
            case YAW -> strip.at().along() < 0 ? -yaw : yaw;
        };
    }
}
