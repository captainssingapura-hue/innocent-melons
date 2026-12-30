package melons.innocent.core.onboard;

/**
 * How an aeroplane is to go just now, as whoever has its controls is told.
 *
 * @param bank   how far it is to lean to the right, in radians
 * @param climbs how fast it is to go up, in metres a second
 * @param speed  how fast through the air
 * @param flaps  how far its flaps are to be down, from nought to one
 */
public record Wanted(double bank, double climbs, double speed, double flaps) {

    /** The same, but going up so fast at least. */
    Wanted atLeast(final double least) {
        return new Wanted(bank, Math.max(least, climbs), speed, flaps);
    }

    /** So, but going up so fast, its flaps so far down. */
    Wanted rising(final double other, final double down) {
        return new Wanted(bank, other, speed, down);
    }
}
