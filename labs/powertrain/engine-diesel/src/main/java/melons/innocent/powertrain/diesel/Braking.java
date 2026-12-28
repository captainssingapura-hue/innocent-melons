package melons.innocent.powertrain.diesel;

/**
 * Which of an engine's brakes are on: those of the front half of its cylinders, those of the rear, or both.
 *
 * @param front whether the front half's are
 * @param rear  whether the rear half's are
 */
public record Braking(boolean front, boolean rear) {

    /** Whether cylinder {@code k}'s, of {@code count}, is on. */
    boolean on(final int k, final int count) {
        return k < count / 2 ? front : rear;
    }
}
