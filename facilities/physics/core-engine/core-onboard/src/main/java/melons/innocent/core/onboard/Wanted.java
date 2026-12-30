package melons.innocent.core.onboard;

import java.util.OptionalDouble;

/**
 * How an aeroplane is to go just now, as whoever has its controls is told.
 *
 * @param bank   how far it is to lean to the right, in radians
 * @param climbs how fast it is to go up, in metres a second
 * @param speed  how fast through the air
 * @param flaps  how far its flaps are to be down, from nought to one
 * @param points which way its nose is to point, where that is not to be where it goes through the air
 */
public record Wanted(double bank, double climbs, double speed, double flaps, OptionalDouble points) {

    /** Its nose kept where it goes through the air. */
    public Wanted(final double bank, final double climbs, final double speed, final double flaps) {
        this(bank, climbs, speed, flaps, OptionalDouble.empty());
    }

    /** The same, its nose turned to point {@code heading}, whichever way the wind has it go. */
    Wanted pointing(final double heading) {
        return new Wanted(bank, climbs, speed, flaps, OptionalDouble.of(heading));
    }

    /** The same, but going up so fast at least. */
    Wanted atLeast(final double least) {
        return new Wanted(bank, Math.max(least, climbs), speed, flaps, points);
    }

    /** So, but going up so fast, its flaps so far down. */
    Wanted rising(final double other, final double down) {
        return new Wanted(bank, other, speed, down, points);
    }

    /** The same with its flaps down at least so far. */
    Wanted flapped(final double least) {
        return new Wanted(bank, climbs, speed, Math.max(flaps, least), points);
    }
}
