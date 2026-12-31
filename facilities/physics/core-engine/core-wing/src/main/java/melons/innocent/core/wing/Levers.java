package melons.innocent.core.wing;

/**
 * How far what turns an aircraft's surfaces is moved, of all the way.
 *
 * @param pitch the stick back, one, or forward, less one
 * @param roll  to the right, or the left
 * @param yaw   the right pedal, or the left
 * @param flaps how far the flaps are down, from nought to one
 */
public record Levers(double pitch, double roll, double yaw, double flaps) {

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
