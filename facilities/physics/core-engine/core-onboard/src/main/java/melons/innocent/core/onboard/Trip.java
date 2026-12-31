package melons.innocent.core.onboard;

import melons.innocent.core.motion.Spot;

/**
 * A flight of what can stand in the air, by itself: off, there, and down. In metres and seconds.
 *
 * @param to       where it is to come down, as the world has it
 * @param over     how high over all that is in its way it goes
 * @param speed    and how fast, at the most
 * @param leg      how far it has come
 * @param since    how long it has been in that
 * @param sweep    what it sees of its way
 * @param clearing what it sees of where it is to come down
 */
public record Trip(Spot to, double over, double speed, Leg leg, double since, Sweep sweep, Clearing clearing) {

    /** One begun. */
    public Trip(final Spot to, final double over, final double speed) {
        this(to, over, speed, Leg.RISES, 0, new Sweep(), new Clearing(to));
    }

    /** It come down as near {@code at} as can be, instead. */
    public Trip down(final Spot at) {
        return new Trip(at, over, speed, leg == Leg.RISES ? Leg.GOES : leg, 0, sweep, new Clearing(at));
    }

    Trip next(final Leg other) {
        return new Trip(to, over, speed, other, 0, sweep, clearing);
    }

    Trip on(final double seconds) {
        return new Trip(to, over, speed, leg, since + seconds, sweep, clearing);
    }

    Trip seen(final Sweep other) {
        return new Trip(to, over, speed, leg, since, other, clearing);
    }

    /** Its spot looked for so far; it comes down on it once one is found. */
    Trip found(final Clearing other) {
        return new Trip(other.found() ? other.at() : to, over, speed, leg, since, sweep, other);
    }
}
